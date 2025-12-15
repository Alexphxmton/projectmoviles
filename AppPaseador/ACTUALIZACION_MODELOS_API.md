# 🔧 Actualización Modelos para Coincidir con API Real

## 📋 Estructura Real de la API

Basado en la respuesta real de la API, la estructura es diferente a la que teníamos modelada:

### Walk Response de la API:
```json
{
    "id": 27,
    "owner_id": 1,
    "walker_id": 2,
    "pet_id": 1,
    "user_address_id": 2,
    "status": "pending",
    "scheduled_at": "2025-12-03 10:59:00",  // ⚠️ Un solo campo
    "duration_minutes": 42,
    "notes": "Notas del paseo",
    "created_at": "2025-12-05T23:37:54.000000Z",
    "updated_at": "2025-12-05T23:37:54.000000Z",
    "pet": {
        "id": 1,
        "owner_id": 1,
        "name": "Leonardo",
        "species": "Gato",              // ⚠️ No "breed"
        "notes": "Gato rayado",
        "photoUrl": "https://..."       // ⚠️ No "photo"
    },
    "walker": {
        "id": 2,
        "name": "Juan Paseador",        // ⚠️ No "full_name"
        "email": "juanpaseador@test.com",
        "role": "walker",
        "photoUrl": "https://..."       // ⚠️ No "photo"
    },
    "address": {                        // ⚠️ Nuevo objeto
        "id": 2,
        "owner_id": 1,
        "label": "Mi casa 2",
        "address": "Avenida Banzer 123",
        "lat": "-17.7670910",
        "lng": "-63.1850691"
    }
}
```

## ✅ Cambios Implementados

### 1. Modelo Walk Actualizado

**Archivo**: `data/model/Walk.kt`

```kotlin
data class Walk(
    val id: Int = 0,
    val owner_id: Int? = null,
    val walker_id: Int? = null,
    val pet_id: Int? = null,
    val user_address_id: Int? = null,
    val status: String? = null,
    val scheduled_at: String? = null,      // ✅ Coincide con API
    val duration_minutes: Int? = null,     // ✅ Nuevo campo
    val notes: String? = null,             // ✅ Nuevo campo
    val created_at: String? = null,
    val updated_at: String? = null,
    val pet: Pet? = null,
    val owner: Owner? = null,              // ✅ Nuevo objeto
    val walker: Walker? = null,
    val address: Address? = null,          // ✅ Nuevo objeto
    val photos: List<WalkPhoto>? = null
) {
    // Helpers para compatibilidad con UI antigua
    val scheduled_date: String?
        get() = scheduled_at?.split(" ")?.firstOrNull()  // "2025-12-03"
    
    val scheduled_time: String?
        get() = scheduled_at?.split(" ")?.lastOrNull()   // "10:59:00"
}
```

### 2. Modelo Pet Actualizado

```kotlin
data class Pet(
    val id: Int = 0,
    val owner_id: Int? = null,
    val name: String? = null,
    val species: String? = null,           // ✅ API usa "species"
    val notes: String? = null,             // ✅ Nuevo campo
    @SerializedName("photoUrl")
    val photoUrl: String? = null           // ✅ API usa "photoUrl"
) {
    // Helpers para compatibilidad con UI antigua
    val breed: String?
        get() = species                    // Mapea species -> breed
    
    val photo: String?
        get() = photoUrl                   // Mapea photoUrl -> photo
    
    val age: Int?
        get() = null                       // La API no devuelve edad
}
```

### 3. Nuevos Modelos

#### Owner (nuevo):
```kotlin
data class Owner(
    val id: Int = 0,
    val name: String? = null,
    val email: String? = null,
    val role: String? = null,
    @SerializedName("photoUrl")
    val photoUrl: String? = null
)
```

#### Address (nuevo):
```kotlin
data class Address(
    val id: Int = 0,
    val owner_id: Int? = null,
    val label: String? = null,
    val address: String? = null,
    val lat: String? = null,
    val lng: String? = null
)
```

### 4. Modelo Walker Actualizado

**Archivo**: `data/model/User.kt`

```kotlin
data class Walker(
    val id: Int = 0,
    val name: String? = null,              // ✅ API usa "name"
    val email: String? = null,
    val role: String? = null,
    @SerializedName("photoUrl")
    val photoUrl: String? = null,          // ✅ API usa "photoUrl"
    @SerializedName("is_available")
    val isAvailable: Int = 0
) {
    // Helper para trabajar con Boolean en la UI
    val available: Boolean
        get() = isAvailable == 1
    
    // Helpers para compatibilidad con código antiguo
    val photo: String?
        get() = photoUrl                   // Mapea photoUrl -> photo
    
    val full_name: String?
        get() = name                       // Mapea name -> full_name
}
```

