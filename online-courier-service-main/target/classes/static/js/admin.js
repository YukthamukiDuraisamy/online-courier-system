// Admin Dashboard JavaScript
const API_BASE_URL = `${window.location.protocol}//${window.location.host}/api`;
let currentUser = null;
let adminMap = null;

// Initialize on page load
document.addEventListener('DOMContentLoaded', function() {
    checkAuth();
    setupLoginForm();
    setupAdminEventListeners();
});

// Check if user is already authenticated
function checkAuth() {
    const authToken = sessionStorage.getItem('adminAuth');
    if (authToken) {
        const user = JSON.parse(authToken);
        currentUser = user;
        showDashboard();
    }
}

// Setup login form
function setupLoginForm() {
    const loginForm = document.getElementById('login-form');
    if (loginForm) {
        loginForm.addEventListener('submit', handleLogin);
    }
}

// Handle login
async function handleLogin(e) {
    e.preventDefault();
    
    const username = document.getElementById('username').value;
    const password = document.getElementById('password').value;
    const errorDiv = document.getElementById('login-error');
    
    errorDiv.textContent = '';
    showLoading(true);
    
    try {
        const response = await fetch(`${API_BASE_URL}/auth/login`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json'
            },
            body: JSON.stringify({ username, password })
        });
        
        const data = await response.json();
        
        if (data.success) {
            // Store auth info
            currentUser = data.user;
            sessionStorage.setItem('adminAuth', JSON.stringify(data.user));
            
            // Show dashboard
            showDashboard();
        } else {
            errorDiv.textContent = data.message || 'Login failed';
        }
    } catch (error) {
        console.error('Login error:', error);
        errorDiv.textContent = 'Connection error. Please try again.';
    } finally {
        showLoading(false);
    }
}

// Show dashboard
function showDashboard() {
    document.getElementById('login-screen').style.display = 'none';
    document.getElementById('admin-dashboard').style.display = 'flex';
    
    // Set admin name
    if (currentUser) {
        document.getElementById('admin-name').textContent = currentUser.username;
    }
    
    // Load initial data
    loadDashboardData();
    initializeAdminMap();
}

// Logout
function logout() {
    sessionStorage.removeItem('adminAuth');
    currentUser = null;
    document.getElementById('login-screen').style.display = 'flex';
    document.getElementById('admin-dashboard').style.display = 'none';
    document.getElementById('login-form').reset();
}

// Setup admin event listeners
function setupAdminEventListeners() {
    // Sidebar navigation
    document.querySelectorAll('.nav-item').forEach(item => {
        item.addEventListener('click', function(e) {
            e.preventDefault();
            const page = this.getAttribute('data-page');
            showPage(page);
            
            // Update active state
            document.querySelectorAll('.nav-item').forEach(nav => nav.classList.remove('active'));
            this.classList.add('active');
        });
    });
    
    // Menu toggle
    const menuToggle = document.getElementById('menu-toggle');
    if (menuToggle) {
        menuToggle.addEventListener('click', function() {
            document.querySelector('.admin-sidebar').classList.toggle('collapsed');
        });
    }
    
    // Assign form
    const assignForm = document.getElementById('assign-form');
    if (assignForm) {
        assignForm.addEventListener('submit', handleAssignShipment);
    }
    
    // Status form
    const statusForm = document.getElementById('status-form');
    if (statusForm) {
        statusForm.addEventListener('submit', handleUpdateStatus);
    }
    
    // Admin route button
    const adminShowRoute = document.getElementById('admin-show-route');
    if (adminShowRoute) {
        adminShowRoute.addEventListener('click', showAdminRoute);
    }
}

