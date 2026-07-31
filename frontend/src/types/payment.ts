export type PaymentStatus =
  | "PENDING"
  | "PROCESSING"
  | "COMPLETED"
  | "FAILED"
  | "CANCELLED";

export interface Payment {
  id: string;
  concept: string;
  productQuantity: number;
  payer: string;
  payee: string;
  totalAmount: number;
  status: PaymentStatus;
  createdAt?: string;
  updatedAt?: string;
  version?: number;
}

export interface PageResponse<T> {
  content: T[];
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
}

export interface CreatePaymentPayload {
  concept: string;
  productQuantity: number;
  payer: string;
  payee: string;
  totalAmount: number;
}

export interface AuthResponse {
  token: string;
  type: string;
  expiresIn: number;
}

export interface PaymentStatusResponse {
  id: string;
  status: PaymentStatus;
}

export const ALLOWED_TRANSITIONS: Record<PaymentStatus, PaymentStatus[]> = {
  PENDING: ["PROCESSING", "CANCELLED"],
  PROCESSING: ["COMPLETED", "FAILED"],
  COMPLETED: [],
  FAILED: ["PENDING"],
  CANCELLED: [],
};
