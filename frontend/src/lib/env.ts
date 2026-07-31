const DEFAULT_API_URL = "http://localhost:8080";

function resolveApiUrl(): string {
  const value = process.env.NEXT_PUBLIC_API_URL ?? DEFAULT_API_URL;

  try {
    new URL(value);
    return value.replace(/\/$/, "");
  } catch {
    throw new Error("NEXT_PUBLIC_API_URL must be a valid URL");
  }
}

export const env = {
  apiUrl: resolveApiUrl(),
  appName: process.env.NEXT_PUBLIC_APP_NAME ?? "Payment Management",
} as const;
