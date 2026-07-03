/**
 * 底部导航 · 三字，无图标
 */

import type { TabKey } from '../types/sign';
import './BottomNav.css';

interface BottomNavProps {
  active: TabKey;
  onChange: (tab: TabKey) => void;
}

const TABS: Array<{ key: TabKey; label: string }> = [
  { key: 'today', label: '今 日' },
  { key: 'verify', label: '验 签' },
  { key: 'archive', label: '签 簿' },
  { key: 'wallpaper', label: '锁 屏' },
];

export function BottomNav({ active, onChange }: BottomNavProps) {
  return (
    <nav className="bottom-nav">
      <div className="bottom-nav__inner">
        {TABS.map((tab) => (
          <button
            key={tab.key}
            className={`bottom-nav__item ${active === tab.key ? 'is-active' : ''}`}
            onClick={() => onChange(tab.key)}
          >
            <span className="bottom-nav__label">{tab.label}</span>
            {active === tab.key && <span className="bottom-nav__dot" />}
          </button>
        ))}
      </div>
    </nav>
  );
}
