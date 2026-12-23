import api from "./apiClient";

const BASE_URL = "/api/v1/organizations";

export async function registerOrganization(data) {
  const response = await api.post(`${BASE_URL}/register`, data);
  return response.data;
}

export async function getMyOrganization() {
  const response = await api.get(`${BASE_URL}/me`);
  return response.data;
}

export async function getMyOpportunities() {
  const response = await api.get(`${BASE_URL}/me/opportunities`);
  return response.data;
}

export async function submitOrganizationOpportunity(
  organizationId,
  opportunity
) {
  const response = await api.post(
    `${BASE_URL}/${organizationId}/opportunities`,
    opportunity
  );
  return response.data;
}


export async function getPendingOrganizations() {
  const response = await api.get("/api/v1/admin/organizations/pending");
  return response.data;
}

export async function approveOrganization(id) {
  const response = await api.patch(
    `/api/v1/admin/organizations/${id}/approve`
  );
  return response.data;
}

export async function rejectOrganization(id) {
  const response = await api.patch(
    `/api/v1/admin/organizations/${id}/reject`
  );
  return response.data;
}

const organizationApi = {
  registerOrganization,
  getMyOrganization,
  getMyOpportunities,
  submitOrganizationOpportunity,
  getPendingOrganizations,
  approveOrganization,
  rejectOrganization,
};

export default organizationApi;
