<%@ page language="java" contentType="text/html; charset=UTF-8"
pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>
<%-- Los datos los pone UsuarioServlet; abierta directo no los tendria, asi que se los pide --%>
<c:if test="${datos == null}">
  <c:redirect url="/UsuarioServlet?type=misdatos" />
</c:if>
<!doctype html>
<html lang="es">
  <head>
    <meta charset="UTF-8" />
    <meta name="viewport" content="width=device-width, initial-scale=1.0" />
    <title>Mis datos - Boleteria</title>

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
        <h1>Mis datos</h1>

        <p class="login-subtitulo">
          Usuario <strong><c:out value="${datos.usuario}" /></strong>
          · <c:out value="${datos.rol.nombre}" />
        </p>

        <c:if test="${not empty mensaje}">
          <p class="error-login" role="alert"><c:out value="${mensaje}" /></p>
        </c:if>
        <c:if test="${empty mensaje and param.guardado == '1'}">
          <p class="exito-datos" role="status">Tus datos se guardaron.</p>
        </c:if>

        <form
          class="formulario-login"
          action="${pageContext.request.contextPath}/UsuarioServlet"
          method="post"
        >
          <input type="hidden" name="type" value="actualizar" />

          <div class="campo-login">
            <label for="nombres">Nombres</label>
            <input
              type="text"
              id="nombres"
              name="nombres"
              value="${fn:escapeXml(datos.nombres)}"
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
              value="${fn:escapeXml(datos.apellidos)}"
              autocomplete="family-name"
              maxlength="50"
              required
            />
          </div>

          <div class="campo-login">
            <label for="correo">Correo electrónico</label>
            <input
              type="email"
              id="correo"
              name="correo"
              value="${fn:escapeXml(datos.correo)}"
              autocomplete="email"
              maxlength="80"
              required
            />
          </div>

          <button type="submit" class="boton-login">Guardar cambios</button>
        </form>
      </section>
    </main>

    <%@ include file="/WEB-INF/footer.jspf" %>
  </body>
</html>
