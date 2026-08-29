import React, { useState } from 'react';
import { Lock, Delete, ShieldCheck, ArrowRight } from 'lucide-react';
import { Logo } from './Logo';

interface PinLockModalProps {
  correctPin: string;
  onUnlock: () => void;
}

export const PinLockModal: React.FC<PinLockModalProps> = ({ correctPin, onUnlock }) => {
  const [enteredPin, setEnteredPin] = useState<string>('');
  const [error, setError] = useState<boolean>(false);

  const handleDigit = (digit: string) => {
    if (enteredPin.length < 4) {
      const next = enteredPin + digit;
      setEnteredPin(next);
      setError(false);

      if (next.length === 4) {
        if (next === correctPin) {
          onUnlock();
        } else {
          setError(true);
          setTimeout(() => {
            setEnteredPin('');
            setError(false);
          }, 800);
        }
      }
    }
  };

  const handleBackspace = () => {
    setEnteredPin(prev => prev.slice(0, -1));
    setError(false);
  };

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center p-4 bg-slate-950">
      <div className="w-full max-w-xs flex flex-col items-center justify-center text-center space-y-6">
        {/* Logo */}
        <Logo size="lg" showSubtitle={true} />

        <div className="space-y-1">
          <div className="flex items-center justify-center gap-1.5 text-emerald-400 font-bold text-sm">
            <Lock className="w-4 h-4" />
            <span>App Locked</span>
          </div>
          <p className="text-xs text-slate-400">Enter your 4-digit PIN to open</p>
        </div>

        {/* PIN Dots Display */}
        <div className="flex gap-4 my-2">
          {[0, 1, 2, 3].map(idx => {
            const isFilled = enteredPin.length > idx;
            return (
              <div
                key={idx}
                className={`w-4 h-4 rounded-full border-2 transition-all ${
                  error
                    ? 'border-rose-500 bg-rose-500 animate-shake'
                    : isFilled
                      ? 'border-emerald-400 bg-emerald-400 scale-110 shadow-lg shadow-emerald-500/40'
                      : 'border-slate-700 bg-slate-900'
                }`}
              />
            );
          })}
        </div>

        {error && (
          <p className="text-xs font-bold text-rose-400">
            Incorrect PIN. Try again.
          </p>
        )}

        {/* Keypad */}
        <div className="grid grid-cols-3 gap-3 w-full">
          {['1', '2', '3', '4', '5', '6', '7', '8', '9'].map(num => (
            <button
              key={num}
              type="button"
              onClick={() => handleDigit(num)}
              className="h-14 rounded-2xl bg-slate-900 hover:bg-slate-800 active:scale-90 text-white font-mono font-bold text-xl border border-slate-800 transition-all flex items-center justify-center"
            >
              {num}
            </button>
          ))}
          <div />
          <button
            type="button"
            onClick={() => handleDigit('0')}
            className="h-14 rounded-2xl bg-slate-900 hover:bg-slate-800 active:scale-90 text-white font-mono font-bold text-xl border border-slate-800 transition-all flex items-center justify-center"
          >
            0
          </button>
          <button
            type="button"
            onClick={handleBackspace}
            className="h-14 rounded-2xl bg-slate-900 hover:bg-slate-800 active:scale-90 text-slate-300 font-bold border border-slate-800 transition-all flex items-center justify-center"
          >
            <Delete className="w-5 h-5" />
          </button>
        </div>
      </div>
    </div>
  );
};
