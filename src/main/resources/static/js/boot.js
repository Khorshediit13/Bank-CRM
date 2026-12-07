import { $, app, dialog, state, esc } from "./core.js";

import { token } from "./api.js";

import { login } from "./auth.js";

import { initialize, navigate } from "./app.js";

window.addEventListener("hashchange", navigate);

dialog.addEventListener("click", (e) => {
  if (e.target === dialog) {
    const r = dialog.getBoundingClientRect();
    if (
      e.clientX < r.left ||
      e.clientX > r.right ||
      e.clientY < r.top ||
      e.clientY > r.bottom
    )
      dialog.close();
  }
});

(async () => {
  try {
    await token();
    await initialize();
  } catch (e) {
    if (state.me)
      app.innerHTML = `<div class="error-state">${esc(e.message)}. Refresh to retry.</div>`;
    else login();
  }
})();
