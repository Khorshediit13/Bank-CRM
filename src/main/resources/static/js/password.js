import { $, dialog, state, toast, clearSession } from "./core.js";
import { api } from "./api.js";
import { login } from "./auth.js";
export function changePassword(required = false) {
  dialog.innerHTML = `<div class="dialog-header"><h2 id="dialog-title">Change password</h2><button id="close-password" type="button">Close</button></div><form id="password-form"><div class="form-body"><label>Current password<input name="currentPassword" type="password" autocomplete="current-password" required maxlength="72"></label><label>New password<input name="newPassword" type="password" autocomplete="new-password" required minlength="6" maxlength="72"></label><label>Confirm new password<input name="confirmPassword" type="password" autocomplete="new-password" required maxlength="72"></label><p class="hint span-2">Use a unique password of at least 6 characters (maximum 72 UTF-8 bytes). All existing sessions will be signed out.</p><div id="password-error" class="form-error" role="alert"></div></div><div class="dialog-footer"><button class="primary" type="submit">Save password</button></div></form>`;
  dialog.showModal();
  $("#close-password").onclick = () => dialog.close();
  $("#password-form").onsubmit = async (event) => {
    event.preventDefault();
    const button = event.target.querySelector('[type="submit"]');
    button.disabled = true;
    try {
      const data = Object.fromEntries(new FormData(event.target));
      if (data.newPassword !== data.confirmPassword) throw new Error("New passwords do not match.");
      delete data.confirmPassword;
      await api("auth/password", {
        method: "POST",
        body: JSON.stringify(data),
      });
      dialog.close();
      clearSession();
      login();
      toast("Password changed. Sign in with your new password.");
    } catch (error) {
      const box = $("#password-error");
      if (box) {
        box.textContent = error.message;
        box.classList.add("visible");
      }
    } finally {
      button.disabled = false;
    }
  };
}
