import { state, clearSession } from "./core.js";

import { login } from "./auth.js";

async function token() {
  state.csrf = await api("auth/csrf");
}

let requestQueue = Promise.resolve();

function api(path, options = {}) {
  // A response replaces the session cookie. Wait for it before sending the next API request.
  const send = () => request(path, options);
  const locks = globalThis.navigator?.locks;
  if (locks) return locks.request("bankcrm-api", send);
  const next = requestQueue.then(send);
  requestQueue = next.catch(() => {});
  return next;
}

async function request(path, options) {
  const headers = { ...options.headers };

  if (
    options.body &&
    !(options.body instanceof FormData) &&
    !headers["Content-Type"]
  )
    headers["Content-Type"] = "application/json";

  if (options.method && options.method !== "GET") {
    if (!state.csrf) state.csrf = await request("auth/csrf", {});
    headers[state.csrf.headerName] = state.csrf.token;
  }

  let r;
  try {
    r = await fetch("/api/v1/" + path, {
      ...options,
      headers,
      credentials: "same-origin",
    });
  } catch {
    throw new Error(
      "Cannot connect to BankCRM. Check the server and try again.",
    );
  }

  if (r.status === 204) return null;

  if (!r.ok) {
    const error = await r
      .json()
      .catch(() => ({ message: "The request could not be completed" }));
    if (r.status === 403) state.csrf = null;
    if (r.status === 401 && path !== "auth/login") {
      clearSession();
      login();
    }
    throw new Error(error.message || "The request could not be completed");
  }

  return options.responseType === "blob" ? r.blob() : r.json();
}

async function download(path, filename) {
  const blob = await api(path, { responseType: "blob" });
  const url = URL.createObjectURL(blob),
    anchor = document.createElement("a");
  anchor.href = url;
  anchor.download = filename;
  document.body.append(anchor);
  anchor.click();
  anchor.remove();
  setTimeout(() => URL.revokeObjectURL(url), 1000);
}
export { api, token, download };
