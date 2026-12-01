# TryKeeper (AureaFlora)

Aplicación multiplataforma para la gestión de productos, pedidos, clientes y facturas de una tienda de arreglos florales.

Multiplatform application for managing products, orders, clients and invoices of a floral arrangements store.

---

## 🇪🇸 Español

### Descripción

TryKeeper permite a un vendedor iniciar sesión, consultar el catálogo de productos, armar una compra con materiales adicionales, registrar el cliente y la dirección de entrega, y revisar los pedidos y facturas generados.

### Tecnologías

| Tecnología | Uso |
| --- | --- |
| Kotlin Multiplatform | Código compartido entre plataformas |
| Compose Multiplatform | Interfaz de usuario (Material Design) |
| SQLDelight 2.0.2 | Base de datos SQLite y consultas tipadas |
| Koin 4.0.2 | Inyección de dependencias |
| PreCompose 1.6.2 | Navegación y ViewModels |
| kotlinx-datetime | Manejo de fechas (fecha de venta y entrega) |
| kotlinx-coroutines | Operaciones asíncronas |

### Estructura del proyecto

```
TryKeeper/
├── composeApp/                       # Módulo principal de la aplicación
│   └── src/
│       ├── commonMain/               # Código compartido (UI, lógica, modelos, esquema de BD)
│       │   ├── kotlin/com/compose/trykeeper/
│       │   │   ├── App.kt            # Punto de entrada de la UI
│       │   │   ├── AppTheme.kt       # Tema y colores
│       │   │   ├── navigation/       # Rutas de navegación
│       │   │   ├── di/               # Módulo de Koin (inyección de dependencias)
│       │   │   ├── model/            # Modelos de datos
│       │   │   ├── domain/           # Interfaces de repositorios
│       │   │   ├── data/             # Implementaciones de repositorios y drivers de BD
│       │   │   ├── presentacion/     # ViewModels y resultados por pantalla
│       │   │   └── ui/               # Pantallas (Compose)
│       │   ├── sqldelight/           # Esquema SQL, datos iniciales y consultas (aureaDB.sq)
│       │   └── composeResources/     # Imágenes de productos y fuentes
│       ├── androidMain/              # Código específico de Android (MainActivity, manifest)
│       ├── desktopMain/              # Código específico de Desktop
│       ├── iosMain/                  # Código específico de iOS
│       ├── nativeMain/               # Código nativo (iOS)
│       └── wasmJsMain/               # Código específico para Web (Kotlin/Wasm)
├── iosApp/                           # Proyecto de iOS (SwiftUI que aloja la vista de Compose)
├── gradle/libs.versions.toml         # Catálogo de versiones de dependencias
├── build.gradle.kts                  # Configuración de Gradle del proyecto
├── settings.gradle.kts               # Módulos incluidos
└── gradle.properties                 # Propiedades de Gradle
```

### Pantallas y flujo de uso

| Ruta | Pantalla | Qué permite |
| --- | --- | --- |
| `/login` | Inicio de sesión | Ingresar usuario y contraseña (con opción de mostrar/ocultar la contraseña). Si los datos son incorrectos se muestra un aviso durante 3 segundos. Incluye un enlace para registrarse. |
| `/register` | Registro | Crear un usuario vendedor con nombre, apellido, cédula, celular, código de vendedor, usuario y contraseña. Todos los campos son obligatorios. |
| `/home` | Productos | Ver el catálogo en cuadrícula de 3 columnas, filtrar por categoría con chips (Todos, Azul, Ramos, Mariposa, Brazalete, Rojo) y seleccionar un producto. Un botón flotante abre la pantalla de pedidos. |
| `/purchases/{idProduct}` | Carrito | Ver los datos del producto, elegir materiales y cantidades (sin superar el stock disponible), ingresar los datos del cliente y la dirección de entrega, y ver el total actualizado. |
| `/details` | Detalles de pedidos | Consultar pedidos, detalles por producto y materiales, factura asociada y estado. Permite eliminar un pedido. |

**Flujo principal:**

1. Iniciar sesión en `/login`.
2. Elegir un producto en `/home`.
3. Seleccionar materiales y completar los datos del cliente en `/purchases`.
4. Al enviar el pedido, la aplicación guarda el cliente, el pedido, la factura y los detalles, descuenta el stock de los materiales y vuelve a `/home`.
5. Revisar o eliminar pedidos en `/details`.

