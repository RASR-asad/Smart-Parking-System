// 消息提示管理工具
import { ElMessage } from 'element-plus'

class MessageManager {
  constructor() {
    this.messageQueue = []
  }

  // 成功消息
  success(message, options = {}) {
    const defaultOptions = {
      message,
      type: 'success',
      duration: 3000,
      showClose: true,
      offset: 20
    }
    this.showMessage({ ...defaultOptions, ...options })
  }

  // 错误消息
  error(message, options = {}) {
    const defaultOptions = {
      message,
      type: 'error',
      duration: 5000,
      showClose: true,
      offset: 20
    }
    this.showMessage({ ...defaultOptions, ...options })
  }

  // 警告消息
  warning(message, options = {}) {
    const defaultOptions = {
      message,
      type: 'warning',
      duration: 4000,
      showClose: true,
      offset: 20
    }
    this.showMessage({ ...defaultOptions, ...options })
  }

  // 信息消息
  info(message, options = {}) {
    const defaultOptions = {
      message,
      type: 'info',
      duration: 3000,
      showClose: true,
      offset: 20
    }
    this.showMessage({ ...defaultOptions, ...options })
  }

  // 显示消息
  showMessage(options) {
    this.messageQueue.push(ElMessage(options))
  }

  // 关闭所有消息
  closeAll() {
    ElMessage.closeAll()
    this.messageQueue = []
  }
}

// 创建消息管理器实例
const messageManager = new MessageManager()

// 创建可调用对象，支持 this.$message({...}) 和 this.$message.success(...) 两种调用方式
const messageProxy = function(options) {
  return messageManager.showMessage(options)
}

// 将其他方法绑定到可调用对象上
messageProxy.success = messageManager.success.bind(messageManager)
messageProxy.error = messageManager.error.bind(messageManager)
messageProxy.warning = messageManager.warning.bind(messageManager)
messageProxy.info = messageManager.info.bind(messageManager)
messageProxy.closeAll = messageManager.closeAll.bind(messageManager)

export default messageProxy
