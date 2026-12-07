import { state } from "./core.js";
export const workRoutes = ["complaints", "service-requests", "tasks"];
export function isWorkManager() {
  return ["SUPER_ADMIN", "ADMIN", "BRANCH_MANAGER"].includes(
    state.me?.user?.role,
  );
}
export function isWorker() {
  return ["CUSTOMER_SERVICE", "RELATIONSHIP_MANAGER"].includes(
    state.me?.user?.role,
  );
}
export function canManageWork(route, row) {
  return (
    !workRoutes.includes(route) ||
    !row?.id ||
    isWorkManager() ||
    Number(row.assignedOfficerId) === Number(state.me?.user?.id)
  );
}