### Lógica de negocio

- **Total del pedido:** precio del producto + (precio de cada material × cantidad seleccionada).
- **Fecha de venta:** fecha actual.
- **Fecha de entrega:** fecha actual + 5 días.
- **Estado inicial del pedido:** `Pendiente`. Los estados posibles son `Pendiente`, `En Proceso` y `Entregado`.
- **Stock:** al guardar un pedido se descuenta de la tabla `Material` la cantidad solicitada.
- **Eliminar pedido:** borra el pedido, sus detalles y su factura.

### Base de datos

La persistencia usa SQLite a través de SQLDelight (archivo `AureaFloraDatabase.db` en Android). El esquema se define en `composeApp/src/commonMain/sqldelight/com/compose/trykeeper/db/aureaDB.sq`.

| Tabla | Descripción |
| --- | --- |
| `Usuario_Vendedor` | Usuarios que inician sesión en la app |
| `Cliente` | Datos de los clientes |
| `Producto` | Catálogo de productos (nombre, valor y categoría) |
| `Material` | Materiales complementarios (nombre, tipo, color, precio y stock) |
| `Pedido` | Pedidos (cliente, vendedor, fechas, dirección, total y estado) |
| `Detalle_Pedido` | Productos y materiales incluidos en cada pedido |
| `Facturas` | Factura generada por cada pedido |

**Datos iniciales precargados:**

- **Productos:** Ramo 20 Rosas, Brazalete y Broche Pareja, Brazalete 1 Rosa, Ramo 10 Rosas, Broche Caballero y Ramo 30 Rosas.
- **Materiales:** Cinta, Mariposa, Birrete y Peluche.
- **Usuario de ejemplo:** usuario `aurea`, contraseña `1234`, código de vendedor `001`.

### Plataformas

El proyecto está configurado para Android, iOS, Desktop (JVM) y Web (Kotlin/Wasm). La plataforma principal de uso es **Android**.

### Requisitos

- JDK 11 o superior.
- Android Studio (o IntelliJ IDEA) con soporte para Kotlin Multiplatform.
- Android SDK: `compileSdk` 34, `minSdk` 24.
- Para iOS: Xcode.

### Cómo ejecutar

**Android:**

1. Abrir el proyecto en Android Studio.
2. Seleccionar la configuración `composeApp` y un emulador o dispositivo.
3. Ejecutar la aplicación, o desde la terminal:
   ```bash
   ./gradlew :composeApp:installDebug
   ```

**Web (Kotlin/Wasm):**

```bash
./gradlew :composeApp:wasmJsBrowserDevelopmentRun
```

**Desktop:**

```bash
./gradlew :composeApp:run
```

**iOS:** abrir `iosApp/iosApp.xcodeproj` en Xcode y ejecutar en un simulador.

---

## 🇺🇸 English

### Description

TryKeeper lets a salesperson sign in, browse the product catalog, build a purchase with additional materials, register the client and delivery address, and review the orders and invoices that were generated.

### Technologies

| Technology | Purpose |
| --- | --- |
| Kotlin Multiplatform | Code shared across platforms |
| Compose Multiplatform | User interface (Material Design) |
| SQLDelight 2.0.2 | SQLite database and typed queries |
| Koin 4.0.2 | Dependency injection |
| PreCompose 1.6.2 | Navigation and ViewModels |
| kotlinx-datetime | Date handling (sale and delivery dates) |
| kotlinx-coroutines | Asynchronous operations |

### Project structure

