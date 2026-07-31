"use client";

import { useState } from "react";
import { Loader2 } from "lucide-react";
import { toast } from "sonner";
import { api, ApiClientError } from "@/lib/api";
import { statusLabel, t } from "@/lib/messages";
import type { Payment, PaymentStatus } from "@/types/payment";
import { ALLOWED_TRANSITIONS } from "@/types/payment";
import { Button } from "@/components/ui/button";
import {
  Dialog,
  DialogContent,
  DialogDescription,
  DialogFooter,
  DialogHeader,
  DialogTitle,
} from "@/components/ui/dialog";
import { Label } from "@/components/ui/label";
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from "@/components/ui/select";
import { StatusBadge } from "@/components/payments/status-badge";

interface UpdateStatusDialogProps {
  payment: Payment | null;
  open: boolean;
  onOpenChange: (open: boolean) => void;
  onUpdated: (payment: Payment) => void;
}

export function UpdateStatusDialog({
  payment,
  open,
  onOpenChange,
  onUpdated,
}: UpdateStatusDialogProps) {
  const [newStatus, setNewStatus] = useState<PaymentStatus | "">("");
  const [isSubmitting, setIsSubmitting] = useState(false);

  const allowedStatuses = payment ? ALLOWED_TRANSITIONS[payment.status] : [];

  async function handleUpdate() {
    if (!payment || !newStatus) {
      return;
    }

    setIsSubmitting(true);
    try {
      const updated = await api.updatePaymentStatus(payment.id, newStatus);
      onUpdated(updated);
      toast.success(t("payments.updateSuccess"));
      setNewStatus("");
      onOpenChange(false);
    } catch (error) {
      const message =
        error instanceof ApiClientError ? error.message : t("payments.updateFailed");
      toast.error(message);
    } finally {
      setIsSubmitting(false);
    }
  }

  return (
    <Dialog
      open={open}
      onOpenChange={(nextOpen) => {
        if (!nextOpen) {
          setNewStatus("");
        }
        onOpenChange(nextOpen);
      }}
    >
      <DialogContent className="gap-0 overflow-hidden p-0 sm:max-w-md">
        <DialogHeader className="border-b border-border px-6 py-4">
          <DialogTitle className="text-base">{t("statusDialog.title")}</DialogTitle>
          <DialogDescription className="text-xs">
            {t("statusDialog.description")}
          </DialogDescription>
        </DialogHeader>

        {payment && (
          <div className="space-y-4 px-6 py-5">
            <div className="rounded-md border border-border bg-muted/30 px-4 py-3">
              <p className="text-sm font-medium">{payment.concept}</p>
              <p className="mt-1 font-mono text-[11px] text-muted-foreground">{payment.id}</p>
              <div className="mt-3 flex items-center gap-2">
                <span className="text-sm text-muted-foreground">
                  {t("statusDialog.currentStatus")}:
                </span>
                <StatusBadge status={payment.status} />
              </div>
            </div>

            {allowedStatuses.length > 0 ? (
              <div className="space-y-2">
                <Label>{t("statusDialog.newStatus")}</Label>
                <Select
                  value={newStatus}
                  onValueChange={(value) => setNewStatus(value as PaymentStatus)}
                >
                  <SelectTrigger className="w-full">
                    <SelectValue placeholder={t("statusDialog.selectStatus")} />
                  </SelectTrigger>
                  <SelectContent>
                    {allowedStatuses.map((status) => (
                      <SelectItem key={status} value={status}>
                        {statusLabel(status)}
                      </SelectItem>
                    ))}
                  </SelectContent>
                </Select>
              </div>
            ) : (
              <p className="text-sm text-muted-foreground">
                {t("statusDialog.noTransitions")}
              </p>
            )}
          </div>
        )}

        <DialogFooter className="border-t border-border bg-muted/30 px-6 py-4">
          <Button variant="outline" onClick={() => onOpenChange(false)}>
            {t("statusDialog.cancel")}
          </Button>
          <Button
            onClick={handleUpdate}
            disabled={!newStatus || isSubmitting || allowedStatuses.length === 0}
          >
            {isSubmitting ? (
              <>
                <Loader2 className="size-4 animate-spin" />
                {t("statusDialog.submitting")}
              </>
            ) : (
              t("statusDialog.submit")
            )}
          </Button>
        </DialogFooter>
      </DialogContent>
    </Dialog>
  );
}
