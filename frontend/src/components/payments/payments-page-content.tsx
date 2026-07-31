"use client";

import { ChevronLeft, ChevronRight, Loader2, RefreshCw } from "lucide-react";
import { useState } from "react";
import { CreatePaymentDialog } from "@/components/payments/create-payment-dialog";
import { PaymentDetailDialog } from "@/components/payments/payment-detail-dialog";
import { StatusBadge } from "@/components/payments/status-badge";
import { UpdateStatusDialog } from "@/components/payments/update-status-dialog";
import { Button } from "@/components/ui/button";
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from "@/components/ui/select";
import {
  Table,
  TableBody,
  TableCell,
  TableHead,
  TableHeader,
  TableRow,
} from "@/components/ui/table";
import { usePayments } from "@/hooks/use-payments";
import { formatCurrency, formatDate } from "@/lib/formatters";
import { statusLabel, t } from "@/lib/messages";
import type { Payment, PaymentStatus } from "@/types/payment";

const STATUS_FILTERS: Array<PaymentStatus | "ALL"> = [
  "ALL",
  "PENDING",
  "PROCESSING",
  "COMPLETED",
  "FAILED",
  "CANCELLED",
];

const PAGE_SIZE = 20;

function StatCard({
  label,
  value,
  accent,
}: {
  label: string;
  value: number;
  accent: string;
}) {
  return (
    <div className="rounded-md border border-border bg-card">
      <div className={`border-l-[3px] px-5 py-4 ${accent}`}>
        <p className="text-xs font-medium uppercase tracking-wide text-muted-foreground">
          {label}
        </p>
        <p className="mt-1 font-mono text-2xl font-medium tabular-nums text-foreground">
          {value}
        </p>
      </div>
    </div>
  );
}

