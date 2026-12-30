import React, { useEffect, useState } from 'react';
import { Lock, X } from 'lucide-react';
import { generateParentChallenge, verifyParentAnswer } from '../lib/toddlerRules';
import type { ParentChallenge } from '../types';

interface ParentGateModalProps {
  open: boolean;
  onClose: () => void;
  onUnlocked: () => void;
  reason?: string;
}

export const ParentGateModal: React.FC<ParentGateModalProps> = ({
  open,
  onClose,
  onUnlocked,
  reason = 'For grown-ups only — settings and Google Play launch tools are inside.',
}) => {
  const [challenge, setChallenge] = useState<ParentChallenge>(() => generateParentChallenge());
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    if (open) {
      setChallenge(generateParentChallenge(Date.now()));
      setError(null);
    }
  }, [open]);

  useEffect(() => {
    if (!open) return;
    const onKey = (e: KeyboardEvent) => {
      if (e.key === 'Escape') onClose();
    };
    window.addEventListener('keydown', onKey);
    return () => window.removeEventListener('keydown', onKey);
  }, [open, onClose]);

  if (!open) return null;

  const handleSelect = (option: number) => {
    if (verifyParentAnswer(challenge, option)) {
      setError(null);
      onUnlocked();
    } else {
      setError('Not quite — please try the new question.');
      setChallenge(generateParentChallenge(Date.now() + option));
    }
  };

  return (
    <div
      className="fixed inset-0 z-50 flex items-center justify-center bg-[#292524]/40 backdrop-blur-sm p-4"
      role="dialog"
      aria-modal="true"
      aria-labelledby="parent-gate-title"
    >
      <div className="w-full max-w-md rounded-3xl bg-[#FFFDF9] border border-[#E5DDD0] p-6 sm:p-8 space-y-6 animate-gentle-pop">
        <div className="flex items-start justify-between gap-4">
          <div className="flex items-center gap-3">
            <div className="w-11 h-11 rounded-2xl bg-[#E8EFEA] text-[#3F6E5B] flex items-center justify-center shrink-0">
              <Lock className="w-5 h-5" />
            </div>
            <div>
              <h2 id="parent-gate-title" className="font-display text-2xl font-bold text-[#292524]">
                Grown-Ups Check
              </h2>
              <p className="text-sm text-[#78716C] mt-0.5">{reason}</p>
            </div>
          </div>
          <button
            type="button"
            onClick={onClose}
            aria-label="Close parent check"
            className="min-h-[44px] min-w-[44px] rounded-full flex items-center justify-center text-[#78716C] hover:bg-[#F3EDE3] cursor-pointer"
          >
            <X className="w-5 h-5" />
          </button>
        </div>

        <div className="rounded-2xl bg-[#F7F3EC] border border-[#E8E0D4] py-6 px-4 text-center">
          <p className="text-sm font-medium text-[#78716C]">Solve to continue</p>
          <p className="font-display text-4xl font-bold text-[#292524] mt-1 tabular-nums">
            {challenge.prompt}
          </p>
        </div>

        {error && (
          <p className="text-sm font-medium text-[#9A3412] bg-[#FEF2F2] border border-[#FECACA] rounded-xl px-4 py-2.5 text-center" role="alert">
            {error}
          </p>
        )}

        <div className="grid grid-cols-2 gap-3">
          {challenge.options.map((opt) => (
            <button
              key={opt}
              type="button"
              onClick={() => handleSelect(opt)}
              className="min-h-[56px] rounded-2xl bg-[#EFEAE2] border border-[#DFD7C8] font-display text-2xl font-bold text-[#292524] hover:bg-[#3F6E5B] hover:text-[#FAF7F2] hover:border-[#3F6E5B] transition-colors tabular-nums cursor-pointer"
            >
              {opt}
            </button>
          ))}
        </div>

        <button
          type="button"
          onClick={onClose}
          className="w-full min-h-[44px] text-sm font-medium text-[#78716C] hover:text-[#292524] cursor-pointer"
        >
          Back to play
        </button>
      </div>
    </div>
  );
};
