export interface AccountDto {
  id: number;
  customerId: number;
  branchId: number | null;
  balance: number;
  status: string;
  createdAt: string;
  version: number;
}

export interface CreateAccountRequest {
  customerId: number;
  branchId?: number;
  initialBalance: number;
}
