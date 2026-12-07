import {
  f,
  customerField,
  officerField,
  priorityField,
  dueField,
} from "../fields.js";

export default {
  title: "Audit logs",
  singular: "audit entry",
  subtitle: "An append-only history of changes, sign-ins, and data exports.",
  icon: "audit",
  columns: [
    ["createdAt", "Date"],
    ["actor", "User"],
    ["action", "Action"],
    ["module", "Module"],
    ["recordId", "Record"],
    ["oldValue", "Before"],
    ["newValue", "After"],
  ],
};
