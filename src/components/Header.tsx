import React from 'react';
import { 
  Volume2, 
  History, 
  Settings, 
  BarChart3, 
  Instagram,
  ShieldCheck,
  RotateCcw
} from 'lucide-react';
import { Logo } from './Logo';
import { AppSettings } from '../types';

interface HeaderProps {
  settings: AppSettings;
  finalCashAmount: number;
  onOpenHistory: () => void;
  onOpenSummary: () => void;
  onOpenSettings: () => void;
  onSpeak: () => void;
  onOpenAbout: () => void;
  onQuickReset?: () => void;
  isLocked?: boolean;
}

export const Header: React.FC<HeaderProps> = ({
  settings,
  finalCashAmount,
  onOpenHistory,
  onOpenSummary,
  onOpenSettings,
  onSpeak,
  onOpenAbout,
  onQuickReset,
  isLocked
}) => {
  return (
    <header className="sticky top-0 z-40 bg-gradient-to-r from-emerald-950 via-emerald-900 to-teal-950 border-b border-emerald-800/50 shadow-md">
      <div className="max-w-2xl mx-auto px-2.5 py-1.5 sm:py-2 flex items-center justify-between">
        {/* Left: Brand Logo & Title */}
        <div 
          onClick={onOpenAbout}
          className="cursor-pointer active:scale-95 transition-transform"
          title="Click to view About CASH CALCULATOR BY SAHIL"
        >
          <Logo size="sm" showSubtitle={true} />
        </div>

        {/* Right Actions */}
        <div className="flex items-center gap-1 sm:gap-1.5">
          {/* Instagram Discreet Branding */}
          <a
            href={`https://instagram.com/${settings.instagramHandle}`}
            target="_blank"
            rel="noopener noreferrer"
            className="flex items-center gap-0.5 bg-gradient-to-r from-pink-900/40 via-purple-900/30 to-amber-900/30 hover:from-pink-800/60 hover:to-purple-800/60 text-pink-200 border border-pink-500/30 px-1.5 py-0.5 rounded-full text-[10px] font-medium transition-all shadow-xs active:scale-95"
            title={`Instagram: @${settings.instagramHandle}`}
          >
            <Instagram className="w-3 h-3 text-pink-400" />
            <span className="font-mono text-[9.5px]">Sahil</span>
          </a>

          {/* Voice Speaker Button */}
          <button
            onClick={onSpeak}
            className="p-1.5 rounded-lg bg-emerald-800/60 hover:bg-emerald-700 text-emerald-200 border border-emerald-600/40 active:scale-90 transition-all shadow-xs flex items-center justify-center"
            title="Read Total Amount Aloud (Bolkar Batayein)"
            aria-label="Speak Amount"
          >
            <Volume2 className="w-3.5 h-3.5 text-amber-300" />
          </button>

          {/* Summary / Dashboard */}
          <button
            onClick={onOpenSummary}
            className="p-1.5 rounded-lg bg-emerald-800/60 hover:bg-emerald-700 text-emerald-200 border border-emerald-600/40 active:scale-90 transition-all shadow-xs"
            title="Cash Summary & Analytics"
            aria-label="Daily Summary"
          >
            <BarChart3 className="w-3.5 h-3.5 text-emerald-300" />
          </button>

          {/* History */}
          <button
            onClick={onOpenHistory}
            className="p-1.5 rounded-lg bg-emerald-800/60 hover:bg-emerald-700 text-emerald-200 border border-emerald-600/40 active:scale-90 transition-all shadow-xs"
            title="Transaction & Counter History"
            aria-label="History"
          >
            <History className="w-3.5 h-3.5 text-emerald-300" />
          </button>

          {/* Settings */}
          <button
            onClick={onOpenSettings}
            className="p-1.5 rounded-lg bg-emerald-800/60 hover:bg-emerald-700 text-emerald-200 border border-emerald-600/40 active:scale-90 transition-all shadow-xs"
            title="App Settings"
            aria-label="Settings"
          >
            <Settings className="w-3.5 h-3.5 text-emerald-300" />
          </button>
        </div>
      </div>
    </header>
  );
};
