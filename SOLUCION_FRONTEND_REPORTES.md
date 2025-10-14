# 🔧 SOLUCIÓN: Error en ComparativaCard - Reportes

## ❌ Error Detectado

```
Uncaught TypeError: Cannot read properties of undefined (reading 'toLocaleString')
  at ComparativaCard (Reportes.tsx:312:27)
```

**Causa:** El componente `ComparativaCard` está intentando acceder a `data.valorActual.toLocaleString()` pero `data` o `data.valorActual` es `undefined`.

---

## ✅ SOLUCIÓN 1: Validar Datos en ComparativaCard

### Archivo: `Reportes.tsx` (o donde esté ComparativaCard)

**ANTES (código con error):**
```typescript
<div className="text-xl font-bold text-white mb-2">
  {data.valorActual.toLocaleString("es-PE")}
</div>
```

**DESPUÉS (código corregido):**
```typescript
<div className="text-xl font-bold text-white mb-2">
  {data?.valorActual?.toLocaleString("es-PE") ?? "0"}
</div>
```

**Explicación:**
- `data?.valorActual` → Uso de optional chaining para evitar errores si es `undefined`
- `?? "0"` → Si es `null` o `undefined`, muestra "0"

---

## ✅ SOLUCIÓN 2: Validar Datos Antes de Renderizar

### En la función que carga los datos comparativos:

**ANTES:**
```typescript
const cargarDatosOverview = async () => {
  const comparativo = await ReportesApi.obtenerComparativo();
  setComparativa(comparativo); // ❌ No valida si tiene datos
};
```

**DESPUÉS:**
```typescript
const cargarDatosOverview = async () => {
  try {
    const comparativo = await ReportesApi.obtenerComparativo();
    
    // ✅ Validar que sea array con datos
    if (Array.isArray(comparativo) && comparativo.length > 0) {
      setComparativa(comparativo);
    } else {
      console.warn("⚠️ No hay datos comparativos");
      setComparativa([]); // Array vacío para evitar errores
    }
  } catch (error) {
    console.error("❌ Error al cargar comparativo:", error);
    setComparativa([]); // Array vacío en caso de error
  }
};
```

---

## ✅ SOLUCIÓN 3: Componente ComparativaCard Completo y Seguro

```typescript
interface ComparativaCardProps {
  data: ReporteComparativoDTO | undefined;
}

const ComparativaCard: React.FC<ComparativaCardProps> = ({ data }) => {
  // ✅ Si no hay datos, mostrar placeholder
  if (!data) {
    return (
      <div className="bg-gray-100 rounded-lg p-4">
        <div className="text-sm text-gray-500 mb-2">Sin datos</div>
        <div className="text-xl font-bold text-gray-400">-</div>
      </div>
    );
  }

  // ✅ Valores con defaults
  const valorActual = data.valorActual ?? 0;
  const valorAnterior = data.valorAnterior ?? 0;
  const diferencia = data.diferencia ?? 0;
  const porcentajeCambio = data.porcentajeCambio ?? 0;
  const tendencia = data.tendencia ?? "ESTABLE";

  // ✅ Determinar color según tendencia
  const getTendenciaColor = () => {
    if (tendencia === "ALZA") return "text-green-600";
    if (tendencia === "BAJA") return "text-red-600";
    return "text-gray-600";
  };

  const getTendenciaIcon = () => {
    if (tendencia === "ALZA") return "↗";
    if (tendencia === "BAJA") return "↘";
    return "→";
  };

  return (
    <div className="bg-white rounded-lg shadow-md p-4">
      {/* Título */}
      <div className="text-sm text-gray-600 mb-2">{data.metrica || "Métrica"}</div>
      
      {/* Valor Actual */}
      <div className="text-2xl font-bold text-gray-900 mb-1">
        {valorActual.toLocaleString("es-PE")}
      </div>
      
      {/* Comparación */}
      <div className={`flex items-center gap-2 text-sm ${getTendenciaColor()}`}>
        <span className="text-lg">{getTendenciaIcon()}</span>
        <span className="font-semibold">{Math.abs(porcentajeCambio).toFixed(1)}%</span>
        <span className="text-gray-500">vs mes anterior</span>
      </div>
      
      {/* Diferencia */}
      <div className="text-xs text-gray-500 mt-1">
        {diferencia > 0 ? "+" : ""}{diferencia.toLocaleString("es-PE")} de diferencia
      </div>
    </div>
  );
};
```

---

## ✅ SOLUCIÓN 4: Manejo de Estado de Carga

