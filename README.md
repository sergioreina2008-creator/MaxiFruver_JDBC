# MaxiFruver Express — módulo de productos JDBC

Aplicación de consola Java 17 para administrar el catálogo de productos almacenado en MySQL 8. Incluye creación, consulta, actualización y eliminación (CRUD), usando PreparedStatement y cierre seguro de recursos.

## Estructura

- `config/DatabaseConnection.java`: conexión JDBC a MySQL desde variables de entorno.
- `model/Product.java`: entidad de producto.
- `dao/ProductDao.java`: operaciones CRUD y consultas con categoría.
- `ui/ProductConsole.java`: menú y validación de entradas.
- `src/main/resources/db/schema.sql`: esquema de MaxiFruver Express.

## Requisitos

Java 17+, Maven 3.8+ y MySQL 8+. La base `maxifruver_express` y sus tablas se crean ejecutando el script SQL incluido. Para registrar una categoría, por ejemplo: `INSERT INTO categorias(nombre, descripcion) VALUES ('Frutas', 'Frutas frescas');`.

## Configuración y ejecución

Configure `DB_URL` (por defecto `jdbc:mysql://localhost:3306/maxifruver_express?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC`), `DB_USER` (por defecto `root`) y `DB_PASSWORD` (sin valor por defecto). No almacene contraseñas en el código ni en el repositorio.

En PowerShell:

```powershell
$env:DB_URL = 'jdbc:mysql://localhost:3306/maxifruver_express?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC'
$env:DB_USER = 'root'
$env:DB_PASSWORD = 'tu_clave'
mvn compile exec:java
```

El usuario de MySQL necesita permisos para consultar y modificar `productos` y leer `categorias`.

## Versionamiento y entrega

Este proyecto contiene `.git` local con historial inicial. Revisa `ENLACE_REPOSITORIO.txt`: reemplaza el valor indicado por la URL del repositorio remoto después de publicarlo. No se inventó un enlace remoto porque no se proporcionó una cuenta o URL. El ZIP está preparado como `APRENDIZ_AA2_EV01.zip`; cambia `APRENDIZ` por nombre y apellido antes de entregar.

## Alcance

El módulo gestiona productos. El borrado físico puede ser rechazado por MySQL si el producto aparece en un detalle de pedido, por la integridad referencial establecida en el modelo. La interfaz web de demostración existente aún no está conectada a este backend.
