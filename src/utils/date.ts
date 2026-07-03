/**
 * 日期与干支工具
 * 简化实现：以 1900-01-31（庚子日）为基准计算干支
 */

const TIAN_GAN = ['甲', '乙', '丙', '丁', '戊', '己', '庚', '辛', '壬', '癸'] as const;
const DI_ZHI = ['子', '丑', '寅', '卯', '辰', '巳', '午', '未', '申', '酉', '戌', '亥'] as const;

// 基准日：1900-01-31 为甲辰日，天干序号=0，地支序号=4
const BASE_DATE = new Date(1900, 0, 31).getTime();
const DAY_MS = 24 * 60 * 60 * 1000;

/**
 * 计算某日的干支
 */
export function getGanzhi(date: Date): { gan: string; zhi: string } {
  const dayDiff = Math.floor((date.getTime() - BASE_DATE) / DAY_MS);
  const ganIdx = ((dayDiff % 10) + 10) % 10;
  const zhiIdx = ((dayDiff + 4) % 12 + 12) % 12;
  return {
    gan: TIAN_GAN[ganIdx],
    zhi: DI_ZHI[zhiIdx],
  };
}

/**
 * 计算某日的"日种子"，用于稳定生成同一天的签
 */
export function getDaySeed(date: Date): number {
  const y = date.getFullYear();
  const m = date.getMonth() + 1;
  const d = date.getDate();
  return y * 10000 + m * 100 + d;
}

/**
 * 简单的稳定伪随机（mulberry32）
 */
export function seededRandom(seed: number): () => number {
  let s = seed >>> 0;
  return () => {
    s = (s + 0x6D2B79F5) >>> 0;
    let t = s;
    t = Math.imul(t ^ (t >>> 15), t | 1);
    t ^= t + Math.imul(t ^ (t >>> 7), t | 61);
    return ((t ^ (t >>> 14)) >>> 0) / 4294967296;
  };
}

/**
 * 格式化日期为 YYYY·M·D
 */
export function formatChineseDate(date: Date): string {
  return `${date.getFullYear()} · ${date.getMonth() + 1} · ${date.getDate()}`;
}

/**
 * 格式化日期为 YYYY-MM-DD（作为 key）
 */
export function toDateKey(date: Date): string {
  const y = date.getFullYear();
  const m = String(date.getMonth() + 1).padStart(2, '0');
  const d = String(date.getDate()).padStart(2, '0');
  return `${y}-${m}-${d}`;
}

/**
 * 从 dateKey 恢复 Date
 */
export function fromDateKey(key: string): Date {
  const [y, m, d] = key.split('-').map(Number);
  return new Date(y, m - 1, d);
}

/**
 * 中文星期
 */
export function getWeekdayCn(date: Date): string {
  return ['日', '一', '二', '三', '四', '五', '六'][date.getDay()];
}
