
const API_BASE = window.location.origin; // This automatically uses current port

// Then update all your fetch calls from:
// fetch('/api/users/login') 
// To:
// fetch(`${API_BASE}/api/users/login`)
let currentUser = null;
let stompClient = null;
let isWebSocketConnected = false;
let dashboardRefreshInterval = null;

// Show/hide sections
function showSection(sectionId) {
    document.getElementById('loginSection').classList.add('hidden');
    document.getElementById('userSection').classList.add('hidden');
    document.getElementById('adminSection').classList.add('hidden');
    document.getElementById('historySection').classList.add('hidden');
    document.getElementById(sectionId).classList.remove('hidden');
}

// Display message
function showMessage(elementId, message, isError = false) {
    const element = document.getElementById(elementId);
    element.innerHTML = message;
    element.className = isError ? 'error' : 'success';
    element.style.display = 'block';
    
    if (!isError) {
        setTimeout(() => {
            element.style.display = 'none';
        }, 5000);
    }
}

// Clear messages
function clearMessages() {
    document.getElementById('loginMessage').style.display = 'none';
    document.getElementById('userMessage').style.display = 'none';
}

// WebSocket connection for real-time updates
function connectWebSocket() {
    if (isWebSocketConnected) return;
    
    const socket = new SockJS('/ws-attendance');
    stompClient = Stomp.over(socket);
    
    stompClient.connect({}, function(frame) {
        console.log('WebSocket Connected: ' + frame);
        isWebSocketConnected = true;
        
        stompClient.subscribe('/topic/attendance', function(message) {
            const update = JSON.parse(message.body);
            console.log('Real-time update:', update);
            
            if (currentUser && (currentUser === 'admin' || currentUser.includes('admin'))) {
                if (document.getElementById('adminSection').style.display !== 'none') {
                    refreshDashboard();
                }
                showRealTimeNotification(update);
            }
        });
        
    }, function(error) {
        console.log('WebSocket connection error: ', error);
        isWebSocketConnected = false;
        setTimeout(connectWebSocket, 5000);
    });
}

// Show real-time notification
function showRealTimeNotification(update) {
    const notification = document.createElement('div');
    notification.style.cssText = `
        position: fixed;
        top: 20px;
        right: 20px;
        background: ${update.type === 'CHECKIN' ? '#4CAF50' : '#2196F3'};
        color: white;
        padding: 15px;
        border-radius: 5px;
        box-shadow: 0 2px 10px rgba(0,0,0,0.2);
        z-index: 1000;
        max-width: 300px;
    `;
    
    let message = '';
    if (update.type === 'CHECKIN') {
        message = `🟢 User checked in (Active: ${update.activeUsers})`;
    } else if (update.type === 'CHECKOUT') {
        message = `🔴 User checked out (Active: ${update.activeUsers})`;
    } else {
        message = `🔄 Dashboard updated (Active: ${update.activeUsers})`;
    }
    
    notification.innerHTML = `
        <div style="font-weight: bold; margin-bottom: 5px;">Real-time Update</div>
        <div>${message}</div>
    `;
    
    document.body.appendChild(notification);
    
    setTimeout(() => {
        if (notification.parentNode) {
            notification.parentNode.removeChild(notification);
        }
    }, 3000);
}

// Load WebSocket library dynamically
function loadWebSocketLibrary() {
    if (typeof Stomp === 'undefined') {
        const script = document.createElement('script');
        script.src = 'https://cdn.jsdelivr.net/npm/sockjs-client@1.5.0/dist/sockjs.min.js';
        script.onload = function() {
            const stompScript = document.createElement('script');
            stompScript.src = 'https://cdn.jsdelivr.net/npm/stompjs@2.3.3/lib/stomp.min.js';
            stompScript.onload = function() {
                setTimeout(connectWebSocket, 1000);
            };
            document.head.appendChild(stompScript);
        };
        document.head.appendChild(script);
    } else {
        connectWebSocket();
    }
}

// Auto-refresh dashboard
function startDashboardAutoRefresh() {
    if (dashboardRefreshInterval) {
        clearInterval(dashboardRefreshInterval);
    }
    dashboardRefreshInterval = setInterval(() => {
        if (document.getElementById('adminSection').style.display !== 'none') {
            refreshDashboard();
        }
    }, 10000);
}

