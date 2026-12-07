const $ = (s) => document.querySelector(s),
  app = $("#app"),
  dialog = $("#editor");

const state = {
  me: null,
  csrf: null,
  route: "dashboard",
  page: 0,
  search: "",
  status: "",
  list: null,
  lookups: {},
  profile: null,
  tab: "accounts",
};

const paths = {
  bank: "M3 9l9-6 9 6M4 10h16M6 11v8m6-8v8m6-8v8M3 21h18",
  dashboard: "M3 3h7v7H3zm11 0h7v7h-7zM3 14h7v7H3zm11 0h7v7h-7z",
  customers:
    "M16 21v-2a4 4 0 0 0-4-4H6a4 4 0 0 0-4 4v2m20 0v-2a4 4 0 0 0-3-3.87M9 11a4 4 0 1 0 0-8 4 4 0 0 0 0 8m8-7.87a4 4 0 0 1 0 7.75",
  accounts: "M3 5h18v14H3zM3 10h18M7 15h3",
  interactions:
    "M21 11.5a8.4 8.4 0 0 1-.9 3.8 8.5 8.5 0 0 1-7.6 4.7 8.4 8.4 0 0 1-3.8-.9L3 21l1.9-5.7a8.4 8.4 0 0 1-.9-3.8 8.5 8.5 0 0 1 4.7-7.6 8.4 8.4 0 0 1 3.8-.9h.5a8.5 8.5 0 0 1 8 8v.5z",
  complaints:
    "M12 8v5m0 3h.01M10.3 3.8 1.8 18a2 2 0 0 0 1.7 3h17a2 2 0 0 0 1.7-3L13.7 3.8a2 2 0 0 0-3.4 0z",
  requests:
    "M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8zm0 0v6h6M8 13h8m-8 4h6",
  tasks: "M9 5H5v16h14V5h-4M9 3h6v4H9zm-1 11 3 3 5-6",
  reports: "M4 20h17M7 16v-5m5 5V5m5 11V9",
  audit: "M12 3 3 7v5c0 5 9 9 9 9s9-4 9-9V7zm-4 9 3 3 5-6",
  search: "m21 21-5-5M10 18a8 8 0 1 0 0-16 8 8 0 0 0 0 16",
  plus: "M12 5v14M5 12h14",
  arrow: "M5 12h14m-5-5 5 5-5 5",
  download: "M12 3v12m-5-5 5 5 5-5M5 17v4h14v-4",
  calendar: "M5 5h14v16H5zM8 3v4m8-4v4M5 11h14",
  logout: "M9 21H4V3h5m5 5 5 4-5 4m-7-4h12",
  close: "m6 6 12 12M6 18 18 6",
  menu: "M3 6h18M3 12h18M3 18h18",
  back: "M19 12H5m5-5-5 5 5 5",
  edit: "m16 3 5 5-12 12-6 1 1-6zm-2 2 5 5",
  check: "m5 12 4 4L19 6",
};

function icon(name) {
  return `<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.55" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><path d="${paths[name] || paths.requests}"/></svg>`;
}

const esc = (v) =>
  String(v ?? "").replace(
    /[&<>"']/g,
    (c) =>
      ({ "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;" })[
        c
      ],
  );

const human = (v) =>
  String(v ?? "")
    .toLowerCase()
    .replace(/_/g, " ")
    .replace(/\b\w/g, (x) => x.toUpperCase());

const initials = (v) =>
  String(v || "?")
    .split(" ")
    .filter(Boolean)
    .slice(0, 2)
    .map((x) => x[0])
    .join("")
    .toUpperCase();

const date = (v) =>
  v
    ? new Date(
        String(v).length === 10 ? v + "T00:00:00" : v,
      ).toLocaleDateString("en-GB", {
        day: "2-digit",
        month: "short",
        year: "numeric",
      })
    : "—";

const today = () => new Date().toLocaleDateString("en-CA");

const can = (p) => state.me?.permissions.includes(p);

function badge(v) {
  let color = [
    "ACTIVE",
    "LOW",
    "RESOLVED",
    "COMPLETED",
    "CLOSED",
    "DONE",
  ].includes(v)
    ? "green"
    : ["HIGH", "URGENT", "INACTIVE"].includes(v)
      ? "red"
      : ["MEDIUM", "OPEN", "CREATED", "TODO", "NORMAL", "FOLLOW_UP"].includes(v)
        ? "amber"
        : "blue";
  return `<span class="badge ${color}">${esc(human(v))}</span>`;
}

function toast(message) {
  $("#toast").textContent = message;
  $("#toast").classList.add("show");
  clearTimeout(toast.timer);
  toast.timer = setTimeout(() => $("#toast").classList.remove("show"), 3800);
}

export {
  $,
  app,
  dialog,
  state,
  icon,
  esc,
  human,
  initials,
  date,
  today,
  can,
  badge,
  toast,
};

export function clearSession() {
  state.me = null;
  state.csrf = null;
  state.lookups = {};
  state.profile = null;
  state.list = null;
  if (dialog.open) dialog.close();
}
