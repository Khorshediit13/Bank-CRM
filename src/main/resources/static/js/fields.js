const f = (name, label, type = "text", required = true, options = null) => ({
  name,
  label,
  type,
  required,
  options,
});

const customerField = f("customerId", "Customer", "customer"),
  officerField = f("assignedOfficerId", "Assigned officer", "officer", false),
  priorityField = f("priority", "Priority", "select", true, "priority"),
  dueField = f("dueDate", "Due date", "date");

export { f, customerField, officerField, priorityField, dueField };
