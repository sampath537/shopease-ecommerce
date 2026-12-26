// The backend serves these pages, so the API is on the same address
const API_BASE = "/api";

// ---- session helpers (token + user info live in localStorage) ----
function getToken() { return localStorage.getItem("token"); }
function getUser() {
    const raw = localStorage.getItem("user");
    return raw ? JSON.parse(raw) : null;
}
function saveSession(authResponse) {
    localStorage.setItem("token", authResponse.token);
    localStorage.setItem("user", JSON.stringify({
        id: authResponse.userId,
        fullName: authResponse.fullName,
        email: authResponse.email,
        role: authResponse.role
    }));
}
function clearSession() {
    localStorage.removeItem("token");
    localStorage.removeItem("user");
}
function isLoggedIn() { return !!getToken(); }
function isAdmin() {
    const u = getUser();
    return !!u && u.role === "ADMIN";
}

// ---- generic request wrapper ----
async function apiRequest(path, { method = "GET", body = null, auth = false } = {}) {
    const headers = { "Content-Type": "application/json" };
    if (auth) {
        const token = getToken();
        if (token) headers["Authorization"] = token;
    }

    const res = await fetch(`${API_BASE}${path}`, {
        method,
        headers,
        body: body ? JSON.stringify(body) : undefined
    });

    let data = null;
    const text = await res.text();
    try { data = text ? JSON.parse(text) : null; } catch { data = text; }

    if (!res.ok) {
        const message = (data && data.message) ? data.message : (typeof data === "string" ? data : "Request failed");
        throw new Error(message || `Request failed (${res.status})`);
    }
    return data;
}

// ---- shared header rendering (login/logout state, cart count) ----
function renderHeaderAuthState() {
    const area = document.getElementById("nav-user-area");
    if (!area) return;
    const user = getUser();
    if (user) {
        area.innerHTML = `
            <span style="margin-right:10px; color: var(--muted);">Hi, ${user.fullName.split(" ")[0]}</span>
            ${user.role === "ADMIN" ? '<a href="admin.html" style="margin-right:10px;">Admin</a>' : ""}
            <a href="orders.html" style="margin-right:10px;">My Orders</a>
            <a href="#" id="logout-link">Log out</a>
        `;
        document.getElementById("logout-link").addEventListener("click", (e) => {
            e.preventDefault();
            clearSession();
            window.location.href = "index.html";
        });
    } else {
        area.innerHTML = `<a href="login.html" style="margin-right:10px;">Log in</a><a href="register.html">Sign up</a>`;
    }
}

document.addEventListener("DOMContentLoaded", renderHeaderAuthState);
