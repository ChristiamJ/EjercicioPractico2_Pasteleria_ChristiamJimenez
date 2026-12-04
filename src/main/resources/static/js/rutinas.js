document.addEventListener('DOMContentLoaded', function () {
    const ventana = document.getElementById('modalEliminar');
    if (ventana) {
        ventana.addEventListener('show.bs.modal', function (evento) {
            const boton = evento.relatedTarget;
            document.getElementById('modalIdEliminar').value = boton.getAttribute('data-bs-id');
            document.getElementById('modalNombreEliminar').textContent = boton.getAttribute('data-bs-nombre');
        });
    }

    setTimeout(function () {
        document.querySelectorAll('.toast').forEach(function (aviso) {
            aviso.classList.remove('show');
        });
    }, 4000);
});
