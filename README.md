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

En la carpeta `Boleteria/src/main/resources/`, copia `.env.example` como `.env`
(en la misma carpeta) y pon tu usuario y clave de MySQL:

```
DB_USER=root
DB_PASSWORD=tu_clave
```

`.env` está en el `.gitignore`: cada uno tiene el suyo y nunca se sube.

Va en `src/main/resources` porque Eclipse copia esa carpeta dentro de la aplicación
(`WEB-INF/classes`) al desplegarla, y así Tomcat lo encuentra sin configurar nada.

### 3. Importar en Eclipse

*File → Import → Existing Projects into Workspace* y elige la carpeta `Boleteria`.
Si Eclipse no encuentra Tomcat: clic derecho al proyecto → *Properties → Targeted Runtimes* → marca tu Tomcat 9.

### 4. Ejecutar

Clic derecho al proyecto → *Run As → Run on Server* → Tomcat 9.
Abre <http://localhost:8080/Boleteria/>.

### Si Tomcat da problemas

- **`No se encontró el archivo .env`**: falta el paso 2. Después de crear el `.env`,
  clic derecho al proyecto → *Refresh*, y en la pestaña *Servers*, clic derecho a Tomcat → *Clean…* y reinícialo.
- **`Could not initialize class util.MySQLConnection`**: sube en la consola hasta el **primer** error;
  ese dice la causa real (casi siempre el `.env`). Corrígelo y **reinicia Tomcat**.
- **Un cambio no se ve**: *Clean…* en Tomcat y reinícialo.
- **Respaldo**: si aun así no encuentra el `.env`, indícale la ruta a mano:
  *Servers* → doble clic en Tomcat → *Open launch configuration* → *Arguments* →
  al final de *VM arguments* agrega `-Dapp.env="C:\ruta\a\Boleteria\src\main\resources\.env"`.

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
