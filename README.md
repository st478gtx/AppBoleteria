# Boleteria

Aplicación web para comprar entradas a eventos. Java (JSP + Servlets) con MySQL.

## Requisitos

- JDK 21
- Apache Tomcat 9 (Servlet 4.0, paquetes `javax.*`; Tomcat 10 o superior **no** sirve)
- MySQL 8
- Eclipse IDE for Enterprise Java and Web Developers

## Cómo levantar el proyecto

### 1. Crear la base de datos

Ejecuta `sql/Boleteria_Script.sql` en MySQL Workbench (*File → Open SQL Script* y el rayo ⚡).
Crea la base `boleteria`, las tablas, los datos de prueba y los procedimientos.

Para volver a crearla desde cero, primero ejecuta `DROP DATABASE boleteria;`.

### 2. Configurar la conexión

Copia `Boleteria/.env.example` como `Boleteria/.env` y pon tu usuario y clave de MySQL:

```
DB_USER=root
DB_PASSWORD=tu_clave
```

`.env` está en el `.gitignore`: cada uno tiene el suyo y nunca se sube.

### 3. Importar en Eclipse

*File → Import → Existing Projects into Workspace* y elige la carpeta `Boleteria`.
Si Eclipse no encuentra Tomcat: clic derecho al proyecto → *Properties → Targeted Runtimes* → marca tu Tomcat 9.

### 4. Ejecutar

Clic derecho al proyecto → *Run As → Run on Server* → Tomcat 9.
Abre <http://localhost:8080/Boleteria/>.

Si la consola dice `No se encontró el archivo .env`, Tomcat arrancó en otra carpeta.
Indícale la ruta: *Servers* → doble clic en Tomcat → *Open launch configuration* →
*Arguments* → al final de *VM arguments* agrega:

```
-Dapp.env=C:\ruta\a\Boleteria\.env
```

## Usuarios de prueba

| Usuario | Clave | Rol |
|---|---|---|
| `admin` | `admin123` | ADMINISTRADOR |
| `coordinador` | `coord123` | TRABAJADOR |
| `jlopez` | `docente123` | USUARIO |
| `inactivo` | `inactivo123` | USUARIO (desactivado, no puede entrar) |

## Estructura

```
Boleteria/src/main/java
├── dao/         DAOFactory: entrega el modelo de cada tabla
├── entidad/     Clases que representan las tablas
├── interfaces/  Qué operaciones tiene cada modelo
├── modelo/      Consultas SQL de cada tabla
├── servlet/     Reciben los formularios y deciden a qué página ir
└── util/        Conexión, .env, sesión y constantes
Boleteria/src/main/webapp   JSP, CSS, JS e imágenes
sql/                        Script de la base de datos
```
