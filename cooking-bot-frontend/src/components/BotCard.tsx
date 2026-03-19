import React from 'react';
import type { Bot } from '../types';

interface BotCardProps {
  bot: Bot;
}

export const BotCard: React.FC<BotCardProps> = ({ bot }) => {
  const isProcessing = bot.status === 'PROCESSING';

  return (
    <div className={`relative p-5 rounded-xl shadow-lg border-2 flex flex-col items-center justify-center min-h-[140px] transition-all duration-500 ${isProcessing ? 'bg-mcd-yellow border-[#eab308]' : 'bg-gray-50 border-gray-200'}`}>
      
      {/* Status Dot */}
      <div className={`absolute top-3 right-3 w-3 h-3 rounded-full ${isProcessing ? 'bg-mcd-red animate-ping' : 'bg-gray-400'}`}></div>
      <div className={`absolute top-3 right-3 w-3 h-3 rounded-full ${isProcessing ? 'bg-mcd-red' : 'bg-gray-400'}`}></div>

      <div className="text-sm font-bold text-gray-600 mb-1">BOT #{bot.id}</div>
      
      {isProcessing ? (
        <div className="flex flex-col items-center">
          <div className="text-xs font-semibold uppercase text-mcd-red tracking-widest mb-2 animate-pulse">Cooking</div>
          <div className="bg-white px-4 py-2 rounded-lg shadow-sm font-black text-gray-800 border-2 border-mcd-red/20">
            Order #{bot.currentOrderId}
          </div>
        </div>
      ) : (
        <div className="flex flex-col items-center">
          <div className="text-sm font-semibold uppercase text-gray-400 tracking-widest">Idle</div>
          <div className="mt-2 text-2xl">💤</div>
        </div>
      )}
    </div>
  );
};
