// Comentario de archivo: Controlador JS para capturar credenciales y enviarlas a la API de Java
const formLogin = document.getElementById('formLogin');
const mensajeError = document.getElementById('mensajeError');

formLogin.addEventListener('submit', async (e) => {
    e.preventDefault(); // Evita que la página se recargue

    const correo = document.getElementById('correo').value;
    const password = document.getElementById('password').value;

    mensajeError.style.display = 'none';

    try {
        // Enviamos las credenciales mediante POST en formato JSON
        const respuesta = await fetch('http://localhost:8080/api/login', {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json'
            },
            body: JSON.stringify({ correo: correo, password: password })
        });

        const datos = await respuesta.json();

        if (datos.status === "SUCCESS") {
            // 1. Guardamos los datos del usuario en la sesión del navegador
            sessionStorage.setItem("usuarioStockE", JSON.stringify(datos.usuario));
            
            // 2. Redirigimos al dashboard
            window.location.href = "./dashboard.html";
        } else {
            // Mostramos el mensaje de error que nos devuelva Java
            mensajeError.innerText = datos.mensaje;
            mensajeError.style.display = 'block';
        }

    } catch (error) {
        mensajeError.innerText = "❌ No se pudo conectar con el servidor central.";
        mensajeError.style.display = 'block';
        console.error("Error en la autenticación:", error);
    }
});