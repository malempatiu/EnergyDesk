import { useSearchParams } from 'react-router';
import { ParticipantDirectoryHeader } from '../../components/layout/ParticipantDirectoryHeader';
import { OperatorRegistrationForm } from '../../features/operators/components/OperatorRegistrationForm';
import { OperatorsTableCard } from '../../features/operators/components/OperatorsTableCard';
import { OPERATORS_PAGE_SIZE, useOperatorsQuery } from '../../features/operators/queries';

function parsePageParam(rawPage: string | null): number {
  if (!rawPage) return 0;
  const parsed = Number.parseInt(rawPage, 10);
  if (Number.isNaN(parsed) || parsed < 0) return 0;
  return parsed;
}

export function OperatorsPage() {
  const [searchParams, setSearchParams] = useSearchParams();
  const page = parsePageParam(searchParams.get('page'));

  const operatorsQuery = useOperatorsQuery(page, OPERATORS_PAGE_SIZE);

  const handlePageChange = (nextPage: number) => {
    const safePage = Math.max(0, nextPage);
    const nextParams = new URLSearchParams(searchParams);
    if (safePage === 0) {
      nextParams.delete('page');
    } else {
      nextParams.set('page', String(safePage));
    }
    setSearchParams(nextParams);
  };

  return (
    <div>
      <ParticipantDirectoryHeader operatorCount={operatorsQuery.data?.totalOperators} />

      <div className="grid grid-cols-1 items-start gap-6 lg:grid-cols-[minmax(330px,380px)_minmax(0,1fr)] xl:grid-cols-[400px_minmax(0,1fr)]">
        <OperatorRegistrationForm />

        <OperatorsTableCard
          data={operatorsQuery.data}
          isLoading={operatorsQuery.isPending}
          isFetching={operatorsQuery.isFetching}
          isError={operatorsQuery.isError}
          error={operatorsQuery.error}
          onRetry={() => {
            void operatorsQuery.refetch();
          }}
          onPageChange={handlePageChange}
        />
      </div>
    </div>
  );
}
