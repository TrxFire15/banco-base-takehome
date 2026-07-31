import messages from "@/constants/messages.json";

type MessageTree = typeof messages;

function getNestedValue(tree: MessageTree, path: string): string {
  const keys = path.split(".");
  let current: unknown = tree;

  for (const key of keys) {
    if (typeof current !== "object" || current === null || !(key in current)) {
      return path;
    }
    current = (current as Record<string, unknown>)[key];
  }

  return typeof current === "string" ? current : path;
}

export function t(
  path: keyof MessageTree | string,
  params?: Record<string, string | number>,
): string {
  let value = getNestedValue(messages, path);
  if (params) {
    for (const [key, replacement] of Object.entries(params)) {
      value = value.replace(`{${key}}`, String(replacement));
    }
  }
  return value;
}

export function statusLabel(status: string): string {
  const labels = messages.statusLabels as Record<string, string>;
  return labels[status] ?? status;
}

export { messages };
