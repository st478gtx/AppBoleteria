<%@ page language="java" contentType="text/html; charset=UTF-8"
pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%-- Esta en WEB-INF: solo se llega por EventoAdminServlet, que ya paso por AdminFiltro y cargo los datos --%>
<!doctype html>
<html lang="es">
  <head>
    <meta charset="UTF-8" />
    <meta name="viewport" content="width=device-width, initial-scale=1.0" />
    <title>Eventos - Administración - Boleteria</title>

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

      <div class="encabezado-resultados">
        <h1 class="titulo-eventos">Eventos</h1>
        <a class="boton-login boton-admin" href="${pageContext.request.contextPath}/admin/eventos?type=nuevo">
          Nuevo evento
        </a>
      </div>

      <c:choose>
        <c:when test="${empty eventos}">
          <p class="eventos-vacio">Todavía no hay eventos. Crea el primero.</p>
        </c:when>
        <c:otherwise>
          <table class="tabla-tickets tabla-admin">
            <thead>
              <tr>
                <th scope="col">Evento</th>
                <th scope="col">Fecha</th>
                <th scope="col">Categoría</th>
                <th scope="col">Estado</th>
                <th scope="col"><span class="visually-hidden">Acciones</span></th>
              </tr>
            </thead>
            <tbody>
              <c:forEach var="evento" items="${eventos}">
                <tr>
                  <td>
                    <strong><c:out value="${evento.nombre}" /></strong>
                    <br /><span class="evento-lugar"><c:out value="${evento.lugar}" /></span>
                  </td>
                  <td><c:out value="${evento.fechaEvento.format(formatoFecha)}" /></td>
                  <td><c:out value="${nombresCategoria[evento.idCategoria]}" /></td>
                  <td>
                    <span class="estado-orden estado-evento-${evento.estado}">${evento.estado}</span>
                  </td>
                  <td class="acciones-fila">
                    <a href="${pageContext.request.contextPath}/admin/eventos?type=editar&amp;id=${evento.id}">
                      Editar y entradas
                    </a>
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
