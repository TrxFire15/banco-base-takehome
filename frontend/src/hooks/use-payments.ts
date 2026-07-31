"use client";

import { useCallback, useEffect, useState } from "react";
import { toast } from "sonner";
import { api, ApiClientError } from "@/lib/api";
import { t } from "@/lib/messages";
import type { Payment, PaymentStatus } from "@/types/payment";

interface UsePaymentsOptions {
  page?: number;
  size?: number;
  status?: PaymentStatus | "ALL";
}

export function usePayments({
  page = 0,
  size = 20,
  status = "ALL",
}: UsePaymentsOptions = {}) {
  const [payments, setPayments] = useState<Payment[]>([]);
  const [totalElements, setTotalElements] = useState(0);
  const [totalPages, setTotalPages] = useState(0);
  const [isLoading, setIsLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  const loadPayments = useCallback(async () => {
    setIsLoading(true);
    setError(null);

    try {
      const response = await api.getPayments({
        page,
        size,
        status: status === "ALL" ? undefined : status,
      });
      setPayments(response.content);
      setTotalElements(response.totalElements);
      setTotalPages(response.totalPages);
    } catch (err) {
      const message =
        err instanceof ApiClientError ? err.message : t("payments.loadFailed");
      setError(message);
      toast.error(message);
    } finally {
      setIsLoading(false);
    }
  }, [page, size, status]);

  useEffect(() => {
    queueMicrotask(() => {
      void loadPayments();
    });
  }, [loadPayments]);

  const upsertPayment = useCallback((payment: Payment) => {
    setPayments((current) => {
      const index = current.findIndex((item) => item.id === payment.id);
      if (index === -1) {
        return [payment, ...current];
      }
      return current.map((item) => (item.id === payment.id ? payment : item));
    });
  }, []);

  return {
    payments,
    totalElements,
    totalPages,
    page,
    size,
    isLoading,
    error,
    loadPayments,
    upsertPayment,
  };
}
