import { ChevronLeft, ChevronRight } from 'lucide-react';

export interface PaginationProps {
  currentPage: number;
  totalPages: number;
  totalItems: number;
  pageSize: number;
  currentPageItemCount: number;
  isFirstPage: boolean;
  isLastPage: boolean;
  itemLabel: string;
  itemLabelPlural?: string;
  isLoading?: boolean;
  onPageChange: (page: number) => void;
}

function getVisiblePages(
  currentPage: number,
  totalPages: number,
): (number | 'ellipsis-start' | 'ellipsis-end')[] {
  if (totalPages <= 7) {
    return Array.from({ length: totalPages }, (_, index) => index);
  }

  const pages: (number | 'ellipsis-start' | 'ellipsis-end')[] = [0];
  const windowStart = Math.max(1, currentPage - 1);
  const windowEnd = Math.min(totalPages - 2, currentPage + 1);

  if (windowStart > 1) {
    pages.push('ellipsis-start');
  }

  for (let page = windowStart; page <= windowEnd; page += 1) {
    pages.push(page);
  }

  if (windowEnd < totalPages - 2) {
    pages.push('ellipsis-end');
  }

  pages.push(totalPages - 1);
  return pages;
}

export function Pagination({
  currentPage,
  totalPages,
  totalItems,
  pageSize,
  currentPageItemCount,
  isFirstPage,
  isLastPage,
  itemLabel,
  itemLabelPlural,
  isLoading = false,
  onPageChange,
}: PaginationProps) {
  const pluralLabel = itemLabelPlural ?? `${itemLabel}s`;
  const countLabel = totalItems === 1 ? itemLabel : pluralLabel;

  const rangeStart =
    totalItems === 0 || currentPageItemCount === 0 ? 0 : currentPage * pageSize + 1;
  const rangeEnd =
    totalItems === 0 || currentPageItemCount === 0 ? 0 : rangeStart + currentPageItemCount - 1;

  const visiblePages = getVisiblePages(currentPage, totalPages);
  const prevDisabled = isLoading || isFirstPage || currentPage <= 0;
  const nextDisabled = isLoading || isLastPage || totalPages === 0 || currentPage >= totalPages - 1;

  return (
    <div className="flex flex-wrap items-center justify-between gap-3 border-t border-line/60 px-5 py-3.5 text-sm text-cool-slate sm:px-6">
      <p>
        {totalItems === 0 ? (
          <>Showing 0 of 0 {pluralLabel}</>
        ) : (
          <>
            Showing{' '}
            <span className="font-medium text-ink">
              {rangeStart}&ndash;{rangeEnd}
            </span>{' '}
            of <span className="font-medium text-ink">{totalItems}</span> {countLabel}
          </>
        )}
      </p>

      <p className="text-sm text-cool-slate">
        Page <span className="font-medium text-ink">{currentPage}</span> of{' '}
        <span className="font-medium text-ink">{totalPages}</span>
      </p>

      <nav aria-label="Pagination" className="flex flex-wrap items-center gap-1.5">
        <button
          type="button"
          disabled={prevDisabled}
          onClick={() => onPageChange(currentPage - 1)}
          className="inline-flex h-8 items-center gap-1 rounded-md border border-line bg-white px-2.5 text-xs font-medium text-ink transition-colors hover:border-brand hover:text-brand focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-brand disabled:cursor-not-allowed disabled:border-line/70 disabled:text-slate-blue disabled:hover:border-line/70 disabled:hover:text-slate-blue"
        >
          <ChevronLeft className="h-3.5 w-3.5" aria-hidden="true" />
          Prev
        </button>

        {visiblePages.map((entry) => {
          if (typeof entry !== 'number') {
            return (
              <span key={entry} className="px-1 text-xs text-cool-slate" aria-hidden="true">
                &hellip;
              </span>
            );
          }

          const isCurrent = entry === currentPage;
          return (
            <button
              key={entry}
              type="button"
              disabled={isLoading}
              aria-label={`Page ${entry}`}
              aria-current={isCurrent ? 'page' : undefined}
              onClick={() => onPageChange(entry)}
              className={[
                'inline-flex h-8 min-w-8 items-center justify-center rounded-md border px-2 font-mono text-xs font-medium transition-colors focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-brand disabled:cursor-not-allowed',
                isCurrent
                  ? 'border-brand bg-ice text-navy-dark'
                  : 'border-line bg-white text-ink hover:border-brand hover:text-brand',
              ].join(' ')}
            >
              {entry}
            </button>
          );
        })}

        <button
          type="button"
          disabled={nextDisabled}
          onClick={() => onPageChange(currentPage + 1)}
          className="inline-flex h-8 items-center gap-1 rounded-md border border-line bg-white px-2.5 text-xs font-medium text-ink transition-colors hover:border-brand hover:text-brand focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-brand disabled:cursor-not-allowed disabled:border-line/70 disabled:text-slate-blue disabled:hover:border-line/70 disabled:hover:text-slate-blue"
        >
          Next
          <ChevronRight className="h-3.5 w-3.5" aria-hidden="true" />
        </button>
      </nav>
    </div>
  );
}
