const utcDateFormatter = new Intl.DateTimeFormat('en-CA', {
  timeZone: 'UTC',
  year: 'numeric',
  month: '2-digit',
  day: '2-digit',
});

/**
 * Formats a UTC ISO-8601 date-time string as a consistent YYYY-MM-DD UTC date.
 */
export function formatUtcDate(isoString: string): string {
  const date = new Date(isoString);
  if (Number.isNaN(date.getTime())) {
    return isoString;
  }
  return utcDateFormatter.format(date);
}
