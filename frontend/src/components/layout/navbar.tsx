"use client";

import { LogOut } from "lucide-react";
import { useAuth } from "@/context/auth-context";
import { t } from "@/lib/messages";
import { Button } from "@/components/ui/button";

export function Navbar() {
  const { logout } = useAuth();

  return (
    <header className="border-b border-border bg-card">
      <div className="mx-auto flex h-14 max-w-7xl items-center justify-between px-6">
        <div className="flex items-baseline gap-3">
          <span className="text-[15px] font-semibold tracking-tight text-foreground">
            {t("app.title")}
          </span>
          <span className="hidden text-xs text-muted-foreground sm:inline">
            {t("app.subtitle")}
          </span>
        </div>

        <Button variant="outline" size="sm" onClick={logout}>
          <LogOut className="size-3.5" />
          {t("nav.signOut")}
        </Button>
      </div>
    </header>
  );
}
