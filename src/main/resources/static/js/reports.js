import { $, icon, esc, toast } from "./core.js";

import { api, download } from "./api.js";

import { title } from "./app.js";

import { dashboard } from "./dashboard.js";

async function reports() {
  const data = await api("reports/dashboard");
  const defs = [
    [
      "customers",
      "Customer register",
      "Customer identity, relationship type, risk, and status.",
    ],
    [
      "complaints",
      "Complaint register",
      "Complaint ownership, priority, due dates, and progress.",
    ],
    [
      "service-requests",
      "Service request register",
      "Request types, assigned officers, and completion status.",
    ],
    [
      "officer-performance",
      "Officer performance",
      "Assigned case volumes and completed tasks by officer.",
    ],
  ];
  $("#content").innerHTML =
    title(
      "Reports",
      "Review your customer portfolio and service operations.",
      '<button id="print">' + icon("reports") + " Print overview</button>",
      "Insights",
    ) +
    `<div class="reports">${defs.map(([r, t, d]) => `<div class="panel report-card"><div class="report-icon">${icon("reports")}</div><h2>${t}</h2><p>${d}</p><button data-report="${r}">${icon("download")} Download CSV</button></div>`).join("")}</div><div class="panel report-performance"><div class="panel-header"><h2>Officer workload & completion</h2></div><div class="table-wrap"><table><thead><tr><th>Officer</th><th>Complaints assigned</th><th>Requests assigned</th><th>Tasks completed</th></tr></thead><tbody>${data.officerPerformance.map((row) => `<tr>${row.map((v) => `<td>${esc(v)}</td>`).join("")}</tr>`).join("")}</tbody></table></div></div>`;
  document
    .querySelectorAll("[data-report]")
    .forEach((b) => (b.onclick = () => downloadReport(b.dataset.report)));
  $("#print").onclick = () => window.print();
}

async function downloadReport(route) {
  try {
    await download(`reports/${route}.csv`, `bankcrm-${route}.csv`);
  } catch (e) {
    toast(e.message);
  }
}

export { reports, downloadReport };
