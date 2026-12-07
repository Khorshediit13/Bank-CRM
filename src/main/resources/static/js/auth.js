import { $, app, icon } from "./core.js";

import { api, token } from "./api.js";

import { initialize } from "./app.js";

function login() {
  app.innerHTML = `<main class="login"><section class="login-art"><div class="brand"><span class="brand-mark">${icon("bank")}</span><div>BankCRM<small>RELATIONSHIP WORKSPACE</small></div></div><div><div class="eyebrow">Built around your customers</div><h1>Better relationships.<br>Every interaction.</h1><p>A shared workspace for customer service, branch teams, and relationship managers.</p></div><footer>BANKCRM &nbsp; / &nbsp; CUSTOMER RELATIONSHIP MANAGEMENT</footer><div class="art-mark"></div></section><section class="login-form-area"><form class="login-form" id="login-form"><div class="eyebrow muted">Welcome to BankCRM</div><h2>Sign in to your workspace</h2><p>Sign in with the employee account issued by your administrator.</p><label>Username<input name="username" autocomplete="username" required maxlength="60" placeholder="Enter your username"></label><label>Password<input name="password" type="password" autocomplete="current-password" required maxlength="72" placeholder="Enter your password"></label><div class="form-error" id="login-error" role="alert"></div><button class="primary" type="submit">Sign in ${icon("arrow")}</button><p class="login-footer">Need access or a password reset? Contact your BankCRM administrator. Sessions expire after 15 minutes of inactivity or 60 minutes after sign-in.</p></form></section></main>`;

  $("#login-form").onsubmit = async (e) => {
    e.preventDefault();
    const button = e.target.querySelector("button");
    button.disabled = true;
    try {
      await token();
      const data = new URLSearchParams(new FormData(e.target));
      await api("auth/login", {
        method: "POST",
        headers: { "Content-Type": "application/x-www-form-urlencoded" },
        body: data,
      });
      await token();
      await initialize();
    } catch (error) {
      const box = $("#login-error");
      if (box) {
        const password = e.target.elements.password;
        password.value = "";
        password.focus();
        box.textContent = error.message;
        box.classList.add("visible");
      }
    } finally {
      button.disabled = false;
    }
  };
}

export { login };
