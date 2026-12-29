export interface OperatorDto {
  id: string;
  companyName: string;
  email: string;
  address: string;
  phone: string;
  createdAt: string;
}

export interface OperatorsDto {
  operators: OperatorDto[];
  totalOperators: number;
  totalPages: number;
  currentPage: number;
  isLastPage: boolean;
  isFirstPage: boolean;
}

export interface OperatorCreateRequestDto {
  companyName: string;
  address: string;
  email: string;
  phone: string;
}
