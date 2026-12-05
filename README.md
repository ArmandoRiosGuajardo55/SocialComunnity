# Social Community

[![Release automática](https://github.com/ArmandoRiosGuajardo55/SocialComunnity/actions/workflows/release.yml/badge.svg)](https://github.com/ArmandoRiosGuajardo55/SocialComunnity/actions/workflows/release.yml)
[![Último release](https://img.shields.io/github/v/release/ArmandoRiosGuajardo55/SocialComunnity?label=descargar%20APK)](https://github.com/ArmandoRiosGuajardo55/SocialComunnity/releases/latest)

Red social para Android: publica texto, fotos y videos, sigue a otras personas, comenta y recibe notificaciones.

> Estado: **Alpha** (en desarrollo).

<!-- Agrega aquí capturas de pantalla, por ejemplo: ![Inicio](docs/inicio.png) -->

## Qué es

Social Community es una aplicación móvil para Android donde cada persona crea su cuenta, comparte publicaciones con texto, fotos o videos, sigue a otras cuentas y conversa en los comentarios. Todo se actualiza en tiempo real y los avisos llegan como notificaciones del teléfono.

## Por qué

Nació como un proyecto para construir una aplicación completa de punta a punta: una interfaz moderna con Jetpack Compose, cuentas y datos en la nube con Firebase, archivos multimedia con Cloudinary y publicación automática de versiones con GitHub Actions.

## Funciones

**Cuenta**
- Registro con nombre, correo, contraseña, fecha de nacimiento y aceptación de términos.
- Inicio de sesión. Quien abre la app por primera vez ve primero el registro; quien ya tuvo sesión, el inicio de sesión.
- Una sola cuenta por correo.
- Recuperar la contraseña con un enlace que llega al correo.

**Publicaciones**
- Crear publicaciones con texto, foto o video.
- Me gusta, comentarios y compartir. Borrar y copiar el texto de tus propias publicaciones.
- Responder a un comentario: la persona recibe una notificación.
- Vista previa de fotos a pantalla completa con zoom (pellizcar, arrastrar y doble toque).
- Reproductor de video con controles que se ocultan solos.

**Personas**
- Buscar cuentas, con historial de búsquedas recientes.
- Seguir y dejar de seguir. Listas de **seguidores** y **siguiendo**, en tu perfil y en el de otras cuentas.
- Perfil con foto, biografía, estadísticas y publicaciones.
- Recorte de la foto de perfil antes de subirla (mover y hacer zoom detrás de un círculo).

**Notificaciones**
- Avisos de me gusta, comentarios, respuestas y nuevos seguidores.
- Al tocar una notificación se abre la publicación (con el comentario resaltado) o el perfil de quien te siguió.
- Avisos en la barra de notificaciones de Android, también con la app cerrada (ver el paso 4 de [Cómo desarrollar](#cómo-desarrollar)).

**Experiencia de uso**
- Tema claro, oscuro o el del sistema.
- Deslizar de lado para pasar entre Inicio, Videos, Buscar y Perfil.
- La barra inferior se oculta al bajar por una lista y vuelve al subir.
- Pantalla de arranque con el logo de la app.

## Cómo funciona

```mermaid
flowchart LR
    A[App Android] -->|correo y contraseña| B[Firebase Authentication]
    A -->|publicaciones, comentarios, seguidores| C[(Cloud Firestore)]
    A -->|fotos y videos| D[Cloudinary]
    C -->|nueva notificación| E[Cloud Function]
    E -->|mensaje push| F[Firebase Cloud Messaging]
    F --> A
```

- **Cuentas:** Firebase Authentication maneja el registro, el inicio de sesión y la recuperación de contraseña.
- **Datos:** Cloud Firestore guarda los perfiles y a quién sigue cada persona (`usuarios`), las publicaciones con sus comentarios (`publicaciones`) y los avisos (`notificaciones`). La app escucha los cambios en tiempo real.
- **Fotos y videos:** la app los sube directo a Cloudinary con un *upload preset* sin firma. En Firestore solo se guarda la dirección del archivo.
- **Notificaciones:** cada me gusta, comentario, respuesta o seguidor crea un aviso en Firestore. Con la app abierta o en segundo plano se muestra en el teléfono. Con la app cerrada, una Cloud Function lo envía como mensaje push.
- **Versiones:** cada push a la rama principal compila la app y publica un release con el APK (ver [Releases automáticas](#releases-automáticas)).

## Prerequisitos

- **Android Studio** reciente (incluye el JDK y el SDK de Android).
- Un teléfono con **Android 7.0 (API 24)** o superior, o un emulador.
- Una cuenta de **Firebase** y una de **Cloudinary** (ambas con plan gratuito).
- Solo para las notificaciones con la app cerrada: **Node.js 22** y la CLI de Firebase, y el plan **Blaze** de Firebase (pago por uso, con cuota gratuita amplia).

## Stack tecnológico

| Área | Herramienta |
|---|---|
| Lenguaje e interfaz | Kotlin 2.2, Jetpack Compose (Material 3) |
| Cuentas | Firebase Authentication (correo y contraseña) |
| Base de datos | Cloud Firestore |
| Notificaciones push | Firebase Cloud Messaging y Cloud Functions (Node.js) |
| Fotos y videos | Cloudinary (subida sin firma con OkHttp) |
| Compilación | Gradle 9.5 |
| Integración continua | GitHub Actions |
| Versión mínima de Android | 7.0 (API 24) |

## Cómo instalar

Para usar la app sin compilar nada:

1. Entra a la página de [**Releases**](https://github.com/ArmandoRiosGuajardo55/SocialComunnity/releases/latest) y descarga el archivo `.apk` de la versión más reciente.
2. Ábrelo en tu teléfono Android. Si es la primera vez, Android te pedirá permitir la instalación desde esa fuente.
3. Pulsa **Instalar** y abre **Social Community**.

Si Android no deja instalar una versión nueva encima de la anterior, desinstala la app y vuelve a instalarla.

## Cómo desarrollar

### 1. Clonar el proyecto

```bash
git clone https://github.com/ArmandoRiosGuajardo55/SocialComunnity.git
```

Ábrelo con Android Studio y espera a que Gradle sincronice.

### 2. Configurar Firebase

1. Crea un proyecto en la [consola de Firebase](https://console.firebase.google.com).
2. Agrega una app de Android con el nombre de paquete `com.example.socialcomunnity`.
3. Descarga el archivo `google-services.json` y colócalo en la carpeta `app/`.
4. En **Authentication → Método de acceso**, activa **Correo electrónico/contraseña**.
5. En **Firestore Database**, crea la base de datos y pega el contenido de `firestore.rules` en la pestaña **Reglas**.

### 3. Configurar Cloudinary

1. Crea una cuenta en [Cloudinary](https://cloudinary.com) y copia tu **Cloud name** desde el panel.
2. En **Settings → Upload → Upload presets**, crea un preset de tipo **Unsigned**.
3. Abre `app/src/main/java/com/example/socialcomunnity/nube/ConfigCloudinary.kt` y cambia los dos valores:

```kotlin
const val NOMBRE_NUBE = "tu-cloud-name"
const val PRESET = "tu-upload-preset"
```

### 4. Notificaciones con la app cerrada (opcional)

Con la app en segundo plano, los avisos aparecen en la barra de Android sin hacer nada más. Para que lleguen también con la app **cerrada**, hay que publicar la función de la carpeta `functions/`:

```bash
npm install -g firebase-tools
firebase login
firebase use --add            # elige tu proyecto
cd functions && npm install && cd ..
firebase deploy --only functions,firestore:rules
```

Los correos de recuperar contraseña se pueden poner en español en **Authentication → Plantillas** de la consola de Firebase.

### 5. Ejecutar y compilar

Conecta un teléfono o abre un emulador y pulsa **Run** en Android Studio. Desde la terminal:

```bash
./gradlew assembleDebug     # genera el APK en app/build/outputs/apk/debug/
./gradlew installDebug      # lo instala en el teléfono conectado
```

### Releases automáticas

El archivo `.github/workflows/release.yml` publica una versión nueva cada vez que se hace push a `main` (o `master`):

1. GitHub Actions descarga el código y prepara Java 21 y Gradle.
2. Compila el APK con `./gradlew assembleDebug`.
3. Crea un release con la etiqueta `v<versionName>-build.<número>` (por ejemplo `v1.0-build.7`), con las notas generadas a partir de los commits y el APK adjunto.

Para cambiar el número de versión que aparece en el release, edita `versionName` en `app/build.gradle.kts`. El workflow no se ejecuta cuando el push solo cambia archivos `.md`, y también se puede lanzar a mano desde la pestaña **Actions**.

Si `google-services.json` no está en el repositorio, guarda su contenido como secreto con el nombre `GOOGLE_SERVICES_JSON` en **Settings → Secrets and variables → Actions**.

## Autor

[ArmandoRiosGuajardo55](https://github.com/ArmandoRiosGuajardo55)
