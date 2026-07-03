/**
 * 签生成规则引擎（后端版）
 */

import { FLAGS, JI, LUCKY_HOURS, UNLUCKY_HOURS, YI } from './lexicon';
import { getDaySeed, getGanzhi, seededRandom, toDateKey } from './date';

export interface DailySign {
  dateKey: string;
  gan: string;
  zhi: string;
  flag: string;
  yi: string[];
  ji: string[];
  luckyHour: string;
  unluckyHour: string;
}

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

export function generateDailySign(date: Date): DailySign {
  const seed = getDaySeed(date);
  const rand = seededRandom(seed);
  const { gan, zhi } = getGanzhi(date);
  return {
    dateKey: toDateKey(date),
    gan, zhi,
    flag: pickOne(FLAGS, rand),
    yi: pickN(YI, 3, rand),
    ji: pickN(JI, 3, rand),
    luckyHour: pickOne(LUCKY_HOURS, rand),
    unluckyHour: pickOne(UNLUCKY_HOURS, rand),
  };
}
