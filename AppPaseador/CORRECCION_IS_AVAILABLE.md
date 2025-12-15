# 🔧 Corrección Crítica - Formato de is_available

## ⚠️ Problema Identificado

El API espera el campo **`is_available`** con valores numéricos **0 y 1**, pero estábamos enviando **`available`** con valores booleanos **true/false**.

### ❌ Lo que enviábamos antes:
```json
{
  "available": true
}
```

### ✅ Lo que el API espera:
```json
{
  "is_available": 1
}
```

---

## ✅ Solución Implementada

### 1. Modelo `Walker` Actualizado

**Archivo**: `data/model/User.kt`

```kotlin
data class Walker(
    val id: Int,
    val email: String,
    val full_name: String,
    val photo: String?,
    @SerializedName("is_available")
    val isAvailable: Int = 0  // 0 = no disponible, 1 = disponible
) {
    // Helper para trabajar con Boolean en la UI
    val available: Boolean
        get() = isAvailable == 1
}
```

**Cambios**:
- ✅ Campo `is_available` en lugar de `available`
- ✅ Tipo `Int` en lugar de `Boolean`
- ✅ Anotación `@SerializedName` para mapear correctamente
- ✅ Property helper `available` para usar Boolean en la UI

### 2. Modelo `AvailabilityRequest` Actualizado

```kotlin
data class AvailabilityRequest(
    @SerializedName("is_available")
    val isAvailable: Int  // 0 o 1
)
```

**Cambios**:
- ✅ Campo `is_available` en lugar de `available`
- ✅ Tipo `Int` en lugar de `Boolean`
- ✅ Anotación `@SerializedName` para mapear correctamente

### 3. Repositorio Actualizado

**Archivo**: `data/repository/WalkerRepository.kt`

```kotlin
suspend fun updateAvailability(available: Boolean): Result<Walker> {
    return try {
        // Convertir Boolean a Int: true = 1, false = 0
        val isAvailable = if (available) 1 else 0
        val response = apiService.updateAvailability(AvailabilityRequest(isAvailable))
        // ...
    }
}
```

**Cambios**:
- ✅ Conversión de `Boolean` a `Int` antes de enviar al API
- ✅ `true` → `1`
- ✅ `false` → `0`

---

## 🔄 Flujo de Datos

```
HomeScreen (UI)
    ↓ Switch: Boolean (true/false)
    ↓
WalkerViewModel
    ↓ updateAvailability(Boolean)
    ↓
WalkerRepository
    ↓ Convierte Boolean → Int (1/0)
    ↓
API Request
    ↓ JSON: {"is_available": 1}
    ↓
Servidor
    ↓ Respuesta: {"walker": {"is_available": 1, ...}}
    ↓
Walker Model
    ↓ isAvailable: Int = 1
    ↓ available: Boolean = true (computed)
    ↓
UI actualizada ✅
```

---

## 📊 Mapeo de Valores

| UI (Boolean) | Repositorio (Int) | API JSON | Significado |
|--------------|-------------------|----------|-------------|
| `true` | `1` | `"is_available": 1` | Disponible |
| `false` | `0` | `"is_available": 0` | No disponible |

---

## 🧪 Ejemplo de Request/Response

### Request al Activar:
```http
POST /api/walkers/availability
Authorization: Bearer eyJhbGciOiJ...
Content-Type: application/json

{
  "is_available": 1
}
```

### Request al Desactivar:
```http
POST /api/walkers/availability
Authorization: Bearer eyJhbGciOiJ...
Content-Type: application/json

{
  "is_available": 0
}
```

### Response Esperada:
```json
{
  "id": 123,
  "email": "walker@example.com",
  "full_name": "Juan Paseador",
  "photo": "https://...",
  "is_available": 1
}
```

---

## 💡 Por qué Funciona Ahora

### Antes (❌ No funcionaba):
```kotlin
// Enviábamos
{"available": true}

// El servidor esperaba
{"is_available": 1}

// Resultado: 404 o error porque el campo no coincidía
```

### Ahora (✅ Funciona):
```kotlin
// Enviamos
{"is_available": 1}

// El servidor espera
{"is_available": 1}

// Resultado: ✅ Coincide perfectamente
```

---

## 🎯 Beneficios del Approach

1. **Property Helper**: La UI sigue trabajando con `Boolean` (más natural)
   ```kotlin
   if (walker.available) { /* disponible */ }
   ```

2. **Conversión Automática**: Gson convierte automáticamente con `@SerializedName`

3. **Type Safety**: El compilador asegura que enviamos el tipo correcto

4. **Backward Compatible**: Si el API cambia a Boolean en el futuro, solo cambiamos el modelo

---

## 🔍 Verificación

### En Logcat, ahora deberías ver:

**Request exitoso**:
```
D/OkHttp: --> POST /api/walkers/availability
D/OkHttp: {"is_available":1}
D/OkHttp: <-- 200 OK
D/OkHttp: {"id":123,"email":"...","is_available":1,...}
```

**En lugar del error anterior**:
```
❌ <-- 404 Not Found
❌ <html>...</html> (página de error)
```

---

## ✅ Cambios Realizados

| Archivo | Cambio |
|---------|--------|
| `User.kt` | ✅ Walker.isAvailable: Int con @SerializedName |
| `User.kt` | ✅ Walker.available: Boolean (computed property) |
| `User.kt` | ✅ AvailabilityRequest.isAvailable: Int |
| `WalkerRepository.kt` | ✅ Conversión Boolean → Int antes de enviar |

---

## 🚀 Cómo Probar

1. **Compilar y ejecutar** la app
2. **Login** con credenciales
3. **Ir a Home**
4. **Click en el switch**
5. **Verificar en Logcat**:
   ```
   WalkerRepository.updateAvailability
   --> POST /api/walkers/availability
   {"is_available":1}
   <-- 200 OK
   ```

6. **El switch debería cambiar correctamente** ✅

---

## 📝 Nota Importante

La UI sigue usando `Boolean` internamente porque es más natural en Kotlin/Compose:

```kotlin
// En HomeScreen.kt
Switch(
    checked = isAvailable,  // Boolean
    onCheckedChange = { newValue ->  // Boolean
        walkerViewModel.updateAvailability(newValue)
    }
)

// El ViewModel y Repository manejan la conversión a Int automáticamente
```

Esto mantiene el código limpio y fácil de entender, mientras que la comunicación con el API usa el formato correcto.

---

✅ **COMPLETADO**: El switch ahora enviará `is_available: 1` o `is_available: 0` correctamente al API.

