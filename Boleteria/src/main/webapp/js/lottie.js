// Animaciones Lottie de la pagina. Se usa desde el HTML, sin escribir JavaScript:
//   <div data-animacion="ruta/animacion.json">respaldo</div>       se reproduce una vez
//   <div data-animacion="..." data-loop="true"></div>              se repite
//   <form data-cargando="ruta/cargando.json">                      al enviar, el boton muestra la animacion
// Si algo falla (no hay archivo, no carga el reproductor o la persona pide menos movimiento),
// queda lo que ya estaba en el HTML: la pagina nunca muestra un hueco.

// lottie-web, el mismo reproductor de la vista previa aprobada.
// Version fija: una actualizacion del reproductor no puede cambiar la pagina sin que nadie lo note
const REPRODUCTOR = "https://cdnjs.cloudflare.com/ajax/libs/lottie-web/5.12.2/lottie.min.js";

const prefiereMenosMovimiento = window.matchMedia("(prefers-reduced-motion: reduce)").matches;

let reproductor = null;

// Se descarga una sola vez aunque la pagina tenga varias animaciones
function cargarReproductor() {
  if (!reproductor) {
    reproductor = new Promise((resolve, reject) => {
      const script = document.createElement("script");
      script.src = REPRODUCTOR;
      script.onload = () => resolve(window.lottie);
      script.onerror = () => reject(new Error("No cargó " + REPRODUCTOR));
      document.head.appendChild(script);
    });
  }
  return reproductor;
}

async function existe(ruta) {
  const respuesta = await fetch(ruta, { method: "HEAD" });
  return respuesta.ok;
}

function reproducir(lottie, lienzo, ruta, repetir) {
  return lottie.loadAnimation({
    container: lienzo,
    renderer: "svg",
    loop: repetir,
    autoplay: true,
    path: ruta,
  });
}

async function mostrarAnimacion(contenedor) {
  const ruta = contenedor.dataset.animacion;
  try {
    // Primero se confirma que el archivo existe, para no cambiar el respaldo por un espacio vacio
    if (!(await existe(ruta))) {
      return;
    }
    const lottie = await cargarReproductor();

    const lienzo = document.createElement("div");
    lienzo.className = "lottie-lienzo";
    contenedor.replaceChildren(lienzo);
    reproducir(lottie, lienzo, ruta, contenedor.dataset.loop === "true");
  } catch (error) {
    // Sin internet o el CDN no responde: se queda el respaldo
    console.warn("No se pudo cargar la animación " + ruta + ":", error);
  }
}

// Al enviar, el boton se desactiva: un doble clic ya no puede mandar la compra dos veces
function prepararFormulario(formulario) {
  const boton = formulario.querySelector("[type=submit]");
  if (!boton) {
    return;
  }
  const textoOriginal = boton.innerHTML;
  const ruta = formulario.dataset.cargando;

  // Se precarga para que el spinner aparezca al instante al hacer clic
  if (!prefiereMenosMovimiento) {
    cargarReproductor().catch(() => {});
  }

  formulario.addEventListener("submit", () => {
    // Se desactiva despues de que el navegador ya tomo el envio; antes lo cancelaria
    setTimeout(() => { boton.disabled = true; }, 0);

    const lienzo = document.createElement("span");
    lienzo.className = "boton-spinner";
    lienzo.setAttribute("aria-hidden", "true");
    boton.replaceChildren(lienzo, document.createTextNode("Procesando…"));

    if (window.lottie && !prefiereMenosMovimiento) {
      reproducir(window.lottie, lienzo, ruta, true);
    }
  });

  // Al volver con "Atras", el navegador puede mostrar la pagina guardada con el boton aun desactivado
  window.addEventListener("pageshow", (evento) => {
    if (evento.persisted) {
      boton.disabled = false;
      boton.innerHTML = textoOriginal;
    }
  });
}

if (!prefiereMenosMovimiento) {
  document.querySelectorAll("[data-animacion]").forEach(mostrarAnimacion);
}
document.querySelectorAll("form[data-cargando]").forEach(prepararFormulario);