```typescript
const Reportes = () => {
  const [comparativa, setComparativa] = useState<ReporteComparativoDTO[]>([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);

  const cargarDatosOverview = async () => {
    setLoading(true);
    setError(null); // ✅ Resetear error anterior
    
    try {
      const comparativo = await ReportesApi.obtenerComparativo();
      
      if (Array.isArray(comparativo) && comparativo.length > 0) {
        setComparativa(comparativo);
      } else {
        setComparativa([]);
        setError("No hay datos comparativos disponibles");
      }
    } catch (error: any) {
      console.error("❌ Error al cargar comparativo:", error);
      setComparativa([]);
      
      // ✅ Mensaje de error específico
      if (error.response?.status === 401) {
        setError("Sesión expirada. Por favor, inicia sesión nuevamente.");
      } else if (error.response?.status === 403) {
        setError("No tienes permisos para ver estos reportes.");
      } else {
        setError("Error al cargar los reportes. Intenta nuevamente.");
      }
    } finally {
      setLoading(false);
    }
  };

  return (
    <div>
      {/* Mostrar error si existe */}
      {error && (
        <div className="bg-red-100 border border-red-400 text-red-700 px-4 py-3 rounded mb-4">
          {error}
        </div>
      )}

      {/* Mostrar loading */}
      {loading ? (
        <div className="text-center py-8">
          <div className="spinner-border" role="status">
            <span className="sr-only">Cargando...</span>
          </div>
        </div>
      ) : (
        /* Renderizar datos */
        <div className="grid grid-cols-1 md:grid-cols-4 gap-4">
          {comparativa.length > 0 ? (
            comparativa.map((item, index) => (
              <ComparativaCard key={index} data={item} />
            ))
          ) : (
            <div className="col-span-4 text-center text-gray-500 py-8">
              No hay datos comparativos para mostrar
            </div>
          )}
        </div>
      )}
    </div>
  );
};
```

---

## 🎯 CAMBIOS ESPECÍFICOS A APLICAR

### 1️⃣ En `Reportes.tsx` línea 312 (donde está el error):

**BUSCA:**
```typescript
{data.valorActual.toLocaleString("es-PE")}
```

**REEMPLAZA POR:**
```typescript
{data?.valorActual?.toLocaleString("es-PE") ?? "0"}
```

### 2️⃣ En toda la función `cargarDatosOverview`:

**AGREGA** al inicio:
```typescript
try {
  // ... código existente
} catch (error) {
  console.error("Error:", error);
  toast.error("Error al cargar reportes");
  setComparativa([]); // ✅ IMPORTANTE: Array vacío
}
```

### 3️⃣ En el `return` del componente:

**BUSCA:**
```typescript
{comparativa.map((item, index) => (
  <ComparativaCard key={index} data={item} />
))}
```

**REEMPLAZA POR:**
```typescript
{comparativa && comparativa.length > 0 ? (
  comparativa.map((item, index) => (
    <ComparativaCard key={index} data={item} />
  ))
) : (
  <div className="text-center text-gray-500 py-4">
    No hay datos comparativos disponibles
  </div>
)}
```

---

## 🧪 PRUEBA RÁPIDA

Después de aplicar los cambios, ejecuta en la consola del navegador:

```javascript
// Verificar que el token existe
console.log('Token:', localStorage.getItem('access_token'));

// Probar endpoint manualmente
fetch('http://localhost:8080/api/reportes/comparativo', {
  headers: {
    'Authorization': `Bearer ${localStorage.getItem('access_token')}`
  }
})
.then(r => r.json())
.then(data => {
  console.log('✅ Datos recibidos:', data);
  console.log('✅ Cantidad de métricas:', data.length);
  console.log('✅ Primera métrica:', data[0]);
})
.catch(err => console.error('❌ Error:', err));
```

**Respuesta esperada:**
```javascript
✅ Datos recibidos: [
  {
    metrica: "Ingresos",
    valorActual: 0,
    valorAnterior: 0,
    diferencia: 0,
    porcentajeCambio: 0,
    tendencia: "ESTABLE"
  },
  // ... más métricas
]
```

---

## 📋 CHECKLIST DE CORRECCIONES

- [ ] Agregar `?.` (optional chaining) en todos los accesos a propiedades
- [ ] Agregar `?? "0"` para valores por defecto
- [ ] Validar que `comparativa` sea un array antes de `.map()`
- [ ] Agregar manejo de errores con `try/catch`
- [ ] Mostrar mensaje cuando no hay datos
- [ ] Verificar que el token se esté enviando en las peticiones

---

## 🚀 RESULTADO FINAL

Después de aplicar estos cambios:

1. ✅ **No más errores de TypeError**
2. ✅ **Muestra "0" o "-" cuando no hay datos**
3. ✅ **Manejo elegante de errores**
4. ✅ **Mensajes claros al usuario**
5. ✅ **Componente robusto y a prueba de fallos**

---

## 💡 NOTA IMPORTANTE

El backend **SÍ está funcionando correctamente** (lo confirmé en los logs). El problema era **solo en el frontend** intentando leer propiedades de datos que aún no habían llegado o eran `undefined`.

Con estas correcciones, el componente:
- ✅ Esperará los datos sin romper
- ✅ Mostrará placeholders mientras carga
- ✅ Manejará errores sin crashear
- ✅ Mostrará mensajes útiles al usuario

¡Aplica estos cambios y los reportes funcionarán perfectamente! 🎉
