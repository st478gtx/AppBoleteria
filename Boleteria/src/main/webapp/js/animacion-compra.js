// Cambia el ✓ de la compra confirmada por una animacion Lottie.
// Si algo falla (no hay archivo, no carga el reproductor o la persona pide menos movimiento), queda el ✓.

// Version fija y no @latest: una actualizacion del reproductor no puede romper la pagina sin que nadie lo note
const REPRODUCTOR = "https://unpkg.com/@lottiefiles/dotlottie-wc@0.12.2/dist/dotlottie-wc.js";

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

    await import(REPRODUCTOR);

    const animacion = document.createElement("dotlottie-wc");
    animacion.setAttribute("src", rutaAnimacion);
    // Sin loop: se reproduce una vez, como un sello de "listo"
    animacion.setAttribute("autoplay", "");
    animacion.className = "lottie-compra";

    contenedor.replaceChildren(animacion);
  } catch (error) {
    // Sin internet o el CDN no responde: se queda el ✓
    console.warn("No se pudo cargar la animación de compra:", error);
  }
}
