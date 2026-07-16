export interface TransferDto {
  id: number;
  fromAccountId: number;
  toAccountId: number;
  amount: number;
  status: string;
  createdAt: string;
}

export interface CreateTransferRequest {
  fromAccountId: number;
  toAccountId: number;
  amount: number;
}
