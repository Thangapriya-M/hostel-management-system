// =============================================
//  Hostel Management System - Global Script
// =============================================

const API_BASE = 'http://localhost:8080/api';

/**
 * Redirect to login if not authenticated.
 * Call on every protected page.
 */
function checkAuth() {
  const adminId = sessionStorage.getItem('adminId');
  if (!adminId) {
    window.location.href = 'login.html';
  }
}

/**
 * Clear session and redirect to login.
 */
function logout() {
  if (confirm('Are you sure you want to logout?')) {
    sessionStorage.clear();
    window.location.href = 'login.html';
  }
}

/**
 * Generic fetch wrapper with error handling.
 * Returns parsed JSON or throws with a message.
 */
async function apiRequest(endpoint, options = {}) {
  const defaults = {
    headers: { 'Content-Type': 'application/json' },
  };
  const config = { ...defaults, ...options, headers: { ...defaults.headers, ...(options.headers || {}) } };

  const response = await fetch(`${API_BASE}${endpoint}`, config);

  if (!response.ok) {
    let errorMsg = `HTTP ${response.status}: ${response.statusText}`;
    try {
      const err = await response.json();
      errorMsg = err.message || errorMsg;
    } catch (_) { /* ignore */ }
    throw new Error(errorMsg);
  }

  // Return null for 204 No Content
  if (response.status === 204) return null;

  return response.json();
}

/**
 * Format a date string (YYYY-MM-DD) to a readable form.
 */
function formatDate(dateStr) {
  if (!dateStr) return '—';
  const d = new Date(dateStr);
  return d.toLocaleDateString('en-IN', { day: '2-digit', month: 'short', year: 'numeric' });
}

/**
 * Format a number as Indian currency.
 */
function formatCurrency(amount) {
  if (amount == null) return '—';
  return '₹' + parseFloat(amount).toLocaleString('en-IN', { minimumFractionDigits: 2 });
}

/**
 * Show a dismissible bootstrap alert inside a container element.
 * @param {string} containerId – id of the container div
 * @param {'success'|'danger'|'warning'|'info'} type
 * @param {string} message
 */
function showAlert(containerId, type, message) {
  const container = document.getElementById(containerId);
  if (!container) return;
  container.innerHTML = `
    <div class="alert alert-${type} alert-dismissible fade show" role="alert">
      <i class="bi bi-${alertIcon(type)} me-2"></i>${message}
      <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Close"></button>
    </div>`;
  // Auto-dismiss after 4 seconds
  setTimeout(() => {
    const alert = container.querySelector('.alert');
    if (alert) {
      const bsAlert = bootstrap.Alert.getOrCreateInstance(alert);
      bsAlert.close();
    }
  }, 4000);
}

function alertIcon(type) {
  const icons = { success: 'check-circle', danger: 'x-circle', warning: 'exclamation-triangle', info: 'info-circle' };
  return icons[type] || 'info-circle';
}

/**
 * Truncate a long string to maxLen characters.
 */
function truncate(str, maxLen = 60) {
  if (!str) return '—';
  return str.length > maxLen ? str.substring(0, maxLen) + '…' : str;
}
