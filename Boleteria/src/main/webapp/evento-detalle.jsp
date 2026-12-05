<%@ page language="java" contentType="text/html; charset=UTF-8"
pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>
<%@ taglib prefix="bol" uri="/WEB-INF/boleteria.tld"%>
<%-- Los datos los pone EventoServlet; si alguien abre esta JSP directo, no hay evento que mostrar --%>
<c:if test="${evento == null}">
  <c:redirect url="/EventoServlet?type=listar" />
</c:if>
<!doctype html>
<html lang="es">
  <head>
    <meta charset="UTF-8" />
    <meta name="viewport" content="width=device-width, initial-scale=1.0" />
    <title><c:out value="${evento.nombre}" /> - Boleteria</title>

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
      <a
        class="volver-eventos"
        href="${pageContext.request.contextPath}/EventoServlet?type=listar"
      >
        ← Todos los eventos
      </a>

      <article class="detalle-evento">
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

        <div class="detalle-evento-texto">
          <h1><c:out value="${evento.nombre}" /></h1>

          <dl class="detalle-evento-datos">
            <dt>Fecha</dt>
            <dd><c:out value="${evento.fechaEvento.format(formatoFecha)}" /></dd>

            <dt>Lugar</dt>
            <dd>
              <c:out value="${evento.lugar}" />
              <c:if test="${not empty evento.direccion}">
                <br /><span class="evento-lugar"><c:out value="${evento.direccion}" /></span>
              </c:if>
            </dd>
          </dl>

          <c:if test="${not empty evento.descripcion}">
            <p class="detalle-evento-descripcion">
              <c:out value="${evento.descripcion}" />
            </p>
          </c:if>
        </div>
      </article>

      <section class="tickets-evento">
        <h2>Entradas</h2>

        <c:choose>
          <c:when test="${empty tickets}">
            <p class="eventos-vacio">
              Aún no hay entradas a la venta para este evento.
            </p>
          </c:when>

          <c:otherwise>
            <c:if test="${not empty mensaje}">
              <p class="error-login" role="alert"><c:out value="${mensaje}" /></p>
            </c:if>

            <%-- data-cargando: al enviar, js/lottie.js desactiva el boton (evita comprar dos veces) y muestra el spinner --%>
            <form
              action="${pageContext.request.contextPath}/CompraServlet"
              method="post"
              data-cargando="${pageContext.request.contextPath}/animaciones/cargando.json"
            >
              <input type="hidden" name="type" value="comprar" />
              <input type="hidden" name="idEvento" value="${evento.id}" />

              <table class="tabla-tickets">
                <thead>
                  <tr>
                    <th scope="col">Zona</th>
                    <th scope="col">Precio</th>
                    <th scope="col">Disponibles</th>
                    <th scope="col">Cantidad</th>
                  </tr>
                </thead>
                <tbody>
                  <c:forEach var="ticket" items="${tickets}">
                    <tr>
                      <td>
                        <strong><c:out value="${ticket.nombre}" /></strong>
                        <c:if test="${not empty ticket.descripcion}">
                          <br /><span class="evento-lugar"><c:out value="${ticket.descripcion}" /></span>
                        </c:if>
                      </td>
                      <td><bol:precio valor="${ticket.precio}" /></td>
                      <td>
                        <c:choose>
                          <c:when test="${ticket.stock > 0}">${ticket.stock}</c:when>
                          <c:otherwise><span class="ticket-agotado">Agotado</span></c:otherwise>
                        </c:choose>
                      </td>
                      <td>
                        <%-- idTicket y cantidad van en pareja: si la zona esta agotada no se envia ninguno de los dos --%>
                        <c:if test="${ticket.stock > 0}">
                          <input type="hidden" name="idTicket" value="${ticket.id}" />
                          <input
                            class="cantidad-ticket"
                            type="number"
                            name="cantidad"
                            value="0"
                            min="0"
                            max="${ticket.stock < 10 ? ticket.stock : 10}"
                            aria-label="Cantidad de entradas <c:out value='${ticket.nombre}' />"
                          />
                        </c:if>
                      </td>
                    </tr>
                  </c:forEach>
                </tbody>
              </table>

              <div class="acciones-compra">
                <c:choose>
                  <c:when test="${empty sessionScope.usuarioLogueado}">
                    <a
                      class="boton-login boton-compra"
                      href="${pageContext.request.contextPath}/login.jsp"
                    >
                      Inicia sesión para comprar
                    </a>
                  </c:when>
                  <c:otherwise>
                    <button type="submit" class="boton-login boton-compra">
                      Comprar
                    </button>
                  </c:otherwise>
                </c:choose>
              </div>
            </form>
          </c:otherwise>
        </c:choose>
      </section>
    </main>

    <%@ include file="/WEB-INF/footer.jspf" %>
    <script defer src="${pageContext.request.contextPath}/js/lottie.js"></script>
  </body>
</html>
