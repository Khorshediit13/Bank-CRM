import { api } from "./api.js";
import { initializeWorkspace, showMessage, customerCell, emptyRow } from "./ui.js";

async function loadDashboard() {
    await initializeWorkspace();
    const [customers, accounts] = await Promise.all([api.get("/customers"), api.get("/accounts")]);
    document.getElementById("customerCount").textContent = customers.length;
    document.getElementById("accountCount").textContent = accounts.length;
    document.getElementById("savingsCount").textContent = accounts.filter(account => account.accountType === "Savings").length;
    document.getElementById("currentCount").textContent = accounts.filter(account => account.accountType === "Current").length;
    const table = document.getElementById("recentCustomers");
    table.replaceChildren();
    const latest = [...customers].sort((a, b) => b.id - a.id).slice(0, 5);
    if (!latest.length) emptyRow(table, 3, "No customers yet. Add your first customer to begin.");
    for (const customer of latest) {
        const row = table.insertRow();
        customerCell(row, customer);
        row.insertCell().textContent = customer.email;
        row.insertCell().textContent = customer.phone;
    }
}
loadDashboard().catch(error => {
    showMessage(error.message, "error");
    const table = document.getElementById("recentCustomers");
    table.replaceChildren();
    emptyRow(table, 3, "Customer records could not be loaded. Refresh to try again.");
});
