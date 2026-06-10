/* ==========================================================================
   Prajapati Electrical Contractors - Global Navigation & UX Script
   ========================================================================== */

document.addEventListener('DOMContentLoaded', function () {
    // 1. Sticky Navbar styling on scroll
    const navbar = document.querySelector('.navbar');
    window.addEventListener('scroll', function () {
        if (window.scrollY > 50) {
            navbar.style.padding = '10px 0';
            navbar.style.boxShadow = '0 5px 20px rgba(0, 0, 0, 0.3)';
        } else {
            navbar.style.padding = '15px 0';
            navbar.style.boxShadow = 'none';
        }
    });

    // 2. Automatically mark the active navigation item based on current URL path
    const currentPath = window.location.pathname;
    const navLinks = document.querySelectorAll('.nav-link');
    
    let matched = false;
    navLinks.forEach(link => {
        const href = link.getAttribute('href');
        if (href && (currentPath.endsWith(href) || (currentPath === '/' && href === 'index.html'))) {
            link.classList.add('active');
            matched = true;
        } else {
            link.classList.remove('active');
        }
    });

    // Fallback active state for index if matched nothing
    if (!matched && navLinks.length > 0 && (currentPath === '/' || currentPath.endsWith('index.html') || currentPath === '')) {
        navLinks[0].classList.add('active');
    }

    // 3. Simple animation triggers for numbers/stats if they exist on the page
    const stats = document.querySelectorAll('.stat-number');
    if (stats.length > 0) {
        const observer = new IntersectionObserver((entries) => {
            entries.forEach(entry => {
                if (entry.isIntersecting) {
                    const target = entry.target;
                    const countTo = parseInt(target.getAttribute('data-count'), 10);
                    let count = 0;
                    const duration = 2000; // ms
                    const stepTime = Math.abs(Math.floor(duration / countTo));
                    
                    const timer = setInterval(() => {
                        count++;
                        target.innerText = count + (target.innerText.includes('+') ? '+' : '');
                        if (count >= countTo) {
                            target.innerText = countTo + (target.getAttribute('data-plus') === 'true' ? '+' : '');
                            clearInterval(timer);
                        }
                    }, stepTime);
                    
                    observer.unobserve(target);
                }
            });
        }, { threshold: 0.5 });

        stats.forEach(stat => observer.observe(stat));
    }
});
