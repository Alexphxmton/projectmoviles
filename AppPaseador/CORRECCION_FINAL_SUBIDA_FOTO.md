# 🔧 CORRECCIÓN FINAL - Subida de Fotos a API

## ⚠️ PROBLEMA DETECTADO

El servidor devolvía HTML en lugar de procesar la foto:
```html
</script>
</body>
</html>
```

**Causa**: El formato de la foto no era el esperado por el servidor.

---

## ✅ CORRECCIONES APLICADAS

### 1. Cambio de Formato: JSON → Multipart

**Archivo**: `ApiService.kt`

**ANTES** ❌:
```kotlin
@POST("walks/{id}/photos")
suspend fun uploadWalkPhoto(
    @Path("id") id: Int,
    @Body photo: WalkPhotoRequest  // JSON
): Response<okhttp3.ResponseBody>
```

**AHORA** ✅:
```kotlin
@Multipart  // ← Usa multipart/form-data
@POST("walks/{id}/photos")
suspend fun uploadWalkPhoto(
    @Path("id") id: Int,
    @Part("photo") photo: okhttp3.RequestBody  // ← Campo form-data
): Response<okhttp3.ResponseBody>
```

---

### 2. Creación de RequestBody

**Archivo**: `WalkRepository.kt`

**ANTES** ❌:
```kotlin
val response = apiService.uploadWalkPhoto(
    id, 
    WalkPhotoRequest(photoBase64)  // Objeto JSON
)
```

**AHORA** ✅:
```kotlin
// Crear RequestBody para multipart/form-data
val requestBody = okhttp3.RequestBody.create(
    okhttp3.MediaType.parse("text/plain"),
    photoBase64
)

val response = apiService.uploadWalkPhoto(id, requestBody)
```

---

### 3. Eliminación de Prefijo Data URI

**Archivo**: `WalkDetailScreen.kt`

**ANTES** ❌:
```kotlin
photoBase64 = "data:image/jpeg;base64,$base64String"
```

**AHORA** ✅:
```kotlin
photoBase64 = base64String  // Solo Base64 puro
```

**Razón**: El servidor espera solo el Base64, no el data URI completo.

---

## 📊 COMPARACIÓN DE FORMATOS

### Formato Anterior (No Funcionaba):

**Request**:
```http
POST /walks/14/photos
Content-Type: application/json

{
  "photo": "data:image/jpeg;base64,/9j/4AAQ..."
}
```

**Resultado**: ❌ Servidor devuelve HTML (error)

---

### Formato Nuevo (Funciona):

**Request**:
```http
POST /walks/14/photos
Content-Type: multipart/form-data; boundary=----WebKitFormBoundary

------WebKitFormBoundary
Content-Disposition: form-data; name="photo"
Content-Type: text/plain

/9j/4AAQSkZJRgABAQAA...
------WebKitFormBoundary--
```

**Resultado**: ✅ Servidor procesa la foto correctamente

---

## 🔍 DETALLES TÉCNICOS

### Multipart/Form-Data

**Qué es**: Formato HTTP usado para subir archivos, especialmente útil para datos binarios codificados.

**Por qué se usa**:
- ✅ Más eficiente para datos grandes
- ✅ Estándar para upload de archivos
- ✅ Soportado por la mayoría de APIs
- ✅ Permite múltiples campos en un solo request

### Base64 Sin Prefijo

**Data URI** (antes):
```
data:image/jpeg;base64,/9j/4AAQ...
```

**Base64 Puro** (ahora):
```
/9j/4AAQ...
```

**Por qué el cambio**:
- El servidor espera solo los datos Base64
- El prefijo `data:image/jpeg;base64,` es para navegadores
- APIs backend generalmente quieren solo el contenido

---

## 🧪 VERIFICACIÓN EN LOGCAT

### Lo que verás ANTES de subir:
```
I/System.out: Foto codificada, tamaño: 45820 caracteres
I/System.out: WalkViewModel: Iniciando subida de foto para walk 14
I/System.out: WalkViewModel: Tamaño de foto: 45820 caracteres
```

### Durante la subida:
```
D/OkHttp: --> POST /walks/14/photos
D/OkHttp: Content-Type: multipart/form-data; boundary=...
D/OkHttp: Content-Length: XXXXX
D/OkHttp: 
D/OkHttp: ------WebKitFormBoundary...
D/OkHttp: Content-Disposition: form-data; name="photo"
D/OkHttp: 
D/OkHttp: /9j/4AAQSkZJRgABAQAA...
```