function stopDashboardAutoRefresh() {
    if (dashboardRefreshInterval) {
        clearInterval(dashboardRefreshInterval);
        dashboardRefreshInterval = null;
    }
}

// Register user
async function register() {
    const username = document.getElementById('username').value;
    const password = document.getElementById('password').value;
    
    if (!username || !password) {
        showMessage('loginMessage', 'Please enter username and password', true);
        return;
    }

    clearMessages();
    
    try {
        const response = await fetch('/api/users/register', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({
                username: username,
                password: password,
                fullName: username,
                role: 'USER'
            })
        });
        
        if (response.ok) {
            const data = await response.json();
            showMessage('loginMessage', `✅ Registration successful! Welcome ${data.username}. Please login.`);
            document.getElementById('username').value = '';
            document.getElementById('password').value = '';
        } else {
            const errorText = await response.text();
            console.error('Registration error:', errorText);
            
            try {
                const errorJson = JSON.parse(errorText);
                showMessage('loginMessage', `❌ Registration failed: ${errorJson.message || errorText}`, true);
            } catch {
                showMessage('loginMessage', `❌ Registration failed: ${errorText}`, true);
            }
        }
    } catch (error) {
        console.error('Registration exception:', error);
        showMessage('loginMessage', `❌ Network error: ${error.message}`, true);
    }
}

// Login user
async function login() {
    const username = document.getElementById('username').value;
    const password = document.getElementById('password').value;
    
    if (!username || !password) {
        showMessage('loginMessage', 'Please enter username and password', true);
        return;
    }

    clearMessages();
    
    try {
        const response = await fetch('/api/users/login', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ username, password })
        });
        
        if (response.ok) {
            currentUser = username;
            document.getElementById('userName').textContent = username;
            showSection('userSection');
            
            if (username === 'admin' || username.includes('admin')) {
                document.getElementById('adminSection').classList.remove('hidden');
                refreshDashboard();
                startDashboardAutoRefresh();
            }
            
            showMessage('userMessage', `✅ Welcome back, ${username}!`);
            document.getElementById('username').value = '';
            document.getElementById('password').value = '';
        } else {
            const errorText = await response.text();
            console.error('Login error:', errorText);
            showMessage('loginMessage', '❌ Login failed: Invalid username or password', true);
        }
    } catch (error) {
        console.error('Login exception:', error);
        showMessage('loginMessage', `❌ Network error: ${error.message}`, true);
    }
}

// Check-in with WebSocket notification
async function checkIn() {
    if (!currentUser) {
        showMessage('userMessage', '❌ Please login first', true);
        return;
    }

    clearMessages();
    
    try {
        showMessage('userMessage', '⏳ Checking in...');
        
        const response = await fetch(`/api/attendance/checkin/${currentUser}`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json'
            }
        });
        
        console.log('Check-in response status:', response.status);
        
        if (response.ok) {
            const data = await response.json();
            const checkInTime = data.checkInTime ? new Date(data.checkInTime) : new Date();
            showMessage('userMessage', `✅ Checked in successfully at ${checkInTime.toLocaleString()}`);
            
            if (stompClient && isWebSocketConnected) {
                stompClient.send("/app/checkin", {}, JSON.stringify({user: currentUser}));
            }
        } else {
            const errorText = await response.text();
            console.error('Check-in error:', errorText);
            
            try {
                const errorJson = JSON.parse(errorText);
                showMessage('userMessage', `❌ Check-in failed: ${errorJson.message || errorText}`, true);
            } catch {
                showMessage('userMessage', `❌ Check-in failed: ${errorText}`, true);
            }
        }
    } catch (error) {
        console.error('Check-in exception:', error);
        showMessage('userMessage', `❌ Network error: ${error.message}`, true);
    }
}

