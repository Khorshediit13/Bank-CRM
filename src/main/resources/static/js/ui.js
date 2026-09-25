import { api } from "./api.js";

export function showMessage(text, kind = "success", id = "pageMessage") {
    const element = document.getElementById(id);
    element.textContent = text;
    element.dataset.kind = kind;
    element.hidden = false;
}

export async function initializeWorkspace() {
    const user = await api.get("/auth/me");
    document.getElementById("currentUser").textContent = user.username;
    document.querySelector(".user-avatar").textContent = user.username.slice(0, 2).toUpperCase();
    const date = new Date();
    const time = document.getElementById("today");
    time.textContent = date.toLocaleDateString("en-GB", { day: "numeric", month: "short", year: "numeric" });
    time.dateTime = date.toISOString();
    document.getElementById("menuToggle").addEventListener("click", event => {
        const open = document.getElementById("sidebar").classList.toggle("open");
        event.currentTarget.setAttribute("aria-expanded", String(open));
    });
    document.getElementById("logoutButton").addEventListener("click", async () => {
        try {
            await api.post("/auth/logout");
            location.replace("/index.html");
        } catch (error) { showMessage(error.message, "error"); }
    });
    document.addEventListener("keydown", event => {
        if (event.key === "Escape") {
            document.getElementById("sidebar").classList.remove("open");
            document.getElementById("menuToggle").setAttribute("aria-expanded", "false");
        }
    });
    document.querySelectorAll("[data-close]").forEach(button => {
        button.addEventListener("click", () => document.getElementById(button.dataset.close).close());
    });
    return user;
}

export function customerCell(row, customer) {
    const cell = row.insertCell();
    const wrapper = document.createElement("div");
    wrapper.className = "customer-cell";
    const avatar = document.createElement("span");
    avatar.className = "customer-avatar";
    avatar.textContent = (customer.name || "?").split(" ").filter(Boolean).slice(0, 2).map(word => word[0]).join("").toUpperCase();
    const details = document.createElement("div");
    const name = document.createElement("strong");
    name.textContent = customer.name;
    const id = document.createElement("small");
    id.textContent = "Customer #" + customer.id;
    details.append(name, id);
    wrapper.append(avatar, details);
    cell.append(wrapper);
}

export function emptyRow(table, columns, text) {
    const cell = table.insertRow().insertCell();
    cell.colSpan = columns;
    cell.className = "empty";
    cell.textContent = text;
}

export function deleteButton(row, label, action) {
    const button = document.createElement("button");
    button.type = "button";
    button.className = "delete-button";
    button.textContent = "Delete";
    button.setAttribute("aria-label", "Delete " + label);
    button.addEventListener("click", async () => {
        if (!confirm("Delete " + label + "? This cannot be undone.")) return;
        button.disabled = true;
        try { await action(); }
        catch (error) { showMessage(error.message, "error"); }
        finally { button.disabled = false; }
    });
    row.insertCell().append(button);
}

export function openForm(id) {
    document.getElementById("formMessage").hidden = true;
    document.getElementById(id).showModal();
}
