/**
 * Customer Interface JavaScript
 * Professional courier service customer portal
 */

// Global variables and configuration
const config = {
    apiBase: '/api',
    toastDuration: 5000,
    animationDuration: 300
};

let currentUser = null;
let notifications = [];

// DOM Content Loaded Event
document.addEventListener('DOMContentLoaded', function() {
    initializeApp();
});

/**
 * Initialize the application
 */
function initializeApp() {
    setupEventListeners();
    setupSmoothScrolling();
    setupMobileMenu();
    setupModals();
    checkAuthStatus();
    initializeToastContainer();
}

/**
 * Setup all event listeners
 */
function setupEventListeners() {
    // Navigation
    setupNavigationListeners();
    
    // Forms
    setupFormListeners();
    
    // Buttons
    setupButtonListeners();
    
    // Window events
    window.addEventListener('scroll', handleScroll);
    window.addEventListener('resize', handleResize);
}

/**
 * Setup navigation event listeners
 */
function setupNavigationListeners() {
    // Navigation links
    document.querySelectorAll('.nav-link, .mobile-nav-link').forEach(link => {
        link.addEventListener('click', function(e) {
            const href = this.getAttribute('href');
            if (href && href.startsWith('#')) {
                e.preventDefault();
                const targetId = href.substring(1);
                scrollToSection(targetId);
                
                // Update active nav link
                updateActiveNavLink(this);
                
                // Close mobile menu if open
                closeMobileMenu();
            }
        });
    });
    
    // Login/Signup buttons
    document.getElementById('loginBtn')?.addEventListener('click', () => openModal('loginModal'));
    document.getElementById('signupBtn')?.addEventListener('click', () => openModal('signupModal'));
    document.getElementById('mobileLogin')?.addEventListener('click', () => openModal('loginModal'));
    document.getElementById('mobileSignup')?.addEventListener('click', () => openModal('signupModal'));
}

/**
 * Setup form event listeners
 */
function setupFormListeners() {
    // Booking form
    const bookingForm = document.getElementById('bookingForm');
    if (bookingForm) {
        bookingForm.addEventListener('submit', handleBookingSubmit);
    }
    
    // Login form
    const loginForm = document.querySelector('#loginModal .login-form');
    if (loginForm) {
        loginForm.addEventListener('submit', handleLoginSubmit);
    }
    
    // Signup form
    const signupForm = document.querySelector('#signupModal .signup-form');
    if (signupForm) {
        signupForm.addEventListener('submit', handleSignupSubmit);
    }
    
    // Contact form
    const contactForm = document.querySelector('.contact-form');
    if (contactForm) {
        contactForm.addEventListener('submit', handleContactSubmit);
    }
}

/**
 * Setup button event listeners
 */
function setupButtonListeners() {
    // Add click handlers for various buttons that might not be in HTML yet
    document.addEventListener('click', function(e) {
        // Handle dynamically added buttons
        if (e.target.matches('[onclick*="calculatePrice"]')) {
            e.preventDefault();
            calculatePrice();
        }
        if (e.target.matches('[onclick*="trackShipment"]')) {
            e.preventDefault();
            trackShipment();
        }
        if (e.target.matches('[onclick*="quickTrackShipment"]')) {
            e.preventDefault();
            quickTrackShipment();
        }
    });
}

/**
 * Setup smooth scrolling
 */
function setupSmoothScrolling() {
    // Already handled by CSS scroll-behavior: smooth
    // This function is for additional smooth scrolling enhancements
}

/**
 * Setup mobile menu functionality
 */
function setupMobileMenu() {
    const mobileMenuToggle = document.getElementById('mobileMenuToggle');
    const mobileMenuClose = document.getElementById('mobileMenuClose');
    const mobileMenu = document.getElementById('mobileMenu');
    
    if (mobileMenuToggle && mobileMenu) {
        mobileMenuToggle.addEventListener('click', openMobileMenu);
    }
    
    if (mobileMenuClose && mobileMenu) {
        mobileMenuClose.addEventListener('click', closeMobileMenu);
    }
    
    // Close on backdrop click
    if (mobileMenu) {
        mobileMenu.addEventListener('click', function(e) {
            if (e.target === mobileMenu) {
                closeMobileMenu();
            }
        });
    }
}

