// 数据同步工具类
class DataSync {
  constructor() {
    this.dataCache = new Map() // 数据缓存
    this.subscribers = new Map() // 订阅者列表
  }

  // 设置数据
  set(key, data) {
    this.dataCache.set(key, data)
    this.notify(key, data)
  }

  // 获取数据
  get(key) {
    return this.dataCache.get(key)
  }

  // 删除数据
  remove(key) {
    this.dataCache.delete(key)
    this.notify(key, null)
  }

  // 清空数据
  clear() {
    const keys = Array.from(this.dataCache.keys())
    this.dataCache.clear()
    keys.forEach(key => {
      this.notify(key, null)
    })
  }

  // 订阅数据变化
  subscribe(key, callback) {
    if (!this.subscribers.has(key)) {
      this.subscribers.set(key, [])
    }
    this.subscribers.get(key).push(callback)

    // 返回取消订阅函数
    return () => {
      const callbacks = this.subscribers.get(key)
      if (callbacks) {
        const index = callbacks.indexOf(callback)
        if (index > -1) {
          callbacks.splice(index, 1)
        }
      }
    }
  }

  // 通知订阅者
  notify(key, data) {
    const callbacks = this.subscribers.get(key)
    if (callbacks) {
      callbacks.forEach(callback => {
        try {
          callback(data)
        } catch (error) {
          console.error(`Error in subscriber callback for ${key}:`, error)
        }
      })
    }
  }

  // 同步数据（从API获取数据并更新缓存）
  async syncData(key, apiFn, params = {}) {
    try {
      const response = await apiFn(params)
      if (response && response.data && response.data.code === 0) {
        this.set(key, response.data.data)
        return response.data.data
      }
      return null
    } catch (error) {
      console.error(`Error syncing data for ${key}:`, error)
      throw error
    }
  }

  // 批量同步数据
  async syncMultipleData(dataMap) {
    const promises = Object.entries(dataMap).map(([key, { apiFn, params }]) => {
      return this.syncData(key, apiFn, params)
    })
    return Promise.all(promises)
  }

  // 检查数据是否过期（基于时间戳）
  isDataExpired(key, expiryTime = 5 * 60 * 1000) { // 默认5分钟过期
    const data = this.get(key)
    if (!data) return true
    
    const timestamp = data.timestamp || 0
    return Date.now() - timestamp > expiryTime
  }

  // 获取带时间戳的数据
  getWithTimestamp(key) {
    const data = this.get(key)
    if (!data) return null
    
    if (this.isDataExpired(key)) {
      this.remove(key)
      return null
    }
    
    return data.data
  }

  // 设置带时间戳的数据
  setWithTimestamp(key, data) {
    this.set(key, {
      data,
      timestamp: Date.now()
    })
  }
}

// 导出单例实例
const dataSync = new DataSync()
export default dataSync
