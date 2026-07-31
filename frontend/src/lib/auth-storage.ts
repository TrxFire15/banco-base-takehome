const TOKEN_KEY = "payment_auth_token";
const EXPIRES_AT_KEY = "payment_auth_expires_at";

export function getToken(): string | null {
  if (typeof window === "undefined") return null;
  return localStorage.getItem(TOKEN_KEY);
}

export function setToken(token: string, expiresInMs: number) {
  localStorage.setItem(TOKEN_KEY, token);
  localStorage.setItem(EXPIRES_AT_KEY, String(Date.now() + expiresInMs));
}

export function clearToken(): void {
  localStorage.removeItem(TOKEN_KEY);
  localStorage.removeItem(EXPIRES_AT_KEY);
}

export function hasValidToken(): boolean {
  const token = getToken();
  if (!token) {
    return false;
  }

  const expiresAt = localStorage.getItem(EXPIRES_AT_KEY);
  if (!expiresAt) {
    return true;
  }

  return Date.now() < Number(expiresAt);
}
