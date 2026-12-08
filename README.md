# Social Community

[![Release automática](https://github.com/ArmandoRiosGuajardo55/SocialComunnity/actions/workflows/release.yml/badge.svg?branch=master)](https://github.com/ArmandoRiosGuajardo55/SocialComunnity/actions/workflows/release.yml)
[![Descargar APK](https://img.shields.io/badge/Descargar-APK-3DDC84?logo=android&logoColor=white)](https://github.com/ArmandoRiosGuajardo55/SocialComunnity/releases/latest/download/SocialCommunity.apk)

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

Para usar la app sin compilar nada. Por ahora solo hay versión para **Android** (`.apk`): la app está hecha en Kotlin y Jetpack Compose, así que no existe un `.ipa` para iPhone.

1. Descarga el APK con este enlace directo: [**SocialCommunity.apk**](https://github.com/ArmandoRiosGuajardo55/SocialComunnity/releases/latest/download/SocialCommunity.apk). También lo encuentras en la página de [Releases](https://github.com/ArmandoRiosGuajardo55/SocialComunnity/releases/latest).
2. Ábrelo desde tu teléfono Android. La primera vez, Android pide permiso para instalar apps desde esa fuente: pulsa **Configuración** y activa **Permitir desde esta fuente**.
3. Pulsa **Instalar** y abre **Social Community**.

Si Android no deja instalar una versión nueva encima de la anterior, desinstala la app y vuelve a instalarla.

## Cómo desarrollar

Esta guía parte de cero: al terminar tendrás la app funcionando con tu propio Firebase y tu propio Cloudinary. Los nombres de los menús aparecen en español y, entre paréntesis, en inglés, porque las consolas cambian según el idioma de tu navegador.

### 1. Clonar el proyecto

En Android Studio: **File → New → Project from Version Control**, pega esta dirección y pulsa **Clone**:

```
https://github.com/ArmandoRiosGuajardo55/SocialComunnity.git
```

Espera a que abajo termine la barra de progreso de Gradle. La primera vez tarda unos minutos.

### 2. Firebase: cuentas, base de datos y conexión con la app

Firebase guarda las cuentas de las personas y todos los datos (publicaciones, comentarios, seguidores, notificaciones). Es gratis para este uso.

#### 2.1 Crear el proyecto

1. Entra a [console.firebase.google.com](https://console.firebase.google.com) con tu cuenta de Google.
2. Pulsa **Crear un proyecto** (*Add project*).
3. Escribe un nombre, por ejemplo `SocialCommunity`, y pulsa **Continuar**.
4. En Google Analytics puedes apagar el interruptor: la app no lo usa. Pulsa **Crear proyecto**.
5. Cuando termine, pulsa **Continuar**.

#### 2.2 Registrar la app de Android

1. En la página principal de tu proyecto pulsa el **ícono de Android** (o **Agregar app**, *Add app*).
2. En **Nombre del paquete de Android** (*Android package name*) escribe exactamente:

   ```
   com.example.socialcomunnity
   ```

   Respeta las minúsculas y no agregues espacios. Este nombre no se puede cambiar después de registrarlo.
3. El apodo es opcional. Deja vacío el campo **SHA-1**: no hace falta para iniciar sesión con correo y contraseña.
4. Pulsa **Registrar app**.

#### 2.3 Descargar `google-services.json` y ponerlo en su lugar

1. Pulsa **Descargar google-services.json** (*Download google-services.json*).
2. Mueve el archivo a la carpeta **`app/`** del proyecto, la que contiene el `build.gradle.kts` de la app. **No** va en la raíz del proyecto.
   - En Android Studio, cambia el panel izquierdo de **Android** a **Project** (menú desplegable de arriba), y arrastra el archivo encima de la carpeta `app`.
3. Revisa que el archivo se llame exactamente `google-services.json`. Si el navegador lo guardó como `google-services (1).json`, quítale el `(1)`.
4. De vuelta en la consola de Firebase, pulsa **Siguiente** en los pasos que faltan y al final **Continuar a la consola**. No hay que copiar nada más: el proyecto ya trae las dependencias de Firebase.

#### 2.4 Activar el inicio de sesión con correo y contraseña

1. En el menú de la izquierda abre **Compilación → Authentication** (*Build → Authentication*) y pulsa **Comenzar** (*Get started*).
2. Abre la pestaña **Sign-in method** (*Método de acceso*).
3. Elige **Correo electrónico/contraseña** (*Email/Password*).
4. Activa el **primer** interruptor, **Habilitar** (*Enable*). Deja apagado el segundo, "Vínculo de correo electrónico (acceso sin contraseña)".
5. Pulsa **Guardar**.

#### 2.5 Crear la base de datos

1. En el menú de la izquierda abre **Compilación → Firestore Database** y pulsa **Crear base de datos** (*Create database*).
2. Si te pide la edición, elige **Standard**. Deja el ID de la base de datos en `(default)`.
3. Elige la **ubicación** más cercana a ti. No se puede cambiar después. Pulsa **Siguiente**.
4. Elige **Iniciar en modo de producción** (*Start in production mode*) y pulsa **Crear**.

#### 2.6 Pegar las reglas de seguridad

Las reglas dicen quién puede leer y escribir cada dato. Sin ellas, la app no puede guardar nada.

1. Dentro de **Firestore Database**, abre la pestaña **Reglas** (*Rules*).
2. Borra todo el texto que hay.
3. Abre el archivo `firestore.rules` de este proyecto, copia todo su contenido y pégalo.
4. Pulsa **Publicar** (*Publish*).

#### 2.7 Comprobar que quedó bien

Ejecuta la app (paso 5), crea una cuenta y revisa en la consola:

- En **Authentication → Users** aparece el correo con el que te registraste.
- En **Firestore Database → Datos** aparece la colección `usuarios` con tu cuenta.

Si la app muestra "Revisa las reglas de Firestore", las reglas del paso 2.6 no se publicaron: vuelve a pegarlas y pulsa **Publicar**.

### 3. Cloudinary: fotos y videos

Cloudinary guarda las fotos y videos que suben las personas. En Firestore solo queda la dirección de cada archivo. El plan gratuito alcanza para probar la app.

#### 3.1 Crear la cuenta

1. Entra a [cloudinary.com](https://cloudinary.com) y pulsa **Sign up for free**.
2. Regístrate y confirma tu correo con el mensaje que te llega.
3. Al terminar entras a la **Console** (el panel de Cloudinary).

#### 3.2 Copiar el Cloud name

1. En la barra lateral izquierda pulsa el ícono de **engranaje** (*Settings*).
2. Abre **API Keys**.
3. Copia el valor de **Cloud name**. También aparece en el **Dashboard**, arriba, bajo **Product Environment**.

Solo necesitas el Cloud name. **No uses ni compartas el API Secret**: la app no lo necesita y nunca debe subirse a GitHub.

#### 3.3 Crear el Upload preset

El *upload preset* es una configuración que permite a la app subir archivos sin usar contraseñas.

1. En **Settings** (engranaje) abre **Upload** y baja hasta la sección **Upload presets**. También puedes entrar directo a [console.cloudinary.com/app/settings/upload/presets](https://console.cloudinary.com/app/settings/upload/presets).
2. Pulsa **Add upload preset**.
3. En **Upload preset name** escribe un nombre sin espacios, por ejemplo `socialcommunity`.
4. En **Signing mode** elige **Unsigned**. Si queda en **Signed**, las subidas fallan.
5. Si quieres, en **Asset folder** escribe una carpeta para ordenar los archivos, por ejemplo `socialcommunity`. Es opcional.
6. Pulsa **Save**.

#### 3.4 Poner tus datos en la app

1. En Android Studio abre el archivo `app/src/main/java/com/example/socialcomunnity/nube/ConfigCloudinary.kt`.
2. Cambia los dos valores por los tuyos, entre comillas y respetando mayúsculas y minúsculas:

   ```kotlin
   const val NOMBRE_NUBE = "tu-cloud-name"   // el Cloud name del paso 3.2
   const val PRESET = "tu-upload-preset"     // el nombre del preset del paso 3.3
   ```

#### 3.5 Comprobar que quedó bien

Publica una foto desde la app. Después abre la Console de Cloudinary, entra a **Assets** y verás la imagen. Si no aparece, el mensaje de error de la app indica qué corregir:

| Mensaje de Cloudinary | Qué revisar |
|---|---|
| `Upload preset not found` | El nombre de `PRESET` no coincide exactamente con el preset (mayúsculas, espacios). |
| `Upload preset must be whitelisted for unsigned uploads` | El preset está en **Signed**. Cámbialo a **Unsigned** (paso 3.3, punto 4). |
| `Invalid cloud_name` | `NOMBRE_NUBE` no es el **Cloud name** de tu cuenta (paso 3.2). |
| `Falta configurar Cloudinary` | `NOMBRE_NUBE` o `PRESET` están vacíos. |

### 4. Notificaciones con la app cerrada (opcional)

Con la app en segundo plano, los avisos aparecen en la barra de Android sin hacer nada más. Para que lleguen también con la app **cerrada**, hay que publicar la función de la carpeta `functions/`. Esto requiere el plan **Blaze** de Firebase: se paga solo lo que se usa y tiene una cuota gratuita amplia, pero pide una tarjeta.

1. **Plan Blaze:** en la consola de Firebase, abajo a la izquierda, junto al nombre del plan (**Spark**), pulsa **Actualizar** (*Upgrade*), elige **Blaze** y sigue los pasos para vincular la tarjeta.
2. **Node.js:** instala la versión **22 LTS** desde [nodejs.org](https://nodejs.org).
3. **Publicar la función.** Abre una terminal en la carpeta del proyecto y ejecuta, uno por uno:

   ```bash
   npm install -g firebase-tools
   firebase login
   firebase use --add
   cd functions
   npm install
   cd ..
   firebase deploy --only functions,firestore:rules
   ```

   - `firebase login` abre el navegador para que inicies sesión con tu cuenta de Google.
   - `firebase use --add` te deja elegir tu proyecto de la lista. Cuando pregunte por un alias, escribe `default`.
4. **Comprobar:** en la consola de Firebase abre **Compilación → Functions**. Debe aparecer la función `enviarAvisoPush`.

Los correos de recuperar contraseña salen en inglés por defecto. Para ponerlos en español abre **Authentication → Templates** (*Plantillas*), elige **Password reset** (*Restablecer contraseña*), pulsa el lápiz y cambia el idioma.

### 5. Ejecutar y compilar

Conecta un teléfono con la depuración USB activada, o abre un emulador, y pulsa **Run** (el triángulo verde) en Android Studio. Desde la terminal:

```bash
./gradlew assembleDebug     # genera el APK en app/build/outputs/apk/debug/
./gradlew installDebug      # lo instala en el teléfono conectado
```

### Releases automáticas

El archivo `.github/workflows/release.yml` publica una versión nueva cada vez que se hace push a `main` (o `master`):

1. GitHub Actions descarga el código y prepara Java 21 y Gradle.
2. Compila el APK. Si guardaste tu llave de firma como secreto (ver más abajo), compila el **APK de release firmado con tu llave**, que es el binario final. Si no hay llave, compila el APK de depuración: también se instala, pero no es el binario final.
3. Crea un release con la etiqueta `v<versionName>-build.<número>` (por ejemplo `v1.0-build.7`), con las notas generadas a partir de los commits y el APK adjunto. El APK siempre se llama **`SocialCommunity.apk`**, sin el número de versión, así el enlace de descarga directa nunca cambia.

Para cambiar el número de versión que aparece en el release, edita `versionName` en `app/build.gradle.kts`. El workflow no se ejecuta cuando el push solo cambia archivos `.md`, y también se puede lanzar a mano desde la pestaña **Actions**.

Ajustes en GitHub, una sola vez:

1. **Permisos:** en tu repositorio abre **Settings → Actions → General**, baja hasta **Workflow permissions**, elige **Read and write permissions** y pulsa **Save**. Sin esto el workflow no puede crear el release.
2. **Firebase:** si `google-services.json` no está subido al repositorio, abre **Settings → Secrets and variables → Actions → New repository secret**. En **Name** escribe `GOOGLE_SERVICES_JSON`, en **Secret** pega todo el contenido del archivo y pulsa **Add secret**.
3. **Firma del APK (binario final):** sigue la guía de abajo. Sin este paso el workflow funciona, pero publica el APK de depuración.

#### Firmar el APK con tu llave

Android solo instala apps firmadas. La llave de firma es un archivo que te identifica como autor de la app. Con la misma llave, cada versión nueva se instala encima de la anterior sin borrar los datos.

**Paso 1. Crear la llave** (una sola vez):

1. En Android Studio abre **Build → Generate Signed App Bundle / APK…**.
2. Elige **APK** y pulsa **Next**.
3. Junto a **Key store path** pulsa **Create new…**.
4. En **Key store path** elige una carpeta **fuera del proyecto**, por ejemplo `C:\Users\TU_USUARIO\llaves\`, y escribe el nombre `socialcommunity.jks`.
5. Escribe una **Password** y repítela en **Confirm**. Esa es la contraseña del archivo de la llave.
6. En **Alias** escribe `socialcommunity`. Escribe también una **Password** para la llave (puede ser la misma) y repítela.
7. Deja **Validity** en 25 años. En **First and Last Name** escribe tu nombre. Pulsa **OK**.
8. Cuando vuelva al asistente, ya puedes cerrarlo con **Cancel**: no hace falta compilar nada desde ahí.

Anota el alias y las dos contraseñas, y guarda una copia del archivo `.jks` en otro lugar (USB o nube privada). **Si lo pierdes, nadie podrá actualizar la app sin desinstalarla.** Nunca subas ese archivo a GitHub.

**Paso 2. Convertir la llave a texto.** GitHub guarda los secretos como texto. Abre **PowerShell** y ejecuta este comando, con tu ruta real. Copia el resultado al portapapeles:

```powershell
[Convert]::ToBase64String([IO.File]::ReadAllBytes("C:\Users\TU_USUARIO\llaves\socialcommunity.jks")) | Set-Clipboard
```

**Paso 3. Guardar los 4 secretos.** En tu repositorio abre **Settings → Secrets and variables → Actions** y pulsa **New repository secret** cuatro veces:

| Name | Secret (lo que pegas) |
|---|---|
| `KEYSTORE_BASE64` | Lo que copiaste en el paso 2 (Ctrl + V) |
| `KEYSTORE_PASSWORD` | La contraseña del paso 1, punto 5 |
| `KEY_ALIAS` | `socialcommunity` |
| `KEY_PASSWORD` | La contraseña de la llave del paso 1, punto 6 |

**Paso 4. Comprobar.** Entra a **Actions → Release automática → Run workflow**. En el registro, el paso **Compilar el APK de release firmado** debe terminar en verde y mostrar `Verifies`. Si en cambio sale un aviso amarillo que dice "No hay llave de firma", faltó guardar `KEYSTORE_BASE64`.

La primera vez que instales un APK firmado con tu llave, Android puede negarse a actualizarlo sobre uno anterior de depuración. Desinstala la app una vez y vuelve a instalarla. A partir de ahí, cada versión se instala encima de la anterior.

## Autor

[ArmandoRiosGuajardo55](https://github.com/ArmandoRiosGuajardo55)
