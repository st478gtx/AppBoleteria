<%@ page language="java" contentType="text/html; charset=UTF-8"
pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib prefix="bol" uri="/WEB-INF/boleteria.tld"%>
<%-- Los datos los pone CompraServlet; si alguien abre esta JSP directo, no hay compra que mostrar --%>
<c:if test="${orden == null}">
  <c:redirect url="/EventoServlet?type=listar" />
</c:if>
<!doctype html>
<html lang="es">
  <head>
    <meta charset="UTF-8" />
    <meta name="viewport" content="width=device-width, initial-scale=1.0" />
    <title>${desdeMisCompras ? 'Detalle de tu compra' : 'Compra confirmada'} - Boleteria</title>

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
      <section class="tarjeta-confirmacion">
        <c:choose>
          <c:when test="${desdeMisCompras}">
            <h1>Detalle de tu compra</h1>
          </c:when>
          <c:otherwise>
            <%-- El ✓ es el respaldo: animacion-compra.js lo cambia por la animacion solo si esta puede cargarse --%>
            <div
              class="animacion-compra"
              aria-hidden="true"
              data-animacion="${pageContext.request.contextPath}/animaciones/compra-exitosa.lottie"
            >
              <p class="confirmacion-check">✓</p>
            </div>
            <h1>¡Compra confirmada!</h1>
          </c:otherwise>
        </c:choose>
        <c:if test="${evento != null}">
          <p class="login-subtitulo"><c:out value="${evento.nombre}" /></p>
        </c:if>

        <p class="codigo-orden">
          Código de tu orden
          <strong><c:out value="${orden.codigo}" /></strong>
          <c:out value="${orden.fechaOrden.format(formatoFecha)}" />
        </p>

        <table class="tabla-tickets">
          <thead>
            <tr>
              <th scope="col">Zona</th>
              <th scope="col">Cantidad</th>
              <th scope="col">Precio</th>
              <th scope="col">Subtotal</th>
            </tr>
          </thead>
          <tbody>
            <c:forEach var="linea" items="${lineas}">
              <tr>
                <td><c:out value="${ticketsPorId[linea.idTicket].nombre}" /></td>
                <td>${linea.cantidad}</td>
                <td><bol:precio valor="${linea.precioUnitario}" /></td>
                <td><bol:precio valor="${linea.subTotal}" /></td>
              </tr>
            </c:forEach>
          </tbody>
          <tfoot>
            <tr>
              <th scope="row" colspan="3">Total</th>
              <td><strong><bol:precio valor="${orden.total}" /></strong></td>
            </tr>
          </tfoot>
        </table>

        <c:choose>
          <c:when test="${desdeMisCompras}">
            <a
              class="boton-login boton-compra"
              href="${pageContext.request.contextPath}/CompraServlet?type=misCompras"
            >
              Volver a Mis compras
            </a>
          </c:when>
          <c:otherwise>
            <a
              class="boton-login boton-compra"
              href="${pageContext.request.contextPath}/EventoServlet?type=listar"
            >
              Ver más eventos
            </a>
          </c:otherwise>
        </c:choose>
      </section>
    </main>

    <%@ include file="/WEB-INF/footer.jspf" %>
    <script type="module" src="${pageContext.request.contextPath}/js/animacion-compra.js"></script>
  </body>
</html>