/**
 * Open mobile menu
 */
function openMobileMenu() {
    const mobileMenu = document.getElementById('mobileMenu');
    if (mobileMenu) {
        mobileMenu.classList.add('active');
        document.body.style.overflow = 'hidden';
    }
}

/**
 * Close mobile menu
 */
function closeMobileMenu() {
    const mobileMenu = document.getElementById('mobileMenu');
    if (mobileMenu) {
        mobileMenu.classList.remove('active');
        document.body.style.overflow = '';
    }
}

/**
 * Setup modal functionality
 */
function setupModals() {
    // Close modal on backdrop click
    document.querySelectorAll('.modal-overlay').forEach(modal => {
        modal.addEventListener('click', function(e) {
            if (e.target === modal) {
                closeModal(modal.id);
            }
        });
    });
    
    // Close modal on escape key
    document.addEventListener('keydown', function(e) {
        if (e.key === 'Escape') {
            closeAllModals();
        }
    });
}

/**
 * Open modal
 */
function openModal(modalId) {
    const modal = document.getElementById(modalId);
    if (modal) {
        modal.classList.add('active');
        document.body.style.overflow = 'hidden';
        
        // Focus first input
        const firstInput = modal.querySelector('input');
        if (firstInput) {
            setTimeout(() => firstInput.focus(), config.animationDuration);
        }
    }
}

/**
 * Close modal
 */
function closeModal(modalId) {
    const modal = document.getElementById(modalId);
    if (modal) {
        modal.classList.remove('active');
        document.body.style.overflow = '';
    }
}

/**
 * Close all modals
 */
function closeAllModals() {
    document.querySelectorAll('.modal-overlay.active').forEach(modal => {
        modal.classList.remove('active');
    });
    document.body.style.overflow = '';
}

/**
 * Switch between modals
 */
function switchModal(fromModalId, toModalId) {
    closeModal(fromModalId);
    setTimeout(() => openModal(toModalId), config.animationDuration);
}

/**
 * Scroll to section
 */
function scrollToSection(sectionId) {
    const section = document.getElementById(sectionId);
    if (section) {
        const headerHeight = document.querySelector('.header').offsetHeight;
        const targetPosition = section.offsetTop - headerHeight - 20;
        
        window.scrollTo({
            top: targetPosition,
            behavior: 'smooth'
        });
    }
}

/**
 * Update active navigation link
 */
function updateActiveNavLink(activeLink) {
    // Remove active class from all nav links
    document.querySelectorAll('.nav-link, .mobile-nav-link').forEach(link => {
        link.classList.remove('active');
    });
    
    // Add active class to clicked link
    activeLink.classList.add('active');
}

/**
 * Handle scroll events
 */
function handleScroll() {
    const header = document.querySelector('.header');
    const scrolled = window.scrollY > 100;
    
    if (header) {
        header.style.boxShadow = scrolled ? 'var(--shadow-lg)' : 'none';
    }
    
    // Update active nav link based on scroll position
    updateNavOnScroll();
}

/**
 * Update navigation on scroll
 */
function updateNavOnScroll() {
    const sections = document.querySelectorAll('section[id]');
    const navLinks = document.querySelectorAll('.nav-link[href^="#"]');
    
    let current = '';
    const headerHeight = document.querySelector('.header').offsetHeight;
    
    sections.forEach(section => {
        const sectionTop = section.offsetTop - headerHeight - 50;
        const sectionHeight = section.clientHeight;
        
        if (window.scrollY >= sectionTop && window.scrollY < sectionTop + sectionHeight) {
            current = section.getAttribute('id');
        }
    });
    
    navLinks.forEach(link => {
        link.classList.remove('active');
        if (link.getAttribute('href') === `#${current}`) {
            link.classList.add('active');
        }
    });
}

