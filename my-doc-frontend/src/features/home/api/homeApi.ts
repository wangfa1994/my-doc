import type { paths } from '@/shared/api/generated/schema'
import { apiClient } from '@/shared/api/client'

type HealthResponse = paths['/']['get']['responses'][200]['content']['*/*']

export type HomeStatus = NonNullable<HealthResponse['data']>

export function getHomeStatus(): Promise<HomeStatus> {
  return apiClient<HomeStatus>('/')
}
