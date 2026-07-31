import { ProtectedLayout } from "@/components/layout/protected-layout";
import { PaymentsPageContent } from "@/components/payments/payments-page-content";

export default function PaymentsPage() {
  return (
    <ProtectedLayout>
      <PaymentsPageContent />
    </ProtectedLayout>
  );
}
