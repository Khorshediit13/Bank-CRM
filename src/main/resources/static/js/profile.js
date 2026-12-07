import {
  $,
  dialog,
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

import { api, download } from "./api.js";

import { meta } from "./meta.js";

import { allPages, lookups, title } from "./app.js";

import { cell, bindEdits } from "./table.js";

import { edit } from "./forms.js";

async function profile(id) {
  const c = await api("customers/" + id);
  state.profile = c;

  $("#content").innerHTML =
    title(
      c.name,
      `Customer profile · ${c.cif}`,
      `<button id="back-customers">${icon("back")} Customers</button>${can("CUSTOMER_UPDATE") ? `<button class="primary" id="edit-customer">${icon("edit")} Edit profile</button>` : ""}`,
      "Customer relationships",
    ) +
    `<div class="profile-grid"><div class="panel"><div class="profile-card"><div class="avatar">${esc(initials(c.name))}</div><h2>${esc(c.name)}</h2><div class="actions">${badge(c.status)}${badge(c.riskCategory)}</div><div class="profile-details">${[
      ["CIF", c.cif],
      ["Customer type", human(c.customerType)],
      ["Branch", state.lookups.branches.find((b) => b.id === c.branchId)?.name],
      ["Mobile", c.mobile],
      ["Email", c.email],
      ["NID / passport", c.identityNumber],
      ["Date of birth", date(c.dateOfBirth)],
      ["Gender", human(c.gender)],
      ["Occupation", c.occupation],
      ["Address", c.address],
    ]
      .map(([l, v]) => `<div><small>${l}</small>${esc(v || "—")}</div>`)
      .join(
        "",
      )}</div>${can("CUSTOMER_DELETE") ? '<button class="danger small" id="delete-customer">Delete customer</button>' : ""}</div></div><div><div class="tabs" role="tablist" aria-label="Customer records">${["accounts", "interactions", "complaints", "service-requests", "tasks", "addresses", "documents", "activity"].map((k) => `<button role="tab" data-tab="${k}" class="${state.tab === k ? "active" : ""}" aria-selected="${state.tab === k}">${esc(k === "documents" ? "Documents" : k === "activity" ? "Activity" : meta[k].title)}</button>`).join("")}</div><div id="profile-records" class="panel"></div></div></div>`;

  $("#back-customers").onclick = () => (location.hash = "customers");
  $("#edit-customer")?.addEventListener("click", () => edit("customers", id));

  $("#delete-customer")?.addEventListener("click", () => deleteCustomer(c));

  document.querySelectorAll("[data-tab]").forEach(
    (b) =>
      (b.onclick = () => {
        state.tab = b.dataset.tab;
        document.querySelectorAll("[data-tab]").forEach((x) => {
          x.classList.toggle("active", x === b);
          x.setAttribute("aria-selected", String(x === b));
        });
        profileRecords().catch((e) => toast(e.message));
      }),
  );
  await profileRecords();
}

async function profileRecords() {
  const tab = state.tab,
    id = state.profile.id;
  const panel = $("#profile-records");
  panel.innerHTML = '<div class="empty">Loading records…</div>';

  if (tab === "documents") {
    const records = await api("documents?customerId=" + id);
    panel.innerHTML = `<div class="panel-header"><h2>Customer documents</h2></div><div class="panel-body">${can("DOCUMENT_MANAGE") ? `<form id="upload-form"><label>Upload PDF, PNG or JPEG · up to 5 MB<input type="file" name="file" accept="application/pdf,image/png,image/jpeg" required></label><p class="hint">Documents are available only to signed-in employees.</p><button type="submit" class="primary small">Upload document</button></form>` : ""}</div>${records.map((d) => `<div class="profile-record"><div><h3>${esc(d.name)}</h3><p>${(d.size / 1024).toFixed(1)} KB · ${date(d.createdAt)} · ${esc(d.uploadedBy)}</p></div><button data-document="${d.id}" class="text-button">Download</button></div>`).join("") || '<div class="empty">No documents uploaded yet.</div>'}`;

    document.querySelectorAll("[data-document]").forEach(
      (b) =>
        (b.onclick = async () => {
          try {
            const doc = records.find(
              (d) => String(d.id) === b.dataset.document,
            );
            await download(`documents/${doc.id}/download`, doc.name);
          } catch (e) {
            toast(e.message);
          }
        }),
    );
    $("#upload-form")?.addEventListener("submit", async (e) => {
      e.preventDefault();
      let btn = e.target.querySelector("button");
      btn.disabled = true;
      try {
        let data = new FormData(e.target);
        data.append("customerId", id);
        await api("documents", { method: "POST", body: data });
        toast("Document uploaded");
        await profileRecords();
      } catch (e) {
        toast(e.message);
        btn.disabled = false;
      }
    });
    return;
  }

  if (tab === "activity") {
    const records = await allPages(`customers/${id}/activity`);
    panel.innerHTML =
      '<div class="panel-header"><h2>Customer activity history</h2></div>' +
      records
        .map(
          (r) =>
            `<div class="profile-record"><div><h3>${esc(r.action)} · ${esc(r.module)}</h3><p>${esc(r.actor)} · ${date(r.createdAt)}</p><p>Before: ${esc(r.oldValue || "—")}<br>After: ${esc(r.newValue || "—")}</p></div></div>`,
        )
        .join("");
    if (!records.length)
      panel.innerHTML += '<div class="empty">No recorded activity yet.</div>';
    return;
  }

  const records = await allPages(`${tab}?customerId=${id}`);

  panel.innerHTML = `<div class="panel-header"><h2>${meta[tab].title}</h2>${can(meta[tab].create) ? '<button class="primary small" id="add-linked">' + icon("plus") + " Add " + meta[tab].singular + "</button>" : ""}</div>${records.length ? records.map((r) => `<div class="profile-record"><div><h3>${esc(r.subject || r.accountNumber || r.addressType)}</h3><p>${tab === "accounts" ? `${esc(human(r.accountType))} · ${cell(r, "balance")}` : esc(r.description || r.addressLine || human(r.requestType || r.interactionType || ""))}<br>${date(r.dueDate || r.interactionDate || r.openingDate)}</p></div><div class="actions">${badge(r.status)}<button class="small" data-edit="${r.id}" data-module="${tab}">${can(meta[tab].edit) ? "Manage" : "Details"}</button></div></div>`).join("") : '<div class="empty">No linked records yet.</div>'}`;

  $("#add-linked")?.addEventListener("click", () => edit(tab));
  bindEdits();
}

function deleteCustomer(c) {
  dialog.innerHTML = `<div class="dialog-header"><h2 id="dialog-title">Delete customer?</h2></div><div class="panel-body"><p>This permanently removes ${esc(c.name)}. Customers with linked accounts or CRM records cannot be deleted; set their status to inactive instead.</p><div class="form-error" id="delete-error" role="alert"></div></div><div class="dialog-footer"><button id="cancel-delete">Cancel</button><button class="danger" id="confirm-delete">Delete customer</button></div>`;
  dialog.showModal();
  $("#cancel-delete").onclick = () => dialog.close();
  $("#confirm-delete").onclick = async () => {
    try {
      await api("customers/" + c.id, { method: "DELETE" });
      dialog.close();
      await lookups();
      location.hash = "customers";
      toast("Customer deleted");
    } catch (e) {
      $("#delete-error").textContent = e.message;
      $("#delete-error").classList.add("visible");
    }
  };
}

export { profile, profileRecords, deleteCustomer };
