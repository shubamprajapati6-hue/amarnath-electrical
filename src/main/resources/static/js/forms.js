/* ==========================================================================
   Amarnath Electrical - AJAX Lead Form Submission Handlers
   ========================================================================== */

document.addEventListener('DOMContentLoaded', function () {
    
    // 1. Contact Form Submission (JSON Endpoint)
    const contactForm = document.getElementById('contactForm');
    if (contactForm) {
        contactForm.addEventListener('submit', function (e) {
            e.preventDefault();
            
            const submitBtn = contactForm.querySelector('button[type="submit"]');
            const originalBtnText = submitBtn.innerHTML;
            
            const payload = {
                name: document.getElementById('contactName').value,
                email: document.getElementById('contactEmail').value,
                mobile: document.getElementById('contactMobile').value,
                subject: document.getElementById('contactSubject').value,
                message: document.getElementById('contactMessage').value
            };
            
            submitBtn.disabled = true;
            submitBtn.innerHTML = '<span class="spinner-border spinner-border-sm" role="status" aria-hidden="true"></span> Sending Inquiry...';
            
            // Retrieve fresh CSRF token dynamically before posting
            fetch('/api/csrf')
                .then(res => res.json())
                .then(csrfData => {
                    return fetch('/api/contact-messages', {
                        method: 'POST',
                        headers: {
                            'Content-Type': 'application/json',
                            'X-CSRF-TOKEN': csrfData.token
                        },
                        body: JSON.stringify(payload)
                    });
                })
                .then(async response => {
                    if (response.ok) {
                        showFormAlert('contactAlertContainer', 'success', '⚡ Thank you! Your inquiry has been sent successfully. Our team will contact you shortly.');
                        contactForm.reset();
                    } else {
                        const text = await response.text();
                        throw new Error(text || 'Server returned an error');
                    }
                })
                .catch(error => {
                    console.error('Error submitting inquiry:', error);
                    showFormAlert('contactAlertContainer', 'danger', `⚠️ Inquiry submission failed: ${error.message}`);
                })
                .finally(() => {
                    submitBtn.disabled = false;
                    submitBtn.innerHTML = originalBtnText;
                });
        });
    }

    // 2. Quote Request Form Submission (Multipart Form Endpoint for File Uploads)
    const quoteForm = document.getElementById('quoteForm');
    if (quoteForm) {
        quoteForm.addEventListener('submit', function (e) {
            e.preventDefault();
            
            const submitBtn = quoteForm.querySelector('button[type="submit"]');
            const originalBtnText = submitBtn.innerHTML;
            
            const formData = new FormData();
            formData.append('name', document.getElementById('quoteName').value);
            formData.append('email', document.getElementById('quoteEmail').value);
            formData.append('mobile', document.getElementById('quoteMobile').value);
            formData.append('serviceType', document.getElementById('quoteService').value);
            formData.append('location', document.getElementById('quoteLocation').value);
            formData.append('description', document.getElementById('quoteDescription').value);
            
            const fileInput = document.getElementById('quoteFile');
            if (fileInput && fileInput.files[0]) {
                formData.append('file', fileInput.files[0]);
            }
            
            submitBtn.disabled = true;
            submitBtn.innerHTML = '<span class="spinner-border spinner-border-sm" role="status" aria-hidden="true"></span> Uploading Blueprint & Requesting Quote...';
            
            // Retrieve fresh CSRF token dynamically before posting
            fetch('/api/csrf')
                .then(res => res.json())
                .then(csrfData => {
                    return fetch('/api/quote-requests', {
                        method: 'POST',
                        headers: {
                            'X-CSRF-TOKEN': csrfData.token
                        },
                        body: formData // Note: Content-Type header must NOT be set manually
                    });
                })
                .then(async response => {
                    if (response.ok) {
                        showFormAlert('quoteAlertContainer', 'success', '⚡ Success! Your quote request has been submitted with your plan. We will review your blueprint and email a quotation.');
                        quoteForm.reset();
                    } else {
                        const text = await response.text();
                        throw new Error(text || 'Server returned an error');
                    }
                })
                .catch(error => {
                    console.error('Error submitting quotation request:', error);
                    showFormAlert('quoteAlertContainer', 'danger', `⚠️ Submission failed: ${error.message}`);
                })
                .finally(() => {
                    submitBtn.disabled = false;
                    submitBtn.innerHTML = originalBtnText;
                });
        });
    }

    // Helper to render alerts
    function showFormAlert(containerId, type, message) {
        const container = document.getElementById(containerId);
        if (container) {
            container.innerHTML = `
                <div class="alert alert-${type} alert-dismissible fade show shadow-sm" role="alert">
                    ${message}
                    <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Close"></button>
                </div>
            `;
            container.scrollIntoView({ behavior: 'smooth', block: 'center' });
        }
    }
});