// Show specific page
function showPage(pageName) {
    // Hide all pages
    document.querySelectorAll('.admin-page').forEach(page => {
        page.classList.remove('active');
    });
    
    // Show selected page
    const page = document.getElementById(`page-${pageName}`);
    if (page) {
        page.classList.add('active');
        
        // Update page title
        const titles = {
            'overview': 'Dashboard Overview',
            'shipments': 'All Shipments',
            'assign': 'Assign Agent',
            'status': 'Update Status',
            'agents': 'Delivery Agents',
            'routes': 'Route Visualization'
        };
        document.getElementById('page-title').textContent = titles[pageName] || 'Dashboard';
        
        // Load page-specific data
        if (pageName === 'shipments') {
            loadAllShipmentsAdmin();
        } else if (pageName === 'overview') {
            loadDashboardData();
        } else if (pageName === 'agents') {
            loadAgentStats();
        } else if (pageName === 'routes') {
            loadAdminMapCities();
        }
    }
}

// Load dashboard data
async function loadDashboardData() {
    showLoading(true);
    try {
        const response = await fetch(`${API_BASE_URL}/shipments`);
        const shipments = await response.json();
        
        // Update statistics
        document.getElementById('total-shipments').textContent = shipments.length;
        
        const pending = shipments.filter(s => s.status === 'PENDING').length;
        const inTransit = shipments.filter(s => s.status === 'IN_TRANSIT').length;
        const delivered = shipments.filter(s => s.status === 'DELIVERED').length;
        
        document.getElementById('pending-shipments').textContent = pending;
        document.getElementById('in-transit-shipments').textContent = inTransit;
        document.getElementById('delivered-shipments').textContent = delivered;
        
        // Update notification count
        document.getElementById('notification-count').textContent = pending;
        
        // Load recent activity
        loadRecentShipments(shipments);
        
        // Load pending actions
        loadPendingActions(shipments);
        
    } catch (error) {
        console.error('Error loading dashboard data:', error);
    } finally {
        showLoading(false);
    }
}

// Load recent shipments
function loadRecentShipments(shipments = null) {
    const container = document.getElementById('recent-activity');
    if (!container) return;
    
    if (!shipments) {
        fetch(`${API_BASE_URL}/shipments`)
            .then(response => response.json())
            .then(data => displayRecentActivity(data))
            .catch(error => console.error('Error:', error));
    } else {
        displayRecentActivity(shipments);
    }
}

function displayRecentActivity(shipments) {
    const container = document.getElementById('recent-activity');
    const recent = shipments.slice(-5).reverse();
    
    if (recent.length === 0) {
        container.innerHTML = '<p class="no-data">No recent activity</p>';
        return;
    }
    
    container.innerHTML = recent.map(shipment => `
        <div class="activity-item">
            <div class="activity-icon">
                <i class="fas fa-box"></i>
            </div>
            <div class="activity-details">
                <p class="activity-title">Shipment #${shipment.id}</p>
                <p class="activity-desc">${shipment.origin} → ${shipment.destination}</p>
                <p class="activity-status status-${shipment.status.toLowerCase()}">${shipment.status}</p>
            </div>
        </div>
    `).join('');
}

// Load pending actions
function loadPendingActions(shipments) {
    const container = document.getElementById('pending-actions');
    const pending = shipments.filter(s => s.status === 'PENDING');
    
    if (pending.length === 0) {
        container.innerHTML = '<p class="no-data">No pending actions</p>';
        return;
    }
    
    container.innerHTML = pending.slice(0, 5).map(shipment => `
        <div class="action-item">
            <div class="action-info">
                <p class="action-title">Shipment #${shipment.id} needs assignment</p>
                <p class="action-desc">${shipment.origin} → ${shipment.destination}</p>
            </div>
            <button class="btn btn-sm" onclick="assignFromAction(${shipment.id})">
                <i class="fas fa-user-plus"></i> Assign
            </button>
        </div>
    `).join('');
}

// Assign from action
function assignFromAction(shipmentId) {
    showPage('assign');
    document.querySelectorAll('.nav-item').forEach(nav => nav.classList.remove('active'));
    document.querySelector('[data-page="assign"]').classList.add('active');
    document.getElementById('assign-shipment-id-admin').value = shipmentId;
}

