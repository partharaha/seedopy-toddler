import React, { useEffect, useRef } from 'react';
import { ArrowLeft, Check, Sprout } from 'lucide-react';
import { APP_ICON_PATH } from '../data/curriculum';
import { LANDING_INTRO_DURATION_MS, type LandingPhase } from '../lib/toddlerRules';

interface LandingExperienceProps {
  phase: Exclude<LandingPhase, 'home'>;
  onIntroComplete: () => void;
  onSelectAgeResponse: (isToddlerTwoToThree: boolean) => void;
  onReturnToAgeCheck: () => void;
}

export const LandingExperience: React.FC<LandingExperienceProps> = ({
  phase,
  onIntroComplete,
  onSelectAgeResponse,
  onReturnToAgeCheck,
}) => {
  const onIntroCompleteRef = useRef(onIntroComplete);
  onIntroCompleteRef.current = onIntroComplete;

  useEffect(() => {
    if (phase !== 'intro') return;
    const timer = window.setTimeout(() => {
      onIntroCompleteRef.current();
    }, LANDING_INTRO_DURATION_MS);
    return () => window.clearTimeout(timer);
  }, [phase]);

  if (phase === 'intro') {
    return (
      <section
        data-testid="landing-intro"
        aria-label="Welcome to TinySprout"
        className="min-h-[72vh] flex flex-col items-center justify-center py-4"
      >
        <div className="w-full max-w-2xl rounded-3xl bg-[#FFFDF9] border border-[#E6DFD3] p-6 sm:p-10 text-center space-y-6 animate-gentle-pop">
          {/* Calm 5-second Storybook Animation Depicting TinySprout's Purpose */}
          <div className="relative mx-auto max-w-lg rounded-3xl bg-[#FBF6EE] border border-[#EFE6D8] px-4 py-6 sm:px-8 sm:py-8 overflow-hidden">
            {/* Soft Sky Sun & Musical Note */}
            <div className="flex items-center justify-between px-2 mb-2">
              <svg viewBox="0 0 60 60" className="w-11 h-11 animate-gentle-float" aria-hidden="true">
                <circle cx="30" cy="30" r="15" fill="#EAB44A" />
                <circle cx="25" cy="28" r="2" fill="#2D241E" />
                <circle cx="35" cy="28" r="2" fill="#2D241E" />
                <path d="M26 33 Q30 37 34 33" stroke="#2D241E" strokeWidth="2" fill="none" strokeLinecap="round" />
              </svg>

              <svg viewBox="0 0 48 48" className="w-9 h-9 animate-intro-note" aria-hidden="true">
                <path d="M20 34V14l14-4v20" stroke="#3F6E5B" strokeWidth="3.5" strokeLinecap="round" strokeLinejoin="round" fill="none" />
                <circle cx="15" cy="35" r="5" fill="#C45B4B" />
                <circle cx="29" cy="31" r="5" fill="#D49A3A" />
              </svg>
            </div>

            {/* 4 Learning Blooms around the Growing Sprout */}
            <div className="grid grid-cols-[1fr_auto_1fr] items-center gap-3 sm:gap-5 my-2">
              {/* Left Blooms: Letters & First Words */}
              <div className="space-y-3 flex flex-col items-end">
                <div className="animate-intro-bloom-1 rounded-2xl bg-[#FFFDF9] border border-[#E6DFD3] px-3.5 py-2.5 flex items-center gap-2.5">
                  <span className="font-display text-xl sm:text-2xl font-bold text-[#C45B4B]">Aa</span>
                  <span className="text-xs sm:text-sm font-semibold text-[#44403C]">Letters</span>
                </div>

                <div className="animate-intro-bloom-3 rounded-2xl bg-[#FFFDF9] border border-[#E6DFD3] px-3.5 py-2.5 flex items-center gap-2">
                  <svg viewBox="0 0 40 40" className="w-6 h-6 shrink-0" aria-hidden="true">
                    <circle cx="14" cy="20" r="8" fill="#C45B4B" />
                    <polygon points="28,12 36,28 20,28" fill="#D49A3A" />
                  </svg>
                  <span className="text-xs sm:text-sm font-semibold text-[#44403C]">Shapes</span>
                </div>
              </div>

              {/* Center Growing TinySprout Seedling */}
              <div className="flex flex-col items-center justify-center px-1">
                <svg viewBox="0 0 120 120" className="w-24 h-24 sm:w-28 sm:h-28" aria-hidden="true">
                  {/* Warm soil mound */}
                  <ellipse cx="60" cy="100" rx="34" ry="9" fill="#C9B7A2" />
                  {/* Sprout stem */}
                  <rect
                    x="57"
                    y="48"
                    width="6"
                    height="50"
                    rx="3"
                    fill="#3F6E5B"
                    className="animate-intro-stem"
                  />
                  {/* Left tender leaf */}
                  <path
                    d="M58 64 C36 60 28 42 40 34 C50 28 58 44 58 64 Z"
                    fill="#6B9E78"
                    className="animate-intro-leaf-left"
                  />
                  {/* Right tender leaf */}
                  <path
                    d="M62 56 C84 52 92 34 80 26 C70 20 62 36 62 56 Z"
                    fill="#4E8464"
                    className="animate-intro-leaf-right"
                  />
                </svg>
              </div>

              {/* Right Blooms: Counting & Peekaboo */}
              <div className="space-y-3 flex flex-col items-start">
                <div className="animate-intro-bloom-2 rounded-2xl bg-[#FFFDF9] border border-[#E6DFD3] px-3.5 py-2.5 flex items-center gap-2">
                  <span className="inline-flex items-center gap-1" aria-hidden="true">
                    <span className="w-3.5 h-3.5 rounded-full bg-[#C45B4B]" />
                    <span className="w-3.5 h-3.5 rounded-full bg-[#D49A3A]" />
                    <span className="w-3.5 h-3.5 rounded-full bg-[#4A7C9B]" />
                  </span>
                  <span className="text-xs sm:text-sm font-semibold text-[#44403C]">1–10</span>
                </div>

                <div className="animate-intro-bloom-4 rounded-2xl bg-[#FFFDF9] border border-[#E6DFD3] px-3.5 py-2.5 flex items-center gap-2">
                  <svg viewBox="0 0 36 36" className="w-6 h-6 shrink-0" aria-hidden="true">
                    <circle cx="18" cy="20" r="10" fill="#B5842A" />
                    <ellipse cx="13" cy="9" rx="3" ry="6" fill="#C99B3B" />
                    <ellipse cx="23" cy="9" rx="3" ry="6" fill="#C99B3B" />
                    <circle cx="15" cy="19" r="1.5" fill="#2D241E" />
                    <circle cx="21" cy="19" r="1.5" fill="#2D241E" />
                  </svg>
                  <span className="text-xs sm:text-sm font-semibold text-[#44403C]">Peekaboo</span>
                </div>
              </div>
            </div>
          </div>

          <div className="space-y-2">
            <h1 className="font-display text-3xl sm:text-4xl font-bold tracking-tight text-[#292524]">
              Welcome to TinySprout
            </h1>
            <p className="text-base sm:text-lg text-[#57534E] max-w-md mx-auto">
              A calm, ad-free picture book world where little ones explore letters, numbers, first words, and play.
            </p>
          </div>

          {/* 5-second visual progress */}
          <div className="max-w-xs mx-auto space-y-2.5">
            <div className="h-2 w-full rounded-full bg-[#EFEAE2] overflow-hidden">
              <div className="h-full w-full rounded-full bg-[#3F6E5B] animate-intro-progress" />
            </div>
            <button
              type="button"
              onClick={onIntroComplete}
              className="text-xs font-medium text-[#78716C] hover:text-[#292524] underline cursor-pointer"
            >
              Skip
            </button>
          </div>
        </div>
      </section>
    );
  }

  if (phase === 'ageCheck') {
    return (
      <section
        data-testid="landing-age-check"
        aria-label="Age check"
        className="min-h-[70vh] flex flex-col items-center justify-center py-4"
      >
        <div className="w-full max-w-lg rounded-3xl bg-[#FFFDF9] border border-[#E6DFD3] p-8 sm:p-10 text-center space-y-7 animate-gentle-pop">
          <img
            src={APP_ICON_PATH}
            alt="TinySprout icon"
            referrerPolicy="no-referrer"
            className="w-20 h-20 rounded-2xl object-cover border border-[#E5DDD0] mx-auto"
          />

          <div className="space-y-2">
            <h1 className="font-display text-3xl sm:text-4xl font-bold tracking-tight text-[#292524]">
              Is your toddler aged 2–3?
            </h1>
            <p className="text-base text-[#57534E]">
              TinySprout is crafted especially for toddlers aged 2 to 3 years.
            </p>
          </div>

          <div className="grid grid-cols-1 sm:grid-cols-2 gap-3.5 pt-1">
            <button
              type="button"
              onClick={() => onSelectAgeResponse(true)}
              className="min-h-[56px] px-6 rounded-full bg-[#3F6E5B] text-[#FAF7F2] font-display font-semibold text-lg flex items-center justify-center gap-2 hover:bg-[#355E4D] active:scale-[0.97] transition-transform cursor-pointer"
            >
              <Check className="w-5 h-5" />
              <span>Yes</span>
            </button>

            <button
              type="button"
              onClick={() => onSelectAgeResponse(false)}
              className="min-h-[56px] px-6 rounded-full bg-[#EFEAE2] border border-[#DDD5C7] text-[#292524] font-display font-semibold text-lg flex items-center justify-center hover:bg-[#E4DDD1] active:scale-[0.97] transition-transform cursor-pointer"
            >
              <span>No</span>
            </button>
          </div>
        </div>
      </section>
    );
  }

  return (
    <section
      data-testid="landing-under-development"
      aria-label="App for grown-ups notice"
      className="min-h-[70vh] flex flex-col items-center justify-center py-4"
    >
      <div className="w-full max-w-lg rounded-3xl bg-[#FFFDF9] border border-[#E6DFD3] p-8 sm:p-10 text-center space-y-6 animate-gentle-pop">
        <div className="w-20 h-20 rounded-full bg-[#FBF3E4] border border-[#EAE0CC] flex items-center justify-center mx-auto text-[#3F6E5B]">
          <Sprout className="w-10 h-10" />
        </div>

        <div className="space-y-3">
          <h1 className="font-display text-3xl sm:text-4xl font-bold tracking-tight text-[#292524]">
            Coming Soon for Grown-Ups
          </h1>
          <p className="text-lg font-medium text-[#44403C]">
            Our app for grown-up is still under development.
          </p>
          <p className="text-base text-[#57534E]">
            Check back after few days.
          </p>
        </div>

        <div className="pt-2">
          <button
            type="button"
            onClick={onReturnToAgeCheck}
            className="min-h-[50px] px-6 rounded-full bg-[#EFEAE2] text-[#292524] font-semibold text-sm inline-flex items-center gap-2 hover:bg-[#E4DDD1] active:scale-[0.97] transition-transform cursor-pointer"
          >
            <ArrowLeft className="w-4 h-4" />
            <span>Back</span>
          </button>
        </div>
      </div>
    </section>
  );
};
