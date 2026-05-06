<template>
  <div class="frontend-notification">
    <div class="top-header">
      <div class="header-content">
        <div class="back-button" @click="goBack">
          <el-icon><ArrowLeft /></el-icon>
        </div>
        <h1>消息通知</h1>
        <div class="mark-all-read" @click="markAllAsRead">
          <el-icon><Check /></el-icon>
        </div>
      </div>
      <div class="header-mesh"></div>
    </div>
    
    <div class="notification-content" v-if="!loading">
      <!-- 消息类型筛选 -->
      <div class="filter-tabs">
        <div 
          class="tab-item" 
          v-for="tab in tabs" 
          :key="tab.name"
          :class="{ active: activeTab === tab.name }"
          @click="activeTab = tab.name"
        >
          {{ tab.label }}
          <span class="badge" v-if="getUnreadCount(tab.name) > 0">{{ getUnreadCount(tab.name) }}</span>
        </div>
      </div>
      
      <!-- 消息列表 -->
      <div class="notification-list">
        <div v-if="filteredNotifications.length === 0" class="empty-list">
          <el-empty description="暂无消息" />
        </div>
        
        <div 
          v-else 
          class="notification-card" 
          v-for="(item, index) in filteredNotifications" 
          :key="index"
          :class="{ 'unread': !item.read }"
          @click="viewNotification(item.id)"
        >
          <div class="icon-box" :class="item.type">
            <el-icon v-if="item.type === 'system'"><Bell /></el-icon>
            <el-icon v-else-if="item.type === 'booking'"><Calendar /></el-icon>
            <el-icon v-else-if="item.type === 'activity'"><Star /></el-icon>
          </div>
          
          <div class="card-body">
            <div class="header-row">
              <h3>{{ item.title }}</h3>
              <span class="time">{{ item.time }}</span>
            </div>
            <p class="content">{{ item.content }}</p>
          </div>
          
          <div v-if="!item.read" class="unread-dot"></div>
        </div>
      </div>
    </div>
    
    <div v-else class="loading-container">
      <el-skeleton :rows="10" animated />
    </div>
  </div>
</template>

<script>
import { ArrowLeft, Bell, Calendar, Star, Check } from '@element-plus/icons-vue';

