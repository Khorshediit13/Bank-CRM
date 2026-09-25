const BASE_URL = "/api";
let csrfToken;

async function request(path, method = "GET", data, form = false) {
    if (method !== "GET" && !csrfToken) {
        csrfToken = await request("/auth/csrf");
    }
    const options = { method, headers: { Accept: "application/json" }, credentials: "same-origin" };
    if (data !== undefined) {
        options.headers["Content-Type"] = form ? "application/x-www-form-urlencoded" : "application/json";
        options.body = form ? new URLSearchParams(data) : JSON.stringify(data);
    }
    if (method !== "GET") options.headers[csrfToken.headerName] = csrfToken.token;
    let response;
    try {
        response = await fetch(BASE_URL + path, options);
    } catch {
        throw new Error("Cannot connect to BankCRM. Check that the application is running.");
    }
    const text = await response.text();
    let result = text || null;
    if (text && response.headers.get("content-type")?.includes("application/json")) {
        try { result = JSON.parse(text); }
        catch { throw new Error("The server returned an invalid response."); }
    }
    if (!response.ok) {
        if (response.status === 403) csrfToken = null;
        if (response.status === 401 && path !== "/auth/login" && location.pathname !== "/index.html" && location.pathname !== "/") {
            location.replace("/index.html");
        }
        throw new Error(result?.message || result?.detail || `Request failed (HTTP ${response.status}).`);
    }
    if (path === "/auth/login" || path === "/auth/logout") csrfToken = null;
    return result;
}

export const api = {
    get: path => request(path),
    post: (path, data) => request(path, "POST", data),
    put: (path, data) => request(path, "PUT", data),
    delete: path => request(path, "DELETE"),
    form: (path, data) => request(path, "POST", data, true)
};
