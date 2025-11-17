        // Modal de registro
        document.getElementById('register-link').addEventListener('click', function(e) {
            e.preventDefault();
            document.getElementById('register-modal').style.display = 'flex';
        });

        document.getElementById('close-modal').addEventListener('click', function() {
            document.getElementById('register-modal').style.display = 'none';
        });

        // Mostrar campos adicionales para profesionales
        document.getElementById('user-type').addEventListener('change', function() {
            if (this.value === 'profesional') {
                document.getElementById('professional-fields').style.display = 'block';
            } else {
                document.getElementById('professional-fields').style.display = 'none';
            }
        });

        // Cerrar modal al hacer clic fuera
        window.addEventListener('click', function(e) {
            if (e.target === document.getElementById('register-modal')) {
                document.getElementById('register-modal').style.display = 'none';
            }
        });

        // Validación de formularios
        document.getElementById('login-form').addEventListener('submit', function(e) {
            e.preventDefault();
            alert('Inicio de sesión exitoso (simulación)');
            // Aquí iría la lógica real de autenticación
        });

        document.getElementById('register-form').addEventListener('submit', function(e) {
            e.preventDefault();
            const password = document.getElementById('register-password').value;
            const confirmPassword = document.getElementById('confirm-password').value;
            
            if (password !== confirmPassword) {
                alert('Las contraseñas no coinciden');
                return;
            }
            

            document.getElementById('register-modal').style.display = 'none';
            // Aquí iría la lógica real de registro
        });