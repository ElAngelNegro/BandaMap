# BandaMap

Aplicación Android que reúne a las bandas locales y nacionales de Chile y conecta a quienes organizan tocatas con las bandas que buscan escenario, mediante **convocatorias**.

Proyecto semestral de **Programación de Aplicaciones Móviles** · INACAP Valparaíso · **Evaluación Final** (diciembre de 2026).

## El problema

Las bandas independientes tienen dificultades para difundir su material de forma constante. La información sobre sus presentaciones y sus redes queda dispersa entre Instagram, Spotify, YouTube y otras plataformas. El público se entera tarde de sus fechas, y quienes organizan tocatas no tienen un canal claro para encontrar bandas.

## Usuarios

| Perfil | Qué necesita |
| --- | --- |
| Bandas y músicos | Difundir su música y conseguir escenarios |
| Productores / organizadores | Publicar convocatorias y armar el cartel de sus tocatas |
| Público (oyentes) | Saber cuándo y dónde tocan las bandas |

## Qué incluye la versión final

| Requisito | Cómo se cumple en BandaMap |
| --- | --- |
| **API externa** | Buscador de bandas con la API pública de **Deezer** (Retrofit + Gson). Muestra los estados *cargando*, *sin resultados*, *error* (por ejemplo, sin internet) con botón **Reintentar**, y la lista de resultados con foto, nombre y fans. |
| **Cloud Firestore** | Las convocatorias se guardan en la nube (colección `convocatorias`) con **CRUD completo**: crear, listar en tiempo real, editar y eliminar. Los datos siguen ahí al cerrar y volver a abrir la app. |
| **Firebase Authentication** | Inicio de sesión con correo y contraseña o con **Continuar con Google** (Credential Manager). Cada convocatoria guarda el `uid` de quien la creó (`ownerUid`). |
| **Reglas de seguridad** | Archivo [`firestore.rules`](firestore.rules): cualquier usuario con sesión puede leer las convocatorias, pero **solo su dueño puede editarlas o eliminarlas**. Los demás solo pueden postular. Los perfiles (`usuarios/{uid}`) solo los ve y edita su dueño. |
| **Hardware: GPS** | Sección **"Ubicación del recinto"** con dos opciones: escribir la **dirección** (acuerdos a distancia) o, si el productor está en el lugar, **"Usar mi ubicación actual"** (Fused Location Provider), que guarda latitud y longitud. Maneja permiso rechazado y ubicación desactivada sin cerrar la app. |
| **Notificaciones push (FCM)** | **Firebase Cloud Messaging**: la app recibe mensajes enviados desde la consola de Firebase. Con la app en segundo plano, Android muestra la notificación y al tocarla se abre la app; en primer plano la muestra `MyFirebaseMessagingService`. Pide el permiso de notificaciones (Android 13+). En **Perfil → Ajustes** se puede **copiar el token** del dispositivo. |
| **Radar de tocatas (WorkManager)** | Tarea en segundo plano que revisa Firestore cada 15 minutos y muestra una notificación local cuando hay convocatorias nuevas. |
| **Flujo integrado** | Al publicar una convocatoria, el productor agrega las **bandas confirmadas** buscándolas en **Deezer** (API), registra la **ubicación del local** con el **GPS** (hardware) y todo se guarda en **un solo documento de Firestore**. Luego, cualquier usuario puede abrir **"Cómo llegar"** en Google Maps (con las coordenadas del GPS o, si no las hay, con la dirección escrita). |
| **Arquitectura** | Pantallas → ViewModel (`StateFlow` con el estado de la UI) → Repository → Firestore / Deezer / GPS / Room. Las pantallas nunca consultan los datos directamente. |
| **Perfiles (cuenta + perfiles)** | Al registrarse, el usuario elige su perfil inicial (**Oyente**, **Banda** o **Productor**). Desde la pestaña **Perfil** puede activar los demás y elegir con cuál usar la app (**"Usando como"**), además de un **tema visual por género**. Solo el Productor publica convocatorias y solo la Banda registra bandas y postula. Se guarda en el documento privado `usuarios/{uid}`. |
| **Room** | Se mantiene para el catálogo local de bandas y favoritos (no reemplaza a Firestore). |

