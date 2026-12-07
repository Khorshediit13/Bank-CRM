import {
  f,
  customerField,
  officerField,
  priorityField,
  dueField,
} from "../fields.js";

export default {
  title: "Addresses",
  singular: "address",
  subtitle: "Customer contact addresses.",
  columns: [
    ["customerId", "Customer"],
    ["addressType", "Type"],
    ["addressLine", "Address"],
    ["city", "City"],
    ["country", "Country"],
  ],
  create: "CUSTOMER_UPDATE",
  edit: "CUSTOMER_UPDATE",
  fields: [
    customerField,
    f("addressType", "Address type", "select", true, "addressType"),
    f("addressLine", "Address", "textarea"),
    f("city", "City"),
    f("postalCode", "Postal code", "text", false),
    f("country", "Country"),
  ],
};
