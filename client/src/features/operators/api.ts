import { apiRequest } from '../../lib/api-client';
import type { OperatorCreateRequestDto, OperatorDto, OperatorsDto } from './types';

export interface GetOperatorsParams {
  page: number;
  size: number;
}

export function getOperators({ page, size }: GetOperatorsParams): Promise<OperatorsDto> {
  return apiRequest<OperatorsDto>('/api/v1/operators', {
    params: { page, size },
  });
}

export function createOperator(payload: OperatorCreateRequestDto): Promise<OperatorDto> {
  return apiRequest<OperatorDto>('/api/v1/operators', {
    method: 'POST',
    body: payload,
  });
}
