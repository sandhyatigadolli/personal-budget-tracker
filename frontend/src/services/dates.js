// Local-time date helpers. toISOString() converts to UTC, which in India
// returns the previous day for a local midnight.
export const toDateString = (date) => {
  const month = String(date.getMonth() + 1).padStart(2, "0");
  const day = String(date.getDate()).padStart(2, "0");
  return `${date.getFullYear()}-${month}-${day}`;
};

// The Monday-Sunday week or calendar month that contains the given day
export const periodRange = (period, dateString) => {
  if (!period || !dateString) return { startDate: "", endDate: "" };
  const [y, m, d] = dateString.split("-").map(Number);
  let start;
  let end;
  if (period === "Weekly") {
    const offset = (new Date(y, m - 1, d).getDay() + 6) % 7;
    start = new Date(y, m - 1, d - offset);
    end = new Date(y, m - 1, d - offset + 6);
  } else {
    start = new Date(y, m - 1, 1);
    end = new Date(y, m, 0);
  }
  return { startDate: toDateString(start), endDate: toDateString(end) };
};
