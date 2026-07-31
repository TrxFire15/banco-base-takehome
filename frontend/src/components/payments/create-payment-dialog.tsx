"use client";

import { FormEvent, useState } from "react";
import { Loader2, Plus } from "lucide-react";
import { toast } from "sonner";
import { api, ApiClientError } from "@/lib/api";
import { t } from "@/lib/messages";
import type { Payment } from "@/types/payment";
import { Button } from "@/components/ui/button";
import {
  Dialog,
  DialogContent,
  DialogDescription,
  DialogFooter,
  DialogHeader,
  DialogTitle,
} from "@/components/ui/dialog";
import { Input } from "@/components/ui/input";
import { Label } from "@/components/ui/label";

interface CreatePaymentDialogProps {
  onCreated: (payment: Payment) => void;
}

export function CreatePaymentDialog({ onCreated }: CreatePaymentDialogProps) {
  const [open, setOpen] = useState(false);
  const [isSubmitting, setIsSubmitting] = useState(false);
  const [form, setForm] = useState({
    concept: "",
    productQuantity: "1",
    payer: "",
    payee: "",
    totalAmount: "",
  });

  function resetForm() {
    setForm({
      concept: "",
      productQuantity: "1",
      payer: "",
      payee: "",
      totalAmount: "",
    });
  }

  async function handleSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    setIsSubmitting(true);

    try {
      const payment = await api.createPayment({
        concept: form.concept,
        productQuantity: Number(form.productQuantity),
        payer: form.payer,
        payee: form.payee,
        totalAmount: Number(form.totalAmount),
      });

      onCreated(payment);
      toast.success(t("payments.createSuccess"));
      resetForm();
      setOpen(false);
    } catch (error) {
      const message =
        error instanceof ApiClientError ? error.message : t("payments.createFailed");
      toast.error(message);
    } finally {
      setIsSubmitting(false);
    }
  }

  return (
    <>
      <Button size="sm" onClick={() => setOpen(true)}>
        <Plus className="size-3.5" />
        {t("payments.newPayment")}
      </Button>

      <Dialog open={open} onOpenChange={setOpen}>
        <DialogContent className="gap-0 overflow-hidden p-0 sm:max-w-lg">
          <DialogHeader className="border-b border-border px-6 py-4">
            <DialogTitle className="text-base">{t("createDialog.title")}</DialogTitle>
            <DialogDescription className="text-xs">
              {t("createDialog.description")}
            </DialogDescription>
          </DialogHeader>

          <form onSubmit={handleSubmit} className="space-y-4 px-6 py-5">
            <div className="space-y-1.5">
              <Label htmlFor="concept" className="text-xs font-medium uppercase tracking-wide text-muted-foreground">
                {t("createDialog.concept")}
              </Label>
              <Input
                id="concept"
                value={form.concept}
                onChange={(event) =>
                  setForm((prev) => ({ ...prev, concept: event.target.value }))
                }
                required
              />
            </div>

            <div className="grid gap-4 sm:grid-cols-2">
              <div className="space-y-2">
                <Label htmlFor="productQuantity">{t("createDialog.productQuantity")}</Label>
                <Input
                  id="productQuantity"
                  type="number"
                  min="1"
                  value={form.productQuantity}
                  onChange={(event) =>
                    setForm((prev) => ({
                      ...prev,
                      productQuantity: event.target.value,
                    }))
                  }
                  required
                />
              </div>
              <div className="space-y-2">
                <Label htmlFor="totalAmount">{t("createDialog.totalAmount")}</Label>
                <Input
                  id="totalAmount"
                  type="number"
                  min="0.01"
                  step="0.01"
                  value={form.totalAmount}
                  onChange={(event) =>
                    setForm((prev) => ({ ...prev, totalAmount: event.target.value }))
                  }
                  required
                />
              </div>
            </div>

            <div className="space-y-2">
              <Label htmlFor="payer">{t("createDialog.payer")}</Label>
              <Input
                id="payer"
                value={form.payer}
                onChange={(event) =>
                  setForm((prev) => ({ ...prev, payer: event.target.value }))
                }
                required
              />
            </div>

            <div className="space-y-2">
              <Label htmlFor="payee">{t("createDialog.payee")}</Label>
              <Input
                id="payee"
                value={form.payee}
                onChange={(event) =>
                  setForm((prev) => ({ ...prev, payee: event.target.value }))
                }
                required
              />
            </div>

            <DialogFooter className="border-t border-border bg-muted/30 px-6 py-4">
              <Button type="button" variant="outline" onClick={() => setOpen(false)}>
                {t("createDialog.cancel")}
              </Button>
              <Button type="submit" disabled={isSubmitting}>
                {isSubmitting ? (
                  <>
                    <Loader2 className="size-4 animate-spin" />
                    {t("createDialog.submitting")}
                  </>
                ) : (
                  t("createDialog.submit")
                )}
              </Button>
            </DialogFooter>
          </form>
        </DialogContent>
      </Dialog>
    </>
  );
}
