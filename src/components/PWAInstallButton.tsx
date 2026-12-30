import React, { useState } from 'react';
import { Download } from 'lucide-react';
import { usePWAInstall } from '../hooks/usePWAInstall';

export const PWAInstallButton: React.FC = () => {
  const { isInstallable, isInstalled, isIOS, install } = usePWAInstall();
  const [showIOSGuide, setShowIOSGuide] = useState(false);

  if (isInstalled) {
    return (
      <span className="text-xs font-medium text-[#2F5B48]">
        Installed on device
      </span>
    );
  }

  if (isInstallable) {
    return (
      <button
        type="button"
        onClick={install}
        className="min-h-[40px] px-4 rounded-full bg-[#3F6E5B] text-[#FAF7F2] text-xs font-semibold flex items-center gap-1.5 hover:bg-[#355E4D] cursor-pointer whitespace-nowrap"
      >
        <Download className="w-3.5 h-3.5" />
        <span>Install App Offline</span>
      </button>
    );
  }

  if (isIOS) {
    return (
      <>
        <button
          type="button"
          onClick={() => setShowIOSGuide(true)}
          className="min-h-[40px] px-4 rounded-full bg-[#EFEAE2] text-[#292524] text-xs font-semibold hover:bg-[#E4DDD1] cursor-pointer whitespace-nowrap"
        >
          Install on iPhone / iPad
        </button>

        {showIOSGuide && (
          <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/40 p-4">
            <div className="w-full max-w-sm rounded-3xl bg-[#FFFDF9] border border-[#E5DDD0] p-6 space-y-4">
              <h3 className="font-display text-xl font-bold text-[#292524]">
                Install TinySprout Offline
              </h3>
              <p className="text-sm text-[#57534E] leading-relaxed">
                1. Tap the <strong>Share</strong> button in Safari.
                <br />
                2. Scroll down and tap <strong>Add to Home Screen</strong>.
                <br />
                All picture worlds and sounds work without internet after installing.
              </p>
              <button
                type="button"
                onClick={() => setShowIOSGuide(false)}
                className="w-full min-h-[44px] rounded-full bg-[#3F6E5B] text-[#FAF7F2] text-sm font-semibold cursor-pointer"
              >
                Got it
              </button>
            </div>
          </div>
        )}
      </>
    );
  }

  return (
    <span className="text-xs text-[#78716C]">
      Offline cache active
    </span>
  );
};
