package util;

import java.time.format.DateTimeFormatter;
import java.util.Locale;

// Formatos de fecha de la tarjeta de evento. Se usan en el inicio y en la pagina de Eventos,
// por eso viven aqui y no repetidos en cada servlet o JSP.
// JSTL fmt:formatDate solo entiende java.util.Date, no LocalDateTime; las JSP usan estos con .format()
public final class Formatos {

	private static final Locale PERU = new Locale("es", "PE");

	public static final DateTimeFormatter FECHA_EVENTO = DateTimeFormatter.ofPattern("EEEE d 'de' MMMM, h:mm a", PERU);

	// "dic." en espanol: la JSP le quita el punto y lo pone en mayusculas para la hoja de calendario
	public static final DateTimeFormatter MES_CORTO = DateTimeFormatter.ofPattern("MMM", PERU);

	private Formatos() {
	}
}