/**
 * Handle window resize
 */
function handleResize() {
    // Close mobile menu on resize to desktop
    if (window.innerWidth > 768) {
        closeMobileMenu();
    }
}

/**
 * Check authentication status
 */
function checkAuthStatus() {
    // Simulate checking user authentication
    const token = localStorage.getItem('authToken');
    if (token) {
        // Validate token and set user
        currentUser = {
            id: 1,
            name: 'John Doe',
            email: 'john.doe@example.com'
        };
        updateUIForAuthenticatedUser();
    }
}

/**
 * Update UI for authenticated user
 */
function updateUIForAuthenticatedUser() {
    if (currentUser) {
        // Update navigation buttons
        const loginBtn = document.getElementById('loginBtn');
        const signupBtn = document.getElementById('signupBtn');
        
        if (loginBtn && signupBtn) {
            loginBtn.innerHTML = `<i class="fas fa-user"></i> ${currentUser.name}`;
            signupBtn.style.display = 'none';
        }
    }
}

/**
 * Handle booking form submission
 */
async function handleBookingSubmit(e) {
    e.preventDefault();
    
    showLoading(true);
    
    try {
        const formData = new FormData(e.target);
        const shipmentData = {
            origin: formData.get('origin'),
            destination: formData.get('destination'),
            recipientName: formData.get('recipientName'),
            recipientPhone: formData.get('recipientPhone'),
            packageType: formData.get('packageType'),
            weight: parseFloat(formData.get('weight')) || 1.0,
            instructions: formData.get('instructions')
        };
        
        // Validate required fields
        if (!shipmentData.origin || !shipmentData.destination || !shipmentData.recipientName) {
            throw new Error('Please fill in all required fields.');
        }
        
        const response = await fetch(`${config.apiBase}/shipments/book`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json'
            },
            body: JSON.stringify(shipmentData)
        });
        
        if (!response.ok) {
            throw new Error('Failed to book shipment. Please try again.');
        }
        
        const result = await response.json();
        
        // Show success message
        showBookingSuccess(result.id);
        
        // Reset form
        e.target.reset();
        
        showToast('Shipment booked successfully!', 'success');
        
    } catch (error) {
        console.error('Booking error:', error);
        showToast(error.message || 'An error occurred while booking your shipment.', 'error');
    } finally {
        showLoading(false);
    }
}

/**
 * Show booking success
 */
function showBookingSuccess(trackingId) {
    const bookingForm = document.querySelector('.book-form');
    const bookingSuccess = document.getElementById('bookingSuccess');
    const trackingNumber = document.getElementById('newTrackingNumber');
    
    if (bookingForm && bookingSuccess && trackingNumber) {
        trackingNumber.textContent = `#${trackingId}`;
        bookingForm.style.display = 'none';
        bookingSuccess.style.display = 'block';
        
        // Store tracking ID for later use
        window.newTrackingId = trackingId;
    }
}

/**
 * Track new shipment
 */
function trackNewShipment() {
    if (window.newTrackingId) {
        document.getElementById('trackingNumber').value = window.newTrackingId;
        scrollToSection('track');
        setTimeout(() => trackShipment(), 500);
    }
}

/**
 * Book another shipment
 */
function bookAnother() {
    const bookingForm = document.querySelector('.book-form');
    const bookingSuccess = document.getElementById('bookingSuccess');
    
    if (bookingForm && bookingSuccess) {
        bookingForm.style.display = 'block';
        bookingSuccess.style.display = 'none';
    }
}

/**
 * Handle login form submission
 */
