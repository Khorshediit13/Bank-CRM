import {
  f,
  customerField,
  officerField,
  priorityField,
  dueField,
} from "../fields.js";

export default {
  title: "Interactions",
  singular: "interaction",
  subtitle: "Keep a shared history of customer conversations and follow-ups.",
  icon: "interactions",
  create: "INTERACTION_MANAGE",
  edit: "INTERACTION_MANAGE",
  columns: [
    ["subject", "Subject"],
    ["customerId", "Customer"],
    ["interactionType", "Channel"],
    ["employeeId", "Officer"],
    ["followUpDate", "Follow-up"],
    ["status", "Status"],
  ],
  fields: [
    customerField,
    f("employeeId", "Officer", "officer"),
    f("interactionType", "Channel", "select", true, "interaction_types"),
    f("subject", "Subject"),
    f("interactionDate", "Interaction date", "date"),
    f("followUpDate", "Follow-up date", "date", false),
    priorityField,
    f("status", "Status", "select", true, "interactionStatus"),
    f("description", "Notes", "textarea", false),
  ],
};
