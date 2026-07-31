import type {
  AuthResponse,
  CreatePaymentPayload,
  PageResponse,
  Payment,
  PaymentStatus,
  PaymentStatusResponse,
} from "@/types/payment";
import { API_ENDPOINTS } from "@/constants/endpoints";
import { env } from "@/lib/env";
import { clearToken, getToken } from "@/lib/auth-storage";

export class ApiClientError extends Error {
  status: number;

  constructor(status: number, message: string) {
    super(message);
    this.status = status;
  }
}

let unauthorizedHandler: (() => void) | null = null;

export function setUnauthorizedHandler(handler: (() => void) | null) {
  unauthorizedHandler = handler;
}

async function request<T>(
  path: string,
  options: RequestInit = {},
  authenticated = true,
): Promise<T> {
  const headers: Record<string, string> = {
    "Content-Type": "application/json",
    ...(options.headers as Record<string, string>),
  };

  if (authenticated) {
    const token = getToken();
    if (token) {
      headers.Authorization = `Bearer ${token}`;
    }
  }

  const response = await fetch(`${env.apiUrl}${path}`, {
    ...options,
    headers,
  });

  if (!response.ok) {
    if (response.status === 401) {
      clearToken();
      unauthorizedHandler?.();
    }

    let message = "Request failed";
    try {
      const error = await response.json();
      message = error.message ?? message;
    } catch {
    }

    throw new ApiClientError(response.status, message);
  }

  if (response.status === 204) {
    return undefined as T;
  }

  return response.json();
}

export interface GetPaymentsParams {
  page?: number;
  size?: number;
  status?: PaymentStatus;
}

export const api = {
  login(username: string, password: string) {
    return request<AuthResponse>(
      API_ENDPOINTS.auth.login,
      {
        method: "POST",
        body: JSON.stringify({ username, password }),
      },
      false,
    );
  },

  getPayments({ page = 0, size = 20, status }: GetPaymentsParams = {}) {
    const query = new URLSearchParams({
      page: String(page),
      size: String(size),
    });
    if (status) {
      query.set("status", status);
    }
    return request<PageResponse<Payment>>(`${API_ENDPOINTS.payments.base}?${query}`);
  },

  getPayment(id: string) {
    return request<Payment>(API_ENDPOINTS.payments.byId(id));
  },

  getPaymentStatus(id: string) {
    return request<PaymentStatusResponse>(API_ENDPOINTS.payments.status(id));
  },

  createPayment(payload: CreatePaymentPayload) {
    return request<Payment>(API_ENDPOINTS.payments.base, {
      method: "POST",
      body: JSON.stringify(payload),
    });
  },

  updatePaymentStatus(id: string, status: PaymentStatus) {
    return request<Payment>(API_ENDPOINTS.payments.status(id), {
      method: "PATCH",
      body: JSON.stringify({ status }),
    });
  },
};