async function handleLoginSubmit(e) {
    e.preventDefault();
    
    showLoading(true);
    
    try {
        const formData = new FormData(e.target);
        const loginData = {
            username: formData.get('username') || formData.get('email'),
            password: formData.get('password')
        };
        
        // Customer login API call
        const response = await fetch(`${config.apiBase}/auth/customer/login`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json'
            },
            body: JSON.stringify(loginData)
        });
        
        const result = await response.json();
        
        if (!response.ok || !result.success) {
            throw new Error(result.message || 'Invalid credentials. Please try again.');
        }
        
        // Store auth info
        localStorage.setItem('authToken', 'authenticated');
        localStorage.setItem('currentUser', JSON.stringify(result.user));
        
        // Update current user
        currentUser = result.user;
        updateUIForAuthenticatedUser();
        
        // Close modal
        closeModal('loginModal');
        
        showToast('Login successful!', 'success');
        
    } catch (error) {
        console.error('Login error:', error);
        showToast(error.message || 'Login failed. Please try again.', 'error');
    } finally {
        showLoading(false);
    }
}

/**
 * Handle signup form submission
 */
async function handleSignupSubmit(e) {
    e.preventDefault();
    
    showLoading(true);
    
    try {
        const formData = new FormData(e.target);
        const signupData = {
            firstName: formData.get('firstName'),
            lastName: formData.get('lastName'),
            email: formData.get('email'),
            phone: formData.get('phone'),
            password: formData.get('password')
        };
        
        // Basic validation
        if (!signupData.firstName || !signupData.lastName || !signupData.email || !signupData.password) {
            throw new Error('Please fill in all required fields.');
        }
        
        // Call signup API
        const response = await fetch(`${config.apiBase}/auth/signup`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json'
            },
            body: JSON.stringify(signupData)
        });
        
        const result = await response.json();
        
        if (!response.ok || !result.success) {
            throw new Error(result.message || 'Signup failed. Please try again.');
        }
        
        // Close modal
        closeModal('signupModal');
        
        showToast('Account created successfully! Please log in.', 'success');
        
        // Open login modal
        setTimeout(() => openModal('loginModal'), 1000);
        
    } catch (error) {
        console.error('Signup error:', error);
        showToast(error.message || 'Signup failed. Please try again.', 'error');
    } finally {
        showLoading(false);
    }
}

/**
 * Handle contact form submission
 */
async function handleContactSubmit(e) {
    e.preventDefault();
    
    showLoading(true);
    
    try {
        const formData = new FormData(e.target);
        const contactData = {
            name: formData.get('name'),
            email: formData.get('email'),
            subject: formData.get('subject'),
            message: formData.get('message')
        };
        
        // Simulate contact API call
        await new Promise(resolve => setTimeout(resolve, 1000));
        
        // Reset form
        e.target.reset();
        
        showToast('Message sent successfully! We\'ll get back to you soon.', 'success');
        
    } catch (error) {
        console.error('Contact error:', error);
        showToast('Failed to send message. Please try again.', 'error');
    } finally {
        showLoading(false);
    }
}

/**
 * Track shipment
 */
async function trackShipment() {
    const trackingNumberInput = document.getElementById('trackingNumber');
    const trackResult = document.getElementById('trackResult');
    
    if (!trackingNumberInput || !trackResult) return;
    
    const trackingNumber = trackingNumberInput.value.trim();
    
    if (!trackingNumber) {
        showToast('Please enter a tracking number.', 'warning');
        return;
    }
    
    showLoading(true);
    
    try {
        const response = await fetch(`${config.apiBase}/shipments/track/${trackingNumber}`);
        
        if (!response.ok) {
            throw new Error('Shipment not found. Please check your tracking number.');
        }
        
        const shipment = await response.json();
        
        // Update tracking result
        updateTrackingResult(shipment);
        
        // Show result
        trackResult.style.display = 'block';
        
        // Scroll to result
        trackResult.scrollIntoView({ behavior: 'smooth', block: 'nearest' });
        
    } catch (error) {
        console.error('Tracking error:', error);
        showToast(error.message || 'Failed to track shipment.', 'error');
        trackResult.style.display = 'none';
    } finally {
        showLoading(false);
    }
}

