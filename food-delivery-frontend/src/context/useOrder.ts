import { createContext, useContext } from 'react';
import type { DisplayOrderDto, GroupedOrderItem } from '../types/api';

interface OrderContextValue {
  order: DisplayOrderDto | null;
  lastFinishedOrder: DisplayOrderDto | null;
  groupedItems: GroupedOrderItem[];
  totalCount: number;
  totalPrice: number;
  isOrderLoading: boolean;
  isMutatingOrder: boolean;
  orderError: string | null;
  refreshOrder: () => Promise<void>;
  addToOrder: (dishId: number) => Promise<DisplayOrderDto>;
  removeFromOrder: (dishId: number) => Promise<DisplayOrderDto>;
  confirmOrder: () => Promise<DisplayOrderDto>;
  cancelOrder: () => Promise<DisplayOrderDto>;
  clearFinishedOrder: () => void;
}

export const OrderContext = createContext<OrderContextValue | null>(null);

export function useOrder(): OrderContextValue {
  const ctx = useContext(OrderContext);
  if (!ctx) {
    throw new Error('useOrder must be used within an OrderProvider');
  }
  return ctx;
}
