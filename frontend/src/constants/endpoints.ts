export const API_ENDPOINTS = {
  auth: {
    login: "/api/auth/login",
  },
  payments: {
    base: "/api/payments",
    byId: (id: string) => `/api/payments/${id}`,
    status: (id: string) => `/api/payments/${id}/status`,
  },
  health: "/actuator/health",
} as const;