/**
 * Quick track shipment
 */
async function quickTrackShipment() {
    const quickTrackInput = document.getElementById('quickTrackId');
    
    if (!quickTrackInput) return;
    
    const trackingNumber = quickTrackInput.value.trim();
    
    if (!trackingNumber) {
        showToast('Please enter a tracking number.', 'warning');
        return;
    }
    
    // Set the main tracking input and scroll to track section
    const mainTrackingInput = document.getElementById('trackingNumber');
    if (mainTrackingInput) {
        mainTrackingInput.value = trackingNumber;
        scrollToSection('track');
        
        // Trigger tracking after scroll
        setTimeout(() => trackShipment(), 500);
    }
}

/**
 * Update tracking result
 */
function updateTrackingResult(shipment) {
    // Update tracking ID
    const trackId = document.querySelector('.track-id');
    if (trackId) {
        trackId.textContent = `#${shipment.id}`;
    }
    
    // Update status
    const statusText = document.querySelector('.status-text');
    const statusDot = document.querySelector('.status-dot');
    if (statusText && statusDot) {
        statusText.textContent = getStatusText(shipment.status);
        statusDot.className = `status-dot ${getStatusClass(shipment.status)}`;
    }
    
    // Update details
    updateTrackingDetail('trackOrigin', shipment.origin);
    updateTrackingDetail('trackDestination', shipment.destination);
    updateTrackingDetail('trackRecipient', shipment.recipientName);
    updateTrackingDetail('trackCreated', formatDateTime(shipment.createdAt));
    
    // Update timeline
    updateTrackingTimeline(shipment);
}

/**
 * Update tracking detail
 */
function updateTrackingDetail(elementId, value) {
    const element = document.getElementById(elementId);
    if (element) {
        element.textContent = value || '-';
    }
}

/**
 * Get status text
 */
function getStatusText(status) {
    const statusMap = {
        'PENDING': 'Package Pending',
        'PICKED_UP': 'Package Picked Up',
        'IN_TRANSIT': 'In Transit',
        'OUT_FOR_DELIVERY': 'Out for Delivery',
        'DELIVERED': 'Delivered',
        'CANCELLED': 'Cancelled',
        'DELAYED': 'Delayed'
    };
    return statusMap[status] || status;
}

/**
 * Get status class
 */
function getStatusClass(status) {
    const classMap = {
        'PENDING': 'pending',
        'PICKED_UP': 'picked-up',
        'IN_TRANSIT': 'in-transit',
        'OUT_FOR_DELIVERY': 'out-for-delivery',
        'DELIVERED': 'delivered',
        'CANCELLED': 'cancelled',
        'DELAYED': 'delayed'
    };
    return classMap[status] || 'pending';
}

/**
 * Update tracking timeline
 */
function updateTrackingTimeline(shipment) {
    const timeline = document.querySelector('.track-timeline');
    if (!timeline) return;
    
    // Generate timeline based on status
    const timelineData = generateTimelineData(shipment);
    
    timeline.innerHTML = `
        <h4 style="margin-bottom: 1rem; color: var(--gray-800);">Tracking History</h4>
        <div class="timeline-list">
            ${timelineData.map(item => `
                <div class="timeline-item ${item.completed ? 'completed' : ''} ${item.current ? 'current' : ''}">
                    <div class="timeline-marker">
                        <i class="fas ${item.icon}"></i>
                    </div>
                    <div class="timeline-content">
                        <div class="timeline-title">${item.title}</div>
                        <div class="timeline-time">${item.time}</div>
                    </div>
                </div>
            `).join('')}
        </div>
    `;
}

/**
 * Generate timeline data
 */
function generateTimelineData(shipment) {
    const statuses = ['PENDING', 'PICKED_UP', 'IN_TRANSIT', 'OUT_FOR_DELIVERY', 'DELIVERED'];
    const currentStatusIndex = statuses.indexOf(shipment.status);
    
    return statuses.map((status, index) => ({
        title: getStatusText(status),
        time: index <= currentStatusIndex ? formatDateTime(shipment.createdAt) : 'Pending',
        icon: getStatusIcon(status),
        completed: index < currentStatusIndex,
        current: index === currentStatusIndex
    }));
}

