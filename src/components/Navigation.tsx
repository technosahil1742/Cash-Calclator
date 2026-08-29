import React from 'react';
import { 
  Calculator, 
  Coins, 
  ReceiptText, 
  BookOpenCheck 
} from 'lucide-react';
import { TabType } from '../types';

interface NavigationProps {
  activeTab: TabType;
  onChangeTab: (tab: TabType) => void;
}

export const Navigation: React.FC<NavigationProps> = ({ activeTab, onChangeTab }) => {
  const tabs: { id: TabType; label: string; icon: React.FC<{ className?: string }>; description: string }[] = [
    {
      id: 'BILLING',
      label: 'BILLING',
      icon: ReceiptText,
      description: 'Invoice & POS'
    },
    {
      id: 'CALC',
      label: 'CALC',
      icon: Calculator,
      description: 'Calculator'
    },
    {
      id: 'COUNTER',
      label: 'COUNTER',
      icon: Coins,
      description: 'Cash Counter'
    },
    {
      id: 'KHATA',
      label: 'KHATA',
      icon: BookOpenCheck,
      description: 'Customer Ledger'
    }
  ];

  return (
    <nav className="fixed bottom-0 left-0 right-0 z-40 bg-slate-950/95 backdrop-blur-md border-t border-slate-800/80 shadow-2xl safe-area-bottom">
      <div className="max-w-md mx-auto grid grid-cols-4 px-1.5 py-1 gap-1">
        {tabs.map((tab) => {
          const Icon = tab.icon;
          const isActive = activeTab === tab.id;
          const isCounter = tab.id === 'COUNTER';

          return (
            <button
              key={tab.id}
              onClick={() => onChangeTab(tab.id)}
              className={`relative flex flex-col items-center justify-center py-0.5 px-0.5 rounded-lg transition-all select-none active:scale-95 ${
                isActive
                  ? isCounter
                    ? 'bg-emerald-950/70 text-emerald-300 font-bold border border-emerald-500/30 shadow-inner'
                    : 'bg-slate-800/80 text-amber-300 font-bold border border-slate-700/60'
                  : 'text-slate-400 hover:text-slate-200 hover:bg-slate-900/60'
              }`}
            >
              {/* Highlight badge for primary Counter tab */}
              {isCounter && (
                <div className="absolute -top-1.5 bg-gradient-to-r from-amber-400 to-amber-500 text-slate-950 text-[8px] font-black uppercase px-1 py-0.1 rounded-full tracking-wider shadow-xs">
                  MAIN
                </div>
              )}

              <div className={`p-0.5 rounded transition-transform ${isActive ? 'scale-105' : ''}`}>
                <Icon className={`w-4 h-4 ${
                  isActive 
                    ? isCounter ? 'text-emerald-400' : 'text-amber-400' 
                    : 'text-slate-400'
                }`} />
              </div>
              <span className={`text-[10px] tracking-tight leading-tight ${isActive ? 'font-extrabold' : 'font-medium'}`}>
                {tab.label}
              </span>
            </button>
          );
        })}
      </div>
    </nav>
  );
};
