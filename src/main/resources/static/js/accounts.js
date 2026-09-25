import { api } from "./api.js";
import { initializeWorkspace, showMessage, emptyRow, deleteButton, openForm } from "./ui.js";

const form = document.getElementById("accountForm");
const table = document.getElementById("accountTableBody");
const search = document.getElementById("accountSearch");
const type = document.getElementById("typeFilter");
const customers = document.getElementById("accountCustomerId");
let accounts = [];

function renderAccounts() {
    const query = search.value.trim().toLowerCase();
    const filtered = accounts.filter(account => (!type.value || account.accountType === type.value) && [account.accountNumber, account.customer?.name].some(value => String(value || "").toLowerCase().includes(query)));
    document.getElementById("recordCount").textContent = filtered.length + " of " + accounts.length + " accounts";
    table.replaceChildren();
    if (!filtered.length) emptyRow(table, 5, query || type.value ? "No accounts match these filters." : "No account records yet. Add a customer, then link an account.");
    for (const account of filtered) {
        const row = table.insertRow();
        row.insertCell().textContent = account.accountNumber;
        row.insertCell().textContent = account.customer?.name || "—";
        const badge = document.createElement("span");
        badge.className = "badge" + (account.accountType === "Current" ? " current" : "");
        badge.textContent = account.accountType;
        row.insertCell().append(badge);
        row.insertCell().textContent = Number(account.balance).toLocaleString("en-BD", { minimumFractionDigits: 2, maximumFractionDigits: 2 });
        deleteButton(row, "account " + account.accountNumber, async () => {
            await api.delete(`/accounts/${encodeURIComponent(account.id)}`);
            showMessage("Account record deleted.");
            await loadAccounts();
        });
    }
}

async function loadAccounts() {
    accounts = (await api.get("/accounts")).sort((a, b) => b.id - a.id);
    renderAccounts();
}

async function loadCustomers() {
    const records = await api.get("/customers");
    customers.replaceChildren(new Option("Select a customer", ""));
    records.forEach(customer => customers.add(new Option(`${customer.name} · #${customer.id}`, customer.id)));
    return records.length;
}

async function addAccount() {
    try {
        if (!await loadCustomers()) {
            showMessage("Add a customer on the Customers page before creating an account.", "error");
            return;
        }
        openForm("accountDialog");
    } catch (error) { showMessage(error.message, "error"); }
}

document.getElementById("addAccount").addEventListener("click", addAccount);
search.addEventListener("input", renderAccounts);
type.addEventListener("change", renderAccounts);
form.addEventListener("submit", async event => {
    event.preventDefault();
    const button = form.querySelector("[type=submit]");
    button.disabled = true;
    try {
        await api.post(`/accounts/customer/${encodeURIComponent(customers.value)}`, {
            accountNumber: document.getElementById("accountNumber").value.trim(),
            accountType: document.getElementById("accountType").value,
            balance: Number(document.getElementById("balance").value)
        });
        form.reset();
        document.getElementById("accountDialog").close();
        showMessage("Account record saved successfully.");
        await loadAccounts();
    } catch (error) {
        showMessage(error.message, "error", document.getElementById("accountDialog").open ? "formMessage" : "pageMessage");
    } finally { button.disabled = false; }
});

async function start() {
    await initializeWorkspace();
    await loadAccounts();
    if (new URLSearchParams(location.search).get("new") === "1") {
        history.replaceState(null, "", location.pathname);
        await addAccount();
    }
}
start().catch(error => {
    showMessage(error.message, "error");
    document.getElementById("recordCount").textContent = "Unavailable";
    table.replaceChildren();
    emptyRow(table, 5, "Could not load accounts. Refresh to try again.");
});
