        // Animación de aparición al hacer scroll
        const fadeElements = document.querySelectorAll('.fade-in');

        const appearOptions = {
            threshold: 0.1,
            rootMargin: "0px 0px -100px 0px"
        };

        const appearOnScroll = new IntersectionObserver(function (entries, appearOnScroll) {
            entries.forEach(entry => {
                if (!entry.isIntersecting) {
                    return;
                } else {
                    entry.target.classList.add('appear');
                    appearOnScroll.unobserve(entry.target);
                }
            });
        }, appearOptions);

        fadeElements.forEach(element => {
            appearOnScroll.observe(element);
        });

        // Slider de testimonios
        const track = document.querySelector('.testimonial-track');
        const slides = Array.from(track.children);
        const dots = document.querySelectorAll('.slider-dot');
        const slideWidth = slides[0].getBoundingClientRect().width;

        let currentIndex = 0;

        // Posicionar slides
        const setSlidePosition = (slide, index) => {
            slide.style.left = slideWidth * index + 'px';
        };
        slides.forEach(setSlidePosition);

        // Función para mover al slide específico
        const moveToSlide = (track, currentSlide, targetSlide) => {
            track.style.transform = 'translateX(-' + targetSlide.style.left + ')';
            currentSlide.classList.remove('current-slide');
            targetSlide.classList.add('current-slide');
        };

        // Función para actualizar dots
        const updateDots = (currentDot, targetDot) => {
            currentDot.classList.remove('active');
            targetDot.classList.add('active');
        };

        // Configurar dots
        dots.forEach((dot, index) => {
            dot.addEventListener('click', e => {
                const targetIndex = index;
                const currentSlide = track.querySelector('.current-slide');
                const targetSlide = slides[targetIndex];
                const currentDot = document.querySelector('.slider-dot.active');
                const targetDot = dots[targetIndex];

                moveToSlide(track, currentSlide, targetSlide);
                updateDots(currentDot, targetDot);
                currentIndex = targetIndex;
            });
        });

        // Auto slide cada 5 segundos
        setInterval(() => {
            currentIndex = (currentIndex + 1) % slides.length;

            const currentSlide = track.querySelector('.current-slide');
            const targetSlide = slides[currentIndex];
            const currentDot = document.querySelector('.slider-dot.active');
            const targetDot = dots[currentIndex];

            moveToSlide(track, currentSlide, targetSlide);
            updateDots(currentDot, targetDot);
        }, 5000);
    