// Referencias a los elementos de nuestra pantalla (HTML)
const btnProbarAPI = document.getElementById('btnProbarAPI');
const mensajeRespuesta = document.getElementById('mensajeRespuesta');

// Evento: ¿Qué pasa cuando hacemos clic en el botón?
btnProbarAPI.addEventListener('click', async () => {
    mensajeRespuesta.innerText = "Conectando con Java...";
    mensajeRespuesta.style.color = "blue";

    try {
        // Hacemos la petición HTTP GET a nuestro servidor Java
        const respuesta = await fetch('http://localhost:8080/api/status');
        
        // Convertimos la respuesta de texto plano a un objeto JSON
        const datos = await respuesta.json();

        // Mostramos el éxito en la pantalla
        if(datos.status === "SUCCESS") {
            mensajeRespuesta.innerText = "✅ " + datos.mensaje;
            mensajeRespuesta.style.color = "green";
        }
        
    } catch (error) {
        // Si Java está apagado o hay un error de red, caeremos aquí
        mensajeRespuesta.innerText = "❌ Error: El servidor Java está apagado o inalcanzable.";
        mensajeRespuesta.style.color = "red";
        console.error("Detalle del error:", error);
    }
});