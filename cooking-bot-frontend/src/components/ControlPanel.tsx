import React, { useState } from 'react';

interface ControlPanelProps {
  onNormalOrder: () => Promise<void>;
  onVipOrder: () => Promise<void>;
  onAddBot: () => Promise<void>;
  onRemoveBot: () => Promise<void>;
  disableRemoveBot: boolean;
}

export const ControlPanel: React.FC<ControlPanelProps> = ({
  onNormalOrder,
  onVipOrder,
  onAddBot,
  onRemoveBot,
  disableRemoveBot,
}) => {
  const [loadingAction, setLoadingAction] = useState<string | null>(null);

  const handleAction = async (actionName: string, actionFn: () => Promise<void>) => {
    setLoadingAction(actionName);
    try {
      await actionFn();
    } finally {
      setLoadingAction(null);
    }
  };

  return (
    <div className="bg-white shadow-md w-full p-4 flex flex-col sm:flex-row items-center justify-between border-b-4 border-mcd-red sticky top-0 z-10">
      <div className="flex items-center space-x-4 mb-4 sm:mb-0">
        <h1 className="text-2xl font-black text-mcd-red flex items-center gap-2">
          🍟 McDonald's <span className="text-mcd-yellow stroke-mcd-red">Cooking Bots</span>
        </h1>
      </div>
      
      <div className="flex flex-wrap gap-2 justify-center">
        <button
          onClick={() => handleAction('normal', onNormalOrder)}
          disabled={loadingAction !== null}
          className="px-4 py-2 bg-gray-100 hover:bg-gray-200 text-gray-800 font-semibold rounded-md shadow disabled:opacity-50 transition-colors"
        >
          {loadingAction === 'normal' ? 'Adding...' : 'New Normal Order'}
        </button>
        <button
          onClick={() => handleAction('vip', onVipOrder)}
          disabled={loadingAction !== null}
          className="px-4 py-2 bg-mcd-red hover:bg-[#b02217] text-white font-bold rounded-md shadow disabled:opacity-50 transition-colors"
        >
          {loadingAction === 'vip' ? 'Adding...' : 'New VIP Order'}
        </button>
        <button
          onClick={() => handleAction('addBot', onAddBot)}
          disabled={loadingAction !== null}
          className="px-4 py-2 bg-mcd-yellow hover:bg-[#e0ae27] text-gray-900 font-bold rounded-md shadow disabled:opacity-50 transition-colors"
        >
          {loadingAction === 'addBot' ? 'Working...' : '+ Bot'}
        </button>
        <button
          onClick={() => handleAction('removeBot', onRemoveBot)}
          disabled={disableRemoveBot || loadingAction !== null}
          className="px-4 py-2 bg-gray-800 hover:bg-black text-white font-bold rounded-md shadow disabled:opacity-50 disabled:bg-gray-400 transition-colors"
        >
          {loadingAction === 'removeBot' ? 'Working...' : '- Bot'}
        </button>
      </div>
    </div>
  );
};
