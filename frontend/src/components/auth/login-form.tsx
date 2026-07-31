"use client";

import { FormEvent, useState } from "react";
import { Loader2 } from "lucide-react";
import { toast } from "sonner";
import { useAuth } from "@/context/auth-context";
import { ApiClientError } from "@/lib/api";
import { t } from "@/lib/messages";
import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";
import { Label } from "@/components/ui/label";

export function LoginForm() {
  const { login } = useAuth();
  const [username, setUsername] = useState("");
  const [password, setPassword] = useState("");
  const [isSubmitting, setIsSubmitting] = useState(false);

  async function handleSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    setIsSubmitting(true);

    try {
      await login(username, password);
      toast.success(t("auth.loginSuccess"));
    } catch (error) {
      const message =
        error instanceof ApiClientError ? error.message : t("auth.loginFailed");
      toast.error(message);
    } finally {
      setIsSubmitting(false);
    }
  }

  return (
    <div className="rounded-md border border-border bg-card p-8">
      <div className="mb-6 border-b border-border pb-6">
        <h1 className="text-xl font-semibold">{t("auth.title")}</h1>
        <p className="mt-1 text-sm text-muted-foreground">{t("auth.description")}</p>
      </div>

      <form onSubmit={handleSubmit} className="space-y-5">
        <div className="space-y-1.5">
          <Label htmlFor="username" className="text-xs font-medium uppercase tracking-wide text-muted-foreground">
            {t("auth.username")}
          </Label>
          <Input
            id="username"
            value={username}
            onChange={(event) => setUsername(event.target.value)}
            className="h-9"
            autoComplete="username"
            required
          />
        </div>

        <div className="space-y-1.5">
          <Label htmlFor="password" className="text-xs font-medium uppercase tracking-wide text-muted-foreground">
            {t("auth.password")}
          </Label>
          <Input
            id="password"
            type="password"
            value={password}
            onChange={(event) => setPassword(event.target.value)}
            className="h-9"
            autoComplete="current-password"
            required
          />
        </div>

        <Button type="submit" className="h-9 w-full" disabled={isSubmitting}>
          {isSubmitting ? (
            <>
              <Loader2 className="size-4 animate-spin" />
              {t("auth.submitting")}
            </>
          ) : (
            t("auth.submit")
          )}
        </Button>
      </form>
    </div>
  );
}
