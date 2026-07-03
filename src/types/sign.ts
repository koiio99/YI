/**
 * 签的核心数据结构
 */

export interface DailySign {
  /** 日期 key: YYYY-MM-DD */
  dateKey: string;
  /** 干支 */
  gan: string;
  zhi: string;
  /** 今日 flag */
  flag: string;
  /** 宜三条 */
  yi: string[];
  /** 忌三条 */
  ji: string[];
  /** 吉时 */
  luckyHour: string;
  /** 凶时 */
  unluckyHour: string;
}

/** 引用:签里的哪一条(便于回溯 + 统计) */
export interface PickRef {
  /** 分类:宜 / 忌 */
  kind: 'yi' | 'ji';
  /** 索引 0-2 */
  index: number;
  /** 内容文本(冗余存,便于展示历史) */
  text: string;
}

/**
 * 用户对某日签的验签记录
 * 新版:点选式,不再打分/写字
 */
export interface VerifyRecord {
  /** 对应的日期 key */
  dateKey: string;
  /** 最准的一条 */
  mostAccurate?: PickRef;
  /** 最扯的一条 */
  mostAbsurd?: PickRef;
  /** 验签时间戳 */
  verifiedAt: number;
}

export type TabKey = 'today' | 'verify' | 'archive' | 'wallpaper';
