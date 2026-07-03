/**
 * Cloudflare Workers 入口
 *
 * 路由：
 *   GET /            → 健康检查
 *   GET /today       → 今日签 JSON（按请求方本地日期，兼容 ?date=YYYY-MM-DD）
 *   GET /sign?date=  → 指定日期签
 */

import { fromDateKey } from './date';
import { generateDailySign } from './sign';

const CORS_HEADERS = {
  'Access-Control-Allow-Origin': '*',
  'Access-Control-Allow-Methods': 'GET, OPTIONS',
  'Access-Control-Allow-Headers': 'Content-Type',
  'Access-Control-Max-Age': '86400',
};

function json(data: unknown, status = 200): Response {
  return new Response(JSON.stringify(data), {
    status,
    headers: {
      'content-type': 'application/json; charset=utf-8',
      'cache-control': 'public, max-age=300, s-maxage=600',
      ...CORS_HEADERS,
    },
  });
}

export default {
  async fetch(request: Request): Promise<Response> {
    const url = new URL(request.url);

    // CORS 预检
    if (request.method === 'OPTIONS') {
      return new Response(null, { status: 204, headers: CORS_HEADERS });
    }

    // 健康检查
    if (url.pathname === '/' || url.pathname === '/health') {
      return json({ name: '宜', ok: true, ts: Date.now() });
    }

    // /today
    if (url.pathname === '/today') {
      const dateParam = url.searchParams.get('date');
      const d = dateParam ? fromDateKey(dateParam) : new Date();
      const sign = generateDailySign(d);
      return json(sign);
    }

    // /sign?date=YYYY-MM-DD
    if (url.pathname === '/sign') {
      const dateParam = url.searchParams.get('date');
      if (!dateParam) return json({ error: 'missing date' }, 400);
      const sign = generateDailySign(fromDateKey(dateParam));
      return json(sign);
    }

    return json({ error: 'not found' }, 404);
  },
};
