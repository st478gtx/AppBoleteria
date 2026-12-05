<%@ page language="java" contentType="text/html; charset=UTF-8"
pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>
<%-- Esta en WEB-INF: solo se llega por TrabajadorAdminServlet, que ya reviso que sea administrador --%>
<c:set var="esNuevo" value="${empty enEdicion or enEdicion.id == 0}" />
<!doctype html>
<html lang="es">
  <head>
    <meta charset="UTF-8" />
    <meta name="viewport" content="width=device-width, initial-scale=1.0" />
    <title>Trabajadores - Administración - Boleteria</title>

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

    <main class="contenedor-eventos">
      <%@ include file="/WEB-INF/admin/nav.jspf" %>

      <h1 class="titulo-eventos">Trabajadores</h1>

      <c:if test="${not empty mensaje}">
        <p class="error-login" role="alert"><c:out value="${mensaje}" /></p>
      </c:if>
      <c:if test="${param.aviso == 'guardado'}">
        <p class="exito-datos" role="status">El trabajador se guardó.</p>
      </c:if>
      <c:if test="${param.aviso == 'estado'}">
        <p class="exito-datos" role="status">Se cambió el estado del trabajador.</p>
      </c:if>

      <form
        class="formulario-admin"
        action="${pageContext.request.contextPath}/admin/trabajadores"
        method="post"
      >
        <input type="hidden" name="type" value="guardar" />
        <input type="hidden" name="id" value="${enEdicion.id}" />

        <h2>${esNuevo ? 'Nuevo trabajador' : 'Editar trabajador'}</h2>

        <div class="campo-login">
          <label for="usuario">Usuario</label>
          <c:choose>
            <c:when test="${esNuevo}">
              <input type="text" id="usuario" name="usuario" value="${fn:escapeXml(enEdicion.usuario)}"
                     maxlength="30" autocomplete="off" placeholder="Con este nombre iniciará sesión" required />
            </c:when>
            <c:otherwise>
              <%-- El usuario no se cambia despues de crearlo --%>
              <input type="text" id="usuario" value="${fn:escapeXml(enEdicion.usuario)}" disabled />
            </c:otherwise>
          </c:choose>
        </div>

        <div class="campos-en-fila">
          <div class="campo-login">
            <label for="nombres">Nombres</label>
            <input type="text" id="nombres" name="nombres" value="${fn:escapeXml(enEdicion.nombre)}"
                   maxlength="50" required />
          </div>

          <div class="campo-login">
            <label for="apellidos">Apellidos</label>
            <input type="text" id="apellidos" name="apellidos" value="${fn:escapeXml(enEdicion.apellido)}"
                   maxlength="50" required />
          </div>
        </div>

        <div class="campo-login">
          <label for="correo">Correo electrónico</label>
          <input type="email" id="correo" name="correo" value="${fn:escapeXml(enEdicion.email)}"
                 maxlength="80" required />
        </div>

        <div class="campo-login">
          <label for="cargo">Cargo <span class="campo-opcional">(opcional)</span></label>
          <input type="text" id="cargo" name="cargo" value="${fn:escapeXml(enEdicion.cargo)}"
                 maxlength="50" placeholder="Ej.: Coordinador de eventos" />
        </div>

        <div class="campo-login">
          <label for="clave">
            Contraseña
            <c:if test="${not esNuevo}"><span class="campo-opcional">(déjala vacía para no cambiarla)</span></c:if>
          </label>
          <%-- Nunca se rellena: en la BD solo esta el hash, y no se debe reenviar una clave al navegador --%>
          <input type="password" id="clave" name="clave" minlength="8" maxlength="50"
                 autocomplete="new-password" ${esNuevo ? 'required' : ''} />
        </div>

        <div class="acciones-admin">
          <button type="submit" class="boton-login">Guardar</button>
          <c:if test="${not esNuevo}">
            <a href="${pageContext.request.contextPath}/admin/trabajadores">Cancelar</a>
          </c:if>
        </div>
      </form>

      <c:choose>
        <c:when test="${empty trabajadores}">
          <p class="eventos-vacio">Todavía no hay trabajadores.</p>
        </c:when>
        <c:otherwise>
          <table class="tabla-tickets tabla-admin">
            <thead>
              <tr>
                <th scope="col">Nombre</th>
                <th scope="col">Usuario</th>
                <th scope="col">Correo</th>
                <th scope="col">Cargo</th>
                <th scope="col">Estado</th>
                <th scope="col"><span class="visually-hidden">Acciones</span></th>
              </tr>
            </thead>
            <tbody>
              <c:forEach var="trabajador" items="${trabajadores}">
                <tr>
                  <td><c:out value="${trabajador.nombre} ${trabajador.apellido}" /></td>
                  <td><c:out value="${trabajador.usuario}" /></td>
                  <td><c:out value="${trabajador.email}" /></td>
                  <td><c:out value="${trabajador.cargo}" /></td>
                  <td>
                    <c:choose>
                      <c:when test="${trabajador.estado}"><span class="estado-orden estado-activo">Activo</span></c:when>
                      <c:otherwise><span class="estado-orden estado-inactivo">Inactivo</span></c:otherwise>
                    </c:choose>
                  </td>
                  <td class="acciones-fila">
                    <a href="${pageContext.request.contextPath}/admin/trabajadores?type=editar&amp;id=${trabajador.id}">Editar</a>
                    <form action="${pageContext.request.contextPath}/admin/trabajadores" method="post">
                      <input type="hidden" name="type" value="cambiarEstado" />
                      <input type="hidden" name="id" value="${trabajador.id}" />
                      <button type="submit" class="boton-texto">
                        ${trabajador.estado ? 'Desactivar' : 'Activar'}
                      </button>
                    </form>
                  </td>
                </tr>
              </c:forEach>
            </tbody>
          </table>
        </c:otherwise>
      </c:choose>
    </main>

    <%@ include file="/WEB-INF/footer.jspf" %>
  </body>
</html>
