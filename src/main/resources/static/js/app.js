import { workRoutes, isWorker } from "./work.js";
import { changePassword } from "./password.js";
import {
  $,
  app,
  state,
  icon,
  esc,
  human,
  initials,
  date,
  today,
  can,
  toast,
  clearSession,
} from "./core.js";

import { api } from "./api.js";

import { names } from "./meta.js";

import { login } from "./auth.js";

import { list } from "./table.js";

import { dashboard } from "./dashboard.js";

import { profile } from "./profile.js";

import { reports } from "./reports.js";

import { notifications } from "./notifications.js";

async function allPages(route) {
  let result = [],
    page = 0;
  while (true) {
    const data = await api(
      `${route}${route.includes("?") ? "&" : "?"}size=100&page=${page++}`,
    );
    result.push(...data.content);
    if (data.last) break;
  }
  return result;
}

async function lookups() {
  const [customers, branches, departments, officers, formOptions] = await Promise.all([
    allPages("customers"),
    allPages("branches"),
    allPages("departments"),
    api("lookups/officers"),
    api("lookups/form-options"),
  ]);
  state.lookups = { customers, branches, departments, officers, formOptions };
}

async function initialize() {
  state.me = await api("auth/me");
  if (state.me.user.passwordChangeRequired) {
    app.innerHTML = '<main class="content"><h1>Set your own password</h1><p>Change your temporary password to unlock the workspace.</p><button id="required-password">Change password</button><button id="required-logout">Sign out</button></main>';
    $("#required-password").onclick = () => changePassword(true);
    $("#required-logout").onclick = async () => { await api("auth/logout", {method:"POST"}); clearSession(); login(); };
    changePassword(true);
    return;
  }
  await lookups();
  shell();
  await navigate();
}

function shell() {
  const groups = [
    [
      "Workspace",
      [
        ["dashboard", "dashboard"],
        ["customers", "customers"],
        ["accounts", "accounts"],
        ["interactions", "interactions"],
      ],
    ],
    [
      "Service desk",
      [
        ["complaints", "complaints"],
        ["service-requests", "requests"],
        ["tasks", "tasks"],
        ["notifications", "tasks"],
      ],
    ],
    [
      "Management",
      [
        ["reports", "reports"],
        ...(can("AUDIT_VIEW") ? [["audit-logs", "audit"]] : []),
        ...(can("USER_MANAGE") ? [["users", "customers"]] : []),
        ...(can("ORG_MANAGE")
          ? [
              ["branches", "bank"],
              ["departments", "bank"],
            ]
          : []),
      ],
    ],
  ];

  app.innerHTML = `<aside class="sidebar"><div class="brand"><span class="brand-mark">${icon("bank")}</span><div>BankCRM<small>RELATIONSHIP WORKSPACE</small></div></div><nav class="nav" aria-label="Main navigation">${groups.map(([title, items]) => `<div class="nav-group">${title.toUpperCase()}</div>${items.map(([r, i]) => `<a href="#${r}" data-nav="${r}">${icon(i)}${esc(names[r])}</a>`).join("")}`).join("")}</nav><div class="sidebar-bottom"><div class="environment"><strong>${icon("audit").replace("<svg", '<svg class="tiny"')} Secure employee workspace</strong>Role: ${esc(human(state.me.user.role))}</div></div></aside><main class="main"><header class="topbar"><button class="ghost mobile-menu" id="menu" aria-label="Toggle navigation">${icon("menu")}</button><div class="breadcrumb"><span>Workspace</span><span>/</span><b id="crumb">Overview</b></div><div class="date-chip">${icon("calendar")}${date(today())}</div><div class="userbox"><span class="avatar">${esc(initials(state.me.user.name))}</span><div class="user-name">${esc(state.me.user.name)}<small>${esc(human(state.me.user.role))}</small></div><button class="small" id="change-password" type="button">Change password</button><button class="ghost" id="logout" aria-label="Sign out" title="Sign out">${icon("logout")}</button></div></header><section class="content" id="content" aria-live="polite"></section></main>`;

  $("#change-password").onclick = changePassword;
  $("#logout").onclick = async () => {
    try {
      await api("auth/logout", { method: "POST" });
      clearSession();
      login();
    } catch (e) {
      toast(e.message);
    }
  };

  $("#menu").onclick = () => $(".sidebar").classList.toggle("open");
}

function title(
  heading,
  sub,
  actions = "",
  eyebrow = "Customer relationship management",
) {
  return `<div class="page-title"><div><div class="eyebrow">${esc(eyebrow)}</div><h1>${esc(heading)}</h1><p>${esc(sub)}</p></div><div class="actions">${actions}</div></div>`;
}

let navVersion = 0;

async function navigate() {
  if (!state.me || state.me.user.passwordChangeRequired) return;
  const version = ++navVersion;
  const raw =
    location.hash.slice(1) || document.body.dataset.page || "dashboard";
  const [route, id] = raw.split("/");

  if (!names[route]) {
    location.hash = "dashboard";
    return;
  }

  state.route = route;
  state.page = 0;
  state.search = "";
  state.status = "";
  state.mine = workRoutes.includes(route) && isWorker();
  state.profile = null;

  document
    .querySelectorAll("[data-nav]")
    .forEach((el) => el.classList.toggle("active", el.dataset.nav === route));
  $(".sidebar").classList.remove("open");
  $("#crumb").textContent = names[route];

  $("#content").innerHTML = '<div class="boot">Loading workspace…</div>';

  try {
    if (route === "dashboard") await dashboard();
    else if (route === "reports") await reports();
    else if (route === "notifications") await notifications();
    else if (route === "customers" && id) await profile(Number(id));
    else await list();
  } catch (e) {
    if (version === navVersion && state.me)
      $("#content").innerHTML =
        `<div class="panel error-state">${esc(e.message)}<br><button id="retry">Try again</button></div>`;
    $("#retry")?.addEventListener("click", navigate);
  }
}

export { allPages, lookups, initialize, shell, title, navigate };
