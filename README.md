# Proyecto Final: Sistema de Gestión de Productos de Almacén

Aplicación de escritorio en **Java + Swing + MySQL** con:

- **Gestión de usuarios:** login (contraseña oculta), registro con validación de todos los campos, listado de usuarios registrados, actualizar, eliminar y cerrar sesión.
- **Gestión de productos (CRUD):** listado de productos, botón **Nuevo**, y al hacer clic en un producto se abre su formulario con **Guardar** y **Eliminar**. Los cambios se reflejan automáticamente en el listado.

## Cómo ejecutar (Eclipse)

1. `File > Import > General > Existing Projects into Workspace` y selecciona la carpeta `ProyectoFinal`.
2. El driver de MySQL ya está en `lib/` y en el classpath.
3. Clic derecho en `src/Main.java` > `Run As > Java Application`.

## Base de datos

La conexión se configura en `config.properties`. Con `modo=auto` el sistema intenta, en orden:

1. **Base de datos remota del profesor** (Aiven, `mysql-2773bfae-mysql-p1.g.aivencloud.com:12384/almacenitlafinal`, con SSL).
2. **MySQL local** (XAMPP / MySQL Server). Pon tu usuario y clave en `local.usuario` / `local.clave`.
3. Si ninguna responde, trabaja con **archivos locales** (`usuarios.dat`, `productos.dat`) para no dejar de funcionar.

> **Clave de la base remota:** por seguridad **no está en el repositorio** (GitHub la bloquea como secreto expuesto).
> Para conectarse, crea un archivo `config.local.properties` al lado de `config.properties` con la línea:
> `remota.clave=LA_CLAVE_DEL_PROFESOR`. Ese archivo está en `.gitignore`.

La ventana de login muestra abajo a qué origen de datos está conectada.

Las tablas `usuarios` (`id, usuario, nombre, apellido, telefono, correo, password`) y `productos`
(`id, nombre, marca, categoria, precio, cantidad`) usan la misma estructura que el servidor remoto (ver `script.sql`);
en MySQL local se crean solas si no existen.
Como la base remota es compartida, al eliminar se usa **borrado lógico** (se llena `deleted_at`) y los listados
solo muestran registros activos. Las contraseñas se guardan como hash SHA-256.

## Programación orientada a objetos

| Pilar | Dónde se aplica |
|---|---|
| **Abstracción** | `Entidad`, `Persona` (clases abstractas), `CrudDAO` / `UsuarioDAO` / `ProductoDAO` (interfaces), `ArchivoDAO`, `VentanaBase`, `VentanaTabla`, `IconoBase` |
| **Encapsulamiento** | Atributos `private` con getters/setters en `modelo/*`; `Producto.setPrecio()` y `setCantidad()` rechazan valores negativos |
| **Herencia** | `Usuario → Persona → Entidad`, `Producto → Entidad`; `GestionUsuariosFrame` / `GestionProductosFrame → VentanaTabla → VentanaBase → JFrame`; `UsuarioDAOArchivo` / `ProductoDAOArchivo → ArchivoDAO`; `IconoUsuario`, `IconoCaja`, etc. `→ IconoBase` |
| **Polimorfismo** | `toFila()` y `getTipo()` sobrescritos en `Usuario` y `Producto` (la tabla genérica los usa sin saber el tipo); `construirInterfaz()` en cada ventana; `dibujar()` en cada icono; `UsuarioDAO` puede ser `UsuarioDAOMySQL` o `UsuarioDAOArchivo` |

## Patrones de diseño (comentados en el código)

| Patrón | Clase(s) |
|---|---|
| **Singleton** | `db/ConexionDB.java` (una sola conexión), `util/Sesion.java` (usuario logueado) |
| **Factory** | `dao/DAOFactory.java` (decide si crear el DAO de MySQL o de archivo) |
| **DAO** | `dao/CrudDAO.java` y sus implementaciones |
| **Observer** | `vista/ObservadorDatos.java`: las ventanas de listado se suscriben a los formularios y se refrescan solas |
| **Template Method** | `VentanaBase.mostrar()`, `VentanaTabla.construirInterfaz()`, `ArchivoDAO.actualizar()`, `IconoBase.paintIcon()` |

## Estructura

```
src/
├── Main.java
├── db/        ConexionDB
├── modelo/    Entidad, Persona, Usuario, Producto
├── dao/       CrudDAO, UsuarioDAO, ProductoDAO, DAOFactory, *MySQL, *Archivo
├── util/      PasswordUtil, Sesion
└── vista/     LoginFrame, FormularioUsuarioDialog, MenuPrincipalFrame,
               VentanaTabla, GestionUsuariosFrame, GestionProductosFrame,
               ProductoDialog, Estilo, iconos/
```
