# Riolup TCG

Aplicación móvil desarrollada para Android como proyecto académico de la materia **Aplicaciones Móviles** de Escuela Da Vinci.

Riolup TCG permite administrar una colección personal de cartas Pokémon TCG, consultar publicaciones de intercambio y compraventa, explorar conversaciones y gestionar el perfil del usuario. La versión final incorpora autenticación con Firebase, almacenamiento en la nube y consumo de una API REST externa.

## Funcionalidades

### Inicio de sesión y registro

- Registro e inicio de sesión mediante correo electrónico y contraseña con Firebase Authentication.
- Validación de campos y notificación de errores.
- Recuperación de la sesión al volver a abrir la aplicación.
- Carga o creación del perfil asociado al usuario en Firestore.

### Mi álbum

- Visualización de la colección personal en una grilla de cartas con desplazamiento vertical.
- Búsqueda de cartas reales mediante Pokémon TCG API.
- Incorporación de cartas al álbum y actualización dinámica del contador.
- Eliminación de cartas mediante una pulsación prolongada y confirmación.
- Almacenamiento del álbum por usuario en Firebase Firestore.
- Manejo de errores de carga y opción de reintento.

### Explorar

- Consulta de publicaciones almacenadas en Firestore, con indicador de carga y opción de reintentar ante errores.
- Búsqueda por nombre de carta.
- Filtros por tipo de publicación: Todas, Vendo, Cambio y Busco.
- Filtrado por provincia y ordenamiento por publicaciones recientes o por precio.
- Visualización de información de la carta, vendedor, valoración, ubicación y precio cuando corresponde.

### Chats y conversaciones

- Listado de conversaciones de ejemplo con avatares, categorías e indicadores de mensajes sin leer.
- Filtros por intercambios, claims y ventas.
- Apertura del detalle de una conversación mediante el envío de un objeto serializable en un `Bundle`.
- Escritura y visualización dinámica de mensajes dentro de la conversación.
- Conservación local de los mensajes durante la sesión y limpieza al cerrar sesión.
- Actualización del último mensaje, horario, orden por actividad y mensajes sin leer.
- Creación de conversaciones locales mediante un formulario con nombre y categoría.

### Perfil

- Visualización del nombre, usuario, provincia y estadísticas de la colección.
- Edición del nombre y la provincia con almacenamiento en Firestore.
- Actualización de los datos mostrados tras guardar cambios.
- Cierre de sesión mediante Firebase Authentication.

## Tecnologías utilizadas

| Tecnología | Uso |
| --- | --- |
| Java | Lógica de la aplicación y manejo de eventos |
| Android Studio / Android SDK | Desarrollo y ejecución de la aplicación |
| XML | Interfaces, colores, dimensiones y textos |
| Firebase Authentication | Registro, inicio y cierre de sesión |
| Cloud Firestore | Persistencia de perfiles, álbumes y lectura de publicaciones |
| Volley | Solicitudes HTTP y procesamiento de respuestas de la API |
| Glide | Carga de imágenes de cartas desde URL |
| Pokémon TCG API | Consulta del catálogo de cartas |
| Git y GitHub | Control de versiones y desarrollo colaborativo |
| Figma | Diseño y prototipado de las interfaces |

## Organización del proyecto

```text
app/src/main/
├── AndroidManifest.xml
├── java/com/example/tcg/
│   ├── LoginActivity.java
│   ├── MainActivity.java
│   ├── ExplorarActivity.java
│   ├── ChatsActivity.java
│   ├── ConversationActivity.java
│   ├── PerfilActivity.java
│   ├── Card.java
│   ├── Conversacion.java
│   ├── Publicacion.java
│   ├── Usuario.java
│   ├── ChatRepositorio.java
│   ├── MensajeChat.java
│   ├── InsetsPantalla.java
│   ├── AlbumRepositorio.java
│   ├── PublicacionRepositorio.java
│   ├── UsuarioRepositorio.java
│   ├── PokemonTcgApi.java
│   ├── ResultadoCallback.java
│   ├── Sesion.java
│   ├── Navbar.java
│   └── Estrellas.java
└── res/
    ├── layout/        # Pantallas, diálogos y componentes reutilizables
    ├── drawable/     # Fondos e iconos
    └── values/       # Strings, dimensiones, colores y estilos

firestore/
└── seed_publicaciones.sh
```

