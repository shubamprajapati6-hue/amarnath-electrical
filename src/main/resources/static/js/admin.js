/* ==========================================================================
   Amarnath Electrical - Admin Dashboard Controller
   ========================================================================== */

document.addEventListener('DOMContentLoaded', function () {
    
    // HTML Escaping helper to mitigate XSS
    function escapeHTML(str) {
        if (!str) return '';
        return String(str).replace(/[&<>'"]/g, 
            tag => ({
                '&': '&amp;',
                '<': '&lt;',
                '>': '&gt;',
                "'": '&#39;',
                '"': '&quot;'
            }[tag] || tag)
        );
    }

    // CSRF token retriever (asynchronous fallback)
    function getCsrfToken() {
        return fetch('/api/csrf')
            .then(res => res.json())
            .then(data => data.token);
    }

    if (window.location.pathname.endsWith('admin.html')) {
        checkAdminSession();
    }

    // 1. Session Active Verification
    function checkAdminSession() {
        fetch('/api/admin/check')
            .then(response => {
                if (!response.ok) {
                    window.location.href = '/login.html';
                } else {
                    return response.json();
                }
            })
            .then(admin => {
                if (admin) {
                    document.getElementById('adminName').innerText = escapeHTML(admin.name);
                    initializeDashboard();
                }
            })
            .catch(error => {
                console.error('Session check error:', error);
                window.location.href = '/login.html';
            });
    }

    // 2. Initialize Dashboard View
    function initializeDashboard() {
        loadStats();
        loadInquiries();
        loadQuotations();
        loadTestimonials();
        
        // Wire up project adding form
        const addProjectForm = document.getElementById('addProjectForm');
        if (addProjectForm) {
            addProjectForm.addEventListener('submit', function (e) {
                e.preventDefault();
                addProject();
            });
        }

        // Wire up testimonial adding form
        const addTestimonialForm = document.getElementById('addTestimonialForm');
        if (addTestimonialForm) {
            addTestimonialForm.addEventListener('submit', function (e) {
                e.preventDefault();
                addTestimonial();
            });
        }

        // Wire up change password form
        const changePasswordForm = document.getElementById('changePasswordForm');
        if (changePasswordForm) {
            changePasswordForm.addEventListener('submit', function (e) {
                e.preventDefault();
                changePassword();
            });
        }

        // Wire up logout button
        const logoutBtn = document.getElementById('logoutBtn');
        if (logoutBtn) {
            logoutBtn.addEventListener('click', function (e) {
                e.preventDefault();
                logoutAdmin();
            });
        }
    }

    // 3. Load Dashboard Stats
    function loadStats() {
        fetch('/api/admin/stats')
            .then(res => res.json())
            .then(stats => {
                document.getElementById('statInquiries').innerText = stats.totalInquiries;
                document.getElementById('statQuotations').innerText = stats.totalQuotations;
                document.getElementById('statProjects').innerText = stats.totalProjects;
                document.getElementById('statCustomers').innerText = stats.totalCustomers;
                
                const statReviews = document.getElementById('statTestimonials');
                if (statReviews) statReviews.innerText = stats.totalTestimonials;
                
                const inquiryBadge = document.getElementById('badgePendingInquiries');
                if (inquiryBadge) {
                    inquiryBadge.innerText = stats.pendingInquiries;
                    inquiryBadge.style.display = stats.pendingInquiries > 0 ? 'inline-block' : 'none';
                }
                const quoteBadge = document.getElementById('badgePendingQuotations');
                if (quoteBadge) {
                    quoteBadge.innerText = stats.pendingQuotations;
                    quoteBadge.style.display = stats.pendingQuotations > 0 ? 'inline-block' : 'none';
                }
            })
            .catch(err => console.error('Failed to load stats:', err));
    }

    // 4. Load Customer Inquiries
    function loadInquiries() {
        fetch('/api/admin/contact-messages')
            .then(res => res.json())
            .then(inquiries => {
                const tableBody = document.getElementById('inquiriesTableBody');
                if (!tableBody) return;
                
                if (inquiries.length === 0) {
                    tableBody.innerHTML = '<tr><td colspan="7" class="text-center py-4 text-muted">No customer inquiries found.</td></tr>';
                    return;
                }
                
                tableBody.innerHTML = '';
                inquiries.forEach((inq, index) => {
                    const statusClass = getStatusClass(inq.status);
                    
                    tableBody.innerHTML += `
                        <tr>
                            <td>${index + 1}</td>
                            <td><strong>${escapeHTML(inq.name)}</strong></td>
                            <td>
                                <div><i class="bi bi-telephone"></i> ${escapeHTML(inq.mobile)}</div>
                                <div class="text-muted"><i class="bi bi-envelope"></i> ${escapeHTML(inq.email)}</div>
                            </td>
                            <td><span class="text-secondary font-weight-bold">${escapeHTML(inq.subject || 'N/A')}</span></td>
                            <td><small class="text-muted d-block text-truncate" style="max-width: 250px;" title="${escapeHTML(inq.message)}">${escapeHTML(inq.message)}</small></td>
                            <td><span class="badge-status ${statusClass}">${escapeHTML(inq.status)}</span></td>
                            <td>
                                <div class="btn-group btn-group-sm">
                                    <button class="btn btn-outline-primary" onclick="updateInquiryStatus(${inq.id}, 'CONTACTED')" title="Mark Contacted"><i class="bi bi-chat-dots"></i></button>
                                    <button class="btn btn-outline-success" onclick="updateInquiryStatus(${inq.id}, 'RESOLVED')" title="Mark Resolved"><i class="bi bi-check-circle"></i></button>
                                    <button class="btn btn-outline-danger" onclick="deleteInquiry(${inq.id})" title="Delete"><i class="bi bi-trash"></i></button>
                                </div>
                            </td>
                        </tr>
                    `;
                });
            })
            .catch(err => console.error('Failed to load inquiries:', err));
    }

    // 5. Load Quotation Requests
    function loadQuotations() {
        fetch('/api/admin/quote-requests')
            .then(res => res.json())
            .then(quotes => {
                const tableBody = document.getElementById('quotesTableBody');
                if (!tableBody) return;
                
                if (quotes.length === 0) {
                    tableBody.innerHTML = '<tr><td colspan="8" class="text-center py-4 text-muted">No quotation requests found.</td></tr>';
                    return;
                }
                
                tableBody.innerHTML = '';
                quotes.forEach((q, index) => {
                    const statusClass = getStatusClass(q.status);
                    const planLink = q.planFilePath 
                        ? `<a href="${escapeHTML(q.planFilePath)}" target="_blank" class="btn btn-xs btn-outline-info"><i class="bi bi-file-earmark-pdf"></i> View Plan</a>` 
                        : '<span class="text-muted font-italic">No Plan</span>';
                    
                    tableBody.innerHTML += `
                        <tr>
                            <td>${index + 1}</td>
                            <td><strong>${escapeHTML(q.name)}</strong></td>
                            <td>
                                <div><i class="bi bi-telephone"></i> ${escapeHTML(q.mobile)}</div>
                                <div class="text-muted"><i class="bi bi-envelope"></i> ${escapeHTML(q.email)}</div>
                            </td>
                            <td><span class="badge bg-secondary">${escapeHTML(q.serviceType)}</span></td>
                            <td><small>${escapeHTML(q.location)}</small></td>
                            <td>${planLink}</td>
                            <td><span class="badge-status ${statusClass}">${escapeHTML(q.status)}</span></td>
                            <td>
                                <div class="btn-group btn-group-sm">
                                    <button class="btn btn-outline-primary" onclick="updateQuoteStatus(${q.id}, 'REVIEWED')" title="Mark Reviewed"><i class="bi bi-eye"></i></button>
                                    <button class="btn btn-outline-success" onclick="updateQuoteStatus(${q.id}, 'APPROVED')" title="Mark Approved"><i class="bi bi-check-circle"></i></button>
                                    <button class="btn btn-outline-danger" onclick="deleteQuotation(${q.id})" title="Delete"><i class="bi bi-trash"></i></button>
                                </div>
                            </td>
                        </tr>
                    `;
                });
            })
            .catch(err => console.error('Failed to load quotations:', err));
    }

    // 6. Load Testimonials
    function loadTestimonials() {
        fetch('/api/testimonials')
            .then(res => res.json())
            .then(reviews => {
                const tableBody = document.getElementById('testimonialsTableBody');
                if (!tableBody) return;
                
                if (reviews.length === 0) {
                    tableBody.innerHTML = '<tr><td colspan="6" class="text-center py-4 text-muted">No client reviews found.</td></tr>';
                    return;
                }
                
                tableBody.innerHTML = '';
                reviews.forEach((r, index) => {
                    let starsHtml = '';
                    for (let i = 0; i < r.stars; i++) starsHtml += '★';
                    for (let i = r.stars; i < 5; i++) starsHtml += '☆';
                    
                    tableBody.innerHTML += `
                        <tr>
                            <td>${index + 1}</td>
                            <td><strong>${escapeHTML(r.clientName)}</strong></td>
                            <td><span class="text-navy-steel fw-bold">${escapeHTML(r.role || 'Client')}</span></td>
                            <td><small class="text-muted d-block text-truncate" style="max-width: 300px;" title="${escapeHTML(r.content)}">${escapeHTML(r.content)}</small></td>
                            <td><span class="text-warning fw-bold fs-6">${starsHtml}</span></td>
                            <td>
                                <button class="btn btn-sm btn-outline-danger" onclick="deleteTestimonial(${r.id})" title="Delete Review"><i class="bi bi-trash"></i></button>
                            </td>
                        </tr>
                    `;
                });
            })
            .catch(err => console.error('Failed to load testimonials:', err));
    }

    // 7. Add Project to Gallery
    function addProject() {
        const title = document.getElementById('projectTitle').value;
        const category = document.getElementById('projectCategory').value;
        const imageUrl = document.getElementById('projectImageUrl').value;
        const description = document.getElementById('projectDesc').value;
        const completedDate = document.getElementById('projectDate').value;
        
        const params = new URLSearchParams();
        params.append('title', title);
        params.append('category', category);
        params.append('imageUrl', imageUrl);
        params.append('description', description);
        params.append('completedDate', completedDate);
        
        getCsrfToken().then(token => {
            fetch('/api/admin/projects', {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/x-www-form-urlencoded',
                    'X-CSRF-TOKEN': token
                },
                body: params
            })
            .then(res => {
                if (res.ok) {
                    const modal = bootstrap.Modal.getInstance(document.getElementById('addProjectModal'));
                    if (modal) modal.hide();
                    document.getElementById('addProjectForm').reset();
                    loadStats();
                    alert('⚡ Project added successfully to the gallery!');
                } else {
                    alert('⚠️ Failed to add project. Make sure all fields are entered correctly.');
                }
            })
            .catch(err => console.error('Failed to add project:', err));
        });
    }

    // 8. Add Testimonial
    function addTestimonial() {
        const clientName = document.getElementById('reviewName').value;
        const role = document.getElementById('reviewRole').value;
        const stars = document.getElementById('reviewStars').value;
        const content = document.getElementById('reviewContent').value;
        
        const params = new URLSearchParams();
        params.append('clientName', clientName);
        params.append('role', role);
        params.append('stars', stars);
        params.append('content', content);
        
        getCsrfToken().then(token => {
            fetch('/api/admin/testimonials', {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/x-www-form-urlencoded',
                    'X-CSRF-TOKEN': token
                },
                body: params
            })
            .then(res => {
                if (res.ok) {
                    const modal = bootstrap.Modal.getInstance(document.getElementById('addTestimonialModal'));
                    if (modal) modal.hide();
                    document.getElementById('addTestimonialForm').reset();
                    loadStats();
                    loadTestimonials();
                    alert('⚡ Client testimonial added successfully!');
                } else {
                    alert('⚠️ Failed to add testimonial.');
                }
            })
            .catch(err => console.error('Failed to add testimonial:', err));
        });
    }

    // 9. Update Password
    function changePassword() {
        const oldPassword = document.getElementById('oldPassword').value;
        const newPassword = document.getElementById('newPassword').value;
        const confirmPassword = document.getElementById('confirmPassword').value;

        if (newPassword !== confirmPassword) {
            alert('⚠️ Confirm password does not match.');
            return;
        }

        const params = new URLSearchParams();
        params.append('oldPassword', oldPassword);
        params.append('newPassword', newPassword);

        getCsrfToken().then(token => {
            fetch('/api/admin/change-password', {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/x-www-form-urlencoded',
                    'X-CSRF-TOKEN': token
                },
                body: params
            })
            .then(async res => {
                if (res.ok) {
                    alert('⚡ Password changed successfully.');
                    document.getElementById('changePasswordForm').reset();
                } else {
                    const errorText = await res.text();
                    alert(`⚠️ Error updating password: ${errorText}`);
                }
            })
            .catch(err => {
                console.error('Change password error:', err);
                alert('⚠️ Failed to update password due to network error.');
            });
        });
    }

    // 10. Update Inquiry Status
    window.updateInquiryStatus = function(id, status) {
        getCsrfToken().then(token => {
            fetch(`/api/admin/contact-messages/${id}?status=${status}`, {
                method: 'PUT',
                headers: {
                    'X-CSRF-TOKEN': token
                }
            })
            .then(res => {
                if (res.ok) {
                    loadStats();
                    loadInquiries();
                }
            });
        });
    };

    // 11. Delete Inquiry
    window.deleteInquiry = function(id) {
        if (confirm('Are you sure you want to delete this inquiry?')) {
            getCsrfToken().then(token => {
                fetch(`/api/admin/contact-messages/${id}`, {
                    method: 'DELETE',
                    headers: {
                        'X-CSRF-TOKEN': token
                    }
                })
                .then(res => {
                    if (res.ok) {
                        loadStats();
                        loadInquiries();
                    }
                });
            });
        }
    };

    // 12. Update Quotation Status
    window.updateQuoteStatus = function(id, status) {
        getCsrfToken().then(token => {
            fetch(`/api/admin/quote-requests/${id}?status=${status}`, {
                method: 'PUT',
                headers: {
                    'X-CSRF-TOKEN': token
                }
            })
            .then(res => {
                if (res.ok) {
                    loadStats();
                    loadQuotations();
                }
            });
        });
    };

    // 13. Delete Quotation
    window.deleteQuotation = function(id) {
        if (confirm('Are you sure you want to delete this quotation request?')) {
            getCsrfToken().then(token => {
                fetch(`/api/admin/quote-requests/${id}`, {
                    method: 'DELETE',
                    headers: {
                        'X-CSRF-TOKEN': token
                    }
                })
                .then(res => {
                    if (res.ok) {
                        loadStats();
                        loadQuotations();
                    }
                });
            });
        }
    };

    // 14. Delete Testimonial
    window.deleteTestimonial = function(id) {
        if (confirm('Are you sure you want to delete this review?')) {
            getCsrfToken().then(token => {
                fetch(`/api/admin/testimonials/${id}`, {
                    method: 'DELETE',
                    headers: {
                        'X-CSRF-TOKEN': token
                    }
                })
                .then(res => {
                    if (res.ok) {
                        loadStats();
                        loadTestimonials();
                    }
                });
            });
        }
    };

    // 15. Admin Logout
    function logoutAdmin() {
        getCsrfToken().then(token => {
            fetch('/api/admin/logout', { 
                method: 'POST',
                headers: {
                    'X-CSRF-TOKEN': token
                }
            })
            .then(() => {
                window.location.href = '/login.html';
            })
            .catch(() => {
                window.location.href = '/login.html';
            });
        });
    }

    // Helper for status styling classes
    function getStatusClass(status) {
        switch (status.toUpperCase()) {
            case 'PENDING': return 'status-pending';
            case 'REVIEWED': return 'status-reviewed';
            case 'APPROVED': return 'status-approved';
            case 'CONTACTED': return 'status-contacted';
            case 'RESOLVED': return 'status-resolved';
            default: return '';
        }
    }
});
