import React, { useState } from 'react';
import { Volume2 } from 'lucide-react';
import { COLOR_SHAPE_ITEMS, pickLabel } from '../../data/curriculum';
import { playChime, speakWord } from '../../lib/sound';
import type { AppSettings, ColorShapeItem } from '../../types';
import { ShapeGraphic } from '../ToddlerArtwork';

interface ColorsShapesWorldProps {
  settings: AppSettings;
  onExplore: () => void;
}

export const ColorsShapesWorld: React.FC<ColorsShapesWorldProps> = ({ settings, onExplore }) => {
  const [view, setView] = useState<'colors' | 'shapes'>('colors');
  const [selected, setSelected] = useState<ColorShapeItem>(COLOR_SHAPE_ITEMS[0]);
  const [rippleKey, setRippleKey] = useState(0);

  const items = COLOR_SHAPE_ITEMS.filter((item) => item.kind === (view === 'colors' ? 'color' : 'shape'));

  const handleViewChange = (next: 'colors' | 'shapes') => {
    setView(next);
    const first = COLOR_SHAPE_ITEMS.find((item) => item.kind === (next === 'colors' ? 'color' : 'shape'));
    if (first) setSelected(first);
  };

  const handleTap = (item: ColorShapeItem) => {
    setSelected(item);
    setRippleKey((k) => k + 1);
    playChime(item.noteFreq, settings.soundEnabled);
    speakWord(pickLabel(item.label, settings.language), settings);
    onExplore();
  };

  return (
    <div className="space-y-6">
      <div className="flex items-center gap-2 p-1.5 bg-[#EFEAE2] rounded-full w-fit" role="tablist" aria-label="Colors and shapes mode">
        <button
          type="button"
          role="tab"
          aria-selected={view === 'colors'}
          onClick={() => handleViewChange('colors')}
          className={`min-h-[44px] px-6 rounded-full text-sm font-semibold transition-colors cursor-pointer whitespace-nowrap ${
            view === 'colors' ? 'bg-[#FFFDF9] text-[#292524]' : 'text-[#57534E] hover:text-[#292524]'
          }`}
        >
          Colors
        </button>
        <button
          type="button"
          role="tab"
          aria-selected={view === 'shapes'}
          onClick={() => handleViewChange('shapes')}
          className={`min-h-[44px] px-6 rounded-full text-sm font-semibold transition-colors cursor-pointer whitespace-nowrap ${
            view === 'shapes' ? 'bg-[#FFFDF9] text-[#292524]' : 'text-[#57534E] hover:text-[#292524]'
          }`}
        >
          Shapes
        </button>
      </div>

      {/* Tactile Focus Stage */}
      <div
        className="relative overflow-hidden rounded-3xl p-6 sm:p-8 flex flex-col sm:flex-row items-center justify-between gap-6 border border-[#E6DFD3]"
        style={{ backgroundColor: selected.softBg }}
        aria-live="polite"
      >
        <div className="relative flex items-center justify-center w-32 h-32 sm:w-36 sm:h-36 shrink-0">
          <div
            key={rippleKey}
            className="absolute inset-0 rounded-full animate-soft-ripple pointer-events-none"
            style={{ backgroundColor: selected.hex, opacity: 0.25 }}
          />
          {selected.kind === 'color' ? (
            <div
              className="w-28 h-28 sm:w-32 sm:h-32 rounded-full border-4 border-[#FFFDF9]"
              style={{ backgroundColor: selected.hex }}
            />
          ) : (
            <ShapeGraphic
              shapeType={selected.shapeType || 'circle'}
              color={selected.hex}
              className="w-28 h-28 sm:w-32 sm:h-32"
            />
          )}
        </div>

        <div className="text-center sm:text-left flex-1">
          <p className="font-display text-4xl sm:text-5xl font-bold text-[#292524] tracking-tight">
            {pickLabel(selected.label, settings.language)}
          </p>
          {settings.language !== 'en' && (
            <p className="text-sm text-[#78716C] mt-1">English: {selected.label.en}</p>
          )}
        </div>

        <button
          type="button"
          onClick={() => handleTap(selected)}
          aria-label={`Say ${pickLabel(selected.label, settings.language)}`}
          className="min-h-[52px] px-5 rounded-full bg-[#FFFDF9] border border-[#DFD6C7] text-[#292524] font-semibold text-sm flex items-center gap-2 hover:bg-[#F7F2EA] active:scale-[0.97] transition-transform cursor-pointer shrink-0 whitespace-nowrap"
        >
          <Volume2 className="w-5 h-5" />
          <span>Listen</span>
        </button>
      </div>

      {/* Big Tactile Palette Grid */}
      <div className="grid grid-cols-2 sm:grid-cols-3 gap-4 sm:gap-5">
        {items.map((item) => {
          const isActive = selected.id === item.id;
          return (
            <button
              key={item.id}
              type="button"
              onClick={() => handleTap(item)}
              className={`rounded-3xl p-6 min-h-[172px] flex flex-col items-center justify-center gap-4 border-2 transition-transform active:scale-[0.96] cursor-pointer ${
                isActive ? 'border-[#3F6E5B]' : 'border-[#E9E2D7] hover:border-[#C9C0B1]'
              }`}
              style={{ backgroundColor: item.softBg }}
            >
              {item.kind === 'color' ? (
                <div
                  className="w-20 h-20 rounded-full border-4 border-[#FFFDF9]"
                  style={{ backgroundColor: item.hex }}
                />
              ) : (
                <ShapeGraphic
                  shapeType={item.shapeType || 'circle'}
                  color={item.hex}
                  className="w-20 h-20"
                />
              )}
              {settings.showWordLabels && (
                <span className="font-display font-semibold text-xl text-[#292524]">
                  {pickLabel(item.label, settings.language)}
                </span>
              )}
            </button>
          );
        })}
      </div>
    </div>
  );
};