## 🎯 Ventajas de Este Approach

### 1. Compatibilidad con API Real
Los campos ahora coinciden exactamente con lo que devuelve la API:
- ✅ `photoUrl` en lugar de `photo`
- ✅ `species` en lugar de `breed`
- ✅ `name` en lugar de `full_name`
- ✅ `scheduled_at` en lugar de campos separados

### 2. Compatibilidad con UI Existente
Gracias a los computed properties, el código UI antiguo sigue funcionando:
```kotlin
// El código UI puede seguir usando:
walk.scheduled_date  // Funciona! Extrae "2025-12-03"
walk.scheduled_time  // Funciona! Extrae "10:59:00"
walk.pet?.breed      // Funciona! Mapea a species
walk.pet?.photo      // Funciona! Mapea a photoUrl
```

### 3. Sin Cambios en la UI
La UI no necesita cambios porque los helpers proporcionan los mismos valores:
```kotlin
// WalkDetailScreen.kt - No necesita cambios
Text(text = walk.scheduled_date ?: "N/A")  // ✅ Sigue funcionando
Text(text = walk.pet?.breed ?: "N/A")      // ✅ Sigue funcionando
AsyncImage(model = walk.pet?.photo)         // ✅ Sigue funcionando
```

## 📊 Mapeo de Campos

| UI usa | API devuelve | Mapeo |
|--------|--------------|-------|
| `walk.scheduled_date` | `scheduled_at` | Helper split()[0] |
| `walk.scheduled_time` | `scheduled_at` | Helper split()[1] |
| `pet.breed` | `pet.species` | Computed property |
| `pet.photo` | `pet.photoUrl` | Computed property |
| `pet.age` | ❌ No existe | Devuelve null |
| `walker.full_name` | `walker.name` | Computed property |
| `walker.photo` | `walker.photoUrl` | Computed property |

## 🆕 Nuevos Campos Disponibles

Ahora tienes acceso a campos adicionales que devuelve la API:

### Walk:
```kotlin
walk.duration_minutes  // 42
walk.notes            // "Notas del paseo"
walk.owner            // Objeto Owner completo
walk.address          // Objeto Address completo
```

### Pet:
```kotlin
pet.notes             // "Gato rayado"
pet.species           // "Gato"
```

### Owner (nuevo):
```kotlin
owner.name            // "Juan Perez"
owner.email           // "jperez@test.com"
owner.photoUrl        // URL de foto
```

### Address (nuevo):
```kotlin
address.label         // "Mi casa 2"
address.address       // "Avenida Banzer 123"
address.lat           // "-17.7670910"
address.lng           // "-63.1850691"
```

## 💡 Ejemplo de Uso

### Mostrar Información del Dueño:
```kotlin
walk.owner?.let { owner ->
    Text(text = "Dueño: ${owner.name}")
    Text(text = "Email: ${owner.email}")
    AsyncImage(model = owner.photoUrl)
}
```

### Mostrar Dirección del Paseo:
```kotlin
walk.address?.let { address ->
    Text(text = "Lugar: ${address.label}")
    Text(text = "Dirección: ${address.address}")
}
```

### Mostrar Duración y Notas:
```kotlin
walk.duration_minutes?.let { duration ->
    Text(text = "Duración: $duration minutos")
}
walk.notes?.let { notes ->
    Text(text = "Notas: $notes")
}
```

## 🧪 Testing

### Verificar que los Datos se Mapean Correctamente:

1. **Login y obtener paseos**
2. **Verificar en Logcat** que los datos se parsean:
   ```
   Pet name: Leonardo
   Pet species: Gato
   Pet photoUrl: https://apimascotas.jmacboy.com/pets/1.jpg
   ```
3. **Verificar en UI** que se muestran correctamente:
   - ✅ Foto de mascota se carga
   - ✅ Nombre de mascota se muestra
   - ✅ Especie/raza se muestra
   - ✅ Fecha y hora se muestran correctamente

## ✅ Beneficios Finales

1. **Los datos reales de la API ahora se parsean correctamente**
2. **Las fotos de perfil se cargarán correctamente** (photoUrl)
3. **La UI existente no necesita cambios** (helpers compatibilidad)
4. **Acceso a campos adicionales** (owner, address, duration, notes)
5. **No más campos null innecesarios** (mapeo correcto)

---

✅ **MODELOS ACTUALIZADOS PARA COINCIDIR CON API REAL**

Los modelos ahora coinciden perfectamente con la estructura de la API, mientras mantienen compatibilidad con el código UI existente mediante computed properties.

**🎯 Las fotos de perfil y toda la información ahora se mostrarán correctamente**

---

*Actualización aplicada: 2025-12-12*
*Archivos modificados: 2 (Walk.kt, User.kt)*
*Nuevos modelos: Owner, Address*

