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
		
		

        // Modal de servicio
        document.getElementById('new-service-btn').addEventListener('click', function() {
            openServiceModal();
        });

        document.getElementById('new-service-btn-2').addEventListener('click', function() {
            openServiceModal();
        });

        document.getElementById('close-service-modal').addEventListener('click', function() {
            document.getElementById('service-modal').style.display = 'none';
        });

        // Función para abrir el modal de servicio
        function openServiceModal(service = null) {
            const modal = document.getElementById('service-modal');
            const form = document.getElementById('service-form');
            const title = document.getElementById('service-modal-title');
            const submitBtn = document.getElementById('service-form-submit');
            
            if (service) {
                // Modo edición
                title.textContent = 'Editar Servicio';
                submitBtn.textContent = 'Actualizar Servicio';
                
                document.getElementById('service-name').value = service.name;
                document.getElementById('service-description').value = service.description;
                document.getElementById('service-duration').value = service.duration;
                document.getElementById('service-price').value = service.price;
                
                // Guardar el ID del servicio que se está editando
                form.dataset.editingId = service.id;
            } else {
                // Modo creación
                title.textContent = 'Agregar Nuevo Servicio';
                submitBtn.textContent = 'Agregar Servicio';
                form.reset();
                delete form.dataset.editingId;
            }
            
            modal.style.display = 'flex';
        }

        // Cerrar modal al hacer clic fuera
        window.addEventListener('click', function(e) {
            if (e.target === document.getElementById('service-modal')) {
                document.getElementById('service-modal').style.display = 'none';
            }
        });

        // Función para obtener datos del servicio desde el HTML
        function getServiceData(id) {
            const serviceCard = document.querySelector(`.service-card[data-id="${id}"]`);
            if (!serviceCard) return null;
            
            const name = serviceCard.querySelector('.service-title').textContent;
            const description = serviceCard.querySelector('.service-description').textContent;
            const duration = serviceCard.querySelector('.service-duration span').textContent.replace('Duración: ', '').replace(' minutos', '');
            const price = serviceCard.querySelector('.service-price').textContent.replace('$', '').replace(/,/g, '');
            
            return {
                id: id,
                name: name,
                description: description,
                duration: duration,
                price: price
            };
        }

        // Función para editar servicio
        function editService(id) {
            const service = getServiceData(id);
            if (service) {
                openServiceModal(service);
            }
        }

        // Función para eliminar servicio
        function deleteService(id) {
            if (confirm('¿Estás seguro de que deseas eliminar este servicio?')) {
                const serviceCard = document.querySelector(`.service-card[data-id="${id}"]`);
                if (serviceCard) {
                    serviceCard.remove();
                    alert('Servicio eliminado correctamente');
                    
                    // Si no quedan servicios, mostrar estado vacío
                    const servicesList = document.getElementById('services-list');
                    if (servicesList.children.length === 0) {
                        servicesList.innerHTML = `
                            <div class="empty-state">
                                <i class="fas fa-teeth"></i>
                                <h3>No tienes servicios publicados</h3>
                                <p>Comienza agregando tu primer servicio haciendo clic en el botón "Agregar Nuevo Servicio".</p>
                            </div>
                        `;
                    }
                }
            }
        }

 

        // CRUD Servicios - Agregar/editar servicio
        document.getElementById('service-form').addEventListener('submit', function(e) {
            e.preventDefault();
            
            const name = document.getElementById('service-name').value;
            const description = document.getElementById('service-description').value;
            const duration = document.getElementById('service-duration').value;
            const price = document.getElementById('service-price').value;
            
            const editingId = this.dataset.editingId;
            const servicesList = document.getElementById('services-list');
            
            if (editingId) {
                // Modo edición - Actualizar servicio existente
                const serviceCard = document.querySelector(`.service-card[data-id="${editingId}"]`);
                if (serviceCard) {
                    serviceCard.querySelector('.service-title').textContent = name;
                    serviceCard.querySelector('.service-price').textContent = `$${parseInt(price).toLocaleString('es-CO')}`;
                    serviceCard.querySelector('.service-description').textContent = description;
                    serviceCard.querySelector('.service-duration span').textContent = `Duración: ${duration} minutos`;
                    
                    alert('Servicio actualizado correctamente');
                }
            } else {
                // Modo creación - Agregar nuevo servicio
                // Remover estado vacío si existe
                const emptyState = servicesList.querySelector('.empty-state');
                if (emptyState) {
                    emptyState.remove();
                }
                
                // Generar nuevo ID
                const existingIds = Array.from(servicesList.querySelectorAll('.service-card')).map(card => parseInt(card.dataset.id));
                const newId = existingIds.length > 0 ? Math.max(...existingIds) + 1 : 1;
                
                const newServiceCard = document.createElement('div');
                newServiceCard.className = 'service-card';
                newServiceCard.dataset.id = newId;
                newServiceCard.innerHTML = `
                    <div class="service-header">
                        <div class="service-title">${name}</div>
                        <div class="service-price">$${parseInt(price).toLocaleString('es-CO')}</div>
                    </div>
                    <div class="service-body">
                        <p class="service-description">${description}</p>
                        <div class="service-duration">
                            <i class="fas fa-clock"></i>
                            <span>Duración: ${duration} minutos</span>
                        </div>
                        <div class="service-actions">
                            <button class="btn btn-secondary btn-sm edit-service" data-id="${newId}">Editar</button>
                            <button class="btn btn-danger btn-sm delete-service" data-id="${newId}">Eliminar</button>
                        </div>
                    </div>
                `;
                
                servicesList.appendChild(newServiceCard);
                
                // Agregar event listeners a los nuevos botones
                newServiceCard.querySelector('.edit-service').addEventListener('click', function() {
                    editService(newId);
                });
                
                newServiceCard.querySelector('.delete-service').addEventListener('click', function() {
                    deleteService(newId);
                });
                
                alert('Servicio agregado correctamente');
            }
            
            document.getElementById('service-modal').style.display = 'none';
            document.getElementById('service-form').reset();
            delete this.dataset.editingId;
        });

        // Agregar event listeners a los botones existentes
        document.addEventListener('DOMContentLoaded', function() {
            document.querySelectorAll('.edit-service').forEach(button => {
                button.addEventListener('click', function() {
                    const serviceId = this.getAttribute('data-id');
                    editService(serviceId);
                });
            });

            document.querySelectorAll('.delete-service').forEach(button => {
                button.addEventListener('click', function() {
                    const serviceId = this.getAttribute('data-id');
                    deleteService(serviceId);
                });
            });
        });
    