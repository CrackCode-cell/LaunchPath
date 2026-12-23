import api from "./apiClient";

const BASE_URL = "/api/v1/organizations";

export async function registerOrganization(token, data) {
  const response = await api.post(`${BASE_URL}/register`, data, {
    headers: { Authorization: `Bearer ${token}` },
  });
  return response.data;
}

export async function getMyOrganization(token) {
  const response = await api.get(`${BASE_URL}/me`, {
    headers: { Authorization: `Bearer ${token}` },
  });
  return response.data;
}

export async function getMyOpportunities(token) {
  const response = await api.get(`${BASE_URL}/me/opportunities`, {
    headers: { Authorization: `Bearer ${token}` },
  });
  return response.data;
}

export async function submitOrganizationOpportunity(
  token,
  organizationId,
  opportunity
) {
  const response = await api.post(
    `${BASE_URL}/${organizationId}/opportunities`,
    opportunity,
    { headers: { Authorization: `Bearer ${token}` } }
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
