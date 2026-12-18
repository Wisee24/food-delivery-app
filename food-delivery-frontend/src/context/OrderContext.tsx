import { OrderContext } from './useOrder';
import {
  useCallback,
  useEffect,
  useMemo,
  useRef,
  useState,
  type ReactNode,
} from 'react';
import {
  addDishToOrder,
  cancelPendingOrder,
  confirmPendingOrder,
  fetchPendingOrder,
  removeDishFromOrder,
} from '../api/endpoints';
import {
  groupOrderDishes,
  type DisplayOrderDto,
} from '../types/api';
import { useAuth } from './useAuth';

export function OrderProvider({ children }: { children: ReactNode }) {
  const { user, token } = useAuth();
  const session = user && token ? user.username : null;
  return (
    <SessionOrder key={session} active={!!session}>
      {children}
    </SessionOrder>
  );
}

function SessionOrder({ active, children }: { active: boolean; children: ReactNode }) {
  const pendingRead = useRef<AbortController | null>(null);
  const [order, setOrder] = useState<DisplayOrderDto | null>(null);
  const [lastFinishedOrder, setLastFinishedOrder] =
    useState<DisplayOrderDto | null>(null);
  const [isOrderLoading, setIsOrderLoading] = useState(active);
  const [isMutatingOrder, setIsMutatingOrder] = useState(false);
  const [orderError, setOrderError] = useState<string | null>(null);

  const loadOrder = useCallback(async () => {
    if (!active) return;
    pendingRead.current?.abort();
    const controller = new AbortController();
    pendingRead.current = controller;
    await fetchPendingOrder(controller.signal)
      .then((pending) => {
        if (!controller.signal.aborted) setOrder(pending);
      })
      .catch((err) => {
        if (!controller.signal.aborted) {
          setOrderError(err instanceof Error ? err.message : 'Could not load pending order.');
        }
      })
      .finally(() => {
        if (!controller.signal.aborted) {
          pendingRead.current = null;
          setIsOrderLoading(false);
        }
      });
  }, [active]);

  useEffect(() => {
    void loadOrder();
    return () => pendingRead.current?.abort();
  }, [loadOrder]);

  const refreshOrder = useCallback(async () => {
    if (!active) return;
    setOrderError(null);
    setIsOrderLoading(true);
    await loadOrder();
  }, [active, loadOrder]);

  // A delayed GET must never replace the result of a newer mutation.
  const beginMutation = useCallback(() => {
    pendingRead.current?.abort();
    setIsOrderLoading(false);
    setIsMutatingOrder(true);
    setOrderError(null);
  }, []);

  const addToOrder = useCallback(async (dishId: number) => {
    beginMutation();
    try {
      const updated = await addDishToOrder(dishId);
      setOrder(updated);
      setLastFinishedOrder(null);
      return updated;
    } catch (err) {
      const msg =
        err instanceof Error ? err.message : 'Failed to add dish to order.';
      setOrderError(msg);
      throw err;
    } finally {
      setIsMutatingOrder(false);
    }
  }, [beginMutation]);

  const removeFromOrder = useCallback(async (dishId: number) => {
    beginMutation();
    try {
      const updated = await removeDishFromOrder(dishId);
      setOrder(updated);
      return updated;
    } catch (err) {
      const msg =
        err instanceof Error
          ? err.message
          : 'Failed to remove dish from order.';
      setOrderError(msg);
      throw err;
    } finally {
      setIsMutatingOrder(false);
    }
  }, [beginMutation]);

  const confirmOrder = useCallback(async () => {
    beginMutation();
    try {
      const finalized = await confirmPendingOrder();
      setLastFinishedOrder(finalized);
      setOrder(null);
      return finalized;
    } catch (err) {
      const msg =
        err instanceof Error ? err.message : 'Failed to confirm order.';
      setOrderError(msg);
      throw err;
    } finally {
      setIsMutatingOrder(false);
    }
  }, [beginMutation]);

  const cancelOrder = useCallback(async () => {
    beginMutation();
    try {
      const finalized = await cancelPendingOrder();
      setLastFinishedOrder(finalized);
      setOrder(null);
      return finalized;
    } catch (err) {
      const msg =
        err instanceof Error ? err.message : 'Failed to cancel order.';
      setOrderError(msg);
      throw err;
    } finally {
      setIsMutatingOrder(false);
    }
  }, [beginMutation]);

  const clearFinishedOrder = useCallback(() => {
    setLastFinishedOrder(null);
  }, []);

  const grouped = useMemo(
    () => groupOrderDishes(order?.dishes ?? []),
    [order?.dishes],
  );

  return (
    <OrderContext.Provider
      value={{
        order,
        lastFinishedOrder,
        groupedItems: grouped.items,
        totalCount: grouped.totalCount,
        totalPrice: grouped.totalPrice,
        isOrderLoading,
        isMutatingOrder,
        orderError,
        refreshOrder,
        addToOrder,
        removeFromOrder,
        confirmOrder,
        cancelOrder,
        clearFinishedOrder,
      }}
    >
      {children}
    </OrderContext.Provider>
  );
}
