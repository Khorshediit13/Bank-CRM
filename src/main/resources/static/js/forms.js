import { canManageWork, isWorkManager, workRoutes } from "./work.js";
import {
  $,
  dialog,
  state,
  icon,
  esc,
  human,
  date,
  today,
  can,
  toast,
} from "./core.js";

import { api } from "./api.js";


import { meta } from "./meta.js";

import { lookups, title } from "./app.js";

import { list } from "./table.js";

import { dashboard } from "./dashboard.js";

import { profile } from "./profile.js";

function defaults(route) {
  const value = {
    status: state.lookups.formOptions[meta[route].fields?.find((f) => f.name === "status")?.options]?.[0],
    priority: "NORMAL",
    riskCategory: "LOW",
    customerType: "INDIVIDUAL",
    currency: "BDT",
    balance: "0.00",
    branchId: state.me.user.branchId,
    interactionDate: today(),
    openingDate: today(),
    dueDate: today(),
    employeeId: state.me.user.id,
  };
  if (route === "complaints" || route === "service-requests")
    value.reference =
      (route === "complaints" ? "CMP-" : "SR-") +
      Date.now().toString(36).toUpperCase();
  if (state.profile) value.customerId = state.profile.id;
  return value;
}

async function edit(route, id) {
  try {
    await lookups();
    const m = meta[route],
      row = id ? await api(`${route}/${id}`) : defaults(route),
      writable = id ? can(m.edit) && canManageWork(route, row) : can(m.create);

    if (!m.fields) {
      showDetails(m, row);
      return;
    }

    const workflow = {
      complaints: state.lookups.formOptions.complaint,
      "service-requests": state.lookups.formOptions.request,
      tasks: state.lookups.formOptions.task,
    }[route];

    dialog.innerHTML = `<div class="dialog-header"><h2 id="dialog-title">${writable ? (id ? "Manage" : "Add") : "View"} ${m.singular}</h2><button class="ghost close-dialog" aria-label="Close dialog">${icon("close")}</button></div><form id="record-form"><div class="form-body">${m.fields
      .map((field) => {
        if (!writable && field.name === "password") return "";
        let value = row[field.name] ?? "",
          opts = field.options ? state.lookups.formOptions[field.options] : null;

        if (field.name === "status" && workflow) {
          opts = id
            ? workflow.filter(
                (s, i) =>
                  s === row.status || i === workflow.indexOf(row.status) + 1,
              )
            : [workflow[0]];
          if (!isWorkManager())
            opts = opts.filter(
              (s) => s !== "CLOSED" || row.status === "CLOSED",
            );
        }

        if (
          ["branch", "department", "officer", "customer"].includes(field.type)
        ) {
          const key = {
            branch: "branches",
            department: "departments",
            officer: "officers",
            customer: "customers",
          }[field.type];
          opts = state.lookups[key].map((r) => [
            r.id,
            field.type === "customer"
              ? `${r.name} · ${r.cif}`
              : field.type === "officer"
                ? `${r.name} · ${r.username || ""} · ${human(r.role || "")}`
                : r.name,
          ]);
        }

        let attrs = `name="${field.name}" ${field.required ? "required" : ""} ${!writable || (id && field.name === "assignedOfficerId" && !isWorkManager()) ? "disabled" : ""}`;

        let control = opts
          ? `<select ${attrs}>${!field.required || !value ? '<option value="">Select…</option>' : ""}${opts
              .map((v) => {
                let [val, label] = Array.isArray(v) ? v : [v, human(v)];
                return `<option value="${esc(val)}" ${String(val) === String(value) ? "selected" : ""}>${esc(label)}</option>`;
              })
              .join("")}</select>`
          : field.type === "textarea"
            ? `<textarea ${attrs} maxlength="4000">${esc(value)}</textarea>`
            : `<input ${attrs} type="${field.type}" value="${esc(value)}" ${field.type === "number" ? 'min="0" step="0.01"' : field.type === "password" ? 'minlength="6" maxlength="72" autocomplete="new-password"' : 'maxlength="255"'}>`;

        if (field.name === "password") {
          return `<label>${field.label}${control}</label><div><button type="button" id="generate-password">Generate temporary password</button> <button type="button" id="toggle-password" aria-pressed="false">Show password</button></div>`;
        }
        return `<label class="${field.type === "textarea" ? "span-2" : ""}">${field.label}${field.required ? " *" : ""}${control}</label>`;
      })
      .join(
        "",
      )}${workflow ? `<p class="hint span-2">${workflow.map(human).join(" → ")}. Assign an active officer before advancing. Only the assigned officer or a manager can update this work. A manager reviews and closes complaints/requests. Record resolution or completion notes before finishing. Writing notes alone does not complete the work: select Resolved (complaint), Completed (request), or Done (task), then save to notify managers.</p>` : ""}${workRoutes.includes(route) && state.lookups.officers.length < 2 ? '<p class="hint span-2">Only one eligible officer is available. An administrator can add ACTIVE employees in Employees &amp; users. Auditors cannot receive operational work.</p>' : ""}${route === "users" ? '<p class="hint span-2">Generate or enter a temporary password to create an account or reset access. It expires after 24 hours and must be changed at first sign-in. Leave blank to keep an existing password.</p>' : ""}<div class="form-error" role="alert" id="form-error"></div></div><div class="dialog-footer"><button type="button" class="close-dialog">${writable ? "Cancel" : "Close"}</button>${writable ? '<button class="primary" type="submit">Save changes</button>' : ""}</div></form>`;

    dialog
      .querySelectorAll(".close-dialog")
      .forEach((b) => (b.onclick = () => dialog.close()));
    dialog.showModal();

    if (route === "users" && writable) {
      const password = dialog.querySelector('[name="password"]');
      const toggle = $("#toggle-password");
      toggle.onclick = () => {
        const reveal = password.type === "password";
        password.type = reveal ? "text" : "password";
        toggle.textContent = reveal ? "Hide password" : "Show password";
        toggle.setAttribute("aria-pressed", String(reveal));
      };
      $("#generate-password").onclick = () => {
        const random = crypto.getRandomValues(new Uint8Array(24));
        password.value = btoa(String.fromCharCode(...random))
          .replaceAll("+", "-").replaceAll("/", "_");
        if (password.type === "password") toggle.click();
        password.focus();
        password.select();
      };
    }

    $("#record-form").onsubmit = async (e) => {
      e.preventDefault();
      const button = e.target.querySelector("[type=submit]");
      button.disabled = true;
      try {
        let input = Object.fromEntries(new FormData(e.target));
        if (id && workRoutes.includes(route) && !isWorkManager())
          input.assignedOfficerId = row.assignedOfficerId;
        m.fields.forEach((field) => {
          if (
            ["branch", "department", "officer", "customer"].includes(field.type)
          )
            input[field.name] = input[field.name]
              ? Number(input[field.name])
              : null;
          else if (field.type === "date")
            input[field.name] = input[field.name] || null;
        });
        if (id) input.version = row.version;
        const saved = await api(route + (id ? "/" + id : ""), {
          method: id ? "PUT" : "POST",
          body: JSON.stringify(input),
        });
        if (route === "users" && input.password) {
          e.target.elements.password.value = "";
        }
        dialog.close();
        toast(
          workRoutes.includes(route)
            ? `${human(m.singular)} saved — ${human(saved.status)}${["RESOLVED", "COMPLETED", "DONE"].includes(saved.status) && saved.status !== row.status ? ". Managers notified for review." : ""}`
            : `${human(m.singular)} saved`,
        );
        await lookups();
        await refreshCurrent();
      } catch (e) {
        $("#form-error").textContent = e.message;
        $("#form-error").classList.add("visible");
      } finally {
        button.disabled = false;
      }
    };
  } catch (e) {
    toast(e.message);
  }
}

function showDetails(m, row) {
  dialog.innerHTML = `<div class="dialog-header"><h2 id="dialog-title">${esc(human(m.singular))}</h2><button class="ghost close-dialog" aria-label="Close">${icon("close")}</button></div><div class="form-body">${Object.entries(
    row,
  )
    .map(
      ([k, v]) =>
        `<div><label>${esc(human(k.replace(/([A-Z])/g, " $1")))}</label><p>${esc(v ?? "—")}</p></div>`,
    )
    .join("")}</div>`;
  dialog.querySelector(".close-dialog").onclick = () => dialog.close();
  dialog.showModal();
}

async function refreshCurrent() {
  if (state.profile) await profile(state.profile.id);
  else if (state.route === "dashboard") await dashboard();
  else if (state.route === "notifications")
    await (await import("./notifications.js")).notifications();
  else await list();
}

export { defaults, edit, showDetails, refreshCurrent };
