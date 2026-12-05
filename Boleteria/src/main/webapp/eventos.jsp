<%@ page language="java" contentType="text/html; charset=UTF-8"
pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>
<%-- Los datos los pone EventoServlet; si alguien abre esta JSP directo, no hay lista que mostrar --%>
<c:if test="${eventos == null}">
  <c:redirect url="/EventoServlet?type=listar" />
</c:if>
<!doctype html>
<html lang="es">
  <head>
    <meta charset="UTF-8" />
    <meta name="viewport" content="width=device-width, initial-scale=1.0" />
    <title>Eventos - Boleteria</title>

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
      <%@ include file="/WEB-INF/Barra_seleccion.jspf" %>

      <c:choose>
        <c:when test="${hayFiltros}">
          <div class="encabezado-resultados">
            <h1 class="titulo-eventos">Resultados de tu búsqueda</h1>
            <a href="${pageContext.request.contextPath}/EventoServlet?type=listar">Quitar filtros</a>
          </div>
        </c:when>
        <c:otherwise>
          <h1 class="titulo-eventos">Próximos eventos</h1>
        </c:otherwise>
      </c:choose>

      <c:choose>
        <c:when test="${empty eventos and hayFiltros}">
          <div class="estado-vacio">
            <div
              class="animacion-vacio"
              aria-hidden="true"
              data-animacion="${pageContext.request.contextPath}/animaciones/lupa.json"
              data-loop="true"
            ></div>
            <p class="eventos-vacio">
              No encontramos eventos con esos filtros. Prueba quitando alguno.
            </p>
          </div>
        </c:when>
        <c:when test="${empty eventos}">
          <p class="eventos-vacio">
            Todavía no hay eventos publicados. Vuelve pronto.
          </p>
        </c:when>

        <c:otherwise>
          <ul class="lista-eventos">
            <c:forEach var="evento" items="${eventos}">
              <li>
                <a
                  class="tarjeta-evento"
                  href="${pageContext.request.contextPath}/EventoServlet?type=detalle&amp;id=${evento.id}"
                >
                  <c:choose>
                    <c:when test="${empty evento.imagen}">
                      <img
                        src="${pageContext.request.contextPath}/img/banner/banner01.png"
                        alt=""
                      />
                    </c:when>
                    <c:otherwise>
                      <img
                        src="${pageContext.request.contextPath}/${fn:escapeXml(evento.imagen)}"
                        alt=""
                      />
                    </c:otherwise>
                  </c:choose>

                  <div class="tarjeta-evento-texto">
                    <h2><c:out value="${evento.nombre}" /></h2>
                    <p class="evento-fecha">
                      <c:out value="${evento.fechaEvento.format(formatoFecha)}" />
                    </p>
                    <p class="evento-lugar"><c:out value="${evento.lugar}" /></p>
                  </div>
                </a>
              </li>
            </c:forEach>
          </ul>
        </c:otherwise>
      </c:choose>
    </main>

    <%@ include file="/WEB-INF/footer.jspf" %>
    <script defer src="${pageContext.request.contextPath}/js/lottie.js"></script>
  </body>
</html>
