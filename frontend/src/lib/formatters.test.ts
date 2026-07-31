import { describe, expect, it } from "vitest";
import { formatCurrency, formatDate } from "@/lib/formatters";

describe("formatters", () => {
  it("formats currency values", () => {
    expect(formatCurrency(1500.5)).toBe("$1,500.50");
  });

  it("formats valid dates", () => {
    const formatted = formatDate("2026-01-15T10:30:00.000Z");
    expect(formatted).not.toBe("—");
  });

  it("returns placeholder for missing dates", () => {
    expect(formatDate(undefined)).toBe("—");
  });
});
