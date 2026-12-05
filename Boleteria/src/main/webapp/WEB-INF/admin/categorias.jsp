<%@ page language="java" contentType="text/html; charset=UTF-8"
pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>
<%-- Esta en WEB-INF: solo se llega por CategoriaAdminServlet, que ya reviso el rol y cargo los datos --%>
<!doctype html>
<html lang="es">
  <head>
    <meta charset="UTF-8" />
    <meta name="viewport" content="width=device-width, initial-scale=1.0" />
    <title>Categorías - Administración - Boleteria</title>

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

      <h1 class="titulo-eventos">Categorías</h1>

      <c:if test="${not empty mensaje}">
        <p class="error-login" role="alert"><c:out value="${mensaje}" /></p>
      </c:if>
      <c:if test="${param.aviso == 'guardado'}">
        <p class="exito-datos" role="status">La categoría se guardó.</p>
      </c:if>
      <c:if test="${param.aviso == 'estado'}">
        <p class="exito-datos" role="status">Se cambió el estado de la categoría.</p>
      </c:if>

      <form
        class="formulario-admin"
        action="${pageContext.request.contextPath}/admin/categorias"
        method="post"
      >
        <input type="hidden" name="type" value="guardar" />
        <input type="hidden" name="id" value="${enEdicion.id}" />

        <h2>
          <c:choose>
            <c:when test="${enEdicion.id > 0}">Editar categoría</c:when>
            <c:otherwise>Nueva categoría</c:otherwise>
          </c:choose>
        </h2>

        <div class="campo-login">
          <label for="nombre">Nombre</label>
          <input
            type="text"
            id="nombre"
            name="nombre"
            value="${fn:escapeXml(enEdicion.nombre)}"
            maxlength="80"
            required
          />
        </div>

        <div class="campo-login">
          <label for="descripcion">Descripción <span class="campo-opcional">(opcional)</span></label>
          <input
            type="text"
            id="descripcion"
            name="descripcion"
            value="${fn:escapeXml(enEdicion.descripcion)}"
            maxlength="255"
          />
        </div>

        <div class="acciones-admin">
          <button type="submit" class="boton-login">Guardar</button>
          <c:if test="${enEdicion.id > 0}">
            <a href="${pageContext.request.contextPath}/admin/categorias">Cancelar</a>
          </c:if>
        </div>
      </form>

      <c:choose>
        <c:when test="${empty categorias}">
          <p class="eventos-vacio">Todavía no hay categorías.</p>
        </c:when>
        <c:otherwise>
          <table class="tabla-tickets tabla-admin">
            <thead>
              <tr>
                <th scope="col">Nombre</th>
                <th scope="col">Descripción</th>
                <th scope="col">Estado</th>
                <th scope="col"><span class="visually-hidden">Acciones</span></th>
              </tr>
            </thead>
            <tbody>
              <c:forEach var="categoria" items="${categorias}">
                <tr>
                  <td>
                    <c:choose>
                      <c:when test="${empty fn:trim(categoria.nombre)}"><em>(sin nombre)</em></c:when>
                      <c:otherwise><c:out value="${categoria.nombre}" /></c:otherwise>
                    </c:choose>
                  </td>
                  <td><c:out value="${categoria.descripcion}" /></td>
                  <td>
                    <c:choose>
                      <c:when test="${categoria.estado}"><span class="estado-orden estado-activo">Activa</span></c:when>
                      <c:otherwise><span class="estado-orden estado-inactivo">Inactiva</span></c:otherwise>
                    </c:choose>
                  </td>
                  <td class="acciones-fila">
                    <a href="${pageContext.request.contextPath}/admin/categorias?type=editar&amp;id=${categoria.id}">Editar</a>
                    <%-- POST y no un enlace: un cambio de datos no debe poder dispararse con solo abrir una URL --%>
                    <form action="${pageContext.request.contextPath}/admin/categorias" method="post">
                      <input type="hidden" name="type" value="cambiarEstado" />
                      <input type="hidden" name="id" value="${categoria.id}" />
                      <button type="submit" class="boton-texto">
                        ${categoria.estado ? 'Desactivar' : 'Activar'}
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
