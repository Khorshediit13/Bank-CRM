import {
  f,
  customerField,
  officerField,
  priorityField,
  dueField,
} from "../fields.js";

export default {
  title: "Service requests",
  singular: "service request",
  subtitle: "Track customer requests from registration to completion.",
  icon: "requests",
  create: "REQUEST_MANAGE",
  edit: "REQUEST_MANAGE",
  columns: [
    ["reference", "Reference"],
    ["subject", "Request"],
    ["customerId", "Customer"],
    ["requestType", "Type"],
    ["assignedOfficerId", "Assigned officer"],
    ["dueDate", "Due date"],
    ["status", "Status"],
  ],
  fields: [
    f("reference", "Request number"),
    customerField,
    f("requestType", "Request type", "select", true, "service_request_types"),
    f("subject", "Subject"),
    priorityField,
    officerField,
    dueField,
    f("status", "Status", "select", true, "request"),
    f("description", "Description", "textarea", false),
    f("resolution", "Completion notes", "textarea", false),
  ],
};
