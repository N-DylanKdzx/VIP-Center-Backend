package com.gimnasio.fit.serviceImpl;

import com.gimnasio.fit.dto.PagoRequestDto;
import com.gimnasio.fit.dto.PagoResponseDto;
import com.gimnasio.fit.entity.Cliente;
import com.gimnasio.fit.entity.Pago;
import com.gimnasio.fit.repository.ClienteRepository;
import com.gimnasio.fit.repository.PagoRepository;
import com.gimnasio.fit.service.PagoService;
import com.mercadopago.MercadoPagoConfig;
import com.mercadopago.client.preference.*;
import com.mercadopago.resources.preference.Preference;
import net.glxn.qrgen.QRCode;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.persistence.EntityNotFoundException;

import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Base64;
import java.util.List;
import java.util.UUID;

@Service
public class PagoServiceImpl extends PagoService {

    private final PagoRepository pagoRepository;
    private final ClienteRepository clienteRepository;

    @Value("${mercadopago.access.token}")
    private String mercadoPagoToken;
    
    // Constructor explícito que llama al super con los repositorios requeridos
    public PagoServiceImpl(
        com.gimnasio.fit.repository.PreferenciaMPRepository preferenciaMPRepository,
        ClienteRepository clienteRepository,
        PagoRepository pagoRepository,
        com.gimnasio.fit.service.NotificationService notificationService
    ) {
        super(preferenciaMPRepository, clienteRepository, pagoRepository, notificationService);
        this.clienteRepository = clienteRepository;
        this.pagoRepository = pagoRepository;
    }

    @Value("${app.webhook.base}")
    private String webhookBase;

    // ========== Crear preferencia ==========
    @Override @Transactional
    public PagoResponseDto crearPreferencia(PagoRequestDto dto) throws Exception {
        Cliente cliente = clienteRepository.findById(dto.getClienteId())
                .orElseThrow(() -> new EntityNotFoundException("Cliente no encontrado: " + dto.getClienteId()));

        // Configurar token
        MercadoPagoConfig.setAccessToken(mercadoPagoToken);

        // Ítem
        PreferenceItemRequest item = PreferenceItemRequest.builder()
                .title("Membresía " + dto.getPlanNombre() + " - VIP CENTER FIT")
                .quantity(1)
                .unitPrice(new BigDecimal(dto.getMonto()))
                .currencyId("PEN")
                .description("Plan " + dto.getPlanNombre() + " (" + dto.getPlanDias() + " días)")
                .build();

        // Comprador
        PreferencePayerRequest payer = PreferencePayerRequest.builder()
                .email(dto.getEmailCliente())
                .build();

        // Back URLs (UI)
        PreferenceBackUrlsRequest backUrls = PreferenceBackUrlsRequest.builder()
                .success("http://localhost:5173/pago-exitoso")
                .failure("http://localhost:5173/pago-fallido")
                .pending("http://localhost:5173/pago-pendiente")
                .build();

        // Construir preferencia
        PreferenceRequest request = PreferenceRequest.builder()
                .items(List.of(item))
                .payer(payer)
                .backUrls(backUrls)
                .autoReturn("approved")
                .notificationUrl(webhookBase + "/api/pagos/webhook") // ← Webhook público (ngrok)
                .externalReference(dto.getClienteId() + "|" + dto.getPlanDias() + "|" + dto.getPlanNombre())
                .build();

        PreferenceClient client = new PreferenceClient();
        Preference preference = client.create(request);

        // Guardar pago PENDIENTE
        Pago pago = new Pago();
        pago.setCliente(cliente);
        pago.setPlanNombre(dto.getPlanNombre());
        pago.setPlanDias(dto.getPlanDias());
        pago.setMontoFinal(BigDecimal.valueOf(dto.getMonto()));
        pago.setEstado("pendiente");
        pago.setMpPreferenceId(preference.getId());
        pagoRepository.save(pago);

// ✅ Generar QR
        ByteArrayOutputStream stream = QRCode
                .from(preference.getInitPoint())
                .withSize(300, 300)
                .stream();

        String qrBase64 = Base64.getEncoder().encodeToString(stream.toByteArray());

// ✅ Retornar respuesta completa con QR + link
        return PagoResponseDto.builder()
                .preferenceId(preference.getId())
                .initPoint(preference.getInitPoint())
                .status("pendiente")
                .message("Preferencia creada exitosamente")
                .qrCodeBase64("data:image/png;base64," + qrBase64)
                .build();
    }

    // ========== Webhook ==========
    @Override @Transactional
    public void procesarWebhook(String topic, String action, String id, String body) {
        try {
            Pago pago = pagoRepository.findAll().stream()
                    .filter(p -> id.equals(p.getMpPaymentId()) || "pendiente".equals(p.getEstado()))
                    .findFirst()
                    .orElse(null);

            if (pago != null && pago.getMpPaymentId() == null) {
                pago.setMpPaymentId(id);
            }

            if (pago != null) {
                pago.setEstado("aprobado");
                pago.setMpPayload(body);
                pagoRepository.save(pago);

                Cliente cliente = pago.getCliente();
                LocalDate hoy = LocalDate.now();
                LocalDate base = (cliente.getFechaVencimiento() != null && cliente.getFechaVencimiento().isAfter(hoy))
                        ? cliente.getFechaVencimiento()
                        : hoy;

                cliente.setFechaVencimiento(base.plusDays(pago.getPlanDias()));

                if (cliente.getQrAcceso() == null || cliente.getQrAcceso().isBlank()) {
                    cliente.setQrAcceso(UUID.randomUUID().toString());
                    cliente.setQrActivo(true);
                } else {
                    cliente.setQrActivo(true);
                }

                clienteRepository.save(cliente);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
