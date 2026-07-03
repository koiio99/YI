/**
 * 签卡片 · 产品门面
 * 严格三色纪律：宣纸底 + 徽墨字 + 朱砂强调
 */

import type { DailySign } from '../types/sign';
import { formatChineseDate, fromDateKey } from '../utils/date';
import './SignCard.css';

interface SignCardProps {
  sign: DailySign;
  /** 是否启用入场动画 */
  animate?: boolean;
}

export function SignCard({ sign, animate = true }: SignCardProps) {
  const date = fromDateKey(sign.dateKey);
  const cls = (base: string, d: number) =>
    animate ? `${base} rise-in rise-in--d${d}` : base;

  return (
    <article className="sign-card">
      {/* 干支大字 */}
      <div className={cls('sign-card__ganzhi', 1)}>
        <span className="ganzhi">
          {sign.gan}
          <span className="ganzhi__sep">·</span>
          {sign.zhi}
        </span>
      </div>

      {/* 朱砂短线 */}
      <hr className={cls('ink-line ink-line--short sign-card__rule', 2)} />

      {/* 今日 flag */}
      <div className={cls('sign-card__flag', 2)}>
        <div className="caption sign-card__flag-label">今 日</div>
        <div className="sign-card__flag-name">【 {sign.flag} 】</div>
      </div>

      {/* 宜 */}
      <ul className={cls('sign-card__list sign-card__list--yi', 3)}>
        {sign.yi.map((line, i) => (
          <li key={`yi-${i}`} className="sign-card__row">
            <span className="sign-card__tag sign-card__tag--yi">宜</span>
            <span className="sign-card__text">{line}</span>
          </li>
        ))}
      </ul>

      <hr className={cls('ink-line ink-line--dashed sign-card__soft-rule', 4)} />

      {/* 忌 */}
      <ul className={cls('sign-card__list sign-card__list--ji', 4)}>
        {sign.ji.map((line, i) => (
          <li key={`ji-${i}`} className="sign-card__row">
            <span className="sign-card__tag sign-card__tag--ji">忌</span>
            <span className="sign-card__text sign-card__text--ji">{line}</span>
          </li>
        ))}
      </ul>

      <hr className={cls('ink-line ink-line--dashed sign-card__soft-rule', 5)} />

      {/* 吉凶时辰 */}
      <div className={cls('sign-card__hours', 5)}>
        <div className="sign-card__hour">
          <span className="sign-card__hour-label">吉时</span>
          <span className="sign-card__hour-value">{sign.luckyHour}</span>
        </div>
        <div className="sign-card__hour">
          <span className="sign-card__hour-label sign-card__hour-label--ji">凶时</span>
          <span className="sign-card__hour-value sign-card__hour-value--ji">{sign.unluckyHour}</span>
        </div>
      </div>

      {/* 日期落款 */}
      <div className={cls('sign-card__date footnote', 6)}>
        {formatChineseDate(date)}
      </div>
    </article>
  );
}
