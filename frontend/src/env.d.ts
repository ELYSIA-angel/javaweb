/// <reference types="vite/client" />

import 'vue-router'

declare module 'vue-router' {
  interface RouteMeta {
    /** 页面标题 */
    title?: string
    /** 允许访问的角色；不填表示所有已登录用户可访问 */
    roles?: string[]
    /** 是否无需登录 */
    public?: boolean
    /** 占位页说明 */
    desc?: string
  }
}
