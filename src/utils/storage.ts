/**
 * 本地存储：验签记录
 * key: yi:verify:YYYY-MM-DD
 */

import type { VerifyRecord } from '../types/sign';

const PREFIX = 'yi:verify:';

export function saveVerify(record: VerifyRecord): void {
  try {
    localStorage.setItem(PREFIX + record.dateKey, JSON.stringify(record));
  } catch {
    // 忽略存储失败
  }
}

export function getVerify(dateKey: string): VerifyRecord | null {
  try {
    const raw = localStorage.getItem(PREFIX + dateKey);
    if (!raw) return null;
    return JSON.parse(raw) as VerifyRecord;
  } catch {
    return null;
  }
}

export function getAllVerifies(): VerifyRecord[] {
  const list: VerifyRecord[] = [];
  try {
    for (let i = 0; i < localStorage.length; i++) {
      const key = localStorage.key(i);
      if (!key || !key.startsWith(PREFIX)) continue;
      const raw = localStorage.getItem(key);
      if (!raw) continue;
      try {
        list.push(JSON.parse(raw) as VerifyRecord);
      } catch {
        // 忽略单条解析错误
      }
    }
  } catch {
    // 忽略
  }
  return list.sort((a, b) => (a.dateKey < b.dateKey ? 1 : -1));
}