### Mejoras respecto al Hito 3

- **Notificaciones push con FCM**, además del radar local con WorkManager.
- **Continuar con Google** en el login y el registro.
- **Dirección del recinto** como alternativa al GPS, porque muchos acuerdos se hacen a distancia.
- **Editar y eliminar** también desde las tarjetas de la pantalla Inicio.
- Links a Deezer, vista previa de audio de las bandas confirmadas y **generador de cartel** para compartir la convocatoria.

### Ejemplo de documento en Firestore (flujo integrado)

```
convocatorias/{id}
├── titulo: "Metal Summer 2027"
├── genero: "Metal"
├── fecha: "25 Ene 2027"
├── ciudad: "Valparaíso"
├── cupos: 10
├── bandasConfirmadas: [            ← datos de la API de Deezer
│     { deezerId: 14729755, nombre: "Dewok", fans: 14, foto: "https://..." }
│   ]
├── direccion: "Av. Brasil 2950, Valparaíso"   ← escrita a mano (opcional)
├── latitud: -33.0471983            ← GPS del dispositivo (opcional)
├── longitud: -71.6127
└── ownerUid: "uid del usuario"     ← Firebase Authentication
```

## Arquitectura y estructura del código

```
app/src/main/java/com/example/bandamap/
├── BandaMapApplication.kt   → crea una sola vez la base de datos y los repositorios
├── MainActivity.kt          → inicia el tema y la navegación
├── data/                    → REPOSITORIES (única puerta a los datos)
│   ├── ConvocatoriaRepository.kt → Cloud Firestore (CRUD, tiempo real, postular)
│   ├── DeezerRepository.kt       → API externa de Deezer
│   ├── UbicacionRepository.kt    → GPS (permisos, ubicación activada)
│   ├── PerfilRepository.kt       → perfiles del usuario en Firestore (usuarios/{uid})
│   ├── BandaRepository.kt        → Room (bandas y favoritos)
│   ├── MyFirebaseMessagingService.kt → recibe las notificaciones push (FCM)
│   └── AppDatabase.kt / BandaDao.kt
├── network/
│   └── DeezerApi.kt         → interfaz Retrofit y modelos del JSON de Deezer
├── viewmodel/               → un ViewModel por pantalla + Factory
├── screens/                 → una pantalla por archivo (Jetpack Compose)
├── components/              → tarjetas, barras, buscador de Deezer, generador de cartel y token FCM
├── utils/                   → notificaciones, radar (WorkManager) y reproductor de Deezer
├── navigation/              → rutas y NavHost
└── model/                   → Banda, Convocatoria, BandaConfirmada
```

## Tecnologías

- Kotlin 2.2 · Jetpack Compose con Material 3 · Navigation Compose
- ViewModel + StateFlow · Corrutinas
- Firebase Authentication, Cloud Firestore y Cloud Messaging (Firebase BoM 33.9.0)
- Credential Manager + Google ID (Continuar con Google)
- WorkManager (radar en segundo plano) · Media3 ExoPlayer (vista previa de audio)
- Retrofit 2.11 + Gson (API de Deezer)
- Google Play Services Location 21.3 (GPS)
- Room 2.8 (base de datos local)
- Coil (carga de imágenes)
- Android mínimo: API 24 (Android 7.0)

## Cómo ejecutar el proyecto

### 1. Abrir el proyecto

1. Clonar el repositorio:
   ```
   git clone https://github.com/ElAngelNegro/BandaMap.git
   ```
2. Abrir la carpeta en **Android Studio** y esperar a que termine la sincronización de Gradle.
3. Si Android Studio ofrece actualizar el Android Gradle Plugin u otras versiones, **no aceptar**: el proyecto está probado con las versiones actuales.

### 2. Firebase