```
TryKeeper/
├── composeApp/                       # Main application module
│   └── src/
│       ├── commonMain/               # Shared code (UI, logic, models, database schema)
│       │   ├── kotlin/com/compose/trykeeper/
│       │   │   ├── App.kt            # UI entry point
│       │   │   ├── AppTheme.kt       # Theme and colors
│       │   │   ├── navigation/       # Navigation routes
│       │   │   ├── di/               # Koin module (dependency injection)
│       │   │   ├── model/            # Data models
│       │   │   ├── domain/           # Repository interfaces
│       │   │   ├── data/             # Repository implementations and database drivers
│       │   │   ├── presentacion/     # ViewModels and results per screen
│       │   │   └── ui/               # Screens (Compose)
│       │   ├── sqldelight/           # SQL schema, seed data and queries (aureaDB.sq)
│       │   └── composeResources/     # Product images and fonts
│       ├── androidMain/              # Android-specific code (MainActivity, manifest)
│       ├── desktopMain/              # Desktop-specific code
│       ├── iosMain/                  # iOS-specific code
│       ├── nativeMain/               # Native code (iOS)
│       └── wasmJsMain/               # Web-specific code (Kotlin/Wasm)
├── iosApp/                           # iOS project (SwiftUI host for the Compose view)
├── gradle/libs.versions.toml         # Dependency version catalog
├── build.gradle.kts                  # Project Gradle configuration
├── settings.gradle.kts               # Included modules
└── gradle.properties                 # Gradle properties
```

### Screens and user flow

| Route | Screen | What it does |
| --- | --- | --- |
| `/login` | Sign in | Enter username and password (password can be shown/hidden). If the credentials are wrong, a message is shown for 3 seconds. Includes a link to sign up. |
| `/register` | Sign up | Create a salesperson user with name, last name, national ID, phone, seller code, username and password. All fields are required. |
| `/home` | Products | Browse the catalog in a 3-column grid, filter by category using chips (All, Blue, Bouquets, Butterfly, Bracelet, Red) and select a product. A floating button opens the orders screen. |
| `/purchases/{idProduct}` | Cart | View the product details, choose materials and quantities (not exceeding available stock), enter client data and delivery address, and see the updated total. |
| `/details` | Order details | View orders, product and material details, the associated invoice and status. An order can be deleted. |

**Main flow:**

1. Sign in at `/login`.
2. Pick a product on `/home`.
3. Select materials and fill in the client data on `/purchases`.
4. When the order is submitted, the app saves the client, order, invoice and order details, decreases material stock and returns to `/home`.
5. Review or delete orders on `/details`.

### Business logic

- **Order total:** product price + (price of each material × selected quantity).
- **Sale date:** current date.
- **Delivery date:** current date + 5 days.
- **Initial order status:** `Pendiente` (Pending). Possible statuses are `Pendiente`, `En Proceso` (In Process) and `Entregado` (Delivered).
- **Stock:** when an order is saved, the requested quantity is subtracted from the `Material` table.
- **Delete order:** removes the order, its details and its invoice.

### Database

Data is stored with SQLite through SQLDelight (file `AureaFloraDatabase.db` on Android). The schema is defined in `composeApp/src/commonMain/sqldelight/com/compose/trykeeper/db/aureaDB.sq`.

| Table | Description |
| --- | --- |
| `Usuario_Vendedor` | Users who sign in to the app |
| `Cliente` | Client data |
| `Producto` | Product catalog (name, value and category) |
| `Material` | Additional materials (name, type, color, price and stock) |
| `Pedido` | Orders (client, seller, dates, address, total and status) |
| `Detalle_Pedido` | Products and materials included in each order |
| `Facturas` | Invoice generated for each order |

**Preloaded seed data:**

- **Products:** Ramo 20 Rosas, Brazalete y Broche Pareja, Brazalete 1 Rosa, Ramo 10 Rosas, Broche Caballero and Ramo 30 Rosas.
- **Materials:** Cinta, Mariposa, Birrete and Peluche.
- **Sample user:** username `aurea`, password `1234`, seller code `001`.

### Platforms

The project is configured for Android, iOS, Desktop (JVM) and Web (Kotlin/Wasm). The main target is **Android**.

### Requirements

- JDK 11 or newer.
- Android Studio (or IntelliJ IDEA) with Kotlin Multiplatform support.
- Android SDK: `compileSdk` 34, `minSdk` 24.
- For iOS: Xcode.

### How to run

**Android:**

1. Open the project in Android Studio.
2. Select the `composeApp` run configuration and an emulator or device.
3. Run the app, or from the terminal:
   ```bash
   ./gradlew :composeApp:installDebug
   ```

**Web (Kotlin/Wasm):**

```bash
./gradlew :composeApp:wasmJsBrowserDevelopmentRun
```

**Desktop:**

```bash
./gradlew :composeApp:run
```

**iOS:** open `iosApp/iosApp.xcodeproj` in Xcode and run it on a simulator.
