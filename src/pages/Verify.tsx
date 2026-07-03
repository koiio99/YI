/**
 * 验签页 · v3 · 点选式
 * 用户从今日签的 6 条(宜3 + 忌3)中:
 *   - 选一条最准
 *   - 选一条最扯(可选)
 * 不用打字,不用滑条
 */

import { useEffect, useMemo, useState } from 'react';
import { HangingRope } from '../components/HangingRope';
import { SealMark } from '../components/SealMark';
import { formatChineseDate } from '../utils/date';
import { generateDailySign } from '../utils/sign';
import { getVerify, saveVerify } from '../utils/storage';
import type { PickRef, VerifyRecord } from '../types/sign';
import './Verify.css';

type Phase = 'accurate' | 'absurd' | 'done';

export function Verify() {
  const today = useMemo(() => new Date(), []);
  const sign = useMemo(() => generateDailySign(today), [today]);

  const [accurate, setAccurate] = useState<PickRef | null>(null);
  const [absurd, setAbsurd] = useState<PickRef | null>(null);
  const [phase, setPhase] = useState<Phase>('accurate');
  const [existing, setExisting] = useState<VerifyRecord | null>(null);
  const [stamped, setStamped] = useState(false);

  useEffect(() => {
    const prev = getVerify(sign.dateKey);
    if (prev) {
      setExisting(prev);
      setAccurate(prev.mostAccurate ?? null);
      setAbsurd(prev.mostAbsurd ?? null);
      setPhase('done');
    }
  }, [sign.dateKey]);

  const pickAccurate = (ref: PickRef) => {
    setAccurate(ref);
    setPhase('absurd');
  };

  const pickAbsurd = (ref: PickRef) => {
    setAbsurd(ref);
  };

  const handleStamp = () => {
    if (!accurate) return;
    const record: VerifyRecord = {
      dateKey: sign.dateKey,
      mostAccurate: accurate,
      mostAbsurd: absurd ?? undefined,
      verifiedAt: Date.now(),
    };
    saveVerify(record);
    setExisting(record);
    setStamped(true);
    setPhase('done');
    setTimeout(() => setStamped(false), 1800);
  };

  const restart = () => {
    setAccurate(null);
    setAbsurd(null);
    setPhase('accurate');
    setStamped(false);
  };

  const allRefs: PickRef[] = [
    ...sign.yi.map((text, i) => ({ kind: 'yi' as const, index: i, text })),
    ...sign.ji.map((text, i) => ({ kind: 'ji' as const, index: i, text })),
  ];

  const isSelected = (ref: PickRef, target: PickRef | null) =>
    target !== null && target.kind === ref.kind && target.index === ref.index;

  return (
    <section className="verify">
      <HangingRope length={36} />

      <div className="verify__paper rise-in">
        <div className="verify__holes">
          <span className="verify__hole" />
          <span className="verify__hole" />
        </div>

        <div className="verify__paper-inner">
          <div className="verify__cap caption">对 今 日</div>
          <div className="verify__date footnote">{formatChineseDate(today)}</div>

          {/* 步骤 1:最准 */}
          <div className="verify__section">
            <div className="verify__ask">
              <span className="verify__ask-num">一</span>
              <span className="verify__ask-text">最  准  的  一  条</span>
            </div>

            <ul className="verify__options">
              {allRefs.map((ref) => {
                const selected = isSelected(ref, accurate);
                const absurdMarked = isSelected(ref, absurd);
                return (
                  <li
                    key={`a-${ref.kind}-${ref.index}`}
                    className={[
                      'verify__opt',
                      `verify__opt--${ref.kind}`,
                      selected ? 'is-selected' : '',
                      absurdMarked ? 'is-absurd' : '',
                    ].filter(Boolean).join(' ')}
                    onClick={() => pickAccurate(ref)}
                  >
                    <span className="verify__opt-tag">{ref.kind === 'yi' ? '宜' : '忌'}</span>
                    <span className="verify__opt-text">{ref.text}</span>
                    {selected && <span className="verify__opt-check">✓</span>}
                  </li>
                );
              })}
            </ul>
          </div>

          {/* 步骤 2:最扯(选完最准才出现) */}
          {(phase !== 'accurate' || existing) && (
            <div className="verify__section verify__section--absurd">
              <div className="verify__ask">
                <span className="verify__ask-num">二</span>
                <span className="verify__ask-text">最  扯  的  一  条</span>
                <span className="verify__ask-hint footnote">(可 略)</span>
              </div>

              <ul className="verify__options">
                {allRefs.map((ref) => {
                  const accurateMarked = isSelected(ref, accurate);
                  const selected = isSelected(ref, absurd);
                  return (
                    <li
                      key={`b-${ref.kind}-${ref.index}`}
                      className={[
                        'verify__opt',
                        `verify__opt--${ref.kind}`,
                        selected ? 'is-absurd-selected' : '',
                        accurateMarked ? 'is-disabled' : '',
                      ].filter(Boolean).join(' ')}
                      onClick={() => !accurateMarked && pickAbsurd(ref)}
                    >
                      <span className="verify__opt-tag">{ref.kind === 'yi' ? '宜' : '忌'}</span>
                      <span className="verify__opt-text">{ref.text}</span>
                      {selected && <span className="verify__opt-check verify__opt-check--absurd">×</span>}
                      {accurateMarked && <span className="verify__opt-lock">已选为最准</span>}
                    </li>
                  );
                })}
              </ul>
            </div>
          )}

          {/* 落章按钮或已验签展示 */}
          <div className="verify__action">
            {existing && !stamped ? (
              <>
                <div className="verify__result">
                  <div className="verify__result-row">
                    <SealMark size={22}>验</SealMark>
                    <span className="verify__result-label">中</span>
                    <span className="verify__result-text">{existing.mostAccurate?.text ?? '—'}</span>
                  </div>
                  {existing.mostAbsurd && (
                    <div className="verify__result-row">
                      <SealMark size={22} rotate={-4}>谬</SealMark>
                      <span className="verify__result-label">谬</span>
                      <span className="verify__result-text">{existing.mostAbsurd.text}</span>
                    </div>
                  )}
                </div>
                <button className="verify__stamp-btn verify__stamp-btn--again" onClick={restart}>
                  重 新 验 签
                </button>
                <div className="verify__prev footnote">
                  已 于 {new Date(existing.verifiedAt).toLocaleString('zh-CN', {
                    month: 'numeric', day: 'numeric', hour: '2-digit', minute: '2-digit',
                  })} 验 签
                </div>
              </>
            ) : (
              <button
                className="verify__stamp-btn"
                onClick={handleStamp}
                disabled={!accurate}
              >
                {accurate ? '落 章' : '请 先 选 一 条 最 准'}
              </button>
            )}
          </div>
        </div>
      </div>

      {stamped && (
        <div className="verify__stamp-overlay">
          <div className="verify__seal-fall">
            <SealMark size={130} rotate={-6} fontRatio={0.5} className="seal-mark--large">验</SealMark>
          </div>
        </div>
      )}
    </section>
  );
}
