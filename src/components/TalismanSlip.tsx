/**
 * TalismanSlip · 竖版签条 v4
 * 完全流式布局,不用 absolute 定位,让字体自然撑开高度
 */

import type { DailySign } from '../types/sign';
import { HangingRope } from './HangingRope';
import { SealMark } from './SealMark';
import './TalismanSlip.css';

interface TalismanSlipProps {
  sign: DailySign;
  withRope?: boolean;
  drop?: boolean;
  sway?: boolean;
  small?: boolean;
}

export function TalismanSlip({
  sign,
  withRope = true,
  drop = true,
  sway = true,
  small = false,
}: TalismanSlipProps) {
  const cls = [
    'talisman',
    small ? 'talisman--small' : '',
    drop ? 'talisman--drop' : '',
    sway && !small ? 'talisman--sway' : '',
  ].filter(Boolean).join(' ');

  return (
    <div className="talisman-wrap">
      {withRope && <HangingRope length={small ? 22 : 44} />}
      <div className={cls}>
        <div className="talisman__holes">
          <span className="talisman__hole" />
          <span className="talisman__hole" />
        </div>

        <div className="talisman__paper">
          {/* 主体 · 右起 4 列 */}
          <div className="talisman__body">
            {/* 忌 */}
            <div className="talisman__col talisman__col--ji">
              <SealMark size={20} rotate={2}>忌</SealMark>
              <div className="talisman__lines">
                {sign.ji.map((line, i) => (
                  <p key={`ji-${i}`} className="talisman__line talisman__line--ji">{line}</p>
                ))}
              </div>
            </div>

            {/* 宜 */}
            <div className="talisman__col talisman__col--yi">
              <SealMark size={20} rotate={-3}>宜</SealMark>
              <div className="talisman__lines">
                {sign.yi.map((line, i) => (
                  <p key={`yi-${i}`} className="talisman__line">{line}</p>
                ))}
              </div>
            </div>

            {/* flag */}
            <div className="talisman__flag">
              <div className="talisman__flag-tag">今日</div>
              <div className="talisman__flag-name">{sign.flag}</div>
            </div>

            {/* 干支 */}
            <div className="talisman__gz">
              <span>{sign.gan}</span>
              <span>{sign.zhi}</span>
            </div>
          </div>

          {/* 时辰行 */}
          <div className="talisman__timerow">
            <div className="talisman__time-item">
              <span className="talisman__time-label">吉</span>
              <span className="talisman__time-value">{sign.luckyHour}</span>
            </div>
            <span className="talisman__time-divider" />
            <div className="talisman__time-item talisman__time-item--ji">
              <span className="talisman__time-label">凶</span>
              <span className="talisman__time-value">{sign.unluckyHour}</span>
            </div>
          </div>

          {/* 落款印 */}
          <div className="talisman__seal-slot">
            <SealMark
              size={small ? 28 : 44}
              rotate={-4}
              fontRatio={0.34}
              className="seal-mark--large"
            >
              {sign.gan}{sign.zhi}
            </SealMark>
          </div>
        </div>
      </div>
    </div>
  );
}