// Check-out with WebSocket notification
async function checkOut() {
    if (!currentUser) {
        showMessage('userMessage', '❌ Please login first', true);
        return;
    }

    clearMessages();
    
    try {
        showMessage('userMessage', '⏳ Checking out...');
        
        const response = await fetch(`/api/attendance/checkout/${currentUser}`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json'
            }
        });
        
        console.log('Check-out response status:', response.status);
        
        if (response.ok) {
            const responseText = await response.text();
            console.log('Check-out raw response:', responseText);
            
            try {
                const data = JSON.parse(responseText);
                const checkOutTime = data.checkOutTime ? new Date(data.checkOutTime) : new Date();
                showMessage('userMessage', `✅ Checked out successfully at ${checkOutTime.toLocaleString()}`);
            } catch (jsonError) {
                showMessage('userMessage', `✅ Checked out successfully at ${new Date().toLocaleString()}`);
            }
            
            if (stompClient && isWebSocketConnected) {
                stompClient.send("/app/checkout", {}, JSON.stringify({user: currentUser}));
            }
        } else {
            const errorText = await response.text();
            console.error('Check-out error:', errorText);
            
            try {
                const errorJson = JSON.parse(errorText);
                showMessage('userMessage', `❌ Check-out failed: ${errorJson.message || errorText}`, true);
            } catch {
                showMessage('userMessage', `❌ Check-out failed: ${errorText}`, true);
            }
        }
    } catch (error) {
        console.error('Check-out exception:', error);
        showMessage('userMessage', `❌ Network error: ${error.message}`, true);
    }
}

// View attendance history
async function viewHistory() {
    if (!currentUser) {
        showMessage('userMessage', '❌ Please login first', true);
        return;
    }

    clearMessages();
    
    try {
        showMessage('userMessage', '⏳ Loading attendance history...');
        
        const response = await fetch(`/api/attendance/history/${currentUser}`);
        
        if (!response.ok) {
            throw new Error(`HTTP error! status: ${response.status}`);
        }
        
        const history = await response.json();
        console.log('History data:', history);
        
        if (!Array.isArray(history)) {
            throw new Error('Invalid history data format');
        }
        
        let html = '<table border="1" style="width:100%; border-collapse:collapse; margin-top:10px;">';
        html += '<tr style="background:#f0f0f0;"><th>Check-in Time</th><th>Check-out Time</th><th>Duration</th></tr>';
        
        if (history.length === 0) {
            html += '<tr><td colspan="3" style="text-align:center; padding:20px;">No attendance records found</td></tr>';
        } else {
            history.sort((a, b) => new Date(b.checkInTime) - new Date(a.checkInTime));
            
            history.forEach(record => {
                const checkInTime = record.checkInTime ? 
                    new Date(record.checkInTime).toLocaleString() : 
                    'Unknown';
                
                const checkOutTime = record.checkOutTime ? 
                    new Date(record.checkOutTime).toLocaleString() : 
                    '<span style="color: green; font-weight: bold;">Active</span>';
                
                let duration = '<span style="color: green; font-weight: bold;">Ongoing</span>';
                if (record.checkInTime && record.checkOutTime) {
                    try {
                        const checkIn = new Date(record.checkInTime);
                        const checkOut = new Date(record.checkOutTime);
                        const minutes = Math.round((checkOut - checkIn) / 60000);
                        const hours = Math.floor(minutes / 60);
                        const remainingMinutes = minutes % 60;
                        
                        if (hours > 0) {
                            duration = `${hours}h ${remainingMinutes}m`;
                        } else {
                            duration = `${remainingMinutes}m`;
                        }
                    } catch (e) {
                        duration = '<span style="color: red;">Error</span>';
                    }
                }
                
                html += `<tr>
                    <td style="padding:8px;">${checkInTime}</td>
                    <td style="padding:8px;">${checkOutTime}</td>
                    <td style="padding:8px;">${duration}</td>
                </tr>`;
            });
        }
        
        html += '</table>';
        document.getElementById('historyData').innerHTML = html;
        showSection('historySection');
        showMessage('userMessage', '✅ History loaded successfully!');
        
    } catch (error) {
        console.error('History error:', error);
        showMessage('userMessage', `❌ Error loading history: ${error.message}`, true);
        document.getElementById('historyData').innerHTML = `<p class="error">Failed to load history: ${error.message}</p>`;
    }
}

