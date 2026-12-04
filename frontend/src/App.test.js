import { periodRange } from "./services/dates";

test("a week runs Monday to Sunday", () => {
  expect(periodRange("Weekly", "2026-12-06")).toEqual({ startDate: "2026-11-30", endDate: "2026-12-06" });
});

test("a month covers its first to last day", () => {
  expect(periodRange("Monthly", "2026-12-04")).toEqual({ startDate: "2026-12-01", endDate: "2026-12-31" });
});
