import { api } from "./api.js";
import { initializeWorkspace, showMessage, customerCell, emptyRow, deleteButton, openForm } from "./ui.js";

const form = document.getElementById("customerForm");
const table = document.getElementById("customerTableBody");
const search = document.getElementById("customerSearch");
let customers = [];

function renderCustomers() {
    const query = search.value.trim().toLowerCase();
    const filtered = customers.filter(customer => [customer.name, customer.email, customer.phone, customer.address].some(value => String(value || "").toLowerCase().includes(query)));
    document.getElementById("recordCount").textContent = filtered.length + " of " + customers.length + " customers";
    table.replaceChildren();
    if (!filtered.length) emptyRow(table, 5, query ? "No customers match your search." : "No customers yet. Select Add customer to begin.");
    for (const customer of filtered) {
        const row = table.insertRow();
        customerCell(row, customer);
        for (const value of [customer.email, customer.phone, customer.address]) row.insertCell().textContent = value || "—";
        deleteButton(row, customer.name, async () => {
            await api.delete(`/customers/${encodeURIComponent(customer.id)}`);
            showMessage("Customer deleted.");
            await loadCustomers();
        });
    }
}

async function loadCustomers() {
    customers = (await api.get("/customers")).sort((a, b) => b.id - a.id);
    renderCustomers();
}

document.getElementById("addCustomer").addEventListener("click", () => openForm("customerDialog"));
search.addEventListener("input", renderCustomers);
form.addEventListener("submit", async event => {
    event.preventDefault();
    const button = form.querySelector("[type=submit]");
    button.disabled = true;
    try {
        const customer = Object.fromEntries(new FormData(form));
        Object.keys(customer).forEach(key => customer[key] = customer[key].trim());
        await api.post("/customers", customer);
        form.reset();
        document.getElementById("customerDialog").close();
        showMessage("Customer saved successfully.");
        await loadCustomers();
    } catch (error) {
        showMessage(error.message, "error", document.getElementById("customerDialog").open ? "formMessage" : "pageMessage");
    } finally { button.disabled = false; }
});

async function start() {
    await initializeWorkspace();
    await loadCustomers();
    if (new URLSearchParams(location.search).get("new") === "1") {
        history.replaceState(null, "", location.pathname);
        openForm("customerDialog");
    }
}
start().catch(error => {
    showMessage(error.message, "error");
    document.getElementById("recordCount").textContent = "Unavailable";
    table.replaceChildren();
    emptyRow(table, 5, "Could not load customers. Refresh to try again.");
});
