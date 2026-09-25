import { api } from "./api.js";
import { showMessage } from "./ui.js";

const form = document.getElementById("loginForm");
const password = document.getElementById("password");
document.getElementById("togglePassword").addEventListener("click", event => {
    const visible = password.type === "password";
    password.type = visible ? "text" : "password";
    event.currentTarget.textContent = visible ? "Hide" : "Show";
    event.currentTarget.setAttribute("aria-label", visible ? "Hide password" : "Show password");
    event.currentTarget.setAttribute("aria-pressed", String(visible));
});
form.addEventListener("submit", async event => {
    event.preventDefault();
    const button = form.querySelector("[type=submit]");
    button.disabled = true;
    try {
        await api.form("/auth/login", {
            username: document.getElementById("username").value.trim(),
            password: password.value
        });
        location.replace("/html/dashboard.html");
    } catch (error) { showMessage(error.message, "error"); }
    finally { button.disabled = false; }
});
