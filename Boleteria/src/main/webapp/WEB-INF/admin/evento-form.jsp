<%@ page language="java" contentType="text/html; charset=UTF-8"
pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>
<%@ taglib prefix="bol" uri="/WEB-INF/boleteria.tld"%>
<%-- Esta en WEB-INF: solo se llega por EventoAdminServlet, que ya paso por AdminFiltro y cargo los datos --%>
<c:set var="esNuevo" value="${empty evento or evento.id == 0}" />
<!doctype html>
<html lang="es">
  <head>
    <meta charset="UTF-8" />
    <meta name="viewport" content="width=device-width, initial-scale=1.0" />
    <title>${esNuevo ? 'Nuevo evento' : 'Editar evento'} - Administración - Boleteria</title>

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

      <a class="volver-eventos" href="${pageContext.request.contextPath}/admin/eventos">← Todos los eventos</a>

      <h1 class="titulo-eventos">
        <c:choose>
          <c:when test="${esNuevo}">Nuevo evento</c:when>
          <c:otherwise><c:out value="${evento.nombre}" /></c:otherwise>
        </c:choose>
      </h1>

      <c:if test="${not empty mensaje}">
        <p class="error-login" role="alert"><c:out value="${mensaje}" /></p>
      </c:if>
      <c:if test="${param.aviso == 'guardado'}">
        <p class="exito-datos" role="status">El evento se guardó.</p>
      </c:if>

      <form
        class="formulario-admin formulario-evento"
        action="${pageContext.request.contextPath}/admin/eventos"
        method="post"
      >
        <input type="hidden" name="type" value="guardar" />
        <input type="hidden" name="id" value="${evento.id}" />

        <div class="campo-login">
          <label for="nombre">Nombre</label>
          <input type="text" id="nombre" name="nombre" value="${fn:escapeXml(evento.nombre)}"
                 maxlength="150" required />
        </div>

        <div class="campo-login">
          <label for="idCategoria">Categoría</label>
          <select id="idCategoria" name="idCategoria" required>
            <option value="">Elige una categoría</option>
            <c:forEach var="categoria" items="${categorias}">
              <%-- Las desactivadas no se ofrecen, salvo la que el evento ya tiene --%>
              <c:if test="${categoria.estado or categoria.id == evento.idCategoria}">
                <option value="${categoria.id}" ${categoria.id == evento.idCategoria ? 'selected' : ''}>
                  <c:choose>
                    <c:when test="${empty fn:trim(categoria.nombre)}">(sin nombre)</c:when>
                    <c:otherwise><c:out value="${categoria.nombre}" /></c:otherwise>
                  </c:choose>
                  ${categoria.estado ? '' : ' (desactivada)'}
                </option>
              </c:if>
            </c:forEach>
          </select>
        </div>

        <div class="campo-login">
          <label for="fechaEvento">Fecha y hora</label>
          <input type="datetime-local" id="fechaEvento" name="fechaEvento"
                 value="${evento.fechaEvento.format(formatoFormulario)}" required />
        </div>

        <div class="campo-login">
          <label for="lugar">Lugar</label>
          <input type="text" id="lugar" name="lugar" value="${fn:escapeXml(evento.lugar)}"
                 maxlength="150" placeholder="Ej.: Estadio Nacional" required />
        </div>

        <div class="campo-login">
          <label for="direccion">Dirección <span class="campo-opcional">(opcional)</span></label>
          <input type="text" id="direccion" name="direccion" value="${fn:escapeXml(evento.direccion)}"
                 maxlength="255" />
        </div>

        <div class="campo-login">
          <label for="imagen">Imagen <span class="campo-opcional">(opcional)</span></label>
          <select id="imagen" name="imagen">
            <option value="">Imagen por defecto</option>
            <c:forEach var="imagen" items="${imagenes}">
              <option value="${imagen}" ${imagen == evento.imagen ? 'selected' : ''}>${imagen}</option>
            </c:forEach>
          </select>
        </div>

        <div class="campo-login">
          <label for="descripcion">Descripción <span class="campo-opcional">(opcional)</span></label>
          <textarea id="descripcion" name="descripcion" rows="4"><c:out value="${evento.descripcion}" /></textarea>
        </div>

        <c:choose>
          <c:when test="${esNuevo}">
            <p class="campo-opcional">
              El evento se crea como <strong>BORRADOR</strong>. Después agrégale entradas y publícalo.
            </p>
          </c:when>
          <c:otherwise>
            <div class="campo-login">
              <label for="estado">Estado</label>
              <select id="estado" name="estado">
                <c:forEach var="estado" items="${estados}">
                  <option value="${estado}" ${estado == evento.estado ? 'selected' : ''}>${estado}</option>
                </c:forEach>
              </select>
            </div>
          </c:otherwise>
        </c:choose>

        <div class="acciones-admin">
          <button type="submit" class="boton-login">${esNuevo ? 'Crear evento' : 'Guardar cambios'}</button>
        </div>
      </form>

      <c:if test="${not esNuevo}">
        <section id="entradas" class="tickets-evento">
          <h2>Entradas</h2>

          <c:if test="${param.aviso == 'ticket'}">
            <p class="exito-datos" role="status">La zona se guardó.</p>
          </c:if>
          <c:if test="${param.aviso == 'ticketEstado'}">
            <p class="exito-datos" role="status">Se cambió el estado de la zona.</p>
          </c:if>

          <c:choose>
            <c:when test="${empty tickets}">
              <p class="eventos-vacio">Este evento todavía no tiene entradas.</p>
            </c:when>
            <c:otherwise>
              <table class="tabla-tickets">
                <thead>
                  <tr>
                    <th scope="col">Zona</th>
                    <th scope="col">Precio</th>
                    <th scope="col">Stock</th>
                    <th scope="col">Estado</th>
                    <th scope="col"><span class="visually-hidden">Acciones</span></th>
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
                      <td>${ticket.stock}</td>
                      <td>
                        <c:choose>
                          <c:when test="${ticket.estado}"><span class="estado-orden estado-activo">Activa</span></c:when>
                          <c:otherwise><span class="estado-orden estado-inactivo">Inactiva</span></c:otherwise>
                        </c:choose>
                      </td>
                      <td class="acciones-fila">
                        <a href="${pageContext.request.contextPath}/admin/eventos?type=editar&amp;id=${evento.id}&amp;ticket=${ticket.id}#entradas">Editar</a>
                        <form action="${pageContext.request.contextPath}/admin/eventos" method="post">
                          <input type="hidden" name="type" value="estadoTicket" />
                          <input type="hidden" name="idEvento" value="${evento.id}" />
                          <input type="hidden" name="idTicket" value="${ticket.id}" />
                          <button type="submit" class="boton-texto">${ticket.estado ? 'Desactivar' : 'Activar'}</button>
                        </form>
                      </td>
                    </tr>
                  </c:forEach>
                </tbody>
              </table>
            </c:otherwise>
          </c:choose>

          <%-- Si hubo un error, se muestra lo que la persona escribio (param); si no, la zona en edicion --%>
          <c:set var="conError" value="${not empty mensajeTicket}" />
          <form
            class="formulario-admin"
            action="${pageContext.request.contextPath}/admin/eventos#entradas"
            method="post"
          >
            <input type="hidden" name="type" value="guardarTicket" />
            <input type="hidden" name="idEvento" value="${evento.id}" />
            <input type="hidden" name="idTicket" value="${ticketEnEdicion.id}" />

            <h2>${ticketEnEdicion.id > 0 ? 'Editar zona' : 'Nueva zona'}</h2>

            <c:if test="${conError}">
              <p class="error-login" role="alert"><c:out value="${mensajeTicket}" /></p>
            </c:if>

            <div class="campo-login">
              <label for="nombreTicket">Zona</label>
              <input type="text" id="nombreTicket" name="nombreTicket" maxlength="100" placeholder="Ej.: VIP" required
                     value="${conError ? fn:escapeXml(param.nombreTicket) : fn:escapeXml(ticketEnEdicion.nombre)}" />
            </div>

            <div class="campo-login">
              <label for="descripcionTicket">Descripción <span class="campo-opcional">(opcional)</span></label>
              <input type="text" id="descripcionTicket" name="descripcionTicket" maxlength="255"
                     value="${conError ? fn:escapeXml(param.descripcionTicket) : fn:escapeXml(ticketEnEdicion.descripcion)}" />
            </div>

            <div class="campos-en-fila">
              <div class="campo-login">
                <label for="precio">Precio (S/)</label>
                <input type="text" id="precio" name="precio" inputmode="decimal" placeholder="0.00" required
                       value="${conError ? fn:escapeXml(param.precio) : ticketEnEdicion.precio}" />
              </div>

              <div class="campo-login">
                <label for="stock">Stock</label>
                <input type="number" id="stock" name="stock" min="0" step="1" required
                       value="${conError ? fn:escapeXml(param.stock) : ticketEnEdicion.stock}" />
              </div>
            </div>

            <div class="acciones-admin">
              <button type="submit" class="boton-login">Guardar zona</button>
              <c:if test="${ticketEnEdicion.id > 0}">
                <a href="${pageContext.request.contextPath}/admin/eventos?type=editar&amp;id=${evento.id}#entradas">Cancelar</a>
              </c:if>
            </div>
          </form>
        </section>
      </c:if>
    </main>

    <%@ include file="/WEB-INF/footer.jspf" %>
  </body>
</html>
