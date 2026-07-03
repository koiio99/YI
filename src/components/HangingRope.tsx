/**
 * HangingRope · 麻绳挂钩
 * 从画面上方一个点垂下两条绳，分开到签顶两个挂孔
 */

import './HangingRope.css';

interface HangingRopeProps {
  length?: number;
  className?: string;
}

export function HangingRope({ length = 44, className = '' }: HangingRopeProps) {
  const width = 40;
  const spread = 9; // 底部两绳间距一半
  const centerX = width / 2;
  return (
    <div className={`hanging-rope ${className}`} style={{ height: length }}>
      <svg
        width={width}
        height={length}
        viewBox={`0 0 ${width} ${length}`}
        xmlns="http://www.w3.org/2000/svg"
      >
        {/* 顶部悬挂结（视觉上悬钩） */}
        <ellipse
          cx={centerX}
          cy={2}
          rx="3.5"
          ry="2"
          fill="var(--rope)"
        />

        {/* 左绳：从顶结到左挂孔 */}
        <path
          d={`M ${centerX - 0.5} 3 Q ${centerX - spread * 0.3} ${length * 0.5} ${centerX - spread} ${length}`}
          stroke="var(--rope)"
          strokeWidth="1.6"
          fill="none"
          strokeLinecap="round"
        />
        {/* 左绳暗纹（模拟绞纹） */}
        <path
          d={`M ${centerX - 0.5} 3 Q ${centerX - spread * 0.3} ${length * 0.5} ${centerX - spread} ${length}`}
          stroke="var(--rope-shadow)"
          strokeWidth="0.6"
          fill="none"
          strokeLinecap="round"
          strokeDasharray="2 3"
          opacity="0.65"
        />

        {/* 右绳 */}
        <path
          d={`M ${centerX + 0.5} 3 Q ${centerX + spread * 0.3} ${length * 0.5} ${centerX + spread} ${length}`}
          stroke="var(--rope)"
          strokeWidth="1.6"
          fill="none"
          strokeLinecap="round"
        />
        <path
          d={`M ${centerX + 0.5} 3 Q ${centerX + spread * 0.3} ${length * 0.5} ${centerX + spread} ${length}`}
          stroke="var(--rope-shadow)"
          strokeWidth="0.6"
          fill="none"
          strokeLinecap="round"
          strokeDasharray="2 3"
          opacity="0.65"
        />
      </svg>
    </div>
  );
}