/**
 * Get status icon
 */
function getStatusIcon(status) {
    const iconMap = {
        'PENDING': 'fa-clock',
        'PICKED_UP': 'fa-hand-paper',
        'IN_TRANSIT': 'fa-shipping-fast',
        'OUT_FOR_DELIVERY': 'fa-truck',
        'DELIVERED': 'fa-check-circle'
    };
    return iconMap[status] || 'fa-clock';
}

/**
 * Calculate price
 */
async function calculatePrice() {
    const origin = document.getElementById('origin')?.value;
    const destination = document.getElementById('destination')?.value;
    const weight = parseFloat(document.getElementById('weight')?.value) || 1.0;
    const packageType = document.getElementById('packageType')?.value;
    
    if (!origin || !destination) {
        showToast('Please enter origin and destination to calculate price.', 'warning');
        return;
    }
    
    showLoading(true);
    
    try {
        // Simulate price calculation
        await new Promise(resolve => setTimeout(resolve, 1000));
        
        // Simple price calculation logic
        const basePrice = 15.00;
        const distanceMultiplier = Math.random() * 2 + 1; // Simulate distance
        const weightMultiplier = weight * 0.5;
        const typeMultiplier = packageType === 'fragile' ? 1.5 : packageType === 'electronics' ? 1.3 : 1.0;
        
        const estimatedPrice = (basePrice + weightMultiplier) * distanceMultiplier * typeMultiplier;
        
        // Show price estimate
        const priceEstimate = document.getElementById('priceEstimate');
        const estimatedPriceElement = document.getElementById('estimatedPrice');
        
        if (priceEstimate && estimatedPriceElement) {
            estimatedPriceElement.textContent = `$${estimatedPrice.toFixed(2)}`;
            priceEstimate.style.display = 'block';
            
            // Scroll to price estimate
            priceEstimate.scrollIntoView({ behavior: 'smooth', block: 'nearest' });
        }
        
    } catch (error) {
        console.error('Price calculation error:', error);
        showToast('Failed to calculate price. Please try again.', 'error');
    } finally {
        showLoading(false);
    }
}

/**
 * Show/hide loading overlay
 */
function showLoading(show) {
    const loadingOverlay = document.getElementById('loadingOverlay');
    if (loadingOverlay) {
        if (show) {
            loadingOverlay.classList.add('active');
        } else {
            loadingOverlay.classList.remove('active');
        }
    }
}

/**
 * Initialize toast container
 */
function initializeToastContainer() {
    let toastContainer = document.getElementById('toastContainer');
    if (!toastContainer) {
        toastContainer = document.createElement('div');
        toastContainer.id = 'toastContainer';
        toastContainer.className = 'toast-container';
        document.body.appendChild(toastContainer);
    }
}

/**
 * Show toast notification
 */
function showToast(message, type = 'info') {
    const toastContainer = document.getElementById('toastContainer');
    if (!toastContainer) return;
    
    const toast = document.createElement('div');
    toast.className = `toast ${type}`;
    toast.innerHTML = `
        <div style="display: flex; align-items: center; gap: 0.5rem;">
            <i class="fas ${getToastIcon(type)}"></i>
            <span>${message}</span>
        </div>
    `;
    
    toastContainer.appendChild(toast);
    
    // Show toast
    setTimeout(() => toast.classList.add('show'), 100);
    
    // Auto remove toast
    setTimeout(() => {
        toast.classList.remove('show');
        setTimeout(() => {
            if (toast.parentNode) {
                toast.parentNode.removeChild(toast);
            }
        }, config.animationDuration);
    }, config.toastDuration);
    
    // Click to dismiss
    toast.addEventListener('click', () => {
        toast.classList.remove('show');
        setTimeout(() => {
            if (toast.parentNode) {
                toast.parentNode.removeChild(toast);
            }
        }, config.animationDuration);
    });
}

