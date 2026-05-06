// 加载状态管理工具
import { ElLoading } from 'element-plus'

class LoadingManager {
  constructor() {
    this.loadingCount = 0
    this.loadingInstance = null
  }

  // 显示加载
  showLoading(options = {}) {
    this.loadingCount++
    if (!this.loadingInstance) {
      const defaultOptions = {
        lock: true,
        text: '加载中...',
        spinner: 'el-icon-loading',
        background: 'rgba(0, 0, 0, 0.7)',
        fullscreen: true
      }
      
      const finalOptions = { ...defaultOptions, ...options }
      this.loadingInstance = ElLoading.service(finalOptions)
    }
  }

  // 隐藏加载
  hideLoading() {
    if (this.loadingCount > 0) {
      this.loadingCount--
    }
    
    if (this.loadingCount === 0 && this.loadingInstance) {
      this.loadingInstance.close()
      this.loadingInstance = null
    }
  }

  // 封装请求加载
  async withLoading(apiFn, options = {}) {
    this.showLoading(options)
    try {
      const result = await apiFn()
      return result
    } catch (error) {
      throw error
    } finally {
      this.hideLoading()
    }
  }
}

// 导出单例实例
const loadingManager = new LoadingManager()
export default loadingManager