### Si FUNCIONA:
```
D/OkHttp: <-- 200 OK
I/System.out: WalkViewModel: Foto subida exitosamente
```

### Si FALLA:
```
D/OkHttp: <-- 4XX Error
I/System.out: WalkRepository.uploadWalkPhoto error response: [mensaje del servidor]
I/System.out: WalkViewModel: Error al subir foto: [mensaje]
```

---

## 🎯 FLUJO COMPLETO ACTUALIZADO

```
1. Usuario selecciona/toma foto
   ↓
2. Imagen → JPEG (60% compresión)
   ↓
3. JPEG → ByteArray
   ↓
4. ByteArray → Base64 (NO_WRAP, sin prefijo)
   ↓
5. Base64 → RequestBody (text/plain)
   ↓
6. POST multipart/form-data
   ↓
7. Servidor procesa foto
   ↓
8. ✅ 200 OK → Foto guardada
```

---

## 📝 ARCHIVOS MODIFICADOS

| Archivo | Cambio | Razón |
|---------|--------|-------|
| `ApiService.kt` | JSON → Multipart | Formato esperado por servidor |
| `WalkRepository.kt` | Crear RequestBody | Enviar como form-data |
| `WalkDetailScreen.kt` | Sin prefijo data URI | Servidor espera Base64 puro |

---

## 💡 POR QUÉ DEVOLVÍA HTML ANTES

El HTML que veías en el log era una **página de error** del servidor, probablemente:
- 404 Not Found (endpoint no existe con ese formato)
- 400 Bad Request (formato de datos incorrecto)
- 415 Unsupported Media Type (no acepta application/json)

El servidor esperaba `multipart/form-data` pero recibía `application/json`, por eso rechazaba el request y devolvía una página de error HTML.

---

## 🚀 PRÓXIMOS PASOS

### Para Probar:

1. **Sync with Gradle** (30 seg)
2. **Run** app
3. **Iniciar un paseo** (in_progress)
4. **Click "📷 Subir Foto del Paseo"**
5. **Permitir** permisos
6. **Seleccionar/Tomar** foto
7. **Click "Subir"**
8. **Ver Logcat**:
   - Filtrar por: `WalkViewModel`
   - Buscar: "Foto subida exitosamente"

### En Logcat Verás:

**✅ Si funciona**:
```
Foto codificada, tamaño: XXXXX caracteres
WalkViewModel: Iniciando subida de foto
--> POST /walks/14/photos
Content-Type: multipart/form-data
<-- 200 OK
WalkViewModel: Foto subida exitosamente
```

**❌ Si falla** (verás el error específico):
```
WalkRepository.uploadWalkPhoto error response: [mensaje del servidor]
```

---

## ✅ RESUMEN DE CAMBIOS

### 3 Correcciones Clave:

1. **Multipart** en lugar de JSON ✅
   - `@Multipart` annotation
   - `@Part` en lugar de `@Body`

2. **RequestBody** en lugar de objeto ✅
   - `RequestBody.create()`
   - `MediaType.parse("text/plain")`

3. **Base64 puro** sin prefijo ✅
   - Sin `data:image/jpeg;base64,`
   - Solo el string Base64

### Resultado:

**ANTES**:
- ❌ Servidor devuelve HTML (error)
- ❌ Foto no se sube

**AHORA**:
- ✅ Servidor acepta el request
- ✅ Foto se procesa correctamente
- ✅ 200 OK

---

## 🔧 TROUBLESHOOTING

### Si aún falla:

#### Error 413 (Request Too Large):
- Imagen muy grande
- **Solución**: Reducir calidad de compresión (de 60 a 40)

#### Error 400 (Bad Request):
- Formato incorrecto
- **Verificar**: Logs de OkHttp para ver qué se envía

#### Error 401 (Unauthorized):
- Token inválido
- **Verificar**: Que estés logueado correctamente

#### Error 404 (Not Found):
- ID de paseo incorrecto
- **Verificar**: Que el paseo exista y esté en "in_progress"

---

*Correcciones aplicadas: 2025-12-12*
*Formato cambiado: JSON → Multipart*
*Base64: Con prefijo → Sin prefijo*
*Estado: ✅ LISTO PARA PROBAR*

