import { edit } from "./forms.js";
import { workRoutes } from "./work.js";
import { $, esc, date, state, toast } from "./core.js";

import { api } from "./api.js";

import { title, allPages } from "./app.js";

async function notifications() {
  const records = await allPages("notifications");
  if (state.route !== "notifications" || !state.me) return;

  $("#content").innerHTML =
    title(
      "Notifications",
      "Assignments and completed work awaiting review. Use Refresh to load updates.",
      '<button id="refresh-notifications">Refresh</button>',
    ) +
    '<div class="panel">' +
    (records
      .map(
        (n) =>
          `<div class="profile-record"><div><h3>${esc(n.message)}</h3><p>${date(n.createdAt)}</p></div>${workRoutes.includes(n.module) ? `<button data-open-work="${n.recordId}" data-work-module="${esc(n.module)}">Open work</button>` : ""}${n.readAt ? '<span class="badge green">Read</span>' : `<button data-read="${n.id}">Mark read</button>`}</div>`,
      )
      .join("") ||
      '<div class="empty">No notifications yet. Managers receive a completion notice after work is saved as Resolved, Completed, or Done.</div>') +
    "</div>";

  $("#refresh-notifications").onclick = async (event) => {
    const button = event.currentTarget;
    button.disabled = true;
    try {
      await notifications();
    } catch (error) {
      toast(error.message);
    } finally {
      button.disabled = false;
    }
  };

  document
    .querySelectorAll("[data-open-work]")
    .forEach(
      (b) =>
        (b.onclick = () =>
          edit(b.dataset.workModule, Number(b.dataset.openWork))),
    );
  document.querySelectorAll("[data-read]").forEach(
    (b) =>
      (b.onclick = async () => {
        try {
          await api(`notifications/${b.dataset.read}/read`, { method: "POST" });
          await notifications();
        } catch (e) {
          toast(e.message);
        }
      }),
  );
}

export { notifications };
