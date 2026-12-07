import { workRoutes, canManageWork } from "./work.js";
import {
  $,
  state,
  icon,
  esc,
  human,
  initials,
  date,
  can,
  badge,
  toast,
} from "./core.js";

import { api } from "./api.js";


import { meta } from "./meta.js";

import { lookups, title } from "./app.js";

import { edit } from "./forms.js";

import { profile } from "./profile.js";

import { downloadReport } from "./reports.js";

function customerName(id) {
  return (
    state.lookups.customers.find((c) => c.id === id)?.name || `Customer #${id}`
  );
}

function cell(row, key) {
  const val = row[key];
  if (val == null || val === "") return '<span class="muted">—</span>';

  if (["status", "priority", "riskCategory"].includes(key)) return badge(val);

  if (key === "name" && row.cif)
    return `<div class="customer-cell"><span class="avatar">${esc(initials(val))}</span><div><strong>${esc(val)}</strong><small>${esc(human(row.customerType))}</small></div></div>`;

  if (key === "customerId") return esc(customerName(val));

  if (key === "branchId")
    return esc(state.lookups.branches.find((b) => b.id === val)?.name || val);

  if (["assignedOfficerId", "employeeId"].includes(key))
    return esc(state.lookups.officers.find((u) => u.id === val)?.name || val);

  if (key === "balance")
    return `<span class="mono">${esc(row.currency)} ${Number(val).toLocaleString("en-BD", { minimumFractionDigits: 2, maximumFractionDigits: 2 })}</span>`;

  if (/Date$|At$|lastLogin/.test(key)) return esc(date(val));

  if (
    [
      "role",
      "customerType",
      "accountType",
      "interactionType",
      "requestType",
    ].includes(key)
  )
    return esc(human(val));

  return esc(val);
}

function renderTable(rows, route, compact = false) {
  const m = meta[route];
  const columns = compact
    ? m.columns.filter(([k]) =>
        ["name", "cif", "branchId", "riskCategory", "status"].includes(k),
      )
    : m.columns;

  return `<div class="table-wrap"><table><thead><tr>${columns.map(([, label]) => `<th>${label}</th>`).join("")}<th><span class="muted">Action</span></th></tr></thead><tbody>${rows.length ? rows.map((row) => `<tr>${columns.map(([key]) => `<td>${cell(row, key)}</td>`).join("")}<td>${route === "customers" ? `<a class="text-button" href="#customers/${row.id}" aria-label="View ${esc(row.name)}">View profile ↗</a>` : `<button class="text-button" data-edit="${row.id}" data-module="${route}">${can(m.edit) && canManageWork(route, row) ? "Manage" : "Details"} ${icon("arrow")}</button>`}</td></tr>`).join("") : `<tr><td colspan="${columns.length + 1}"><div class="empty"><strong>No ${esc(m.title.toLowerCase())} found</strong>Try another search or add a record.</div></td></tr>`}</tbody></table></div>`;
}

function bindEdits() {
  document
    .querySelectorAll("[data-edit]")
    .forEach(
      (b) => (b.onclick = () => edit(b.dataset.module, Number(b.dataset.edit))),
    );
}

async function list() {
  const route = state.route,
    m = meta[route];
  state.list = await api(
    `${route}?search=${encodeURIComponent(state.search)}&status=${encodeURIComponent(state.status)}&page=${state.page}&size=10${workRoutes.includes(route) && state.mine ? "&mine=true" : ""}`,
  );

  const allowed = state.lookups.formOptions[m.fields?.find((x) => x.name === "status")?.options] || [];

  $("#content").innerHTML =
    title(
      m.title,
      m.subtitle,
      `${can("REPORT_VIEW") && ["customers", "complaints", "service-requests"].includes(route) ? `<button id="export">${icon("download")} Export</button>` : ""}${can(m.create) ? `<button class="primary" id="add">${icon("plus")} Add ${m.singular}</button>` : ""}`,
      ["complaints", "service-requests", "tasks"].includes(route)
        ? "Service desk"
        : "Workspace",
    ) +
    `<div class="panel"><div class="toolbar"><form class="search" id="search-form">${icon("search")}<input id="search" aria-label="Search ${esc(m.title)}" placeholder="Search ${esc(m.title.toLowerCase())}…" value="${esc(state.search)}"></form><div class="actions">${workRoutes.includes(route) ? `<select id="work-filter" aria-label="Assigned work">${state.lookups.formOptions.workScope.map(([value, label]) => `<option value="${esc(value)}" ${state.mine === (value === "mine") ? "selected" : ""}>${esc(label)}</option>`).join("")}</select><button id="refresh-work" type="button">Refresh</button>` : ""}${allowed.length ? `<select id="status-filter" aria-label="Filter by status"><option value="">All statuses</option>${allowed.map((v) => `<option value="${v}" ${state.status === v ? "selected" : ""}>${human(v)}</option>`).join("")}</select>` : ""}<span class="muted small">${state.list.totalElements} records</span></div></div>${renderTable(state.list.content, route)}<div class="pagination"><span>${state.list.totalElements ? state.page * 10 + 1 : 0}–${Math.min((state.page + 1) * 10, state.list.totalElements)} of ${state.list.totalElements} records</span><div class="actions"><button class="small" id="prev" ${state.list.first ? "disabled" : ""}>Previous</button><span>Page ${state.page + 1} of ${Math.max(1, state.list.totalPages)}</span><button class="small" id="next" ${state.list.last ? "disabled" : ""}>Next</button></div></div></div>`;

  $("#work-filter")?.addEventListener("change", (e) => {
    state.mine = e.target.value === "mine";
    state.page = 0;
    refreshList();
  });
  $("#refresh-work")?.addEventListener("click", refreshList);
  $("#add")?.addEventListener("click", () => edit(route));
  $("#export")?.addEventListener("click", () => downloadReport(route));

  $("#search-form").onsubmit = (e) => {
    e.preventDefault();
    state.search = $("#search").value;
    state.page = 0;
    refreshList();
  };

  $("#status-filter")?.addEventListener("change", (e) => {
    state.status = e.target.value;
    state.page = 0;
    refreshList();
  });

  $("#prev").onclick = () => {
    state.page--;
    refreshList();
  };
  $("#next").onclick = () => {
    state.page++;
    refreshList();
  };
  bindEdits();
}

async function refreshList() {
  try {
    await list();
  } catch (e) {
    toast(e.message);
  }
}

export { customerName, cell, renderTable, bindEdits, list, refreshList };
