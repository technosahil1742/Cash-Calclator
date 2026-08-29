import React from 'react';
import { 
  X, 
  Instagram, 
  ShieldCheck, 
  CheckCircle2, 
  Coins, 
  Receipt, 
  BookOpenCheck, 
  Calculator, 
  Volume2, 
  Heart 
} from 'lucide-react';
import { Logo } from './Logo';
import { AppSettings } from '../types';

interface AboutModalProps {
  settings: AppSettings;
  onClose: () => void;
}

export const AboutModal: React.FC<AboutModalProps> = ({ settings, onClose }) => {
  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center p-3 sm:p-4 bg-black/85 backdrop-blur-sm animate-in fade-in duration-200">
      <div className="bg-slate-900 border border-slate-700 rounded-3xl w-full max-w-md shadow-2xl overflow-hidden flex flex-col max-h-[92vh]">
        {/* Header */}
        <div className="px-4 py-3 bg-emerald-950/90 border-b border-emerald-800/40 flex items-center justify-between">
          <span className="text-xs font-bold text-emerald-400 uppercase tracking-wider">
            About Application
          </span>
          <button
            onClick={onClose}
            className="p-1 rounded-lg text-slate-400 hover:text-white hover:bg-slate-800"
          >
            <X className="w-5 h-5" />
          </button>
        </div>

        {/* Content */}
        <div className="p-5 overflow-y-auto space-y-4 text-center">
          {/* Logo & Brand */}
          <div className="flex flex-col items-center justify-center pt-2">
            <Logo size="lg" showSubtitle={false} />
            <h2 className="text-lg font-black text-white uppercase tracking-tight mt-3">
              CASH CALCULATOR
            </h2>
            <div className="inline-flex items-center gap-1 text-xs font-bold text-amber-300 bg-amber-400/10 px-2.5 py-0.5 rounded-full border border-amber-400/30 mt-1">
              <span>DEVELOPED BY</span>
              <span className="text-white font-extrabold">SAHIL</span>
            </div>
            <span className="text-xs text-slate-400 font-mono mt-1">Version 1.0.0 • Production Release</span>
          </div>

          {/* Instagram Developer Card */}
          <a
            href={`https://instagram.com/${settings.instagramHandle}`}
            target="_blank"
            rel="noopener noreferrer"
            className="block p-3.5 bg-gradient-to-r from-pink-950/40 via-purple-950/30 to-amber-950/30 border border-pink-500/30 rounded-2xl hover:border-pink-400 transition-all text-center group"
          >
            <div className="flex items-center justify-center gap-2 text-pink-300 font-bold text-sm mb-1">
              <Instagram className="w-4 h-4 text-pink-400 group-hover:scale-110 transition-transform" />
              <span>Connect on Instagram</span>
            </div>
            <div className="font-mono font-black text-base text-white">
              @{settings.instagramHandle}
            </div>
            <div className="text-[11px] text-pink-400/80 mt-0.5">
              Tap to open Instagram profile
            </div>
          </a>

          {/* Core Features list */}
          <div className="bg-slate-850 border border-slate-750 rounded-2xl p-3.5 text-left space-y-2">
            <span className="text-[11px] font-bold text-slate-400 uppercase tracking-wider block">
              Core Capabilities
            </span>
            <div className="space-y-1.5 text-xs text-slate-300">
              <div className="flex items-center gap-2">
                <CheckCircle2 className="w-3.5 h-3.5 text-emerald-400 flex-shrink-0" />
                <span>Indian Denomination Counter with Lakhs / Crores</span>
              </div>
              <div className="flex items-center gap-2">
                <CheckCircle2 className="w-3.5 h-3.5 text-emerald-400 flex-shrink-0" />
                <span>Voice Amount Speaker in Hindi & English</span>
              </div>
              <div className="flex items-center gap-2">
                <CheckCircle2 className="w-3.5 h-3.5 text-emerald-400 flex-shrink-0" />
                <span>POS Invoicing & Thermal / A4 PDF Receipts</span>
              </div>
              <div className="flex items-center gap-2">
                <CheckCircle2 className="w-3.5 h-3.5 text-emerald-400 flex-shrink-0" />
                <span>Customer Khata / Udhar-Jama Ledger</span>
              </div>
              <div className="flex items-center gap-2">
                <CheckCircle2 className="w-3.5 h-3.5 text-emerald-400 flex-shrink-0" />
                <span>Offline-first Storage with Backup & Restore</span>
              </div>
            </div>
          </div>

          <div className="text-[11px] text-slate-500 flex items-center justify-center gap-1 pt-1">
            <span>Crafted with</span>
            <Heart className="w-3 h-3 text-rose-500 fill-rose-500" />
            <span>for Indian Merchants & Cashiers</span>
          </div>
        </div>

        {/* Footer */}
        <div className="p-3.5 bg-slate-950 border-t border-slate-800">
          <button
            onClick={onClose}
            className="w-full py-2.5 bg-emerald-700 hover:bg-emerald-600 active:scale-95 text-white font-bold rounded-xl text-sm"
          >
            Close
          </button>
        </div>
      </div>
    </div>
  );
};
