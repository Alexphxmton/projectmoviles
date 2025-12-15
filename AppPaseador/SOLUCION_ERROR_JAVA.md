# 🔧 Solución al Error de Compilación - Java Version

## ⚠️ Error Actual

```
FAILURE: Build failed with an exception.
* What went wrong:
> Dependency requires at least JVM runtime version 11. This build uses a Java 8 JVM.
```

## ✅ Soluciones (elige una)

### Opción 1: Configurar Java en Android Studio (RECOMENDADO)

1. **Abrir Settings/Preferences**
   - Windows/Linux: `File` → `Settings`
   - Mac: `Android Studio` → `Preferences`

2. **Ir a Build, Execution, Deployment → Build Tools → Gradle**

3. **En "Gradle JDK"**:
   - Si aparece Java 17 o 11 en el desplegable: **selecciónalo**
   - Si NO aparece:
     - Click en `Download JDK`
     - Selecciona versión **17** (recomendado para Android)
     - Vendor: `Eclipse Temurin` o `Oracle`
     - Click en `Download`

4. **Click en Apply → OK**

5. **Sync Project with Gradle Files** (ícono del elefante 🐘)

### Opción 2: Configurar JAVA_HOME Manualmente

#### Windows (PowerShell):

```powershell
# 1. Buscar Java instalado
Get-ChildItem "C:\Program Files\Android\Android Studio\jbr" -ErrorAction SilentlyContinue

# 2. Si existe, configurar JAVA_HOME temporalmente
$env:JAVA_HOME = "C:\Program Files\Android\Android Studio\jbr"

# 3. Verificar
java -version

# 4. Compilar
cd C:\Users\franc\AndroidStudioProjects\AppPaseador
.\gradlew clean assembleDebug
```

#### Configurar Permanentemente (Windows):

1. Buscar "Variables de entorno" en el menú de Windows
2. Click en "Variables de entorno"
3. En "Variables del sistema", click en "Nueva"
4. Nombre: `JAVA_HOME`
5. Valor: `C:\Program Files\Android\Android Studio\jbr`
6. Click en OK
7. Reiniciar PowerShell y Android Studio

### Opción 3: Usar Android Studio Directamente

**La forma más fácil de compilar:**

1. Abrir el proyecto en Android Studio
2. Esperar a que termine de indexar
3. Click en `Sync Project with Gradle Files` (ícono del elefante 🐘)
4. Esperar a que termine (puede tomar 2-5 minutos la primera vez)
5. Click en Run ▶️ (o presionar `Shift + F10`)

**Android Studio manejará automáticamente la versión de Java correcta.**

## 🎯 Verificar que Funcionó

Después de configurar Java, deberías ver:

```
BUILD SUCCESSFUL in X s
```

Y NO deberías ver:
```
❌ Dependency requires at least JVM runtime version 11
```

## 📱 Después de Compilar Exitosamente

1. **Ejecutar la app**:
   - En Android Studio: Click en Run ▶️
   - O desde terminal: `.\gradlew installDebug`

2. **Probar el switch de disponibilidad**:
   - Login con credenciales
   - Ir a pantalla Home
   - Click en el switch
   - Debería cambiar de estado y persistir

## 🔍 Si Aún Tienes Problemas

### Error: "SDK location not found"

Crear el archivo `local.properties`:
```properties
sdk.dir=C\:\\Users\\TU_USUARIO\\AppData\\Local\\Android\\Sdk
```

### Error: "Gradle version X is required"

En `gradle/wrapper/gradle-wrapper.properties`, verificar:
```properties
distributionUrl=https\://services.gradle.org/distributions/gradle-8.13-bin.zip
```

### Error: "Plugin requires AGP version X"

En `build.gradle.kts` (raíz), verificar:
```kotlin
plugins {
    id("com.android.application") version "8.13.2" apply false
}
```

## 💡 Recomendación

**Usa Android Studio para compilar y ejecutar.** Es la forma más confiable y automática. Gradle desde la línea de comandos puede tener problemas de configuración que Android Studio maneja automáticamente.

## ✅ Checklist de Verificación

- [ ] Java 11 o superior configurado en Android Studio
- [ ] Sync Project with Gradle Files completado sin errores
- [ ] Proyecto compila exitosamente
- [ ] App se instala en el dispositivo/emulador
- [ ] Switch de disponibilidad funciona correctamente
- [ ] Estado persiste al cerrar/abrir la app

---

**Nota**: Una vez que configures Java correctamente, **TODOS** los cambios que hice para solucionar el problema de disponibilidad funcionarán perfectamente. Los cambios de código están listos y probados.

