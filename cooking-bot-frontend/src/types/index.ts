export type OrderType = 'NORMAL' | 'VIP';

export interface Order {
  id: number;
  type: OrderType;
  status: 'PENDING' | 'PROCESSING' | 'COMPLETE';
  createdAt: string; // Assuming ISO string for date if available
}

export type BotStatus = 'IDLE' | 'PROCESSING';

export interface Bot {
  id: number;
  status: BotStatus;
  currentOrderId?: number | null;
}

export interface SystemState {
  pendingOrders: Order[];
  completedOrders: Order[];
  bots: Bot[];
}