// Load all shipments
async function loadAllShipmentsAdmin() {
    showLoading(true);
    const tbody = document.getElementById('shipments-table-body');
    
    try {
        const response = await fetch(`${API_BASE_URL}/shipments`);
        const shipments = await response.json();
        
        if (shipments.length === 0) {
            tbody.innerHTML = '<tr><td colspan="8" class="text-center">No shipments found</td></tr>';
            return;
        }
        
        tbody.innerHTML = shipments.map(shipment => `
            <tr>
                <td>${shipment.id}</td>
                <td>${shipment.origin}</td>
                <td>${shipment.destination}</td>
                <td>${shipment.recipientName}</td>
                <td><span class="badge badge-${getStatusClass(shipment.status)}">${shipment.status}</span></td>
                <td>${shipment.assignedAgent ? `Agent ${shipment.assignedAgent.username}` : 'Unassigned'}</td>
                <td>${formatDate(shipment.createdAt)}</td>
                <td>
                    <button class="btn-icon" onclick="viewShipmentDetails(${shipment.id})" title="View Details">
                        <i class="fas fa-eye"></i>
                    </button>
                </td>
            </tr>
        `).join('');
        
    } catch (error) {
        console.error('Error loading shipments:', error);
        tbody.innerHTML = '<tr><td colspan="8" class="text-center text-error">Error loading shipments</td></tr>';
    } finally {
        showLoading(false);
    }
}

// View shipment details
async function viewShipmentDetails(id) {
    try {
        const response = await fetch(`${API_BASE_URL}/shipments/track/${id}`);
        const shipment = await response.json();
        
        alert(`Shipment Details:\n\nID: ${shipment.id}\nOrigin: ${shipment.origin}\nDestination: ${shipment.destination}\nRecipient: ${shipment.recipientName}\nStatus: ${shipment.status}\nAgent: ${shipment.assignedAgent ? shipment.assignedAgent.username : 'Unassigned'}`);
    } catch (error) {
        console.error('Error:', error);
        alert('Error loading shipment details');
    }
}

// Handle assign shipment
async function handleAssignShipment(e) {
    e.preventDefault();
    
    const shipmentId = document.getElementById('assign-shipment-id-admin').value;
    const agentId = document.getElementById('assign-agent-id-admin').value;
    const resultDiv = document.getElementById('assign-result-admin');
    
    if (!shipmentId || !agentId) {
        showMessage(resultDiv, 'Please fill in all fields', 'error');
        return;
    }
    
    showLoading(true);
    
    try {
        const response = await fetch(`${API_BASE_URL}/shipments/assign?shipmentId=${shipmentId}&agentId=${agentId}`, {
            method: 'POST'
        });
        
        const data = await response.json();
        
        if (response.ok) {
            showMessage(resultDiv, 'Agent assigned successfully!', 'success');
            document.getElementById('assign-form').reset();
            loadDashboardData();
        } else {
            showMessage(resultDiv, data.message || 'Failed to assign agent', 'error');
        }
    } catch (error) {
        console.error('Error:', error);
        showMessage(resultDiv, 'Error assigning agent', 'error');
    } finally {
        showLoading(false);
    }
}

// Handle update status
async function handleUpdateStatus(e) {
    e.preventDefault();
    
    const shipmentId = document.getElementById('status-shipment-id-admin').value;
    const newStatus = document.getElementById('new-status-admin').value;
    const resultDiv = document.getElementById('status-result-admin');
    
    if (!shipmentId || !newStatus) {
        showMessage(resultDiv, 'Please fill in all fields', 'error');
        return;
    }
    
    showLoading(true);
    
    try {
        const response = await fetch(`${API_BASE_URL}/shipments/${shipmentId}/status?status=${newStatus}`, {
            method: 'PUT'
        });
        
        const data = await response.json();
        
        if (response.ok) {
            showMessage(resultDiv, 'Status updated successfully!', 'success');
            document.getElementById('status-form').reset();
            loadDashboardData();
        } else {
            showMessage(resultDiv, data.message || 'Failed to update status', 'error');
        }
    } catch (error) {
        console.error('Error:', error);
        showMessage(resultDiv, 'Error updating status', 'error');
    } finally {
        showLoading(false);
    }
}