- El archivo `app/google-services.json` **ya viene incluido**. Contiene solo la configuración pública del proyecto Firebase (no es una contraseña ni una credencial de administrador).
- Para usar la app hay que **crear una cuenta** desde la pantalla de registro (correo y contraseña de prueba, mínimo 6 caracteres). No se publican cuentas ni contraseñas en este repositorio.
- **Continuar con Google:** Google solo acepta la app si la huella **SHA-1** del computador que la compila está registrada en Firebase. Para agregar un computador nuevo:
  1. En la Terminal de Android Studio: `.\gradlew signingReport` y copiar la línea **SHA1** de la variante `debug`.
  2. Firebase → ⚙️ Configuración del proyecto → app Android → **Agregar huella digital** → pegar y guardar.
  3. Esperar unos minutos. El emulador debe tener una cuenta de Google iniciada (imagen con Google Play).
- **Solo si se usa un proyecto Firebase propio:** activar también el proveedor **Google** en *Authentication*; activar *Authentication → Correo/contraseña*, crear la base de datos en *Firestore Database* y copiar el contenido de [`firestore.rules`](firestore.rules) en *Firestore Database → Reglas → Publicar*.

### 3. API de Deezer

No requiere configuración: es una API pública, gratuita y **sin clave**. Para verla funcionando desde el navegador:

```
https://api.deezer.com/search/artist?q=Dewok
```

### 4. GPS en el emulador

El emulador no tiene GPS real: usa una ubicación simulada (por defecto, California). Para ponerlo en Valparaíso hay dos opciones:

- **Extended Controls:** en el emulador, **⋮ → Location**, marcar un punto en el mapa y presionar **Set Location**.
- **Por comando** (en la Terminal de Android Studio, con el emulador encendido):
  ```powershell
  & "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe" emu geo fix -71.6127 -33.0472
  ```
  (primero la longitud y después la latitud).

En un teléfono real se usa el GPS del dispositivo sin configurar nada.

### 5. Probar una notificación push (FCM)

1. Ejecutar la app y aceptar el permiso de notificaciones.
2. **Perfil → Ajustes → Notificaciones push (FCM) → Copiar token**.
3. Dejar la app en segundo plano (botón Inicio del teléfono).
4. Firebase → **Messaging → Nueva campaña → Notificaciones** → escribir título y texto → **Enviar mensaje de prueba** → pegar el token → **Probar**.
5. Llega la notificación; al tocarla se abre BandaMap.

El envío desde la consola es gratuito. El envío automático al crear una convocatoria requeriría un servidor (Cloud Functions, plan Blaze); por ahora ese aviso lo cubre el radar con WorkManager.

### 6. Ejecutar

Elegir un emulador o un dispositivo Android y presionar **Run**.

## Guía rápida para la demo

1. **Login** con una cuenta de prueba o con **Continuar con Google**, y navegación por las pestañas.
2. **Perfil → activar Productor** (queda "Usando como Productor").
3. **Convocatorias → botón +**: completar el formulario.
4. **Agregar banda (Deezer)**: buscar "Dewok" → aparece con foto → **Agregar** (consulta real a la API).
5. **Ubicación del recinto**: escribir la dirección o **Usar mi ubicación actual** (GPS: se muestran latitud y longitud).
6. **Publicar** y mostrar el documento en la consola de Firestore (`bandasConfirmadas` + `direccion` o `latitud`/`longitud`).
7. **Editar** con el lápiz y **eliminar** con el basurero (solo aparecen en las convocatorias propias).
8. **Cerrar la app y volver a abrirla**: las convocatorias siguen ahí (persistencia en la nube).
9. **Notificación push (FCM)**: enviar un mensaje de prueba desde la consola con la app en segundo plano y tocarlo para abrir la app.
10. **Errores controlados** (al menos uno):
   - Publicar con un campo obligatorio vacío.
   - Rechazar el permiso de ubicación, o apagar la ubicación del teléfono.
   - Buscar en Deezer con **modo avión** → error con botón **Reintentar**.

## Equipo

- Sebastián Pasmiño
- José Miguel Astudillo Aguirre

Profesor: Mauricio Alberto Daza Rodenas
