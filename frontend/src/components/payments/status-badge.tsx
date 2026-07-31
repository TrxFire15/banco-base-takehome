import { Badge } from "@/components/ui/badge";
import type { PaymentStatus } from "@/types/payment";
import { statusLabel } from "@/lib/messages";

const statusStyles: Record<PaymentStatus, string> = {
  PENDING: "border-amber-300 bg-amber-50 text-amber-900",
  PROCESSING: "border-sky-300 bg-sky-50 text-sky-900",
  COMPLETED: "border-emerald-300 bg-emerald-50 text-emerald-900",
  FAILED: "border-red-300 bg-red-50 text-red-900",
  CANCELLED: "border-border bg-muted text-muted-foreground",
};

export function StatusBadge({ status }: { status: PaymentStatus }) {
  return (
    <Badge
      variant="outline"
      className={`rounded px-2 py-0 text-[11px] font-medium uppercase tracking-wide ${statusStyles[status]}`}
    >
      {statusLabel(status)}
    </Badge>
  );
}