// Load agent stats
async function loadAgentStats() {
    try {
        const response = await fetch(`${API_BASE_URL}/shipments`);
        const shipments = await response.json();
        
        const mikeShipments = shipments.filter(s => s.assignedAgent && s.assignedAgent.id === 4 && s.status !== 'DELIVERED').length;
        const sarahShipments = shipments.filter(s => s.assignedAgent && s.assignedAgent.id === 5 && s.status !== 'DELIVERED').length;
        
        document.getElementById('mike-shipments').textContent = mikeShipments;
        document.getElementById('sarah-shipments').textContent = sarahShipments;
    } catch (error) {
        console.error('Error loading agent stats:', error);
    }
}

// Initialize admin map for Indian cities
function initializeAdminMap() {
    setTimeout(() => {
        if (typeof L !== 'undefined' && !adminMap) {
            const mapElement = document.getElementById('admin-leaflet-map');
            if (mapElement) {
                // Center map on India with appropriate zoom level
                adminMap = L.map('admin-leaflet-map').setView([20.5937, 78.9629], 5);
                L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png', {
                    attribution: '© OpenStreetMap contributors'
                }).addTo(adminMap);
                
                // Load and display Indian cities
                loadIndianCitiesOnMap();
            }
        }
    }, 1000);
}

// Global variables for map layers
let cityMarkersLayer = null;
let routeLayer = null;
let currentRouteInfo = null;

// Load Indian cities on the map
async function loadIndianCitiesOnMap() {
    try {
        const response = await fetch(`${API_BASE_URL}/routes/cities`);
        const cities = await response.json();
        
        // Get city coordinates
        const coordsResponse = await fetch(`${API_BASE_URL}/routes/coordinates`);
        const coordinates = await coordsResponse.json();
        
        // Clear existing city markers
        if (cityMarkersLayer) {
            adminMap.removeLayer(cityMarkersLayer);
        }
        
        // Create marker layer group
        cityMarkersLayer = L.layerGroup().addTo(adminMap);
        
        // Add city markers
        Object.entries(coordinates).forEach(([city, coords]) => {
            const marker = L.marker([coords[0], coords[1]])
                .bindPopup(`<b>${city}</b><br/>Lat: ${coords[0]}<br/>Lng: ${coords[1]}`)
                .addTo(cityMarkersLayer);
                
            // Add click handler to use city as origin
            marker.on('click', () => {
                const originSelect = document.getElementById('admin-map-origin');
                if (originSelect) {
                    originSelect.value = city;
                }
            });
        });
        
        console.log(`Loaded ${Object.keys(coordinates).length} Indian cities on map`);
        
    } catch (error) {
        console.error('Error loading cities on map:', error);
    }
}

// Load admin map cities for dropdowns
async function loadAdminMapCities() {
    try {
        const response = await fetch(`${API_BASE_URL}/routes/cities`);
        const cities = await response.json();
        
        const originSelect = document.getElementById('admin-map-origin');
        const destSelect = document.getElementById('admin-map-destination');
        
        if (originSelect && destSelect) {
            // Sort cities alphabetically for better UX
            cities.sort();
            
            originSelect.innerHTML = '<option value="">Select origin city</option>' + 
                cities.map(city => `<option value="${city}">${city}</option>`).join('');
            destSelect.innerHTML = '<option value="">Select destination city</option>' + 
                cities.map(city => `<option value="${city}">${city}</option>`).join('');
        }
        
        // Refresh map
        if (adminMap) {
            setTimeout(() => adminMap.invalidateSize(), 100);
        }
    } catch (error) {
        console.error('Error loading cities:', error);
    }
}

