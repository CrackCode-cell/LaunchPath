import api from "./apiClient";

const BASE = "/api/v1/admin/opportunities";

export async function getPendingOpportunities() {
  const response = await api.get(`${BASE}/pending`);
  return response.data;
}

export async function approveOpportunity(id) {
  const response = await api.patch(`${BASE}/${id}/approve`);
  return response.data;
}

export async function rejectOpportunity(id) {
  const response = await api.patch(`${BASE}/${id}/reject`);
  return response.data;
}
