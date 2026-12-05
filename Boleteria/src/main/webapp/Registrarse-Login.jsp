<%@ page language="java" contentType="text/html; charset=UTF-8"
pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>

<!doctype html>
<html lang="es">
  <head>
    <meta charset="UTF-8" />
    <meta name="viewport" content="width=device-width, initial-scale=1.0" />

    <title>Registrarse - Boleteria</title>

    <link rel="preconnect" href="https://fonts.googleapis.com" />
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin />

    <link
      href="https://fonts.googleapis.com/css2?family=Geist:wght@100..900&family=Geist+Mono:wght@100..900&display=swap"
      rel="stylesheet"
    />

    <link
      href="https://cdn.jsdelivr.net/npm/bootstrap@6.0.0-alpha.1/dist/css/bootstrap.min.css"
      rel="stylesheet"
      integrity="sha384-B/GM4XqrwHnWXNOWMbloTmrYXZg10cakYGmpfsR/bbzQ6JAJI4ihuyADKLnBgrCe"
      crossorigin="anonymous"
    />

    <link
      rel="stylesheet"
      href="${pageContext.request.contextPath}/css/style.css"
    />
  </head>

  <body data-bs-theme="light">
    <%@ include file="/WEB-INF/menu.jspf" %>

    <main class="contenedor-login">
      <section class="tarjeta-login">
        <h1>Crear cuenta</h1>

        <p class="login-subtitulo">
          Regístrate para descubrir y comprar tus eventos favoritos.
        </p>

        <c:if test="${not empty mensaje}">
          <p class="error-login" role="alert"><c:out value="${mensaje}" /></p>
        </c:if>

        <%-- Si hubo un error, RegistroServlet hace forward a esta pagina y param trae lo que se escribio.
             fn:escapeXml evita que un texto con comillas o < rompa el HTML o inyecte codigo.
             Las contrasenas nunca se rellenan. --%>

        <form
          class="formulario-login"
          action="${pageContext.request.contextPath}/registro"
          method="post"
        >
          <div class="campo-login">
            <label for="nombres">Nombres</label>

            <input
              type="text"
              id="nombres"
              name="nombres"
              value="${fn:escapeXml(param.nombres)}"
              placeholder="Tus nombres"
              autocomplete="given-name"
              maxlength="50"
              required
            />
          </div>

          <div class="campo-login">
            <label for="apellidos">Apellidos</label>

            <input
              type="text"
              id="apellidos"
              name="apellidos"
              value="${fn:escapeXml(param.apellidos)}"
              placeholder="Tus apellidos"
              autocomplete="family-name"
              maxlength="50"
              required
            />
          </div>

          <div class="campo-login">
            <label for="usuario">Usuario</label>

            <input
              type="text"
              id="usuario"
              name="usuario"
              value="${fn:escapeXml(param.usuario)}"
              placeholder="Con este nombre iniciarás sesión"
              autocomplete="username"
              maxlength="30"
              required
            />
          </div>

          <div class="campo-login">
            <label for="correo">Correo electrónico</label>

            <input
              type="email"
              id="correo"
              name="correo"
              value="${fn:escapeXml(param.correo)}"
              placeholder="tucorreo@ejemplo.com"
              autocomplete="email"
              maxlength="80"
              required
            />
          </div>

          <div class="campo-login">
            <label for="clave">Contraseña</label>

            <input
              type="password"
              id="clave"
              name="clave"
              placeholder="Crea una contraseña"
              autocomplete="new-password"
              minlength="8"
              maxlength="50"
              required
            />
          </div>

          <div class="campo-login">
            <label for="confirmar-clave"> Confirmar contraseña </label>

            <input
              type="password"
              id="confirmar-clave"
              name="confirmarClave"
              placeholder="Repite tu contraseña"
              autocomplete="new-password"
              minlength="8"
              maxlength="50"
              required
            />
          </div>

          <button type="submit" class="boton-login">Crear cuenta</button>
        </form>

        <p class="login-registro">
          ¿Ya tienes una cuenta?

          <a href="${pageContext.request.contextPath}/login.jsp">
            Inicia sesión
          </a>
        </p>
      </section>
    </main>

    <%@ include file="/WEB-INF/footer.jspf" %>
  </body>
</html>
