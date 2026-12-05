// Cambia el ✓ de la compra confirmada por la animacion Lottie.
// Si algo falla (no hay archivo, no carga el reproductor o la persona pide menos movimiento), queda el ✓.

// lottie-web, el mismo reproductor de la vista previa aprobada, para que la animacion se vea igual.
// Version fija: una actualizacion del reproductor no puede cambiar la pagina sin que nadie lo note
const REPRODUCTOR = "https://cdnjs.cloudflare.com/ajax/libs/lottie-web/5.12.2/lottie.min.js";

const contenedor = document.querySelector(".animacion-compra");
const prefiereMenosMovimiento = window.matchMedia("(prefers-reduced-motion: reduce)").matches;

if (contenedor && !prefiereMenosMovimiento) {
  mostrarAnimacion(contenedor.dataset.animacion);
}

async function mostrarAnimacion(rutaAnimacion) {
  try {
    // Primero se confirma que el archivo existe, para no cambiar el ✓ por un espacio vacio
    const respuesta = await fetch(rutaAnimacion, { method: "HEAD" });
    if (!respuesta.ok) {
      return;
    }

    await cargarScript(REPRODUCTOR);

    const lienzo = document.createElement("div");
    lienzo.className = "lottie-compra";
    contenedor.replaceChildren(lienzo);

    window.lottie.loadAnimation({
      container: lienzo,
      renderer: "svg",
      // Sin loop: se reproduce una vez, como un sello de "listo"
      loop: false,
      autoplay: true,
      path: rutaAnimacion,
    });
  } catch (error) {
    // Sin internet o el CDN no responde: se queda el ✓
    console.warn("No se pudo cargar la animación de compra:", error);
  }
}

// lottie-web no es un modulo: se agrega como <script> y se espera a que termine de cargar
function cargarScript(url) {
  return new Promise((resolve, reject) => {
    const script = document.createElement("script");
    script.src = url;
    script.onload = resolve;
    script.onerror = () => reject(new Error("No cargó " + url));
    document.head.appendChild(script);
  });
}
