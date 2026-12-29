import { keepPreviousData, useQuery } from '@tanstack/react-query';
import { queryKeys } from '../../lib/query-keys';
import { getOperators } from './api';

export const OPERATORS_PAGE_SIZE = 5;

export function useOperatorsQuery(page: number, size: number = OPERATORS_PAGE_SIZE) {
  return useQuery({
    queryKey: queryKeys.operators.list({ page, size }),
    queryFn: () => getOperators({ page, size }),
    placeholderData: keepPreviousData,
  });
}

/**
 * Reads the total operator count from the default page-0 directory query
 * so navigation chrome shares the same cache entry as the Operators page.
 */
export function useOperatorCountQuery() {
  return useQuery({
    queryKey: queryKeys.operators.list({ page: 0, size: OPERATORS_PAGE_SIZE }),
    queryFn: () => getOperators({ page: 0, size: OPERATORS_PAGE_SIZE }),
    select: (data) => data.totalOperators,
  });
}
