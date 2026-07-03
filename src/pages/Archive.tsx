/**
 * 签簿页 · v3 · 点选式验签的展示
 * 签墙:多张小签悬挂,已验签的显示朱砂"验"字标记
 */

import { useMemo, useState } from 'react';
import { SealMark } from '../components/SealMark';
import { TalismanSlip } from '../components/TalismanSlip';
import type { DailySign, VerifyRecord } from '../types/sign';
import { formatChineseDate, fromDateKey, toDateKey } from '../utils/date';
import { generateDailySign } from '../utils/sign';
import { getAllVerifies, getVerify } from '../utils/storage';
import './Archive.css';

const DAYS_TO_SHOW = 21;

interface ArchiveItem {
  dateKey: string;
  sign: DailySign;
  verify: VerifyRecord | null;
  isToday: boolean;
}

export function Archive() {
  const today = useMemo(() => new Date(), []);
  const [selected, setSelected] = useState<string | null>(null);

  const items = useMemo<ArchiveItem[]>(() => {
    const list: ArchiveItem[] = [];
    for (let i = 0; i < DAYS_TO_SHOW; i++) {
      const d = new Date(today);
      d.setDate(d.getDate() - i);
      const key = toDateKey(d);
      list.push({
        dateKey: key,
        sign: generateDailySign(d),
        verify: getVerify(key),
        isToday: i === 0,
      });
    }
    return list;
  }, [today]);

  const allVerifies = useMemo(() => getAllVerifies(), []);
  const verifiedCount = allVerifies.length;

  return (
    <section className="archive">
      <header className="archive__header rise-in">
        <div className="archive__title">签 簿</div>
        <div className="archive__stats">
          <span>已 验 {verifiedCount}</span>
        </div>
      </header>

      <div className="archive__intro caption rise-in rise-in--d1">
        近 廿 一 日 · 悬 签 于 此
      </div>

      <ul className="archive__wall rise-in rise-in--d2">
        {items.map((item, i) => {
          const d = fromDateKey(item.dateKey);
          return (
            <li
              key={item.dateKey}
              className={`archive__slot ${item.isToday ? 'is-today' : ''}`}
              onClick={() => setSelected(item.dateKey)}
              style={{ animationDelay: `${0.2 + i * 0.03}s` }}
            >
              <div className="archive__slot-inner">
                <TalismanSlip sign={item.sign} small drop={false} sway={false} />
                {item.verify && (
                  <div className="archive__verify-mark">
                    <SealMark size={22} rotate={-4} fontRatio={0.5}>验</SealMark>
                  </div>
                )}
              </div>
              <div className="archive__slot-date footnote">
                {d.getMonth() + 1} · {String(d.getDate()).padStart(2, '0')}
              </div>
            </li>
          );
        })}
      </ul>

      {selected && (
        <div className="archive__modal" onClick={() => setSelected(null)}>
          <div className="archive__modal-inner" onClick={(e) => e.stopPropagation()}>
            <button
              className="archive__modal-close"
              onClick={() => setSelected(null)}
              aria-label="关闭"
            >
              ×
            </button>
            <TalismanSlip
              sign={generateDailySign(fromDateKey(selected))}
              drop={false}
              sway={false}
            />
            {(() => {
              const v = getVerify(selected);
              return v ? (
                <div className="archive__modal-verify">
                  <div className="caption archive__modal-vlabel">你 的 验 签</div>
                  {v.mostAccurate && (
                    <div className="archive__modal-vrow">
                      <span className="archive__modal-vlbl">中</span>
                      <span className="archive__modal-vtxt">{v.mostAccurate.text}</span>
                    </div>
                  )}
                  {v.mostAbsurd && (
                    <div className="archive__modal-vrow">
                      <span className="archive__modal-vlbl archive__modal-vlbl--ji">谬</span>
                      <span className="archive__modal-vtxt">{v.mostAbsurd.text}</span>
                    </div>
                  )}
                  <div className="footnote archive__modal-vdate">
                    {formatChineseDate(fromDateKey(selected))}
                  </div>
                </div>
              ) : (
                <div className="archive__modal-empty footnote">
                  这 一 日 · 未 验 签
                </div>
              );
            })()}
          </div>
        </div>
      )}
    </section>
  );
}
