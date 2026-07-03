/**
 * 今日签 · v2
 * 一张竖签悬挂居中，画面极简
 */

import { useMemo } from 'react';
import { TalismanSlip } from '../components/TalismanSlip';
import { getWeekdayCn } from '../utils/date';
import { generateDailySign } from '../utils/sign';
import './Today.css';

export function Today() {
  const today = useMemo(() => new Date(), []);
  const sign = useMemo(() => generateDailySign(today), [today]);
  const weekday = getWeekdayCn(today);

  return (
    <section className="today">
      {/* 顶部极小 meta，靠边 */}
      <div className="today__meta rise-in">
        <span className="today__gz">{sign.gan}{sign.zhi}</span>
        <span className="today__meta-dot">·</span>
        <span className="today__weekday">星期{weekday}</span>
      </div>

      {/* 悬挂的签 · 撑满可用高度 */}
      <div className="today__hang">
        <TalismanSlip sign={sign} />
      </div>

      {/* 底部极小提示 */}
      <div className="today__hint footnote rise-in rise-in--d4">
        今 日 一 签 · 至 明 晨 更 替
      </div>
    </section>
  );
}
