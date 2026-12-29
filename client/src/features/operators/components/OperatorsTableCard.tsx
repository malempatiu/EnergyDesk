import { AlertCircle, Building2, Loader2, Lock, RefreshCw } from 'lucide-react';
import { Pagination } from '../../../components/ui/Pagination';
import { getApiErrorMessage } from '../../../lib/api-error';
import { formatUtcDate } from '../../../lib/date-time';
import { OPERATORS_PAGE_SIZE } from '../queries';
import type { OperatorsDto } from '../types';

interface OperatorsTableCardProps {
  data?: OperatorsDto;
  isLoading: boolean;
  isFetching: boolean;
  isError: boolean;
  error: unknown;
  onRetry: () => void;
  onPageChange: (page: number) => void;
}

export function OperatorsTableCard({
  data,
  isLoading,
  isFetching,
  isError,
  error,
  onRetry,
  onPageChange,
}: OperatorsTableCardProps) {
  const totalOperators = data?.totalOperators;
  const operators = data?.operators ?? [];
  const showRefreshing = isFetching && !isLoading;

  return (
    <section
      aria-labelledby="registered-operators-heading"
      className="flex min-w-0 flex-col overflow-hidden rounded-xl border border-line bg-white shadow-xs"
    >
      <div className="px-5 pt-5 pb-4 sm:px-6 sm:pt-6">
        <div className="flex flex-wrap items-center justify-between gap-2">
          <div className="flex flex-wrap items-center gap-2.5">
            <h2
              id="registered-operators-heading"
              className="text-xl font-semibold tracking-tight text-ink"
            >
              Registered Operators
            </h2>
            {totalOperators !== undefined ? (
              <span className="rounded-md border border-line/70 bg-page px-2 py-0.5 font-mono text-xs font-medium text-neutral-grey">
                {totalOperators} total
              </span>
            ) : null}
          </div>

          {showRefreshing ? (
            <span
              aria-live="polite"
              className="inline-flex items-center gap-1.5 text-xs font-medium text-brand"
            >
              <Loader2 className="h-3.5 w-3.5 animate-spin" aria-hidden="true" />
              Refreshing...
            </span>
          ) : null}
        </div>

        <p className="mt-2 inline-flex items-center gap-1.5 text-xs text-cool-slate">
          <Lock className="h-3.5 w-3.5 shrink-0" aria-hidden="true" />
          <span>Showing server results (unsorted, server pagination)</span>
        </p>
      </div>

      {isLoading ? (
        <div
          role="status"
          aria-live="polite"
          className="flex flex-col items-center justify-center border-t border-line/60 px-6 py-16 text-center"
        >
          <Loader2 className="h-6 w-6 animate-spin text-brand" aria-hidden="true" />
          <p className="mt-3 text-sm font-medium text-neutral-grey">Loading operators...</p>
        </div>
      ) : isError ? (
        <div
          role="alert"
          className="flex flex-col items-center justify-center border-t border-line/60 px-6 py-14 text-center"
        >
          <span className="flex h-10 w-10 items-center justify-center rounded-full bg-red-50 text-red-600">
            <AlertCircle className="h-5 w-5" aria-hidden="true" />
          </span>
          <h3 className="mt-3 text-sm font-semibold text-ink">Unable to load operators</h3>
          <p className="mt-1 max-w-md text-xs text-neutral-grey">
            {getApiErrorMessage(
              error,
              'An unexpected error occurred while loading the operator directory.',
            )}
          </p>
          <button
            type="button"
            onClick={onRetry}
            className="mt-4 inline-flex items-center gap-1.5 rounded-lg border border-line bg-white px-3.5 py-2 text-xs font-medium text-ink transition-colors hover:border-brand hover:text-brand focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-brand"
          >
            <RefreshCw className="h-3.5 w-3.5" aria-hidden="true" />
            Retry
          </button>
        </div>
      ) : operators.length === 0 ? (
        <div className="flex flex-col items-center justify-center border-t border-line/60 px-6 py-16 text-center">
          <span className="flex h-10 w-10 items-center justify-center rounded-full bg-ice/60 text-brand">
            <Building2 className="h-5 w-5" aria-hidden="true" />
          </span>
          <h3 className="mt-3 text-sm font-semibold text-ink">
            {totalOperators === 0 ? 'No operators registered yet' : 'No operators on this page'}
          </h3>
          <p className="mt-1 max-w-sm text-xs text-neutral-grey">
            {totalOperators === 0
              ? 'Use the Register New Operator form to add the first network operator to the directory.'
              : 'Return to an earlier page to view registered operators.'}
          </p>
          {totalOperators !== undefined && totalOperators > 0 ? (
            <button
              type="button"
              onClick={() => onPageChange(0)}
              className="mt-4 inline-flex items-center rounded-lg border border-line bg-white px-3.5 py-2 text-xs font-medium text-ink transition-colors hover:border-brand hover:text-brand focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-brand"
            >
              Go to page 0
            </button>
          ) : null}
        </div>
      ) : (
        <div className="overflow-x-auto">
          <table className="w-full min-w-[720px] border-collapse text-left text-sm">
            <caption className="sr-only">
              Registered network operators (unsorted, server-paginated)
            </caption>
            <thead>
              <tr className="border-y border-line/60 bg-page/60 text-[11px] font-semibold tracking-wider text-cool-slate uppercase">
                <th scope="col" className="py-3 pr-3 pl-5 sm:pl-6">
                  Company Name
                </th>
                <th scope="col" className="px-3 py-3">
                  Operator UUID
                </th>
                <th scope="col" className="px-3 py-3">
                  Email
                </th>
                <th scope="col" className="px-3 py-3">
                  Phone
                </th>
                <th scope="col" className="px-3 py-3">
                  Address
                </th>
                <th scope="col" className="py-3 pr-5 pl-3 sm:pr-6">
                  Registered Date
                </th>
              </tr>
            </thead>
            <tbody className="divide-y divide-line/50">
              {operators.map((operator) => (
                <tr key={operator.id} className="align-top transition-colors hover:bg-page/50">
                  <td className="py-4 pr-3 pl-5 font-semibold text-ink sm:pl-6">
                    {operator.companyName}
                  </td>
                  <td className="max-w-[180px] px-3 py-4 font-mono text-xs leading-relaxed break-all text-neutral-grey">
                    {operator.id}
                  </td>
                  <td className="max-w-[190px] px-3 py-4 text-xs leading-relaxed break-words text-neutral-grey">
                    {operator.email}
                  </td>
                  <td className="px-3 py-4 text-xs whitespace-nowrap text-neutral-grey">
                    {operator.phone}
                  </td>
                  <td className="max-w-[200px] px-3 py-4 text-xs leading-relaxed text-neutral-grey">
                    {operator.address}
                  </td>
                  <td
                    title={`Registered at ${operator.createdAt} (UTC)`}
                    className="py-4 pr-5 pl-3 font-mono text-xs whitespace-nowrap text-ink sm:pr-6"
                  >
                    {formatUtcDate(operator.createdAt)}
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}

      {data && !isLoading && !isError ? (
        <Pagination
          currentPage={data.currentPage}
          totalPages={data.totalPages}
          totalItems={data.totalOperators}
          pageSize={OPERATORS_PAGE_SIZE}
          currentPageItemCount={operators.length}
          isFirstPage={data.isFirstPage}
          isLastPage={data.isLastPage}
          itemLabel="operator"
          itemLabelPlural="operators"
          isLoading={isFetching}
          onPageChange={onPageChange}
        />
      ) : null}
    </section>
  );
}
