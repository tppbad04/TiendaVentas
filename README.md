# TiendaVentas - Sistema de ventas para una tienda (Java + SQL Server)

Proyecto de Programación Orientada a Objetos. Aplicación de consola con
arquitectura en capas (vista, servicio, DAO, modelo), JDBC y SQL Server.

## Requisitos
- JDK 17 o superior
- Apache NetBeans (con soporte Maven)
- SQL Server (con TCP/IP habilitado en el puerto 1433 y autenticación mixta)

## Puesta en marcha
1. Abre `sql/tienda_db.sql` en SSMS / Azure Data Studio y ejecútalo completo.
   Crea la base `TiendaDB`, las tablas, los procedimientos y los datos iniciales.
2. En NetBeans: File > Open Project > selecciona la carpeta `TiendaVentas`.
3. Edita `src/main/java/util/ConexionBD.java` y cambia USUARIO y CLAVE
   por los de tu SQL Server.
4. Clic derecho en el proyecto > Build with Dependencies (descarga el driver mssql-jdbc).
5. Ejecuta `com.tienda.Main` (clic derecho > Run File).

## Usuarios de prueba
| Usuario  | Clave        | Rol       |
|----------|--------------|-----------|
| admin    | admin123     | ADMIN     |
| vendedor | vendedor123  | VENDEDOR  |

## Estructura
```
src/main/java
 ├── com/tienda/Main.java
 ├── modelo/      entidades y reglas de negocio (herencia, polimorfismo, interfaz Pago)
 ├── dao/         acceso a datos con JDBC (CRUD<T>, transacción en VentaDAO)
 ├── servicio/    validaciones y flujo de negocio
 ├── vista/       menús de consola
 └── util/        ConexionBD (Singleton), Seguridad (SHA-256), Validador, ErroresSQL
sql/tienda_db.sql   script de la base de datos
```

## Problemas frecuentes
- Login failed: revisa USUARIO y CLAVE y que el login de SQL Server exista.
- Connection refused: habilita TCP/IP en SQL Server Configuration Manager y reinicia el servicio.
- ClassNotFoundException del driver: ejecuta Build with Dependencies.
- Tildes mal mostradas: Project Properties > Run > VM Options: -Dfile.encoding=UTF-8