Las Activities administran las interfaces y los eventos del usuario. Los modelos representan los datos, los repositorios encapsulan el acceso a Firestore y `PokemonTcgApi` se encarga de las solicitudes a la API externa. `Navbar` centraliza la navegación y `Sesion` conserva datos del usuario autenticado mientras la aplicación está abierta.

## Integraciones externas

### Pokémon TCG API

La aplicación utiliza [Pokémon TCG API](https://pokemontcg.io/) para buscar cartas por nombre y obtener sus imágenes.

```text
https://api.pokemontcg.io/v2/cards
```

Volley administra las consultas de red y Glide muestra las imágenes a partir de sus URL. La búsqueda incluye un timeout inicial de 10 segundos y un reintento configurado.

### Firebase

Firebase Authentication administra las cuentas de los usuarios. Firestore utiliza la siguiente organización:

```text
usuarios/{uid}                       # Perfil del usuario
usuarios/{uid}/cartas/{idCarta}       # Cartas de su álbum personal
publicaciones/{idPublicacion}        # Publicaciones de Explorar
```

Las operaciones de alta, consulta, actualización y eliminación se realizan según la funcionalidad de cada sección. El álbum se recupera desde Firestore y no se inicializa con cartas fijas para las cuentas nuevas.

## Instalación y ejecución

### Requisitos

- Android Studio con una versión compatible con el Android Gradle Plugin del proyecto.
- Android SDK 37 (SDK mínimo de ejecución: API 24).
- JDK compatible con la versión de Gradle y AGP utilizada.
- Emulador o dispositivo Android con acceso a Internet.
- Proyecto Firebase configurado con Authentication (correo y contraseña) y Cloud Firestore.

### Pasos

1. Clonar este repositorio desde GitHub utilizando su URL actual.
2. Abrir su carpeta raíz en Android Studio.
3. Sincronizar las dependencias de Gradle mediante **Sync Project with Gradle Files**.
4. Verificar la configuración de Firebase en `app/google-services.json` y que Authentication y Firestore estén habilitados en el proyecto correspondiente. Si se utiliza un proyecto Firebase propio, registrar la aplicación con el `applicationId` `com.example.tcg` y colocar el archivo de configuración correspondiente.
5. Verificar que existan publicaciones en la colección `publicaciones` de Firestore para visualizar contenido en Explorar. El repositorio incluye `firestore/seed_publicaciones.sh` para su carga administrativa.
6. Seleccionar un dispositivo o emulador y ejecutar la aplicación con **Run**.

## Alcance de la versión final

El login, el registro y las operaciones de perfiles y álbumes están integrados con Firebase. La búsqueda de cartas utiliza datos de la API externa. La sección Explorar consulta publicaciones de Firestore, pero no procesa transacciones de compraventa.

Chats funciona como una demostración local de navegación e interacción: permite crear conversaciones, conservar mensajes en memoria durante la sesión y actualizar el listado. No existe mensajería remota ni persistencia permanente del historial; los datos locales se reinician al cerrar sesión o al terminar el proceso de la aplicación. Las reseñas no constituyen un sistema de valoraciones implementado.

## Pruebas

El proyecto incluye cinco pruebas unitarias de la lógica de Chats, enfocadas en la conservación de mensajes, la separación entre conversaciones, la actualización del listado, la creación de chats y la limpieza de la sesión.

En Windows, desde la raíz del proyecto:

```powershell
.\gradlew.bat testDebugUnitTest
```

## Integrantes

- Esteban Cabral
- Lucas Pérez

**Materia:** Aplicaciones Móviles  
**Docente:** Sergio Medina  
**Institución:** Escuela Da Vinci  
**Instancia:** Entrega final — 2026

Proyecto con fines educativos. Pokémon y las imágenes de sus cartas pertenecen a sus respectivos titulares.
