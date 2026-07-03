/**
 * SealMark · 朱砂印章
 * 阳文（白字反白 on 朱砂底），带印泥不均感和微旋转
 */

import './SealMark.css';

interface SealMarkProps {
  /** 印章内文字，1-4 字最佳 */
  children: React.ReactNode;
  /** 尺寸像素 */
  size?: number;
  /** 微旋转角度 */
  rotate?: number;
  /** 字号相对 size 的比例 */
  fontRatio?: number;
  /** 附加类名 */
  className?: string;
}

export function SealMark({
  children,
  size = 22,
  rotate = 0,
  fontRatio = 0.52,
  className = '',
}: SealMarkProps) {
  const style: React.CSSProperties = {
    width: `${size}px`,
    height: `${size}px`,
    fontSize: `${Math.round(size * fontRatio)}px`,
    transform: `rotate(${rotate}deg)`,
  };
  return (
    <span className={`seal-mark ${className}`} style={style}>
      <span className="seal-mark__inner">{children}</span>
    </span>
  );
}
