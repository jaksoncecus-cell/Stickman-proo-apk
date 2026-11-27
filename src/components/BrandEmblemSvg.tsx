import React from 'react';

interface BrandEmblemSvgProps {
  compact?: boolean;
  className?: string;
}

/**
 * Custom fighting-game crest & wordmark lockup for Stickman Pro Combat.
 */
export const BrandEmblemSvg: React.FC<BrandEmblemSvgProps> = ({
  compact = false,
  className = '',
}) => {
  return (
    <div className={`flex items-center gap-2.5 select-none shrink-0 ${className}`}>
      <svg
        viewBox="0 0 44 44"
        className={compact ? 'w-8 h-8 shrink-0' : 'w-10 h-10 shrink-0'}
        role="img"
        aria-label="Stickman Pro Combat crest"
      >
        <defs>
          <linearGradient id="spcCrestGold" x1="0%" y1="0%" x2="100%" y2="100%">
            <stop offset="0%" stopColor="#fde047" />
            <stop offset="50%" stopColor="#f59e0b" />
            <stop offset="100%" stopColor="#ea580c" />
          </linearGradient>
          <linearGradient id="spcCrestBlade" x1="0%" y1="100%" x2="100%" y2="0%">
            <stop offset="0%" stopColor="#94a3b8" />
            <stop offset="100%" stopColor="#f8fafc" />
          </linearGradient>
        </defs>
        {/* Chamfered octagon shield */}
        <polygon
          points="13,2 31,2 42,13 42,31 31,42 13,42 2,31 2,13"
          fill="#0b0e17"
          stroke="url(#spcCrestGold)"
          strokeWidth="2.4"
        />
        <polygon
          points="14.5,5.5 29.5,5.5 38.5,14.5 38.5,29.5 29.5,38.5 14.5,38.5 5.5,29.5 5.5,14.5"
          fill="none"
          stroke="rgba(255,255,255,0.12)"
          strokeWidth="1"
        />
        {/* Dynamic action slash */}
        <path
          d="M 10 31 L 25 11 L 29 14 L 14 34 Z"
          fill="url(#spcCrestBlade)"
          opacity="0.92"
        />
        {/* Stylized stickman strike silhouette */}
        <circle cx="25" cy="14" r="3.4" fill="url(#spcCrestGold)" />
        <path
          d="M 23.5 18 L 20.5 26 M 22.5 20.5 L 31.5 18 M 22.5 20.5 L 14 23 M 20.5 26 L 26.5 34 M 20.5 26 L 13 33"
          stroke="url(#spcCrestGold)"
          strokeWidth="2.7"
          strokeLinecap="round"
          strokeLinejoin="round"
          fill="none"
        />
      </svg>

      <div className="min-w-0 leading-none">
        <div className="flex items-baseline gap-1.5 whitespace-nowrap">
          <span
            className={`font-display font-black italic uppercase tracking-wider text-white ${
              compact ? 'text-lg' : 'text-xl sm:text-2xl'
            }`}
          >
            Stickman
          </span>
          <span
            className={`font-display font-black italic uppercase tracking-wider text-amber-400 ${
              compact ? 'text-lg' : 'text-xl sm:text-2xl'
            }`}
          >
            Pro Combat
          </span>
        </div>
        {!compact && (
          <div className="text-[11px] text-slate-400 font-medium tracking-wide mt-0.5 whitespace-nowrap">
            38 Fighters · Multi-Ultimates
          </div>
        )}
      </div>
    </div>
  );
};
