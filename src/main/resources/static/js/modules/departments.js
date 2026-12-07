import {
  f,
  customerField,
  officerField,
  priorityField,
  dueField,
} from "../fields.js";

export default {
  title: "Departments",
  singular: "department",
  subtitle: "Maintain the organizational department directory.",
  icon: "bank",
  create: "ORG_MANAGE",
  edit: "ORG_MANAGE",
  columns: [
    ["name", "Department"],
    ["createdAt", "Created"],
  ],
  fields: [f("name", "Department name")],
};
