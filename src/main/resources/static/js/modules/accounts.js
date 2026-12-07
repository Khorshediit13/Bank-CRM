import {
  f,
  customerField,
  officerField,
  priorityField,
  dueField,
} from "../fields.js";

export default {
  title: "Accounts",
  singular: "account",
  subtitle: "Customer account records. Balances are reference information.",
  icon: "accounts",
  create: "ACCOUNT_MANAGE",
  edit: "ACCOUNT_MANAGE",
  columns: [
    ["accountNumber", "Account number"],
    ["customerId", "Customer"],
    ["accountType", "Type"],
    ["balance", "Balance"],
    ["branchId", "Branch"],
    ["status", "Status"],
  ],
  fields: [
    customerField,
    f("accountNumber", "Account number"),
    f("accountType", "Account type", "select", true, "account_types"),
    f("balance", "Reference balance", "number"),
    f("currency", "Currency"),
    f("branchId", "Branch", "branch"),
    f("openingDate", "Opening date", "date"),
    f("status", "Status", "select", true, "accountStatus"),
  ],
};
