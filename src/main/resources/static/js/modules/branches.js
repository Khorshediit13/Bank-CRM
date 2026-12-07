import {
  f,
  customerField,
  officerField,
  priorityField,
  dueField,
} from "../fields.js";

export default {
  title: "Branches",
  singular: "branch",
  subtitle: "Maintain the branch directory.",
  icon: "bank",
  create: "ORG_MANAGE",
  edit: "ORG_MANAGE",
  columns: [
    ["code", "Code"],
    ["name", "Branch"],
    ["address", "Address"],
    ["status", "Status"],
  ],
  fields: [
    f("code", "Branch code"),
    f("name", "Branch name"),
    f("address", "Address", "textarea", false),
    f("status", "Status", "select", true, "status"),
  ],
};
