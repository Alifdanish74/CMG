import React from 'react';
import type { Order } from '../types';

interface OrderCardProps {
  order: Order;
  isPending?: boolean;
}

export const OrderCard: React.FC<OrderCardProps> = ({ order, isPending = false }) => {
  const isVip = order.type === 'VIP';
  
  return (
    <div 
      className={`relative p-4 rounded-lg shadow border-2 transition-all duration-300 flex flex-col items-center justify-center ${
        isVip 
          ? 'bg-[#fffdf0] border-mcd-yellow' 
          : 'bg-white border-gray-200'
      }`}
    >
      {isVip && isPending && (
        <span className="absolute -top-3 -right-2 bg-mcd-red text-white text-xs font-bold px-2 py-1 rounded-full shadow animate-pulse">
          Priority
        </span>
      )}
      <span className={`text-sm font-bold tracking-wider ${isVip ? 'text-mcd-red' : 'text-gray-500'}`}>
        {order.type}
      </span>
      <span className="text-3xl font-black text-gray-800 mt-1">
        #{order.id}
      </span>
      <span className="text-xs text-gray-400 mt-2">
        {new Date(order.createdAt).toLocaleTimeString()}
      </span>
    </div>
  );
};
