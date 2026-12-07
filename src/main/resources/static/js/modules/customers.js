import {
  f,
  customerField,
  officerField,
  priorityField,
  dueField,
} from "../fields.js";

export default {
  title: "Customers",
  singular: "customer",
  subtitle: "Manage customer relationships and maintain complete profiles.",
  icon: "customers",
  create: "CUSTOMER_CREATE",
  edit: "CUSTOMER_UPDATE",
  columns: [
    ["name", "Customer"],
    ["cif", "CIF number"],
    ["mobile", "Mobile"],
    ["branchId", "Branch"],
    ["riskCategory", "Risk"],
    ["status", "Status"],
  ],
  fields: [
    f("name", "Full name / business name"),
    f("cif", "CIF number"),
    f("identityNumber", "NID / passport"),
    f("dateOfBirth", "Date of birth", "date", false),
    f("gender", "Gender", "select", false, "gender"),
    f("mobile", "Mobile"),
    f("email", "Email", "email", false),
    f("occupation", "Occupation", "text", false),
    f("customerType", "Customer type", "select", true, "customerType"),
    f("riskCategory", "Risk category", "select", true, "risk"),
    f("branchId", "Branch", "branch"),
    f("status", "Status", "select", true, "status"),
    f("address", "Address", "textarea"),
  ],
};
