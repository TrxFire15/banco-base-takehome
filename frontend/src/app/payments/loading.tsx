export default function PaymentsLoading() {
  return (
    <div className="mx-auto max-w-7xl px-6 py-8">
      <div className="h-8 w-48 animate-pulse rounded bg-muted" />
      <div className="mt-6 grid gap-4 sm:grid-cols-3">
        <div className="h-24 animate-pulse rounded-md bg-muted" />
        <div className="h-24 animate-pulse rounded-md bg-muted" />
        <div className="h-24 animate-pulse rounded-md bg-muted" />
      </div>
      <div className="mt-6 h-96 animate-pulse rounded-md bg-muted" />
    </div>
  );
}
