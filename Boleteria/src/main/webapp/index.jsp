<%@ page language="java" contentType="text/html; charset=UTF-8"
pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>
<%@ taglib prefix="bol" uri="/WEB-INF/boleteria.tld"%>
<%
// index.jsp no pasa por un servlet (es la pagina de bienvenida): por eso carga aqui los proximos eventos,
// igual que Barra_seleccion.jspf carga las categorias
java.util.List<entidad.Evento> proximos = dao.DAOFactory.getDaoFactory(dao.DAOFactory.MYSQL)
		.getEvento().listarEventosPublicados();
// Solo los 6 mas cercanos: la cartelera completa esta en la pagina de Eventos
request.setAttribute("proximosEventos", proximos.subList(0, Math.min(6, proximos.size())));
request.setAttribute("formatoFecha", util.Formatos.FECHA_EVENTO);
request.setAttribute("formatoMes", util.Formatos.MES_CORTO);
%>
<!doctype html>
<html lang="es">
  <head>
    <meta charset="UTF-8" />
    <title>Boleteria</title>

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

    <main class="container-boleteria">
      <div class="contenido-boleteria">

        <%@ include file="/WEB-INF/Barra_seleccion.jspf" %>

        <div
          id="carousel"
          class="carousel carousel-overlay slide carousel-boleteria"
          data-bs-autoplay="true"
        >
          <div class="carousel-inner rounded-5 overflow-hidden">
            <div class="carousel-item active">
              <img
                src="${pageContext.request.contextPath}/img/banner/banner01.png"
                class="d-block w-100"
                alt="Coro con trajes coloridos cantando en un escenario iluminado con luces azules"
              />
            </div>

            <div class="carousel-item">
              <img
                src="${pageContext.request.contextPath}/img/banner/banner02.png"
                class="d-block w-100"
                alt="Niño sobre los hombros de su papá disfrutando un concierto al aire libre"
              />
            </div>

            <div class="carousel-item">
              <img
                src="${pageContext.request.contextPath}/img/banner/banner03.png"
                class="d-block w-100"
                alt="Guitarrista tocando frente al público en un concierto íntimo con luz roja"
              />
            </div>

            <div class="carousel-item">
              <img
                src="${pageContext.request.contextPath}/img/banner/banner04.png"
                class="d-block w-100"
                alt="Familias con niños sentadas disfrutando un espectáculo"
              />
            </div>
          </div>

          <div class="carousel-overlay-controls">
            <div>
              <button
                class="btn-icon btn-sm btn-subtle theme-secondary"
                type="button"
                data-bs-target="#carousel"
                data-bs-slide="prev"
              >
                <span class="carousel-icon-prev" aria-hidden="true"></span>
                <span class="visually-hidden">Previous</span>
              </button>

              <button
                class="btn-icon btn-sm btn-subtle theme-secondary"
                type="button"
                data-bs-target="#carousel"
                data-bs-slide="next"
              >
                <span class="carousel-icon-next" aria-hidden="true"></span>
                <span class="visually-hidden">Next</span>
              </button>
            </div>

            <div class="carousel-indicators">
              <button
                type="button"
                data-bs-target="#carousel"
                data-bs-slide-to="0"
                class="active"
                aria-current="true"
                aria-label="Slide 1"
              ></button>
              <button
                type="button"
                data-bs-target="#carousel"
                data-bs-slide-to="1"
                aria-label="Slide 2"
              ></button>
              <button
                type="button"
                data-bs-target="#carousel"
                data-bs-slide-to="2"
                aria-label="Slide 3"
              ></button>
              <button
                type="button"
                data-bs-target="#carousel"
                data-bs-slide-to="3"
                aria-label="Slide 4"
              ></button>
            </div>
          </div>
        </div>

        <%-- Sin eventos publicados la seccion no se muestra: un titulo sobre una lista vacia se ve abandonado --%>
        <c:if test="${not empty proximosEventos}">
          <section class="proximos-eventos" aria-labelledby="titulo-proximos">
            <div class="encabezado-proximos">
              <h2 id="titulo-proximos">Próximos eventos</h2>
              <a href="${pageContext.request.contextPath}/EventoServlet?type=listar">Ver todos los eventos →</a>
            </div>
            <ul class="lista-eventos">
              <c:forEach var="evento" items="${proximosEventos}">
                <%@ include file="/WEB-INF/tarjeta-evento.jspf" %>
              </c:forEach>
            </ul>
          </section>
        </c:if>
      </div>

      <aside class="boleteria-lateral" id="como-comprar">
        <h3>¿Cómo comprar?</h3>

        <ol class="pasos-compra">
          <li>
            <span class="paso-numero">1</span>
            <div>
              <strong>Elige tu evento</strong>
              <p>Busca por nombre, fecha o categoría.</p>
            </div>
          </li>
          <li>
            <span class="paso-numero">2</span>
            <div>
              <strong>Selecciona tu zona</strong>
              <p>Escoge la zona y la cantidad de entradas.</p>
            </div>
          </li>
          <li>
            <span class="paso-numero">3</span>
            <div>
              <strong>Paga y listo</strong>
              <p>Revisa tu compra cuando quieras en Mis compras.</p>
            </div>
          </li>
        </ol>
      </aside>
    </main>

    <%@ include file="/WEB-INF/footer.jspf" %>

    <script
      type="module"
      src="https://cdn.jsdelivr.net/npm/bootstrap@6.0.0-alpha.1/dist/js/bootstrap.bundle.min.js"
      integrity="sha384-1a/pXj49ZQ1aHEmrJ+gMw1otqoVsYwlEnlD8mIfY2TV03r20Y0CN7uqx1tQogjPL"
      crossorigin="anonymous"
    ></script>
  </body>
</html>
