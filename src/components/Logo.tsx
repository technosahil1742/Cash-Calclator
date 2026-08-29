import React from 'react';

interface LogoProps {
  size?: 'sm' | 'md' | 'lg';
  showSubtitle?: boolean;
}

export const Logo: React.FC<LogoProps> = ({ size = 'md', showSubtitle = true }) => {
  const sizeClasses = {
    sm: 'w-8 h-8',
    md: 'w-10 h-10',
    lg: 'w-14 h-14'
  };

  const textClasses = {
    sm: 'text-sm font-bold',
    md: 'text-base font-extrabold',
    lg: 'text-xl font-black'
  };

  return (
    <div className="flex items-center gap-2.5 select-none">
      <div className={`relative ${sizeClasses[size]} rounded-xl bg-gradient-to-br from-emerald-500 via-emerald-600 to-teal-800 p-0.5 shadow-lg shadow-emerald-950/40 flex items-center justify-center flex-shrink-0 border border-emerald-400/30`}>
        {/* Cash & Calculator geometric icon */}
        <svg viewBox="0 0 48 48" fill="none" xmlns="http://www.w3.org/2000/svg" className="w-full h-full p-1.5 drop-shadow">
          {/* Background note */}
          <rect x="6" y="8" width="36" height="24" rx="4" fill="#047857" stroke="#34D399" strokeWidth="2" opacity="0.8" transform="rotate(-6 24 20)" />
          {/* Foreground main note/calc */}
          <rect x="6" y="12" width="36" height="26" rx="5" fill="#064E3B" stroke="#6EE7B7" strokeWidth="2" />
          {/* Note Center emblem */}
          <circle cx="24" cy="25" r="7" fill="#047857" stroke="#FCD34D" strokeWidth="1.5" />
          {/* Rupee Symbol */}
          <path d="M21 21H27M21 24H26M21 21H23.5C25.5 21 25.5 24 23.5 24C21.5 24 21 25 21 25L26 30" stroke="#FDE047" strokeWidth="1.8" strokeLinecap="round" strokeLinejoin="round" />
          {/* Calc grid dots */}
          <circle cx="11" cy="18" r="1.2" fill="#34D399" />
          <circle cx="11" cy="25" r="1.2" fill="#34D399" />
          <circle cx="11" cy="32" r="1.2" fill="#34D399" />
          <circle cx="37" cy="18" r="1.2" fill="#34D399" />
          <circle cx="37" cy="25" r="1.2" fill="#34D399" />
          <circle cx="37" cy="32" r="1.2" fill="#34D399" />
        </svg>
      </div>

      <div className="flex flex-col leading-tight">
        <div className="flex items-center gap-1.5">
          <span className={`tracking-tight text-white font-extrabold uppercase ${textClasses[size]}`}>
            CASH CALCULATOR
          </span>
        </div>
        {showSubtitle && (
          <div className="flex items-center gap-1 text-[11px] font-semibold text-emerald-300/90 tracking-wide">
            <span>BY</span>
            <span className="text-amber-300 font-bold bg-amber-400/10 px-1 py-0.2 rounded border border-amber-400/20">SAHIL</span>
          </div>
        )}
      </div>
    </div>
  );
};