/**
 * Get toast icon
 */
function getToastIcon(type) {
    const iconMap = {
        'success': 'fa-check-circle',
        'error': 'fa-exclamation-circle',
        'warning': 'fa-exclamation-triangle',
        'info': 'fa-info-circle'
    };
    return iconMap[type] || 'fa-info-circle';
}

/**
 * Format date time
 */
function formatDateTime(dateString) {
    if (!dateString) return '-';
    
    try {
        const date = new Date(dateString);
        return date.toLocaleString('en-US', {
            year: 'numeric',
            month: 'short',
            day: 'numeric',
            hour: '2-digit',
            minute: '2-digit'
        });
    } catch (error) {
        return dateString;
    }
}

/**
 * Utility function to debounce function calls
 */
function debounce(func, wait) {
    let timeout;
    return function executedFunction(...args) {
        const later = () => {
            clearTimeout(timeout);
            func(...args);
        };
        clearTimeout(timeout);
        timeout = setTimeout(later, wait);
    };
}

/**
 * Utility function to throttle function calls
 */
function throttle(func, limit) {
    let inThrottle;
    return function() {
        const args = arguments;
        const context = this;
        if (!inThrottle) {
            func.apply(context, args);
            inThrottle = true;
            setTimeout(() => inThrottle = false, limit);
        }
    };
}

// Add CSS for timeline styles
const timelineStyles = `
<style>
.timeline-list {
    position: relative;
}

.timeline-item {
    display: flex;
    align-items: flex-start;
    gap: 1rem;
    margin-bottom: 1.5rem;
    position: relative;
}

.timeline-item:not(:last-child)::after {
    content: '';
    position: absolute;
    left: 15px;
    top: 35px;
    width: 2px;
    height: calc(100% + 0.5rem);
    background: var(--gray-200);
    z-index: 1;
}

.timeline-item.completed::after {
    background: var(--success-color);
}

.timeline-marker {
    width: 32px;
    height: 32px;
    border-radius: 50%;
    background: var(--gray-200);
    display: flex;
    align-items: center;
    justify-content: center;
    font-size: 0.875rem;
    color: var(--gray-500);
    z-index: 2;
    position: relative;
}

.timeline-item.completed .timeline-marker {
    background: var(--success-color);
    color: var(--white);
}

.timeline-item.current .timeline-marker {
    background: var(--primary-color);
    color: var(--white);
    box-shadow: 0 0 0 4px rgba(37, 99, 235, 0.2);
}

.timeline-content {
    flex: 1;
}

.timeline-title {
    font-weight: 500;
    color: var(--gray-800);
    margin-bottom: 0.25rem;
}

.timeline-item.current .timeline-title {
    color: var(--primary-color);
    font-weight: 600;
}

.timeline-time {
    font-size: 0.875rem;
    color: var(--gray-500);
}

.status-dot.pending {
    background: var(--warning-color);
}

.status-dot.picked-up {
    background: var(--info-color);
}

.status-dot.in-transit {
    background: var(--primary-color);
}

.status-dot.out-for-delivery {
    background: var(--accent-color);
}

.status-dot.delivered {
    background: var(--success-color);
}

.status-dot.cancelled {
    background: var(--error-color);
}

.status-dot.delayed {
    background: var(--warning-color);
}
</style>
`;

// Inject timeline styles
document.head.insertAdjacentHTML('beforeend', timelineStyles);

// Export functions for global use
window.scrollToSection = scrollToSection;
window.openModal = openModal;
window.closeModal = closeModal;
window.switchModal = switchModal;
window.trackShipment = trackShipment;
window.quickTrackShipment = quickTrackShipment;
window.calculatePrice = calculatePrice;
window.trackNewShipment = trackNewShipment;
window.bookAnother = bookAnother;