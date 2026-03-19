import React from 'react';
import { useOrderState } from '../hooks/useOrderState';
import { ControlPanel } from './ControlPanel';
import { OrderCard } from './OrderCard';
import { BotCard } from './BotCard';

export const Dashboard: React.FC = () => {
  const { systemState, error, actions } = useOrderState();

  const disableRemoveBot = systemState.bots.length === 0;

  return (
    <div className="min-h-screen bg-gray-50 flex flex-col">
      <ControlPanel
        onNormalOrder={actions.createNormalOrder}
        onVipOrder={actions.createVipOrder}
        onAddBot={actions.addBot}
        onRemoveBot={actions.removeBot}
        disableRemoveBot={disableRemoveBot}
      />

      {error && (
        <div className="bg-red-100 border-l-4 border-mcd-red text-red-700 p-4 m-4 shadow-sm" role="alert">
          <p className="font-bold">Connection Error</p>
          <p>{error}</p>
        </div>
      )}

      <div className="flex-1 p-4 md:p-6 lg:p-8 max-w-7xl mx-auto w-full grid grid-cols-1 lg:grid-cols-12 gap-6 items-start">
        
        {/* PENDING ORDERS AREA */}
        <section className="lg:col-span-3 bg-white rounded-xl shadow-md overflow-hidden border border-gray-100">
          <div className="bg-gray-800 py-3 px-4 border-b-4 border-mcd-yellow">
            <h2 className="text-white font-bold tracking-widest uppercase text-sm flex justify-between">
              <span>Pending</span>
              <span className="bg-gray-600 rounded-full px-2 py-0.5 text-xs">{systemState.pendingOrders.length}</span>
            </h2>
          </div>
          <div className="p-4 flex flex-col gap-3 max-h-[70vh] overflow-y-auto">
            {systemState.pendingOrders.length === 0 ? (
              <p className="text-center text-gray-500 text-sm py-8 italic">No pending orders.</p>
            ) : (
              systemState.pendingOrders.map(order => (
                <OrderCard key={order.id} order={order} isPending={true} />
              ))
            )}
          </div>
        </section>

        {/* COOKING BOTS AREA */}
        <section className="lg:col-span-6 bg-white rounded-xl shadow-md overflow-hidden border border-gray-100">
          <div className="bg-gray-800 py-3 px-4 border-b-4 border-mcd-red">
            <h2 className="text-white font-bold tracking-widest uppercase text-sm flex justify-between">
              <span>Cooking Bots</span>
              <span className="bg-gray-600 rounded-full px-2 py-0.5 text-xs">{systemState.bots.length}</span>
            </h2>
          </div>
          <div className="p-6">
            {systemState.bots.length === 0 ? (
              <div className="flex flex-col items-center justify-center py-12 text-gray-400">
                <div className="text-4xl mb-4">🤖</div>
                <p>No active bots. Add one to start cooking!</p>
              </div>
            ) : (
              <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
                {systemState.bots.map(bot => (
                  <BotCard key={bot.id} bot={bot} />
                ))}
              </div>
            )}
          </div>
        </section>

        {/* COMPLETED ORDERS AREA */}
        <section className="lg:col-span-3 bg-white rounded-xl shadow-md overflow-hidden border border-gray-100 opacity-80 hover:opacity-100 transition-opacity">
          <div className="bg-gray-200 py-3 px-4 border-b-4 border-gray-300">
            <h2 className="text-gray-700 font-bold tracking-widest uppercase text-sm flex justify-between">
              <span>Completed</span>
              <span className="bg-gray-300 rounded-full px-2 py-0.5 text-xs">{systemState.completedOrders.length}</span>
            </h2>
          </div>
          <div className="p-4 grid grid-cols-2 gap-3 max-h-[70vh] overflow-y-auto">
             {systemState.completedOrders.length === 0 ? (
              <p className="col-span-2 text-center text-gray-400 text-sm py-8 italic">No completed orders yet.</p>
            ) : (
              systemState.completedOrders.map(order => (
                <OrderCard key={order.id} order={order} />
              ))
            )}
          </div>
        </section>

      </div>
    </div>
  );
};
