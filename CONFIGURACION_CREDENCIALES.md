# README - Configuración de Credenciales

## Variables de Entorno Requeridas

Para ejecutar este proyecto, necesitas configurar las siguientes variables de entorno:

### MERCADO PAGO
```bash
export MP_ACCESS_TOKEN="tu_access_token_de_mercadopago"
export MP_PUBLIC_KEY="tu_public_key_de_mercadopago"
```

### TWILIO SMS (Opcional)
```bash
export TWILIO_ACCOUNT_SID="tu_account_sid_de_twilio"
export TWILIO_AUTH_TOKEN="tu_auth_token_de_twilio"
export TWILIO_FROM_NUMBER="+51XXXXXXXXX"
export SMS_ENABLED="true"
```

### EMAIL (Opcional)
```bash
export EMAIL_ENABLED="true"
export EMAIL_FROM="Tu Gimnasio <no-reply@tudominio.com>"
```

## Valores para Desarrollo Local

**NOTA:** Los valores reales están en el archivo `application.properties` con valores de ejemplo comentados.

Para desarrollo local, puedes:
1. Copiar los valores comentados de `application.properties`
2. Configurarlos como variables de entorno
3. O reemplazar los valores en `application.properties` (NO commitear cambios)

## Seguridad

⚠️ **IMPORTANTE:** Nunca commitear credenciales reales en el repositorio.
- Usar variables de entorno en producción
- Usar secretos de GitHub Actions para CI/CD
- Mantener `.env` en `.gitignore`
