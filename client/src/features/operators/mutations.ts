import { useMutation, useQueryClient } from '@tanstack/react-query';
import { queryKeys } from '../../lib/query-keys';
import { createOperator } from './api';

export function useCreateOperatorMutation() {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: createOperator,
    onSuccess: async () => {
      await queryClient.invalidateQueries({ queryKey: queryKeys.operators.all });
    },
  });
}
