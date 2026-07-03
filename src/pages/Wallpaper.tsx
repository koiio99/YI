/**
 * 锁屏预览页
 * - 模拟 Android 锁屏（1080×2400 比例）
 * - 顶部时间/日期区（避开签,预留系统时间位置）
 * - 中下部悬挂一张竖签
 * - "存为壁纸"按钮：生成高清 PNG
 */

import { toPng } from 'html-to-image';
import { useMemo, useRef, useState } from 'react';
import { TalismanSlip } from '../components/TalismanSlip';
import { formatChineseDate, getWeekdayCn } from '../utils/date';
import { generateDailySign } from '../utils/sign';
import './Wallpaper.css';

export function Wallpaper() {
  const today = useMemo(() => new Date(), []);
  const sign = useMemo(() => generateDailySign(today), [today]);
  const weekday = getWeekdayCn(today);
  const wallpaperRef = useRef<HTMLDivElement>(null);
  const [downloading, setDownloading] = useState(false);
  const [tip, setTip] = useState<string>('');

  const now = useMemo(() => {
    const h = String(today.getHours()).padStart(2, '0');
    const m = String(today.getMinutes()).padStart(2, '0');
    return `${h}:${m}`;
  }, [today]);

  const handleDownload = async () => {
    if (!wallpaperRef.current) return;
    setDownloading(true);
    setTip('');
    try {
      // 生成 3x 高清（1080 × 2400）
      const dataUrl = await toPng(wallpaperRef.current, {
        pixelRatio: 3,
        cacheBust: true,
        backgroundColor: '#000000',
        skipFonts: true,
        style: {
          fontFamily:
            "'Noto Serif SC','Source Han Serif SC','STSong','SongTi SC','FangSong','SimSun',serif",
        },
      });
      const link = document.createElement('a');
      link.download = `yi-${sign.dateKey}.png`;
      link.href = dataUrl;
      link.click();
      setTip('已下载 · 长按图片保存至相册,设为锁屏壁纸');
    } catch (e) {
      setTip('生成失败,请重试');
    } finally {
      setDownloading(false);
      setTimeout(() => setTip(''), 4000);
    }
  };

  return (
    <section className="wp">
      <div className="wp__title-row rise-in">
        <div className="wp__title">锁 屏</div>
        <div className="wp__subtitle footnote">存 为 壁 纸 · 每 日 更 替</div>
      </div>

      {/* 手机预览框 */}
      <div className="wp__frame rise-in rise-in--d1">
        <div className="wp__notch" />
        <div
          className="wp__canvas"
          ref={wallpaperRef}
        >
          {/* 系统时间区（预留） */}
          <div className="wp__syshead">
            <div className="wp__weekday">{weekday === '日' || weekday === '六' ? `星期${weekday}` : `星期${weekday}`}</div>
            <div className="wp__time">{now}</div>
            <div className="wp__ymd">{formatChineseDate(today)}</div>
          </div>

          {/* 签 */}
          <div className="wp__slip">
            <TalismanSlip
              sign={sign}
              withRope
              drop={false}
              sway={false}
            />
          </div>

          {/* 底部提示（占位不显示,避免遮系统 UI）*/}
          <div className="wp__bottom">
            <div className="wp__mark">宜</div>
          </div>
        </div>
      </div>

      {/* 存为壁纸按钮 */}
      <div className="wp__actions rise-in rise-in--d2">
        <button
          className="wp__btn"
          onClick={handleDownload}
          disabled={downloading}
        >
          {downloading ? '生 成 中 …' : '存 为 壁 纸'}
        </button>
        {tip && <div className="wp__tip footnote">{tip}</div>}
      </div>

      <div className="wp__hint footnote rise-in rise-in--d3">
        建议尺寸 1080 × 2400 · 通用 Android 锁屏
      </div>
    </section>
  );
}
