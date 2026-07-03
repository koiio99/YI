/**
 * 签生成规则引擎
 * 纯规则 + 词库，按当日种子稳定生成
 */

import { FLAGS, JI, LUCKY_HOURS, UNLUCKY_HOURS, YI } from '../data/lexicon';
import type { DailySign } from '../types/sign';
import { getDaySeed, getGanzhi, seededRandom, toDateKey } from './date';

/**
 * 从数组中按种子稳定抽取 n 个不重复元素
 */
function pickN<T>(arr: T[], n: number, rand: () => number): T[] {
  const copy = arr.slice();
  const result: T[] = [];
  for (let i = 0; i < n && copy.length > 0; i++) {
    const idx = Math.floor(rand() * copy.length);
    result.push(copy[idx]);
    copy.splice(idx, 1);
  }
  return result;
}

function pickOne<T>(arr: T[], rand: () => number): T {
  return arr[Math.floor(rand() * arr.length)];
}

/**
 * 生成某一天的签
 */
export function generateDailySign(date: Date): DailySign {
  const seed = getDaySeed(date);
  const rand = seededRandom(seed);
  const { gan, zhi } = getGanzhi(date);

  return {
    dateKey: toDateKey(date),
    gan,
    zhi,
    flag: pickOne(FLAGS, rand),
    yi: pickN(YI, 3, rand),
    ji: pickN(JI, 3, rand),
    luckyHour: pickOne(LUCKY_HOURS, rand),
    unluckyHour: pickOne(UNLUCKY_HOURS, rand),
  };
}