export default {
  components: {
    ArrowLeft,
    Bell,
    Calendar,
    Star,
    Check
  },
  data() {
    return {
      loading: true,
      activeTab: 'all',
      tabs: [
        { label: '全部', name: 'all' },
        { label: '系统', name: 'system' },
        { label: '预约', name: 'booking' },
        { label: '活动', name: 'activity' }
      ],
      notifications: [],
      unreadCount: 0,
      systemUnreadCount: 0,
      bookingUnreadCount: 0,
      activityUnreadCount: 0,
      pollingTimer: null,
      pollingInterval: 30000
    }
  },
  mounted() {
    this.getNotifications()
    this.startPolling()
  },
  beforeUnmount() {
    this.stopPolling()
  },
  computed: {
    filteredNotifications() {
      if (this.activeTab === 'all') {
        return this.notifications
      }
      return this.notifications.filter(notification => notification.type === this.activeTab)
    }
  },
  methods: {
    goBack() {
      this.$router.back()
    },
    getUnreadCount(type) {
      if (type === 'all') return this.unreadCount;
      if (type === 'system') return this.systemUnreadCount;
      if (type === 'booking') return this.bookingUnreadCount;
      if (type === 'activity') return this.activityUnreadCount;
      return 0;
    },
    getReadNotificationsKey() {
      const userInfo = JSON.parse(localStorage.getItem('userInfo')) || null
      const username = userInfo ? userInfo.username : 'guest'
      return `readNotifications_${username}`
    },
    async getNotifications() {
      this.loading = true
      try {
        const userInfo = JSON.parse(localStorage.getItem('userInfo')) || null
        const isAdmin = userInfo && userInfo.role === '管理员'
        
        const [gonggaoResponse, yuyueResponse] = await Promise.all([
          this.$http({ url: 'tingchegonggao/lists', method: 'get' }),
          this.$http({ url: isAdmin ? 'cheweiyuyue/list' : 'cheweiyuyue/list', method: 'get' })
        ])
        
        const readNotificationsKey = this.getReadNotificationsKey()
        const readNotifications = JSON.parse(localStorage.getItem(readNotificationsKey) || '[]')
        const notifications = []
        
        if (gonggaoResponse && gonggaoResponse.data && gonggaoResponse.data.code === 0) {
          const gonggaoList = gonggaoResponse.data.data || []
          gonggaoList.forEach(item => {
            notifications.push({
              id: `gonggao_${item.id}`,
              title: item.biaoti,
              content: item.gonggaoneirong.replace(/<[^>]+>/g, ''),
              type: 'system',
              time: item.fabushijian ? new Date(item.fabushijian).toLocaleString('zh-CN') : new Date(item.addtime).toLocaleString('zh-CN'),
              read: readNotifications.includes(`gonggao_${item.id}`)
            })
          })
        }
        
        if (yuyueResponse && yuyueResponse.data && yuyueResponse.data.code === 0) {
          const yuyueList = yuyueResponse.data.data.list || []
          yuyueList.forEach(item => {
            if (userInfo && item.zhanghao === userInfo.username) {
              notifications.push({
                id: `yuyue_${item.id}`,
                title: `预约${item.ispay === '已支付' ? '成功' : '待支付'}通知`,
                content: `您预约的${item.chechangmingcheng}停车场车位${item.ispay === '已支付' ? '已确认' : '待支付'}，预约时间：${new Date(item.yuyueshijian).toLocaleString('zh-CN')}，时长：${item.yuyueshizhang}小时，总费用：${item.zongfeiyong}元`,
                type: 'booking',
                time: new Date(item.addtime).toLocaleString('zh-CN'),
                read: readNotifications.includes(`yuyue_${item.id}`)
              })
            }
          })
        }
        
        this.notifications = notifications.sort((a, b) => new Date(b.time) - new Date(a.time))
        this.calculateUnreadCounts()
      } catch (error) {
        console.error('获取消息列表失败:', error)
        this.notifications = []
      } finally {
        this.loading = false
      }
    },
    calculateUnreadCounts() {
      this.unreadCount = this.notifications.filter(n => !n.read).length
      this.systemUnreadCount = this.notifications.filter(n => n.type === 'system' && !n.read).length
      this.bookingUnreadCount = this.notifications.filter(n => n.type === 'booking' && !n.read).length
      this.activityUnreadCount = this.notifications.filter(n => n.type === 'activity' && !n.read).length
    },
    markAllAsRead() {
      const readNotificationsKey = this.getReadNotificationsKey()
      const readNotifications = JSON.parse(localStorage.getItem(readNotificationsKey) || '[]')
      
      this.notifications.forEach(notification => {
        if (!notification.read) {
          notification.read = true
          if (!readNotifications.includes(notification.id)) {
            readNotifications.push(notification.id)
          }
        }
      })
      
      localStorage.setItem(readNotificationsKey, JSON.stringify(readNotifications))
      this.calculateUnreadCounts()
      this.$message.success('所有消息已标记为已读')
    },
    viewNotification(notificationId) {
      const notification = this.notifications.find(n => n.id === notificationId)
      if (notification && !notification.read) {
        notification.read = true
        const readNotificationsKey = this.getReadNotificationsKey()
        const readNotifications = JSON.parse(localStorage.getItem(readNotificationsKey) || '[]')
        if (!readNotifications.includes(notificationId)) {
          readNotifications.push(notificationId)
          localStorage.setItem(readNotificationsKey, JSON.stringify(readNotifications))
        }
        this.calculateUnreadCounts()
      }
    },
    startPolling() {
      this.stopPolling()
      this.pollingTimer = setInterval(() => {
        this.getNotifications()
      }, this.pollingInterval)
    },
    stopPolling() {
      if (this.pollingTimer) {
        clearInterval(this.pollingTimer)
        this.pollingTimer = null
      }
    }
  }
}
</script>

