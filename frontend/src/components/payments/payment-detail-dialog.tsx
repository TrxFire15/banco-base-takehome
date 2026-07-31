"use client";

import { useEffect, useState } from "react";
import { Loader2 } from "lucide-react";
import { StatusBadge } from "@/components/payments/status-badge";
import { Button } from "@/components/ui/button";
import {
  Dialog,
  DialogContent,
  DialogDescription,
  DialogFooter,
  DialogHeader,
  DialogTitle,
} from "@/components/ui/dialog";
import { api, ApiClientError } from "@/lib/api";
import { formatCurrency, formatDate } from "@/lib/formatters";
import { t } from "@/lib/messages";
import type { Payment, PaymentStatusResponse } from "@/types/payment";

interface PaymentDetailDialogProps {
  payment: Payment | null;
  open: boolean;
  onOpenChange: (open: boolean) => void;
}

export function PaymentDetailDialog({
  payment,
  open,
  onOpenChange,
}: PaymentDetailDialogProps) {
  const [verifiedStatus, setVerifiedStatus] = useState<PaymentStatusResponse | null>(null);
  const [isVerifying, setIsVerifying] = useState(false);
  const [verifyError, setVerifyError] = useState<string | null>(null);

  useEffect(() => {
    if (!open) {
      queueMicrotask(() => {
        setVerifiedStatus(null);
        setVerifyError(null);
      });
    }
  }, [open]);

  async function verifyStatus() {
    if (!payment) {
      return;
    }

    setIsVerifying(true);
    setVerifyError(null);

    try {
      const status = await api.getPaymentStatus(payment.id);
      setVerifiedStatus(status);
    } catch (error) {
      const message =
        error instanceof ApiClientError ? error.message : t("payments.verifyFailed");
      setVerifyError(message);
    } finally {
      setIsVerifying(false);
    }
  }

  return (
    <Dialog open={open} onOpenChange={onOpenChange}>
      <DialogContent className="gap-0 overflow-hidden p-0 sm:max-w-lg">
        <DialogHeader className="border-b border-border px-6 py-4">
          <DialogTitle className="text-base">{t("detailDialog.title")}</DialogTitle>
          <DialogDescription className="text-xs">
            {t("detailDialog.description")}
          </DialogDescription>
        </DialogHeader>

        {payment && (
          <div className="space-y-4 px-6 py-5 text-sm">
            <dl className="grid grid-cols-[120px_1fr] gap-x-4 gap-y-3">
              <dt className="text-muted-foreground">{t("payments.concept")}</dt>
              <dd className="font-medium">{payment.concept}</dd>

              <dt className="text-muted-foreground">{t("payments.payer")}</dt>
              <dd>{payment.payer}</dd>

              <dt className="text-muted-foreground">{t("payments.payee")}</dt>
              <dd>{payment.payee}</dd>

              <dt className="text-muted-foreground">{t("payments.amount")}</dt>
              <dd className="font-mono tabular-nums">{formatCurrency(payment.totalAmount)}</dd>

              <dt className="text-muted-foreground">{t("payments.status")}</dt>
              <dd>
                <StatusBadge status={payment.status} />
              </dd>

              <dt className="text-muted-foreground">{t("payments.updated")}</dt>
              <dd className="text-muted-foreground">
                {formatDate(payment.updatedAt ?? payment.createdAt)}
              </dd>

              <dt className="text-muted-foreground">ID</dt>
              <dd className="break-all font-mono text-xs text-muted-foreground">{payment.id}</dd>
            </dl>

            <div className="rounded-md border border-border bg-muted/30 px-4 py-3">
              <div className="flex items-center justify-between gap-3">
                <div>
                  <p className="text-xs font-medium uppercase tracking-wide text-muted-foreground">
                    {t("detailDialog.verifiedStatus")}
                  </p>
                  {verifiedStatus ? (
                    <div className="mt-2">
                      <StatusBadge status={verifiedStatus.status} />
                    </div>
                  ) : (
                    <p className="mt-1 text-xs text-muted-foreground">
                      {t("detailDialog.notVerified")}
                    </p>
                  )}
                </div>
                <Button
                  variant="outline"
                  size="sm"
                  onClick={verifyStatus}
                  disabled={isVerifying}
                >
                  {isVerifying ? (
                    <>
                      <Loader2 className="size-3.5 animate-spin" />
                      {t("detailDialog.verifying")}
                    </>
                  ) : (
                    t("detailDialog.verify")
                  )}
                </Button>
              </div>
              {verifyError && (
                <p className="mt-2 text-xs text-destructive">{verifyError}</p>
              )}
            </div>
          </div>
        )}

        <DialogFooter className="border-t border-border bg-muted/30 px-6 py-4">
          <Button variant="outline" onClick={() => onOpenChange(false)}>
            {t("detailDialog.close")}
          </Button>
        </DialogFooter>
      </DialogContent>
    </Dialog>
  );
}
