import {
  f,
  customerField,
  officerField,
  priorityField,
  dueField,
} from "../fields.js";

export default {
  title: "Tasks & follow-ups",
  singular: "task",
  subtitle: "Give every next step an owner and a due date.",
  icon: "tasks",
  create: "TASK_MANAGE",
  edit: "TASK_MANAGE",
  columns: [
    ["subject", "Task"],
    ["customerId", "Customer"],
    ["assignedOfficerId", "Owner"],
    ["dueDate", "Due date"],
    ["priority", "Priority"],
    ["status", "Status"],
  ],
  fields: [
    f("subject", "Task title"),
    { ...customerField, required: false },
    { ...officerField, required: true },
    dueField,
    priorityField,
    f("status", "Status", "select", true, "task"),
    f("description", "Notes", "textarea", false),
  ],
};