<style lang="scss" scoped>
.frontend-notification {
  min-height: 100vh;
  background-color: #f8fafc;
  padding-bottom: 40px;
  font-family: 'PingFang SC', 'Helvetica Neue', Helvetica, 'Hiragino Sans GB', 'Microsoft YaHei', Arial, sans-serif;
  
  .top-header {
    position: relative;
    background: linear-gradient(135deg, #0f172a 0%, #1e293b 100%);
    padding: 20px 24px 60px;
    border-radius: 0 0 30px 30px;
    overflow: hidden;
    color: white;
    box-shadow: 0 10px 30px rgba(15, 23, 42, 0.2);
    
    .header-mesh {
      position: absolute;
      top: 0; left: 0; right: 0; bottom: 0;
      background: radial-gradient(circle at 80% 20%, rgba(79, 70, 229, 0.4), transparent 40%),
                  radial-gradient(circle at 20% 80%, rgba(14, 165, 233, 0.4), transparent 40%);
      opacity: 0.6;
      pointer-events: none;
    }
    
    .header-content {
      position: relative;
      z-index: 2;
      display: flex;
      align-items: center;
      justify-content: center;
      
      .back-button {
        position: absolute;
        left: 0;
        width: 36px;
        height: 36px;
        background: rgba(255,255,255,0.2);
        border-radius: 12px;
        display: flex;
        align-items: center;
        justify-content: center;
        cursor: pointer;
        backdrop-filter: blur(5px);
        transition: all 0.3s;
        
        &:hover { background: rgba(255,255,255,0.3); }
        .el-icon { font-size: 20px; }
      }
      
      h1 {
        font-size: 18px;
        font-weight: 600;
        margin: 0;
        letter-spacing: 1px;
      }
      
      .mark-all-read {
        position: absolute;
        right: 0;
        width: 36px;
        height: 36px;
        background: rgba(255,255,255,0.2);
        border-radius: 12px;
        display: flex;
        align-items: center;
        justify-content: center;
        cursor: pointer;
        backdrop-filter: blur(5px);
        transition: all 0.3s;
        
        &:hover { background: rgba(255,255,255,0.3); }
        .el-icon { font-size: 18px; }
      }
    }
  }
  
  .notification-content {
    padding: 0 20px;
    margin-top: -40px;
    position: relative;
    z-index: 5;
    
    .filter-tabs {
      display: flex;
      background: white;
      padding: 6px;
      border-radius: 12px;
      margin-bottom: 20px;
      box-shadow: 0 4px 15px rgba(0,0,0,0.05);
      
      .tab-item {
        flex: 1;
        text-align: center;
        padding: 8px 0;
        font-size: 13px;
        color: #64748b;
        border-radius: 8px;
        cursor: pointer;
        transition: all 0.3s;
        position: relative;
        
        &.active {
          background: #eff6ff;
          color: #4f46e5;
          font-weight: 600;
        }
        
        .badge {
          position: absolute;
          top: 2px; right: 2px;
          background: #ef4444;
          color: white;
          font-size: 10px;
          padding: 0 4px;
          border-radius: 10px;
          transform: scale(0.8);
        }
      }
    }
    
    .notification-list {
      display: flex;
      flex-direction: column;
      gap: 16px;
      
      .notification-card {
        background: white;
        border-radius: 16px;
        padding: 16px;
        box-shadow: 0 4px 15px rgba(0,0,0,0.05);
        display: flex;
        gap: 16px;
        cursor: pointer;
        position: relative;
        transition: all 0.3s;
        
        &.unread {
          background: #f8fafc;
          border-left: 3px solid #4f46e5;
        }
        
        &:hover {
          transform: translateY(-2px);
          box-shadow: 0 8px 25px rgba(0,0,0,0.08);
        }
        
        .icon-box {
          width: 44px; height: 44px;
          border-radius: 12px;
          display: flex; align-items: center; justify-content: center;
          font-size: 20px;
          flex-shrink: 0;
          
          &.system { background: #eff6ff; color: #3b82f6; }
          &.booking { background: #ecfdf5; color: #10b981; }
          &.activity { background: #fff7ed; color: #f97316; }
        }
        
        .card-body {
          flex: 1;
          
          .header-row {
            display: flex;
            justify-content: space-between;
            align-items: flex-start;
            margin-bottom: 6px;
            
            h3 {
              font-size: 15px;
              font-weight: 600;
              color: #1e293b;
              margin: 0;
              flex: 1;
              padding-right: 10px;
            }
            
            .time {
              font-size: 11px;
              color: #94a3b8;
              white-space: nowrap;
            }
          }
          
          .content {
            font-size: 13px;
            color: #64748b;
            margin: 0;
            line-height: 1.5;
            display: -webkit-box;
            -webkit-line-clamp: 2;
            -webkit-box-orient: vertical;
            overflow: hidden;
          }
        }
        
        .unread-dot {
          position: absolute;
          top: 16px; right: 16px;
          width: 8px; height: 8px;
          background: #ef4444;
          border-radius: 50%;
        }
      }
    }
  }
  
  .loading-container {
    padding: 20px;
    margin-top: 100px;
  }
  
  .empty-list {
    padding: 60px 0;
  }
}
</style>