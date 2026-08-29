import React, { memo } from 'react';
import { Minus, Plus } from 'lucide-react';
import { Denomination } from '../types';
import { formatIndianCurrency } from '../utils/formatters';
import { CurrencyNoteGraphic } from './CurrencyNoteGraphic';

interface DenominationRowProps {
  denomination: Denomination;
  quantity: number;
  currencySymbol: string;
  onChangeQuantity: (denomId: string, qty: number) => void;
}

export const DenominationRow: React.FC<DenominationRowProps> = memo(({
  denomination,
  quantity,
  currencySymbol,
  onChangeQuantity
}) => {
  const amount = denomination.value * (quantity || 0);

  const handleInputChange = (e: React.ChangeEvent<HTMLInputElement>) => {
    const val = e.target.value.replace(/[^0-9]/g, '');
    const num = val === '' ? 0 : parseInt(val, 10);
    if (!isNaN(num) && num >= 0 && num <= 999999) {
      onChangeQuantity(denomination.id, num);
    }
  };

  const increment = (delta: number) => {
    const next = Math.max(0, (quantity || 0) + delta);
    onChangeQuantity(denomination.id, next);
  };

  return (
    <div className="flex items-center justify-between gap-1 sm:gap-2 py-1 px-1.5 sm:px-2.5 bg-slate-900/90 hover:bg-slate-850 border border-slate-800/80 rounded-xl transition-all shadow-xs">
      {/* Indian Currency Note Symbol Badge at the very front */}
      <div 
        onClick={() => increment(1)}
        className="cursor-pointer flex-shrink-0 active:scale-95 transition-transform"
        title="Tap to add note (+1)"
      >
        <CurrencyNoteGraphic 
          value={denomination.value} 
          label={denomination.label} 
          size="md" 
        />
      </div>

      {/* Multiplier Icon */}
      <span className="text-slate-500 font-bold text-[11px] sm:text-xs select-none">✕</span>

      {/* Controls & Quantity Input */}
      <div className="flex items-center gap-1 flex-1 max-w-[125px] sm:max-w-[160px]">
        {/* Minus Button */}
        <button
          type="button"
          onClick={() => increment(-1)}
          disabled={quantity <= 0}
          className="w-6 h-6 sm:w-7 sm:h-7 flex items-center justify-center rounded-md bg-rose-950/80 hover:bg-rose-900 active:scale-90 text-rose-300 disabled:opacity-20 disabled:pointer-events-none transition-transform border border-rose-800/40 select-none flex-shrink-0"
          aria-label={`Decrease ${denomination.label}`}
        >
          <Minus className="w-3 h-3 sm:w-3.5 sm:h-3.5" />
        </button>

        {/* Quantity Direct Input Box (White/High Contrast) */}
        <input
          type="text"
          inputMode="numeric"
          pattern="[0-9]*"
          value={quantity === 0 ? '' : quantity.toString()}
          placeholder="0"
          onChange={handleInputChange}
          className="w-full h-7 sm:h-8 px-1 text-center font-mono font-black text-xs sm:text-sm text-slate-950 bg-white rounded-md border border-slate-300 focus:border-emerald-500 focus:ring-1 focus:ring-emerald-500/40 focus:outline-none transition-all shadow-inner"
          aria-label={`Quantity of ${denomination.label}`}
        />

        {/* Plus Button */}
        <button
          type="button"
          onClick={() => increment(1)}
          className="w-6 h-6 sm:w-7 sm:h-7 flex items-center justify-center rounded-md bg-emerald-700 hover:bg-emerald-600 active:scale-90 text-white transition-transform border border-emerald-500/40 select-none flex-shrink-0 shadow-xs"
          aria-label={`Increase ${denomination.label}`}
        >
          <Plus className="w-3 h-3 sm:w-3.5 sm:h-3.5" />
        </button>
      </div>

      {/* Equals Sign */}
      <span className="text-slate-500 font-bold text-[11px] sm:text-xs select-none">=</span>

      {/* Subtotal Amount */}
      <div className="w-[76px] sm:w-24 text-right flex-shrink-0">
        <div className={`font-mono font-black text-xs sm:text-sm tracking-tight transition-colors ${
          amount > 0 ? 'text-amber-300 drop-shadow-[0_0_6px_rgba(252,211,77,0.25)]' : 'text-slate-500'
        }`}>
          {formatIndianCurrency(amount, currencySymbol)}
        </div>
      </div>
    </div>
  );
});
