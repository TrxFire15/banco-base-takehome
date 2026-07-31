"use client";

import { useEffect } from "react";
import { useRouter } from "next/navigation";
import { Loader2 } from "lucide-react";
import { useAuth } from "@/context/auth-context";
import { LoginForm } from "@/components/auth/login-form";
import { t } from "@/lib/messages";

export default function LoginPage() {
  const { isAuthenticated, isLoading } = useAuth();
  const router = useRouter();

  useEffect(() => {
    if (!isLoading && isAuthenticated) {
      router.replace("/payments");
    }
  }, [isAuthenticated, isLoading, router]);

  if (isLoading) {
    return (
      <div className="flex min-h-screen items-center justify-center bg-background">
        <Loader2 className="size-6 animate-spin text-muted-foreground" />
      </div>
    );
  }

  if (isAuthenticated) {
    return null;
  }

  return (
    <div className="grid min-h-screen lg:grid-cols-[420px_1fr]">
      <aside className="hidden flex-col justify-between border-r border-border bg-primary p-10 text-primary-foreground lg:flex">
        <div>
          <p className="text-lg font-semibold tracking-tight">{t("app.title")}</p>
          <p className="mt-2 text-sm leading-relaxed text-primary-foreground/75">
            {t("auth.panelDescription")}
          </p>
        </div>
        <p className="text-xs text-primary-foreground/50">{t("auth.panelFooter")}</p>
      </aside>

      <div className="flex flex-col justify-center px-6 py-12 sm:px-12 lg:px-16">
        <div className="mx-auto w-full max-w-sm">
          <div className="mb-8 lg:hidden">
            <p className="text-lg font-semibold tracking-tight">{t("app.title")}</p>
          </div>
          <LoginForm />
        </div>
      </div>
    </div>
  );
}
