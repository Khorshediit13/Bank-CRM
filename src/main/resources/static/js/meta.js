import addresses from "./modules/addresses.js";

import customers from "./modules/customers.js";

import accounts from "./modules/accounts.js";

import interactions from "./modules/interactions.js";

import complaints from "./modules/complaints.js";

import service_requests from "./modules/service-requests.js";

import tasks from "./modules/tasks.js";

import users from "./modules/users.js";

import branches from "./modules/branches.js";

import departments from "./modules/departments.js";

import audit_logs from "./modules/audit-logs.js";

const meta = {
  addresses: addresses,
  customers: customers,
  accounts: accounts,
  interactions: interactions,
  complaints: complaints,
  "service-requests": service_requests,
  tasks: tasks,
  users: users,
  branches: branches,
  departments: departments,
  "audit-logs": audit_logs,
};

const names = {
  dashboard: "Overview",
  reports: "Reports",
  notifications: "Notifications",
  ...Object.fromEntries(Object.entries(meta).map(([k, v]) => [k, v.title])),
};

export { meta, names };