// Refresh admin dashboard
async function refreshDashboard() {
    if (!currentUser) {
        return;
    }

    try {
        document.getElementById('dashboardData').innerHTML = '<p>⏳ Loading dashboard...</p>';
        
        const response = await fetch('/api/admin/dashboard');
        
        if (!response.ok) {
            throw new Error(`HTTP error! status: ${response.status}`);
        }
        
        const responseText = await response.text();
        console.log('Dashboard raw response:', responseText);
        
        let data;
        try {
            data = JSON.parse(responseText);
        } catch (jsonError) {
            console.error('JSON parse error:', jsonError);
            throw new Error('Invalid JSON response from server');
        }
        
        console.log('Dashboard parsed data:', data);
        
        const activeUsers = data.activeUsers || 0;
        const todayRecords = data.todayRecords || 0;
        const todayCheckins = data.todayCheckins || [];
        
        let dashboardHTML = `
            <div style="display: flex; gap: 20px; margin-bottom: 20px;">
                <div style="flex: 1; background: #e8f5e8; padding: 15px; border-radius: 5px;">
                    <h3 style="margin:0; color: #2e7d32;">👥 Active Users</h3>
                    <p style="font-size: 24px; margin: 10px 0; font-weight: bold;">${activeUsers}</p>
                </div>
                <div style="flex: 1; background: #e3f2fd; padding: 15px; border-radius: 5px;">
                    <h3 style="margin:0; color: #1565c0;">📊 Today's Records</h3>
                    <p style="font-size: 24px; margin: 10px 0; font-weight: bold;">${todayRecords}</p>
                </div>
            </div>
        `;
        
        if (todayCheckins.length > 0) {
            dashboardHTML += `<h4>🕒 Recent Check-ins Today:</h4><ul style="max-height: 200px; overflow-y: auto;">`;
            
            todayCheckins.forEach(record => {
                const username = record.user?.username || 'Unknown user';
                const time = record.checkInTime ? 
                    new Date(record.checkInTime).toLocaleTimeString() : 
                    'Unknown time';
                const status = record.checkOutTime ? '✅ Checked out' : '🟢 Active';
                
                dashboardHTML += `<li style="margin: 5px 0;">
                    <strong>${username}</strong> - ${time} (${status})
                </li>`;
            });
            
            dashboardHTML += `</ul>`;
        } else {
            dashboardHTML += `<p>📭 No check-ins today yet.</p>`;
        }
        
        dashboardHTML += `<p style="margin-top: 20px; color: #666; font-size: 12px;">
            Last updated: ${new Date().toLocaleTimeString()} ${data.cached ? '(Cached)' : ''}
        </p>`;
        
        document.getElementById('dashboardData').innerHTML = dashboardHTML;
        
    } catch (error) {
        console.error('Dashboard error:', error);
        document.getElementById('dashboardData').innerHTML = 
            `<div class="error">
                <p>❌ Error loading dashboard</p>
                <p style="font-size: 12px;">${error.message}</p>
                <button onclick="refreshDashboard()" style="margin-top: 10px; padding: 5px 10px;">🔄 Retry</button>
            </div>`;
    }
}

// Export CSV
function exportCSV() {
    if (!currentUser) {
        return;
    }
    
    const today = new Date().toISOString().split('T')[0];
    const url = `/api/admin/export/csv?startDate=${today}&endDate=${today}`;
    
    const link = document.createElement('a');
    link.href = url;
    link.download = `attendance_report_${today}.csv`;
    document.body.appendChild(link);
    link.click();
    document.body.removeChild(link);
    
    showMessage('userMessage', '✅ CSV export started...');
}

// Logout
function logout() {
    currentUser = null;
    document.getElementById('username').value = '';
    document.getElementById('password').value = '';
    clearMessages();
    showSection('loginSection');
    stopDashboardAutoRefresh();
    
    // Disconnect WebSocket
    if (stompClient && isWebSocketConnected) {
        stompClient.disconnect();
        isWebSocketConnected = false;
    }
}

// Enter key support for login/register
document.addEventListener('DOMContentLoaded', function() {
    // Load WebSocket libraries
    loadWebSocketLibrary();
    
    document.getElementById('username').addEventListener('keypress', function(e) {
        if (e.key === 'Enter') {
            login();
        }
    });
    
    document.getElementById('password').addEventListener('keypress', function(e) {
        if (e.key === 'Enter') {
            login();
        }
    });
});