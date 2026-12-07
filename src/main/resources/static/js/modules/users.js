import {
  f,
  customerField,
  officerField,
  priorityField,
  dueField,
} from "../fields.js";

export default {
  title: "Employees & users",
  singular: "user",
  subtitle: "Manage access, responsibilities, and employee details.",
  icon: "customers",
  create: "USER_MANAGE",
  edit: "USER_MANAGE",
  columns: [
    ["name", "Employee"],
    ["username", "Username"],
    ["role", "Role"],
    ["branchId", "Branch"],
    ["lastLogin", "Last login"],
    ["status", "Status"],
  ],
  fields: [
    f("employeeId", "Employee ID"),
    f("name", "Name"),
    f("username", "Username"),
    f("email", "Email", "email", false),
    f("branchId", "Branch", "branch"),
    f("departmentId", "Department", "department"),
    f("role", "Role", "select", true, "role"),
    f("status", "Status", "select", true, "status"),
    f("password", "Temporary password (6+ characters; max 72 UTF-8 bytes)", "password", false),
  ],
};