export function PaymentsPageContent() {
  const [page, setPage] = useState(0);
  const [statusFilter, setStatusFilter] = useState<PaymentStatus | "ALL">("ALL");
  const {
    payments,
    totalElements,
    totalPages,
    isLoading,
    error,
    loadPayments,
    upsertPayment,
  } = usePayments({ page, size: PAGE_SIZE, status: statusFilter });

  const [selectedPayment, setSelectedPayment] = useState<Payment | null>(null);
  const [statusDialogOpen, setStatusDialogOpen] = useState(false);
  const [detailDialogOpen, setDetailDialogOpen] = useState(false);

  const pendingOnPage = payments.filter((payment) => payment.status === "PENDING").length;
  const completedOnPage = payments.filter((payment) => payment.status === "COMPLETED").length;

  return (
    <div className="mx-auto max-w-7xl px-6 py-8">
      <div className="flex flex-col gap-4 border-b border-border pb-6 sm:flex-row sm:items-end sm:justify-between">
        <div>
          <h1 className="text-2xl font-semibold">{t("payments.title")}</h1>
          <p className="mt-1 text-sm text-muted-foreground">{t("payments.description")}</p>
        </div>
        <div className="flex flex-wrap gap-2">
          <Select
            value={statusFilter}
            onValueChange={(value) => {
              setStatusFilter(value as PaymentStatus | "ALL");
              setPage(0);
            }}
          >
            <SelectTrigger className="h-8 w-[160px]">
              <SelectValue placeholder={t("payments.filterStatus")} />
            </SelectTrigger>
            <SelectContent>
              {STATUS_FILTERS.map((status) => (
                <SelectItem key={status} value={status}>
                  {status === "ALL" ? t("payments.allStatuses") : statusLabel(status)}
                </SelectItem>
              ))}
            </SelectContent>
          </Select>
          <Button variant="outline" size="sm" onClick={loadPayments} disabled={isLoading}>
            <RefreshCw className={`size-3.5 ${isLoading ? "animate-spin" : ""}`} />
            {t("payments.refresh")}
          </Button>
          <CreatePaymentDialog
            onCreated={(payment) => {
              upsertPayment(payment);
              setPage(0);
            }}
          />
        </div>
      </div>

      <div className="mt-6 grid gap-4 sm:grid-cols-3">
        <StatCard label={t("payments.totalPayments")} value={totalElements} accent="border-l-primary" />
        <StatCard label={t("payments.pending")} value={pendingOnPage} accent="border-l-amber-600" />
        <StatCard label={t("payments.completed")} value={completedOnPage} accent="border-l-emerald-700" />
      </div>

      <section className="mt-6 overflow-hidden rounded-md border border-border bg-card">
        <div className="flex items-center justify-between border-b border-border px-5 py-4">
          <div>
            <h2 className="text-sm font-semibold">{t("payments.listTitle")}</h2>
            <p className="mt-0.5 text-xs text-muted-foreground">{t("payments.listDescription")}</p>
          </div>
          {totalPages > 1 && (
            <p className="text-xs text-muted-foreground">
              {t("payments.pageOf", { current: page + 1, total: totalPages })}
            </p>
          )}
        </div>

        {isLoading ? (
          <div className="flex items-center justify-center py-20 text-sm text-muted-foreground">
            <Loader2 className="mr-2 size-4 animate-spin" />
            {t("payments.loading")}
          </div>
        ) : error ? (
          <div className="space-y-3 py-20 text-center">
            <p className="text-sm text-destructive">{error}</p>
            <Button variant="outline" size="sm" onClick={loadPayments}>
              {t("errors.retry")}
            </Button>
          </div>
        ) : payments.length === 0 ? (
          <div className="py-20 text-center text-sm text-muted-foreground">
            {t("payments.empty")}
          </div>
        ) : (
          <>
            <Table>
              <TableHeader>
                <TableRow className="hover:bg-transparent">
                  <TableHead className="h-10 px-5 text-[11px] font-semibold uppercase tracking-wider text-muted-foreground">
                    {t("payments.concept")}
                  </TableHead>
                  <TableHead className="h-10 px-5 text-[11px] font-semibold uppercase tracking-wider text-muted-foreground">
                    {t("payments.payer")}
                  </TableHead>
                  <TableHead className="h-10 px-5 text-[11px] font-semibold uppercase tracking-wider text-muted-foreground">
                    {t("payments.payee")}
                  </TableHead>
                  <TableHead className="h-10 px-5 text-right text-[11px] font-semibold uppercase tracking-wider text-muted-foreground">
                    {t("payments.amount")}
                  </TableHead>
                  <TableHead className="h-10 px-5 text-[11px] font-semibold uppercase tracking-wider text-muted-foreground">
                    {t("payments.status")}
                  </TableHead>
                  <TableHead className="h-10 px-5 text-[11px] font-semibold uppercase tracking-wider text-muted-foreground">
                    {t("payments.updated")}
                  </TableHead>
                  <TableHead className="h-10 px-5 text-right text-[11px] font-semibold uppercase tracking-wider text-muted-foreground">
                    {t("payments.actions")}
                  </TableHead>
                </TableRow>
              </TableHeader>
              <TableBody>
                {payments.map((payment) => (
                  <TableRow key={payment.id} className="hover:bg-muted/40">
                    <TableCell className="px-5 py-3.5">
                      <button
                        type="button"
                        className="text-left"
                        onClick={() => {
                          setSelectedPayment(payment);
                          setDetailDialogOpen(true);
                        }}
                      >
                        <p className="text-sm font-medium hover:underline">{payment.concept}</p>
                        <p className="mt-0.5 text-xs text-muted-foreground">
                          {payment.productQuantity} {t("payments.products")}
                        </p>
                      </button>
                    </TableCell>
                    <TableCell className="px-5 py-3.5 text-sm">{payment.payer}</TableCell>
                    <TableCell className="px-5 py-3.5 text-sm">{payment.payee}</TableCell>
                    <TableCell className="px-5 py-3.5 text-right font-mono text-sm tabular-nums">
                      {formatCurrency(payment.totalAmount)}
                    </TableCell>
                    <TableCell className="px-5 py-3.5">
                      <StatusBadge status={payment.status} />
                    </TableCell>
                    <TableCell className="px-5 py-3.5 text-xs text-muted-foreground">
                      {formatDate(payment.updatedAt ?? payment.createdAt)}
                    </TableCell>
                    <TableCell className="px-5 py-3.5 text-right">
                      <div className="flex justify-end gap-2">
                        <Button
                          variant="outline"
                          size="sm"
                          onClick={() => {
                            setSelectedPayment(payment);
                            setDetailDialogOpen(true);
                          }}
                        >
                          {t("payments.view")}
                        </Button>
                        <Button
                          variant="outline"
                          size="sm"
                          onClick={() => {
                            setSelectedPayment(payment);
                            setStatusDialogOpen(true);
                          }}
                        >
                          {t("payments.changeStatus")}
                        </Button>
                      </div>
                    </TableCell>
                  </TableRow>
                ))}
              </TableBody>
            </Table>

            {totalPages > 1 && (
              <div className="flex items-center justify-between border-t border-border px-5 py-3">
                <p className="text-xs text-muted-foreground">
                  {t("payments.showing", {
                    from: page * PAGE_SIZE + 1,
                    to: Math.min((page + 1) * PAGE_SIZE, totalElements),
                    total: totalElements,
                  })}
                </p>
                <div className="flex gap-2">
                  <Button
                    variant="outline"
                    size="sm"
                    disabled={page === 0 || isLoading}
                    onClick={() => setPage((current) => current - 1)}
                  >
                    <ChevronLeft className="size-3.5" />
                    {t("payments.previous")}
                  </Button>
                  <Button
                    variant="outline"
                    size="sm"
                    disabled={page >= totalPages - 1 || isLoading}
                    onClick={() => setPage((current) => current + 1)}
                  >
                    {t("payments.next")}
                    <ChevronRight className="size-3.5" />
                  </Button>
                </div>
              </div>
            )}
          </>
        )}
      </section>

      <PaymentDetailDialog
        payment={selectedPayment}
        open={detailDialogOpen}
        onOpenChange={setDetailDialogOpen}
      />

      <UpdateStatusDialog
        payment={selectedPayment}
        open={statusDialogOpen}
        onOpenChange={setStatusDialogOpen}
        onUpdated={upsertPayment}
      />
    </div>
  );
}