// Enhanced function to show shortest route on map with full visualization
async function showAdminRoute() {
    const origin = document.getElementById('admin-map-origin').value;
    const destination = document.getElementById('admin-map-destination').value;
    
    if (!origin || !destination) {
        alert('Please select both origin and destination cities');
        return;
    }
    
    if (origin === destination) {
        alert('Origin and destination cannot be the same');
        return;
    }
    
    showLoading(true);
    
    try {
        const response = await fetch(`${API_BASE_URL}/routes/shortest?origin=${encodeURIComponent(origin)}&destination=${encodeURIComponent(destination)}`);
        
        if (!response.ok) {
            throw new Error(`HTTP error! status: ${response.status}`);
        }
        
        const routeData = await response.json();
        
        if (routeData.reachable === false) {
            alert(`No route available from ${origin} to ${destination}`);
            return;
        }
        
        // Store current route info
        currentRouteInfo = routeData;
        
        // Display route information
        displayRouteInformation(routeData);
        
        // Visualize route on map
        visualizeRouteOnMap(routeData);
        
        // Focus map on the route
        focusMapOnRoute(routeData);
        
    } catch (error) {
        console.error('Error calculating route:', error);
        alert('Error calculating route. Please try again.');
    } finally {
        showLoading(false);
    }
}

// Display detailed route information
function displayRouteInformation(routeData) {
    const routeInfoElement = document.getElementById('admin-route-info');
    const distanceElement = document.getElementById('admin-route-distance');
    const pathElement = document.getElementById('admin-route-path');
    
    if (distanceElement) {
        distanceElement.textContent = `${routeData.distance} km`;
    }
    
    if (pathElement) {
        const pathWithArrows = routeData.path.join(' → ');
        pathElement.innerHTML = `
            <strong>Route:</strong> ${pathWithArrows}<br/>
            <strong>Intermediate Cities:</strong> ${routeData.intermediateCities}<br/>
            <strong>Estimated Time:</strong> ${routeData.estimatedTravelTime || calculateEstimatedTime(routeData.distance)}
        `;
    }
    
    if (routeInfoElement) {
        routeInfoElement.style.display = 'block';
        
        // Add additional route statistics
        const statsHtml = `
            <div class="route-statistics" style="margin-top: 10px; padding: 10px; background: #f8f9fa; border-radius: 5px;">
                <div class="stat-row">
                    <span class="stat-label">Total Distance:</span>
                    <span class="stat-value">${routeData.distance} km</span>
                </div>
                <div class="stat-row">
                    <span class="stat-label">Cities in Route:</span>
                    <span class="stat-value">${routeData.path.length}</span>
                </div>
                <div class="stat-row">
                    <span class="stat-label">Intermediate Stops:</span>
                    <span class="stat-value">${routeData.intermediateCities}</span>
                </div>
                <div class="stat-row">
                    <span class="stat-label">Est. Travel Time:</span>
                    <span class="stat-value">${calculateEstimatedTime(routeData.distance)}</span>
                </div>
            </div>
        `;
        
        if (!routeInfoElement.querySelector('.route-statistics')) {
            routeInfoElement.insertAdjacentHTML('beforeend', statsHtml);
        }
    }
}

