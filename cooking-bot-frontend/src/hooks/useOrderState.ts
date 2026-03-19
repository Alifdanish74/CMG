import { useState, useEffect, useCallback } from 'react';
import type { SystemState } from '../types';
import { fetchSystemState, createNormalOrder, createVipOrder, addBot, removeBot } from '../services/api';

export const useOrderState = () => {
  const [systemState, setSystemState] = useState<SystemState>({
    pendingOrders: [],
    completedOrders: [],
    bots: [],
  });
  const [error, setError] = useState<string | null>(null);

  const loadState = useCallback(async () => {
    try {
      const state = await fetchSystemState();
      setSystemState(state);
      setError(null);
    } catch (err) {
      console.error(err);
      setError('Failed to fetch system state from server.');
    }
  }, []);

  useEffect(() => {
    // Initial load
    loadState();
    
    // Polling every 1000ms
    const intervalId = setInterval(loadState, 1000);
    
    // Cleanup on unmount
    return () => clearInterval(intervalId);
  }, [loadState]);

  const handleCreateNormalOrder = async () => {
    try {
      await createNormalOrder();
      await loadState(); // immediate refresh
    } catch (err) {
      console.error('Failed to create normal order', err);
    }
  };

  const handleCreateVipOrder = async () => {
    try {
      await createVipOrder();
      await loadState(); // immediate refresh
    } catch (err) {
      console.error('Failed to create VIP order', err);
    }
  };

  const handleAddBot = async () => {
    try {
      await addBot();
      await loadState(); // immediate refresh
    } catch (err) {
      console.error('Failed to add bot', err);
    }
  };

  const handleRemoveBot = async () => {
    if (systemState.bots.length === 0) return;
    try {
      await removeBot();
      await loadState(); // immediate refresh
    } catch (err) {
      console.error('Failed to remove bot', err);
    }
  };

  return {
    systemState,
    error,
    actions: {
      createNormalOrder: handleCreateNormalOrder,
      createVipOrder: handleCreateVipOrder,
      addBot: handleAddBot,
      removeBot: handleRemoveBot,
    }
  };
};
