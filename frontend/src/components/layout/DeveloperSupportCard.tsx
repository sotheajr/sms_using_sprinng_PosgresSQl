import React, { useEffect, useState } from 'react';
import { Terminal, Phone, Send, LifeBuoy, Sparkles } from 'lucide-react';
import { developerApi } from '../../api/developer';
import { SupportCardDto } from '../../types';

export const DeveloperSupportCard: React.FC = () => {
  const [support, setSupport] = useState<SupportCardDto>({
    supportName: 'ផ្នែកជំនួយបច្ចេកវិទ្យា',
    supportPhone: '012 345 678',
    supportTelegram: '@school_support',
  });

  useEffect(() => {
    developerApi.getSupportCard()
      .then(res => {
        if (res && res.supportName) {
          setSupport(res);
        }
      })
      .catch(() => {
        // Fallback to initial values if not logged in or network error
      });
  }, []);

  return (
    <div className="bg-slate-800/90 border border-slate-700/70 rounded-xl p-3 text-xs text-slate-300 shadow-inner">
      <div className="flex items-center justify-between mb-1.5">
        <div className="flex items-center space-x-1.5 font-semibold text-indigo-400">
          <Terminal className="w-3.5 h-3.5" />
          <span className="truncate max-w-[140px]">{support.supportName}</span>
        </div>
        <span className="flex h-2 w-2 relative" title="ប្រព័ន្ធសកម្ម">
          <span className="animate-ping absolute inline-flex h-full w-full rounded-full bg-emerald-400 opacity-75"></span>
          <span className="relative inline-flex rounded-full h-2 w-2 bg-emerald-500"></span>
        </span>
      </div>

      <div className="space-y-1 mb-2 text-[11px] text-slate-400">
        <div className="flex items-center space-x-1.5">
          <Phone className="w-3 h-3 text-emerald-400 flex-shrink-0" />
          <a href={`tel:${support.supportPhone.replace(/\s+/g, '')}`} className="hover:text-emerald-300 transition-colors">
            {support.supportPhone}
          </a>
        </div>
        <div className="flex items-center space-x-1.5">
          <Send className="w-3 h-3 text-sky-400 flex-shrink-0" />
          <a
            href={support.supportTelegram.startsWith('http') ? support.supportTelegram : `https://t.me/${support.supportTelegram.replace('@', '')}`}
            target="_blank"
            rel="noopener noreferrer"
            className="hover:text-sky-300 transition-colors"
          >
            {support.supportTelegram}
          </a>
        </div>
      </div>

      <div className="flex items-center justify-between pt-1.5 border-t border-slate-700/50 text-[10px] text-slate-400">
        <span className="flex items-center text-slate-300">
          <LifeBuoy className="w-3 h-3 mr-1 text-indigo-400" /> V1.0.0 (Step 15)
        </span>
        <span className="text-emerald-400 font-medium flex items-center">
          <Sparkles className="w-2.5 h-2.5 mr-0.5" /> សកម្ម
        </span>
      </div>
    </div>
  );
};