// Visualize the shortest route on the map
function visualizeRouteOnMap(routeData) {
    // Clear existing route
    if (routeLayer) {
        adminMap.removeLayer(routeLayer);
    }
    
    routeLayer = L.layerGroup().addTo(adminMap);
    
    // Create route polyline from path coordinates
    if (routeData.pathCoordinates && routeData.pathCoordinates.length > 1) {
        const routeLine = L.polyline(routeData.pathCoordinates, {
            color: '#e74c3c',
            weight: 4,
            opacity: 0.8,
            dashArray: '10, 5'
        }).addTo(routeLayer);
        
        // Add popup to route line
        routeLine.bindPopup(`
            <b>Shortest Route</b><br/>
            ${routeData.origin} → ${routeData.destination}<br/>
            Distance: ${routeData.distance} km<br/>
            Via: ${routeData.intermediateCities} cities
        `);
    }
    
    // Highlight origin and destination cities
    if (routeData.originCoordinates) {
        const originMarker = L.marker(routeData.originCoordinates, {
            icon: L.divIcon({
                className: 'origin-marker',
                html: '<div style="background: #27ae60; color: white; border-radius: 50%; width: 20px; height: 20px; text-align: center; line-height: 20px; font-weight: bold;">A</div>',
                iconSize: [20, 20]
            })
        }).addTo(routeLayer);
        
        originMarker.bindPopup(`<b>Origin: ${routeData.origin}</b>`);
    }
    
    if (routeData.destinationCoordinates) {
        const destMarker = L.marker(routeData.destinationCoordinates, {
            icon: L.divIcon({
                className: 'destination-marker',
                html: '<div style="background: #e74c3c; color: white; border-radius: 50%; width: 20px; height: 20px; text-align: center; line-height: 20px; font-weight: bold;">B</div>',
                iconSize: [20, 20]
            })
        }).addTo(routeLayer);
        
        destMarker.bindPopup(`<b>Destination: ${routeData.destination}</b>`);
    }
    
    // Add intermediate city markers
    if (routeData.path && routeData.pathCoordinates) {
        routeData.path.forEach((city, index) => {
            if (index > 0 && index < routeData.path.length - 1) { // Skip origin and destination
                const coords = routeData.pathCoordinates[index];
                if (coords) {
                    const intermediateMarker = L.marker(coords, {
                        icon: L.divIcon({
                            className: 'intermediate-marker',
                            html: '<div style="background: #f39c12; color: white; border-radius: 50%; width: 16px; height: 16px; text-align: center; line-height: 16px; font-size: 10px; font-weight: bold;">' + (index) + '</div>',
                            iconSize: [16, 16]
                        })
                    }).addTo(routeLayer);
                    
                    intermediateMarker.bindPopup(`<b>Stop ${index}: ${city}</b>`);
                }
            }
        });
    }
}

// Focus map view on the route
function focusMapOnRoute(routeData) {
    if (routeData.pathCoordinates && routeData.pathCoordinates.length > 0) {
        const group = new L.featureGroup(routeLayer.getLayers());
        adminMap.fitBounds(group.getBounds().pad(0.1));
    } else if (routeData.originCoordinates && routeData.destinationCoordinates) {
        const bounds = L.latLngBounds([
            routeData.originCoordinates,
            routeData.destinationCoordinates
        ]);
        adminMap.fitBounds(bounds.pad(0.2));
    }
}

// Calculate estimated travel time
function calculateEstimatedTime(distanceKm) {
    const avgSpeedKmh = 60; // Assuming average speed of 60 km/h
    const hours = Math.floor(distanceKm / avgSpeedKmh);
    const minutes = Math.round((distanceKm % avgSpeedKmh) * 60 / avgSpeedKmh);
    
    if (hours > 0) {
        return `${hours}h ${minutes}m`;
    } else {
        return `${minutes}m`;
    }
}

// Clear route visualization
function clearRouteVisualization() {
    if (routeLayer) {
        adminMap.removeLayer(routeLayer);
        routeLayer = null;
    }
    
    const routeInfoElement = document.getElementById('admin-route-info');
    if (routeInfoElement) {
        routeInfoElement.style.display = 'none';
    }
    
    currentRouteInfo = null;
}

// Refresh dashboard
function refreshDashboard() {
    const activePage = document.querySelector('.admin-page.active');
    if (activePage) {
        const pageId = activePage.id.replace('page-', '');
        showPage(pageId);
    }
}

// Helper functions
function showLoading(show) {
    const overlay = document.getElementById('loading-overlay');
    if (overlay) {
        overlay.style.display = show ? 'flex' : 'none';
    }
}

function showMessage(container, message, type) {
    container.className = `result-message ${type}`;
    container.textContent = message;
    container.style.display = 'block';
    
    setTimeout(() => {
        container.style.display = 'none';
    }, 5000);
}

function getStatusClass(status) {
    const classes = {
        'PENDING': 'warning',
        'ASSIGNED': 'info',
        'IN_TRANSIT': 'primary',
        'DELIVERED': 'success',
        'CANCELLED': 'danger'
    };
    return classes[status] || 'secondary';
}

function formatDate(dateString) {
    if (!dateString) return '-';
    const date = new Date(dateString);
    return date.toLocaleDateString() + ' ' + date.toLocaleTimeString();
}
