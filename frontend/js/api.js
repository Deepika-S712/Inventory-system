const API_BASE = 'http://localhost:8080/api';

// Simple Fetch Helper
async function apiCall(endpoint, method = 'GET', body = null) {
    const options = {
        method,
        headers: {
            'Content-Type': 'application/json'
        }
    };
    if (body) {
        options.body = JSON.stringify(body);
    }
    try {
        const response = await fetch(`${API_BASE}${endpoint}`, options);
        if (!response.ok) throw new Error('API Error');
        if (response.status === 204) return null; // No content
        return await response.json();
    } catch (error) {
        console.error('API Call Failed:', error);
        return null;
    }
}

// User checking (Mock)
function checkAuth() {
    const user = localStorage.getItem('user');
    if (!user && !window.location.pathname.includes('login.html')) {
        window.location.href = 'login.html';
    }
    return user ? JSON.parse(user) : null;
}

function logout() {
    localStorage.removeItem('user');
    window.location.href = 'login.html';
}

if (!window.location.pathname.includes('login.html')) {
    checkAuth();
}
