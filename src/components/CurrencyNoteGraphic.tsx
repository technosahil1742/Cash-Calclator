import React from 'react';

interface CurrencyNoteGraphicProps {
  value: number;
  label?: string;
  size?: 'sm' | 'md' | 'lg' | 'full';
  className?: string;
}

// Authentic Indian Currency Color Schemes and Styling Profiles
interface NoteStyleConfig {
  bgGradient: string;
  borderColor: string;
  textColor: string;
  accentColor: string;
  hindiText: string;
  accentGlow: string;
  motifName: string;
  isCoin?: boolean;
}

export const NOTE_CONFIGS: Record<number, NoteStyleConfig> = {
  2000: {
    bgGradient: 'from-[#be185d] via-[#db2777] to-[#9d174d]',
    borderColor: '#f472b6',
    textColor: '#fdf2f8',
    accentColor: '#fbcfe8',
    hindiText: 'दो हज़ार रुपये',
    accentGlow: 'rgba(219, 39, 119, 0.4)',
    motifName: 'MANGALYAAN'
  },
  500: {
    bgGradient: 'from-[#52525b] via-[#64748b] to-[#475569]',
    borderColor: '#94a3b8',
    textColor: '#f8fafc',
    accentColor: '#cbd5e1',
    hindiText: 'पाँच सौ रुपये',
    accentGlow: 'rgba(148, 163, 184, 0.35)',
    motifName: 'RED FORT'
  },
  200: {
    bgGradient: 'from-[#c2410c] via-[#ea580c] to-[#d97706]',
    borderColor: '#fdba74',
    textColor: '#fffbeb',
    accentColor: '#fef3c7',
    hindiText: 'दो सौ रुपये',
    accentGlow: 'rgba(234, 88, 12, 0.4)',
    motifName: 'SANCHI STUPA'
  },
  100: {
    bgGradient: 'from-[#4338ca] via-[#6366f1] to-[#7c3aed]',
    borderColor: '#c7d2fe',
    textColor: '#eef2ff',
    accentColor: '#e0e7ff',
    hindiText: 'एक सौ रुपये',
    accentGlow: 'rgba(99, 102, 241, 0.35)',
    motifName: 'RANI KI VAV'
  },
  50: {
    bgGradient: 'from-[#0891b2] via-[#06b6d4] to-[#0e7490]',
    borderColor: '#a5f3fc',
    textColor: '#ecfeff',
    accentColor: '#cffafe',
    hindiText: 'पचास रुपये',
    accentGlow: 'rgba(6, 182, 212, 0.35)',
    motifName: 'HAMPI CHARIOT'
  },
  20: {
    bgGradient: 'from-[#65a30d] via-[#84cc16] to-[#4d7c0f]',
    borderColor: '#bef264',
    textColor: '#f7fee7',
    accentColor: '#ecfccb',
    hindiText: 'बीस रुपये',
    accentGlow: 'rgba(132, 204, 22, 0.35)',
    motifName: 'ELLORA CAVES'
  },
  10: {
    bgGradient: 'from-[#78350f] via-[#92400e] to-[#451a03]',
    borderColor: '#fde68a',
    textColor: '#fffbeb',
    accentColor: '#fef3c7',
    hindiText: 'दस रुपये',
    accentGlow: 'rgba(146, 64, 14, 0.4)',
    motifName: 'SUN TEMPLE'
  },
  5: {
    bgGradient: 'from-[#065f46] via-[#047857] to-[#064e3b]',
    borderColor: '#6ee7b7',
    textColor: '#ecfdf5',
    accentColor: '#a7f3d0',
    hindiText: 'पाँच रुपये',
    accentGlow: 'rgba(4, 120, 87, 0.4)',
    motifName: 'TRACTOR'
  },
  2: {
    bgGradient: 'from-[#9f1239] via-[#881337] to-[#4c0519]',
    borderColor: '#fda4af',
    textColor: '#fff1f2',
    accentColor: '#fecdd3',
    hindiText: 'दो रुपये',
    accentGlow: 'rgba(159, 18, 57, 0.35)',
    motifName: 'TIGER NOTE'
  },
  1: {
    bgGradient: 'from-[#1e3a8a] via-[#1d4ed8] to-[#1e40af]',
    borderColor: '#93c5fd',
    textColor: '#eff6ff',
    accentColor: '#bfdbfe',
    hindiText: 'एक रुपया',
    accentGlow: 'rgba(29, 78, 216, 0.35)',
    motifName: 'GOVT OF INDIA'
  }
};

