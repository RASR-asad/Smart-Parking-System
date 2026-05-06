import router from '@/router/router-static'
import storage from '@/utils/storage'
import axios from 'axios'

// 创建axios实例
const http = axios.create({
    timeout: 1000 * 30, // 30秒超时
    withCredentials: true,
    baseURL: '/springbootq6l1n',
    headers: {
        'Content-Type': 'application/json; charset=utf-8'
    }
})

// 请求重试次数
const MAX_RETRY_COUNT = 3

// 请求拦截
http.interceptors.request.use(config => {
    config.headers['Token'] = storage.get('Token') // 请求头带上token
    config.retryCount = 0 // 初始化重试次数
    return config
}, error => {
    return Promise.reject(error)
})

// 响应拦截
http.interceptors.response.use(response => {
    if (response.data && response.data.code === 401) { // 401, token失效
        storage.remove('Token')
        storage.remove('userInfo')
        router.push({ name: 'login' })
    }
    return response
}, error => {
    // 处理网络错误
    const config = error.config
    
    // 如果配置不存在或没有设置重试次数，则直接返回错误
    if (!config || !config.retryCount) {
        return Promise.reject(error)
    }
    
    // 检查是否已经达到最大重试次数
    if (config.retryCount >= MAX_RETRY_COUNT) {
        return Promise.reject(error)
    }
    
    // 增加重试次数
    config.retryCount++
    
    // 重新发送请求
    return new Promise(resolve => {
        setTimeout(() => {
            resolve(http(config))
        }, 1000 * config.retryCount) // 每次重试增加1秒延迟
    })
})

// 添加GET请求方法
http.get = function(url, params, config = {}) {
    return this.request({
        url,
        method: 'get',
        params,
        ...config
    })
}

// 添加POST请求方法
http.post = function(url, data, config = {}) {
    return this.request({
        url,
        method: 'post',
        data,
        ...config
    })
}

// 添加PUT请求方法
http.put = function(url, data, config = {}) {
    return this.request({
        url,
        method: 'put',
        data,
        ...config
    })
}

// 添加DELETE请求方法
http.delete = function(url, params, config = {}) {
    return this.request({
        url,
        method: 'delete',
        params,
        ...config
    })
}

export default http