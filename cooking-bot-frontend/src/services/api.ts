import type { SystemState } from '../types';

const API_BASE_URL = 'http://localhost:8080/api';

export const fetchSystemState = async (): Promise<SystemState> => {
  const response = await fetch(`${API_BASE_URL}/state`);
  if (!response.ok) {
    throw new Error('Failed to fetch system state');
  }
  return response.json();
};

export const createNormalOrder = async (): Promise<void> => {
  const response = await fetch(`${API_BASE_URL}/orders/normal`, { method: 'POST' });
  if (!response.ok) throw new Error('Failed to create normal order');
};

export const createVipOrder = async (): Promise<void> => {
  const response = await fetch(`${API_BASE_URL}/orders/vip`, { method: 'POST' });
  if (!response.ok) throw new Error('Failed to create VIP order');
};

export const addBot = async (): Promise<void> => {
  const response = await fetch(`${API_BASE_URL}/bots`, { method: 'POST' });
  if (!response.ok) throw new Error('Failed to add bot');
};

export const removeBot = async (): Promise<void> => {
  const response = await fetch(`${API_BASE_URL}/bots`, { method: 'DELETE' });
  if (!response.ok) throw new Error('Failed to remove bot');
};