export const CurrencyNoteGraphic: React.FC<CurrencyNoteGraphicProps> = ({
  value,
  label,
  size = 'md',
  className = ''
}) => {
  const config = NOTE_CONFIGS[value] || {
    bgGradient: 'from-slate-700 via-slate-800 to-slate-900',
    borderColor: '#94a3b8',
    textColor: '#f8fafc',
    accentColor: '#cbd5e1',
    hindiText: `${value} रुपये`,
    accentGlow: 'rgba(148, 163, 184, 0.25)',
    motifName: 'COIN/NOTE'
  };

  const displayVal = value.toString();

  // Compact badge size (for tight rows or lists)
  if (size === 'sm') {
    return (
      <div 
        className={`relative overflow-hidden rounded-md px-1.5 py-0.5 bg-gradient-to-r ${config.bgGradient} border shadow-xs flex items-center justify-between min-w-[62px] select-none ${className}`}
        style={{ borderColor: config.borderColor }}
      >
        <div className="flex items-center gap-0.5 z-10">
          <span className="text-[8px] font-bold text-white/90">₹</span>
          <span className="font-mono font-black text-xs text-white tracking-tight leading-none">
            {displayVal}
          </span>
        </div>

        <span className="text-[7px] font-medium text-white/80 truncate max-w-[28px] z-10 text-right">
          {config.hindiText.split(' ')[0]}
        </span>
      </div>
    );
  }

  // Standard Compact note miniature (Front of denomination row on mobile)
  return (
    <div 
      className={`relative overflow-hidden rounded-lg bg-gradient-to-r ${config.bgGradient} border shadow-xs flex flex-col justify-between select-none transition-transform hover:scale-[1.02] ${
        size === 'lg' 
          ? 'w-28 sm:w-32 h-12 p-1.5' 
          : 'w-[72px] sm:w-24 h-7 sm:h-8 p-0.5 sm:p-1'
      } ${className}`}
      style={{ 
        borderColor: config.borderColor,
        boxShadow: `0 1px 4px ${config.accentGlow}`
      }}
    >
      {/* Background Guilloche Security Texture */}
      <svg className="absolute inset-0 w-full h-full opacity-15 pointer-events-none" xmlns="http://www.w3.org/2000/svg">
        <pattern id={`pattern-${value}`} width="8" height="8" patternUnits="userSpaceOnUse">
          <path d="M0 4 Q 2 0, 4 4 T 8 4" fill="none" stroke="#ffffff" strokeWidth="0.5" />
        </pattern>
        <rect width="100%" height="100%" fill={`url(#pattern-${value})`} />
      </svg>

      {/* Top Header: Reserve Bank Micro text & Value */}
      <div className="flex items-center justify-between z-10 leading-none px-0.5">
        <span className="text-[6px] sm:text-[6.5px] font-bold text-white/90 tracking-tighter uppercase font-sans">
          भारतीय रिज़र्व बैंक
        </span>
        
        {/* Top Right Numeral */}
        <span className="font-mono font-black text-[7px] sm:text-[8px] text-white/95 bg-black/30 px-0.5 rounded leading-none">
          ₹{displayVal}
        </span>
      </div>

      {/* Middle Section: Mahatma Gandhi Portrait Vector + Main Denomination */}
      <div className="flex items-center justify-between z-10 my-auto px-0.5">
        {/* Stylized Gandhi Portrait Silhouette */}
        <div className="flex items-center gap-0.5">
          <div className="w-3.5 h-3.5 sm:w-4 sm:h-4 rounded-full bg-white/20 border border-white/40 flex items-center justify-center overflow-hidden flex-shrink-0">
            <svg viewBox="0 0 24 24" className="w-2.5 h-2.5 sm:w-3 sm:h-3 text-white fill-current opacity-90">
              <circle cx="12" cy="10" r="6" fill="none" stroke="currentColor" strokeWidth="1.2" />
              <circle cx="9.5" cy="10" r="2.2" fill="none" stroke="currentColor" strokeWidth="1" />
              <circle cx="14.5" cy="10" r="2.2" fill="none" stroke="currentColor" strokeWidth="1" />
              <line x1="11.7" y1="10" x2="12.3" y2="10" stroke="currentColor" strokeWidth="1.2" />
              <path d="M7 11 C 7 13, 9 14.5, 12 14.5 C 15 14.5, 17 13, 17 11" fill="none" stroke="currentColor" strokeWidth="0.9" />
              <path d="M7 17 C 8 16, 16 16, 17 17 C 18 19, 6 19, 7 17 Z" fill="currentColor" opacity="0.6" />
            </svg>
          </div>

          {/* Security Strip */}
          <div className="h-3 sm:h-3.5 w-0.5 bg-gradient-to-b from-yellow-300 to-emerald-300 opacity-90 rounded-full" />
        </div>

        {/* Big Bold Denomination Value */}
        <div className="text-right flex flex-col items-end">
          <div className="flex items-baseline gap-0.5">
            <span className="text-[7.5px] sm:text-[8px] font-bold text-amber-200">₹</span>
            <span className="font-mono font-black text-xs sm:text-sm text-white tracking-tight leading-none drop-shadow-xs">
              {displayVal}
            </span>
          </div>
        </div>
      </div>

      {/* Bottom Bar: Ashoka Lion Emblem + Hindi Name */}
      <div className="flex items-center justify-between z-10 text-[5px] sm:text-[6px] text-white/75 px-0.5 border-t border-white/15 leading-none">
        <span className="truncate max-w-[42px] font-medium">
          {config.hindiText}
        </span>
        <span className="font-mono text-amber-200 font-bold uppercase">
          RBI
        </span>
      </div>
    </div>
  );
};
