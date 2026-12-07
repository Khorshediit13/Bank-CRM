import {
  f,
  customerField,
  officerField,
  priorityField,
  dueField,
} from "../fields.js";

export default {
  title: "Complaints",
  singular: "complaint",
  subtitle: "Assign ownership, follow progress, and record a clear resolution.",
  icon: "complaints",
  create: "COMPLAINT_MANAGE",
  edit: "COMPLAINT_MANAGE",
  columns: [
    ["reference", "Reference"],
    ["subject", "Complaint"],
    ["customerId", "Customer"],
    ["assignedOfficerId", "Assigned officer"],
    ["priority", "Priority"],
    ["dueDate", "Due date"],
    ["status", "Status"],
  ],
  fields: [
    f("reference", "Complaint number"),
    customerField,
    f("category", "Category", "select", true, "complaint_categories"),
    f("subject", "Subject"),
    priorityField,
    officerField,
    dueField,
    f("status", "Status", "select", true, "complaint"),
    f("description", "Description", "textarea"),
    f("resolution", "Resolution", "textarea", false),
  ],
};
