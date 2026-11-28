import { flushPromises, mount } from '@vue/test-utils'
import { createPinia, setActivePinia } from 'pinia'
import { beforeEach, describe, expect, it, vi } from 'vitest'
import HomeView from './HomeView.vue'
import { getHomeStatus } from '../api/homeApi'

vi.mock('../api/homeApi', () => ({
  getHomeStatus: vi.fn(),
}))

describe('HomeView', () => {
  beforeEach(() => {
    setActivePinia(createPinia())
  })

  it('renders app title and backend status', async () => {
    vi.mocked(getHomeStatus).mockResolvedValue({ service: 'my-doc-backend', status: 'UP' })

    const wrapper = mount(HomeView, {
      global: {
        stubs: { ArcoButton: true },
      },
    })
    await flushPromises()

    expect(wrapper.text()).toContain('my-doc 知识库')
    expect(wrapper.text()).toContain('my-doc-backend UP')
  })
})
