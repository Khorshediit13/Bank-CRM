import { isWorker } from "./work.js";
import { $, icon, esc, human, date, can, badge, state } from "./core.js";

import { api } from "./api.js";


import { title } from "./app.js";

import { customerName, renderTable, bindEdits } from "./table.js";

import { edit } from "./forms.js";

import { reports } from "./reports.js";

async function dashboard() {
  const [summary, tasks, customers] = await Promise.all([
    api("reports/dashboard"),
    api("tasks?size=100" + (isWorker() ? "&mine=true" : "")),
    api("customers?size=5"),
  ]);

  const pending = tasks.content
    .filter((t) => t.status !== "DONE")
    .sort((a, b) => a.dueDate.localeCompare(b.dueDate))
    .slice(0, 4);

  const stats = [
    ["Total accounts", summary.accounts, "accounts", "Linked account records"],
    [
      "Total interactions",
      summary.interactions,
      "interactions",
      "Recorded customer contact",
    ],
    [
      "Recorded activities",
      summary.activities,
      "audit",
      "Audited workspace events",
    ],
    [
      "Total customers",
      summary.customers,
      "customers",
      "Customer relationships",
    ],
    [
      "Open complaints",
      summary.openComplaints,
      "complaints",
      "Awaiting resolution",
    ],
    [
      "Service requests",
      summary.openRequests,
      "requests",
      "In the service queue",
    ],
    [
      "Pending follow-ups",
      summary.pendingTasks,
      "tasks",
      `${summary.overdueTasks} overdue tasks`,
    ],
  ];

  $("#content").innerHTML =
    title(
      "Your workspace at a glance",
      "A clear view of customers, service priorities, and the work ahead.",
      `${can("CUSTOMER_CREATE") ? `<button class="primary" id="new-customer">${icon("plus")} Add customer</button>` : ""}`,
      "Overview",
    ) +
    `<div class="stats">${stats.map(([label, value, i, note]) => `<div class="stat"><div class="stat-top"><span>${label}</span><span class="stat-icon">${icon(i)}</span></div><div class="stat-value">${Number(value).toLocaleString()}</div><div class="stat-footer"><span class="dot"></span>${note}</div></div>`).join("")}</div><div class="dashboard-grid"><div class="panel"><div class="panel-header"><div><h2>${isWorker() ? "My assigned follow-ups" : "Upcoming follow-ups"} <span class="count-pill">${summary.pendingTasks}</span></h2><p>Prioritized by due date</p></div><a class="text-button small" href="#tasks">View all ↗</a></div>${pending.length ? pending.map((t) => `<div class="task-row"><span class="circle"></span><div class="task-content"><h3><button class="text-button" data-edit="${t.id}" data-module="tasks">${esc(t.subject)}</button></h3><p>${esc(customerName(t.customerId))} &nbsp; · &nbsp; ${date(t.dueDate)}</p></div>${badge(t.priority)}</div>`).join("") : '<div class="empty">All caught up. No pending follow-ups.</div>'}</div><div class="panel"><div class="panel-header"><div><h2>Complaint overview</h2><p>Current status distribution</p></div>${icon("complaints")}</div><div class="panel-body">${state.lookups.formOptions.complaint
      .map((status) => {
        const count =
            summary.complaintStatuses.find((r) => r[0] === status)?.[1] || 0,
          total = summary.complaintStatuses.reduce((s, r) => s + r[1], 0);
        return `<div class="chart-row"><div class="chart-label"><span>${human(status)}</span><strong>${count}</strong></div><progress max="${Math.max(1, total)}" value="${count}" aria-label="${human(status)} complaints">${count}</progress></div>`;
      })
      .join(
        "",
      )}<div class="chart-summary">${icon("audit")}Every status change is recorded in the audit trail.</div></div></div></div><div class="panel"><div class="panel-header"><div><h2>Recently added customers</h2><p>New relationships in your workspace</p></div><a class="text-button small" href="#customers">All customers ↗</a></div>${renderTable(customers.content, "customers", true)}</div>`;

  $("#new-customer")?.addEventListener("click", () => edit("customers"));
  bindEdits();
}

export { dashboard };
