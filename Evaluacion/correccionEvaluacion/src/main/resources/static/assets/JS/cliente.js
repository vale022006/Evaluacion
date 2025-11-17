
// Navegación entre secciones
document.querySelectorAll('.sidebar-menu a').forEach(link => {
	link.addEventListener('click', function(e) {
		e.preventDefault();

		// Remover clase active de todos los enlaces
		document.querySelectorAll('.sidebar-menu a').forEach(item => {
			item.classList.remove('active');
		});

		// Agregar clase active al enlace clickeado
		this.classList.add('active');

		// Ocultar todas las secciones
		document.querySelectorAll('.section').forEach(section => {
			section.classList.remove('active');
		});

		// Mostrar la sección correspondiente
		const sectionId = this.getAttribute('data-section');
		document.getElementById(sectionId).classList.add('active');
	});
});

// Modal de cita
document.getElementById('new-appointment-btn').addEventListener('click', function() {
	document.getElementById('appointment-modal').style.display = 'flex';
});

document.getElementById('new-appointment-btn-2').addEventListener('click', function() {
	document.getElementById('appointment-modal').style.display = 'flex';
});

document.getElementById('close-appointment-modal').addEventListener('click', function() {
	document.getElementById('appointment-modal').style.display = 'none';
});

// Cerrar modal al hacer clic fuera
window.addEventListener('click', function(e) {
	if (e.target === document.getElementById('appointment-modal')) {
		document.getElementById('appointment-modal').style.display = 'none';
	}
});

// Función para obtener datos de la cita desde el HTML
function getAppointmentData(id) {
	const appointmentCard = document.querySelector(`.appointment-card[data-id="${id}"]`);
	if (!appointmentCard) return null;

	const service = appointmentCard.querySelector('.appointment-service').textContent;
	const datetime = appointmentCard.querySelector('.appointment-datetime').textContent;
	const professional = appointmentCard.querySelector('.appointment-professional').textContent;

	return {
		id: id,
		service: service,
		datetime: datetime,
		professional: professional
	};
}

// Función para editar cita
function editAppointment(id) {
	const appointment = getAppointmentData(id);
	if (appointment) {
		// Llenar el modal con los datos de la cita
		// Aquí se podría implementar la lógica para pre-cargar los datos en el modal
		document.getElementById('appointment-modal').style.display = 'flex';

		// Cambiar el texto del botón a "Actualizar Cita"
		document.querySelector('#appointment-form button').textContent = 'Actualizar Cita';

		// Aquí normalmente se guardaría el ID de la cita que se está editando
		// para actualizarla cuando se envíe el formulario
	}
}

// Función para eliminar cita
function deleteAppointment(id) {
	if (confirm('¿Estás seguro de que deseas eliminar esta cita?')) {
		const appointmentCard = document.querySelector(`.appointment-card[data-id="${id}"]`);
		if (appointmentCard) {
			appointmentCard.remove();
			alert('Cita eliminada correctamente');

			// Si no quedan citas, mostrar estado vacío
			const appointmentsList = document.getElementById('appointments-list');
			if (appointmentsList.children.length === 0) {
				appointmentsList.innerHTML = `
                            <div class="empty-state">
                                <i class="fas fa-calendar-times"></i>
                                <h3>No tienes citas programadas</h3>
                                <p>Agenda tu primera cita haciendo clic en el botón "Agendar Nueva Cita".</p>
                            </div>
                        `;
			}
		}
	}
}

// CRUD Usuario - Actualizar perfil
document.getElementById('profile-form').addEventListener('submit', function(e) {
	e.preventDefault();

	const password = document.getElementById('profile-password').value;
	const confirmPassword = document.getElementById('profile-confirm-password').value;

	if (password && password !== confirmPassword) {
		alert('Las contraseñas no coinciden');
		return;
	}

	// En una aplicación real, aquí se haría una petición al servidor
	alert('Perfil actualizado correctamente');

	// Actualizar información en el sidebar
	document.querySelector('.profile-name').textContent = document.getElementById('profile-name').value;
	document.querySelector('.profile-email').textContent = document.getElementById('profile-email').value;

	// Limpiar campos de contraseña
	document.getElementById('profile-password').value = '';
	document.getElementById('profile-confirm-password').value = '';
});

// Eliminar cuenta de usuario
document.getElementById('delete-profile-btn').addEventListener('click', function() {
	if (confirm('¿Estás seguro de que deseas eliminar tu cuenta? Esta acción no se puede deshacer.')) {
		// En una aplicación real, aquí se haría una petición al servidor
		alert('Cuenta eliminada correctamente');
		// Redirigir al inicio
		window.location.href = 'index.html';
	}
});

// CRUD Citas - Agendar nueva cita
document.getElementById('appointment-form').addEventListener('submit', function(e) {
	e.preventDefault();

	const service = document.getElementById('appointment-service').value;
	const professional = document.getElementById('appointment-professional').value;
	const date = document.getElementById('appointment-date').value;
	const time = document.getElementById('appointment-time').value;
	const notes = document.getElementById('appointment-notes').value;

	const appointmentsList = document.getElementById('appointments-list');

	// Remover estado vacío si existe
	const emptyState = appointmentsList.querySelector('.empty-state');
	if (emptyState) {
		emptyState.remove();
	}

	// Generar nuevo ID
	const existingIds = Array.from(appointmentsList.querySelectorAll('.appointment-card')).map(card => parseInt(card.dataset.id));
	const newId = existingIds.length > 0 ? Math.max(...existingIds) + 1 : 1;

	// Formatear fecha
	const formattedDate = new Date(date).toLocaleDateString('es-ES', {
		year: 'numeric',
		month: 'short',
		day: 'numeric'
	});

	const newAppointmentCard = document.createElement('div');
	newAppointmentCard.className = 'appointment-card';
	newAppointmentCard.dataset.id = newId;
	newAppointmentCard.innerHTML = `
                <div class="appointment-info">
                    <div class="appointment-service">${document.getElementById('appointment-service').options[document.getElementById('appointment-service').selectedIndex].text}</div>
                    <div class="appointment-datetime">${formattedDate}, ${time}</div>
                    <div class="appointment-professional">${document.getElementById('appointment-professional').options[document.getElementById('appointment-professional').selectedIndex].text}</div>
                </div>
                <div class="appointment-actions">
                    <span class="appointment-status status-pending">Pendiente</span>
                    <button class="btn btn-secondary btn-sm edit-appointment" data-id="${newId}">Editar</button>
                    <button class="btn btn-danger btn-sm delete-appointment" data-id="${newId}">Eliminar</button>
                </div>
            `;

	appointmentsList.appendChild(newAppointmentCard);

	// Agregar event listeners a los nuevos botones
	newAppointmentCard.querySelector('.edit-appointment').addEventListener('click', function() {
		editAppointment(newId);
	});

	newAppointmentCard.querySelector('.delete-appointment').addEventListener('click', function() {
		deleteAppointment(newId);
	});

	alert('Cita agendada correctamente');
	document.getElementById('appointment-modal').style.display = 'none';
	document.getElementById('appointment-form').reset();
});

// Agregar event listeners a los botones existentes
document.addEventListener('DOMContentLoaded', function() {
	document.querySelectorAll('.edit-appointment').forEach(button => {
		button.addEventListener('click', function() {
			const appointmentId = this.getAttribute('data-id');
			editAppointment(appointmentId);
		});
	});

	document.querySelectorAll('.delete-appointment').forEach(button => {
		button.addEventListener('click', function() {
			const appointmentId = this.getAttribute('data-id');
			deleteAppointment(appointmentId);
		});
	});
});
