<%@ page language="java" contentType="text/html; charset=UTF-8"
pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib prefix="bol" uri="/WEB-INF/boleteria.tld"%>
<%-- Los datos los pone CompraServlet; abierta directo no tendria la lista, asi que se la pide --%>
<c:if test="${ordenes == null}">
  <c:redirect url="/CompraServlet?type=misCompras" />
</c:if>
<!doctype html>
<html lang="es">
  <head>
    <meta charset="UTF-8" />
    <meta name="viewport" content="width=device-width, initial-scale=1.0" />
    <title>Mis compras - Boleteria</title>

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
      <h1 class="titulo-eventos">Mis compras</h1>

      <c:choose>
        <c:when test="${empty ordenes}">
          <div class="estado-vacio">
            <div
              class="animacion-vacio"
              aria-hidden="true"
              data-animacion="${pageContext.request.contextPath}/animaciones/ticket-vacio.json"
              data-loop="true"
            ></div>
            <p class="eventos-vacio">
              Todavía no has comprado entradas.
              <a href="${pageContext.request.contextPath}/EventoServlet?type=listar">Mira los próximos eventos</a>.
            </p>
          </div>
        </c:when>

        <c:otherwise>
          <table class="tabla-tickets">
            <thead>
              <tr>
                <th scope="col">Código</th>
                <th scope="col">Fecha</th>
                <th scope="col">Total</th>
                <th scope="col">Estado</th>
                <th scope="col"><span class="visually-hidden">Acciones</span></th>
              </tr>
            </thead>
            <tbody>
              <c:forEach var="orden" items="${ordenes}">
                <tr>
                  <td class="codigo-compra"><c:out value="${orden.codigo}" /></td>
                  <td><c:out value="${orden.fechaOrden.format(formatoFecha)}" /></td>
                  <td><bol:precio valor="${orden.total}" /></td>
                  <td>
                    <span class="estado-orden estado-${orden.estado}">${orden.estado}</span>
                  </td>
                  <td>
                    <a href="${pageContext.request.contextPath}/CompraServlet?type=detalle&amp;id=${orden.id}">
                      Ver detalle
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
    <script defer src="${pageContext.request.contextPath}/js/lottie.js"></script>
  </body>
</html>
