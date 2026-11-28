/**
 * API 客户端基础封装。
 * API 类型定义由后端 OpenAPI 文档生成（见 openspec/specs/tech-stack/spec.md），
 * 此处不手工维护重复的端点与类型副本。
 */
const BASE_URL = import.meta.env.VITE_API_BASE_URL || '/api'

export async function apiGet<T>(path: string): Promise<T> {
  const response = await fetch(`${BASE_URL}${path}`, {
    headers: { Accept: 'application/json' },
  })
  if (!response.ok) {
    throw new Error(`API 请求失败: ${response.status} ${path}`)
  }
  return response.json() as Promise<T>
}
