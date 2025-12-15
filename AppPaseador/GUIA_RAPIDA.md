# 🚀 GUÍA RÁPIDA - 3 Pasos para Ejecutar

## ⚡ Inicio Rápido

## ⚠️ CORRECCIÓN CRÍTICA APLICADA

El API requiere `is_available` con valores **0 y 1** (no `available` con true/false).
✅ **YA ESTÁ CORREGIDO** - El código ahora envía el formato correcto.

Ver detalles en: `CORRECCION_IS_AVAILABLE.md`

---

### 📍 Paso 1: Configurar Java (2 minutos)

1. Abrir Android Studio
2. `File` → `Settings` (o `Ctrl + Alt + S`)
3. `Build, Execution, Deployment` → `Build Tools` → `Gradle`
4. En "Gradle JDK": 
   - ✅ Seleccionar **Java 17** (si aparece)
   - 📥 O click en "Download JDK" → Seleccionar versión 17
5. `Apply` → `OK`

---

### 🐘 Paso 2: Sincronizar Proyecto (3-5 minutos)

1. Click en el ícono del **elefante con flecha** 🐘 en la toolbar
2. O: `File` → `Sync Project with Gradle Files`
3. ⏳ Esperar a que termine (barra de progreso abajo)
4. ✅ Debería decir "BUILD SUCCESSFUL"

---

### ▶️ Paso 3: Ejecutar (1 minuto)

1. Click en el botón verde **Run** ▶️
2. O presionar `Shift + F10`
3. Seleccionar dispositivo/emulador
4. ⏳ Esperar instalación
5. 🎉 App se abre automáticamente

---

## 🧪 Probar el Switch de Disponibilidad

### 1️⃣ Login
```
Email: (tu email registrado)
Password: (tu contraseña)
```

### 2️⃣ Ver el Switch
Estarás en la pantalla **Home** con:
- Card de "Disponibilidad"
- Switch (ON/OFF)
- Botones "Mis Paseos" y "Mis Reviews"

### 3️⃣ Click en el Switch
**Deberías ver:**
- ⚪ Loading spinner (pequeño, al lado del switch)
- 🔄 Switch cambia de estado inmediatamente
- ✅ (Si funciona) Estado cambia y se mantiene
- ❌ (Si falla) Aparece mensaje de error en Snackbar

### 4️⃣ Verificar Persistencia
1. Cierra la app completamente (swipe desde recientes)
2. Vuelve a abrir la app
3. ✅ El switch debería mantener el último estado

---

## 🎬 Comportamiento Esperado

### ✅ Con Conexión a Internet:
```
Click en switch
    ↓
[⚪] Loading 1-2 segundos
    ↓
[✓] Switch cambia de color
    ↓
[✓] Estado se guarda
```

### ⚠️ Sin Conexión:
```
Click en switch
    ↓
[⚪] Loading 1-2 segundos
    ↓
[❌] Snackbar: "Error: No se pudo conectar..."
    ↓
[↩️] Switch vuelve al estado anterior
    ↓
[✓] Puedes hacer click en "OK" para cerrar el mensaje
```

### 🔄 Cerrar y Abrir App:
```
Switch está en ON
    ↓
Cerrar app
    ↓
Abrir app de nuevo
    ↓
[✓] Switch sigue en ON
```

---

## 🎯 ¿Qué Cambió?

### Antes ❌:
- Switch no respondía
- No había feedback visual
- Estado no persistía
- Sin manejo de errores

### Ahora ✅:
- ✅ Switch responde inmediatamente
- ✅ Loading spinner visible
- ✅ Estado persiste en DataStore
- ✅ Errores se muestran en Snackbar
- ✅ Funciona incluso sin conexión

---

## 🐛 Troubleshooting Rápido

### ❌ Error: "Gradle JDK version 11 required"
**Solución:** Ver Paso 1 arriba → Configurar Java 17

### ❌ No compila / muchos errores rojos
**Solución:** `File` → `Sync Project with Gradle Files`

### ❌ App no se instala
**Solución:** 
- Verificar que el emulador/dispositivo está conectado
- Build → Clean Project
- Build → Rebuild Project

### ❌ Switch no responde al click
**Solución:**
- Verificar que tienes permisos de ubicación
- Revisar Logcat para ver el error
- Ver `SOLUCION_ERROR_JAVA.md` para más detalles

### ❌ Siempre muestra error
**Solución:**
- Verificar conexión a internet
- El endpoint del servidor puede no existir
- Revisar Logcat: buscar "WalkerRepository.updateAvailability"

---

## 📱 Capturas Esperadas

### Pantalla Home - Estado OFF:
```
┌───────────────────────────────┐
│  Inicio - Paseador      [🚪]  │
├───────────────────────────────┤
│                               │
│    Aplicación Paseador        │
│                               │
│  ┌─────────────────────────┐  │
│  │   Disponibilidad        │  │
│  │                         │  │
│  │ No disponible    [OFF]  │  │
│  └─────────────────────────┘  │
│                               │
│  ┌─────────────────────────┐  │
│  │     Mis Paseos          │  │
│  └─────────────────────────┘  │
│                               │
│  ┌─────────────────────────┐  │
│  │     Mis Reviews         │  │
│  └─────────────────────────┘  │
│                               │
└───────────────────────────────┘
```

### Durante Loading:
```
┌─────────────────────────┐
│   Disponibilidad        │
│                         │
│ Disponible    [⚪] [ON] │ ← Loading spinner
└─────────────────────────┘
```

### Con Error:
```
┌─────────────────────────────────┐
│                                 │
│  ┌───────────────────────────┐  │
│  │ ❌ Error al actualizar    │  │
│  │    disponibilidad         │  │
│  │                    [OK]   │  │
│  └───────────────────────────┘  │
└─────────────────────────────────┘
```

---

## 📖 Documentación Adicional

- 📄 `RESUMEN_EJECUTIVO.md` - Resumen completo
- 📄 `CAMBIOS_DISPONIBILIDAD.md` - Detalles técnicos
- 📄 `SOLUCION_ERROR_JAVA.md` - Solución error compilación
- 📄 `README.md` - Documentación general del proyecto

---

## ✅ Checklist Final

- [ ] Java 17 configurado
- [ ] Proyecto sincronizado
- [ ] App instalada y ejecutándose
- [ ] Switch de disponibilidad funciona
- [ ] Loading spinner aparece
- [ ] Estado persiste al cerrar/abrir
- [ ] Mensajes de error se muestran (si aplica)

---

🎉 **¡Listo! El problema está resuelto.**

Si todo funciona, marca todos los checkboxes ✅

Si hay problemas, revisa los archivos de documentación adicionales.

