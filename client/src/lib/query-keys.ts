export interface PaginationParams {
  page: number;
  size: number;
}

export const queryKeys = {
  operators: {
    all: ['operators'] as const,
    list: (params: PaginationParams) => ['operators', 'list', params] as const,
  },
};
