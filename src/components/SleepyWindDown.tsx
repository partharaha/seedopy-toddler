import React from 'react';
import { WordIllustration } from './ToddlerArtwork';

interface SleepyWindDownProps {
  childName?: string;
  onRequestMoreTime: () => void;
}

export const SleepyWindDown: React.FC<SleepyWindDownProps> = ({ childName, onRequestMoreTime }) => (
  <div className="min-h-[70vh] flex flex-col items-center justify-center text-center px-6 py-12 space-y-6">
    <div className="w-40 h-40 rounded-full bg-[#ECEAF4] border border-[#DDD9EC] flex items-center justify-center animate-gentle-float">
      <WordIllustration id="moon" className="w-28 h-28" />
    </div>
    <div className="max-w-md space-y-2">
      <h1 className="font-display text-4xl font-bold text-[#292524]">
        {childName ? `All done, ${childName}!` : 'All done for now!'}
      </h1>
      <p className="text-lg text-[#57534E] leading-relaxed">
        TinySprout is taking a little nap. Time for a stretch, a hug, or a storybook together.
      </p>
    </div>
    <button
      type="button"
      onClick={onRequestMoreTime}
      className="min-h-[48px] px-6 rounded-full bg-[#EFEAE2] border border-[#DDD5C7] text-[#44403C] text-sm font-semibold hover:bg-[#E4DDD1] cursor-pointer"
    >
      Play Again
    </button>
  </div>
);
