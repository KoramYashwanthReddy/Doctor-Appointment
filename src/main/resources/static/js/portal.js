(function () {
    const APP_BASE_URL = new URL(".", window.location.href);

    function resolveAppUrl(path) {
        return new URL(path.replace(/^\/+/, ""), APP_BASE_URL).toString();
    }

    function apiUrl(path) {
        return resolveAppUrl(`api/${path.replace(/^\/+/, "")}`);
    }

    function decodeJwtPayload(token) {
        if (!token || typeof token !== "string") {
            return {};
        }

        const parts = token.split(".");
        if (parts.length < 2) {
            return {};
        }

        try {
            const normalized = parts[1].replace(/-/g, "+").replace(/_/g, "/");
            const padded = normalized.padEnd(Math.ceil(normalized.length / 4) * 4, "=");
            return JSON.parse(atob(padded));
        } catch {
            return {};
        }
    }

    function getAuthContext() {
        const token = localStorage.getItem("auraToken") || "";
        const payload = decodeJwtPayload(token);
        return {
            token,
            email: payload.sub || "",
            role: (payload.role || "").toUpperCase(),
        };
    }

    function getRoleHome(role) {
        switch ((role || "").toUpperCase()) {
            case "ADMIN":
                return resolveAppUrl("admin-dashboard.html");
            case "PATIENT":
                return resolveAppUrl("patient-dashboard.html");
            case "DOCTOR":
            default:
                return resolveAppUrl("dashboard.html");
        }
    }

    function requireRole(allowedRoles = []) {
        const auth = getAuthContext();
        if (!auth.token) {
            window.location.href = resolveAppUrl("login.html");
            return auth;
        }

        if (allowedRoles.length && !allowedRoles.includes(auth.role)) {
            window.location.href = getRoleHome(auth.role || "DOCTOR");
            return auth;
        }

        return auth;
    }

    function authHeaders() {
        const { token } = getAuthContext();
        return token ? { Authorization: `Bearer ${token}` } : {};
    }

    async function requestJson(path, options = {}) {
        const { redirectOn401 = false, headers = {}, ...fetchOptions } = options;
        const response = await fetch(apiUrl(path), {
            ...fetchOptions,
            headers: {
                "Content-Type": "application/json",
                ...authHeaders(),
                ...headers,
            },
        });

        const contentType = response.headers.get("content-type") || "";
        const payload = contentType.includes("application/json")
            ? await response.json()
            : await response.text();

        if (!response.ok) {
            if (response.status === 401 && redirectOn401) {
                window.location.href = resolveAppUrl("401.html");
            }

            const message =
                typeof payload === "string"
                    ? payload
                    : payload?.message || payload?.error || "Request failed";
            throw new Error(message);
        }

        return payload;
    }

    function logout() {
        localStorage.removeItem("auraToken");
        window.location.href = resolveAppUrl("login.html");
    }

    function currency(value) {
        const number = Number(value || 0);
        return `₹${number.toFixed(2)}`;
    }

    function formatDateTime(value) {
        if (!value) return "-";
        const date = new Date(value);
        if (Number.isNaN(date.getTime())) return String(value);
        return date.toLocaleString([], {
            year: "numeric",
            month: "short",
            day: "2-digit",
            hour: "2-digit",
            minute: "2-digit",
        });
    }

    function formatDate(value) {
        if (!value) return "-";
        const date = new Date(value);
        if (Number.isNaN(date.getTime())) return String(value);
        return date.toLocaleDateString([], {
            year: "numeric",
            month: "short",
            day: "2-digit",
        });
    }

    function formatTime(value) {
        if (!value) return "-";
        return String(value).slice(0, 5);
    }

    function escapeHtml(value) {
        return String(value ?? "")
            .replace(/&/g, "&amp;")
            .replace(/</g, "&lt;")
            .replace(/>/g, "&gt;")
            .replace(/"/g, "&quot;")
            .replace(/'/g, "&#39;");
    }

    function setText(element, value) {
        if (element) {
            element.textContent = value;
        }
    }

    window.DOC_PORTAL = {
        resolveAppUrl,
        apiUrl,
        getAuthContext,
        getRoleHome,
        requireRole,
        requestJson,
        logout,
        currency,
        formatDateTime,
        formatDate,
        formatTime,
        escapeHtml,
        setText,
    };
})();
