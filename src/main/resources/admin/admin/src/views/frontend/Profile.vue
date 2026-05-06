<template>
  <div class="frontend-profile">
    <!-- 顶部导航 -->
    <div class="top-header">
      <div class="header-content">
        <h1>个人中心</h1>
      </div>
      <div class="header-mesh"></div>
    </div>
    
    <div class="profile-content">
      <!-- 用户信息卡片 -->
      <div class="user-card">
        <div class="user-avatar-wrapper">
          <div class="avatar-border">
            <img :src="userAvatar" alt="用户头像" @error="handleAvatarError">
          </div>
          <div class="role-badge" :class="{ admin: userInfo && userInfo.role === '管理员' }">
            {{ userInfo ? userInfo.role : '普通用户' }}
          </div>
        </div>
        <div class="user-info">
          <h2>{{ userInfo ? (userInfo.nicheng || userInfo.username) : '未登录' }}</h2>
          <p class="user-id" v-if="userInfo">ID: {{ userInfo.username }}</p>
        </div>
      </div>
      
      <!-- 功能列表 -->
      <div class="function-list card">
        <div class="list-header">我的服务</div>
        
        <div class="function-item" @click="navigateTo('/frontend/booking')">
          <div class="icon-box blue"><el-icon><Timer /></el-icon></div>
          <span class="item-title">我的预约</span>
          <el-icon class="arrow"><ArrowRight /></el-icon>
        </div>
        
        <div class="function-item" @click="navigateTo('/frontend/parking')">
          <div class="icon-box green"><el-icon><MapLocation /></el-icon></div>
          <span class="item-title">停车场列表</span>
          <el-icon class="arrow"><ArrowRight /></el-icon>
        </div>
        
        <!-- 只有管理员显示数据统计 -->
        <div v-if="userInfo && userInfo.role === '管理员'" class="function-item" @click="navigateTo('/frontend/stats')">
          <div class="icon-box purple"><el-icon><DataLine /></el-icon></div>
          <span class="item-title">数据统计</span>
          <el-icon class="arrow"><ArrowRight /></el-icon>
        </div>
      </div>
      
      <div class="function-list card">
        <div class="list-header">更多设置</div>
        
        <div class="function-item" @click="navigateTo('/frontend/settings')">
          <div class="icon-box orange"><el-icon><Setting /></el-icon></div>
          <span class="item-title">系统设置</span>
          <el-icon class="arrow"><ArrowRight /></el-icon>
        </div>
        
        <div class="function-item" @click="navigateTo('/frontend/about')">
          <div class="icon-box cyan"><el-icon><InfoFilled /></el-icon></div>
          <span class="item-title">关于我们</span>
          <el-icon class="arrow"><ArrowRight /></el-icon>
        </div>
        
        <div class="function-item logout" v-if="userInfo" @click="handleLogout">
          <div class="icon-box red"><el-icon><SwitchButton /></el-icon></div>
          <span class="item-title">退出登录</span>
          <el-icon class="arrow"><ArrowRight /></el-icon>
        </div>
      </div>
    </div>
    
    <!-- 底部导航 -->
    <div class="bottom-nav">
      <div class="nav-item" @click="navigateTo('/frontend/home')">
        <div class="icon-wrapper"><el-icon><House /></el-icon></div>
        <span>首页</span>
      </div>
      <div class="nav-item" @click="navigateTo('/frontend/parking')">
        <div class="icon-wrapper"><el-icon><Grid /></el-icon></div>
        <span>停车场</span>
      </div>
      <div class="nav-item active" @click="navigateTo('/frontend/profile')">
        <div class="icon-wrapper"><el-icon><UserFilled /></el-icon></div>
        <span>我的</span>
      </div>
      <div class="nav-item" v-if="userInfo && userInfo.role === '管理员'" @click="navigateTo('/index')">
        <div class="icon-wrapper"><el-icon><Tools /></el-icon></div>
        <span>管理</span>
      </div>
    </div>
  </div>
</template>

<script>
import { 
  House, Grid, UserFilled, Tools, ArrowRight, 
  Timer, MapLocation, DataLine, Setting, InfoFilled, SwitchButton 
} from '@element-plus/icons-vue';

export default {
  components: {
    House, Grid, UserFilled, Tools, ArrowRight,
    Timer, MapLocation, DataLine, Setting, InfoFilled, SwitchButton
  },
  data() {
    return {
      userInfo: null,
      userAvatar: require('@/assets/img/avator.png') // 默认头像
    }
  },
  mounted() {
    this.refreshUserInfo();
  },
  methods: {
    // 刷新用户信息
    async refreshUserInfo() {
      this.getUserInfo();
      await this.getUserDetail();
    },
    getUserInfo() {
      // 从本地存储获取用户信息
      this.userInfo = JSON.parse(localStorage.getItem('userInfo')) || null;
    },
    async getUserDetail() {
      // 从后端获取用户详细信息，包括头像
      if (!this.userInfo || !this.userInfo.username) {
        return;
      }
      
      // 检查用户角色
      const role = this.userInfo.role || '用户';
      
      if (role === '管理员') {
        // 管理员从users表获取头像
        try {
          const response = await this.$http({
            url: 'users/session',
            method: 'get'
          });
          
          if (response && response.data && response.data.code === 0) {
            const userDetail = response.data.data;
            // 如果用户有头像，则使用用户头像
            if (userDetail.touxiang) {
              const avatarPath = userDetail.touxiang;
              this.userAvatar = avatarPath.startsWith('http') ? avatarPath : `${this.$base.url}${avatarPath}`;
            } else {
              // 确保头像路径为空字符串，避免使用默认头像
              // this.userAvatar = ''; // 保持默认头像更好看
            }
          }
        } catch (error) {
          console.error('获取管理员详情失败:', error);
        }
      } else {
        // 普通用户从后端获取头像
        try {
          const response = await this.$http({
            url: 'yonghu/list',
            method: 'get',
            params: {
              zhanghao: this.userInfo.username
            }
          });
          
          if (response && response.data && response.data.code === 0) {
            const userList = response.data.data.list || [];
            if (userList.length > 0) {
              const userDetail = userList[0];
              // 如果用户有头像，则使用用户头像
              if (userDetail.touxiang) {
                const avatarPath = userDetail.touxiang;
                this.userAvatar = avatarPath.startsWith('http') ? avatarPath : `${this.$base.url}${avatarPath}`;
              }
            }
          }
        } catch (error) {
          console.error('获取用户详情失败:', error);
        }
      }
    },
    handleAvatarError() {
      // 头像加载失败时使用默认头像
      this.userAvatar = require('@/assets/img/avator.png');
    },
    navigateTo(path) {
      this.$router.push(path);
    },
    handleLogout() {
      localStorage.removeItem('userInfo');
      this.$router.push('/login');
    }
  }
}
</script>

<style lang="scss" scoped>
.frontend-profile {
  min-height: 100vh;
  background-color: #f8fafc;
  padding-bottom: 80px;
  font-family: 'PingFang SC', 'Helvetica Neue', Helvetica, 'Hiragino Sans GB', 'Microsoft YaHei', Arial, sans-serif;
  
  .top-header {
    position: relative;
    background: linear-gradient(135deg, #0f172a 0%, #1e293b 100%);
    padding: 20px 24px 80px; /* 增加底部padding，让卡片上浮 */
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
      text-align: center;
      
      h1 {
        font-size: 20px;
        font-weight: 600;
        margin: 0;
        letter-spacing: 1px;
      }
    }
  }
  
  .profile-content {
    padding: 0 20px;
    margin-top: -60px;
    position: relative;
    z-index: 5;
    display: flex;
    flex-direction: column;
    gap: 20px;
    
    .user-card {
      background: white;
      border-radius: 20px;
      padding: 24px;
      box-shadow: 0 10px 30px rgba(0,0,0,0.08);
      display: flex;
      flex-direction: column;
      align-items: center;
      text-align: center;
      
      .user-avatar-wrapper {
        position: relative;
        margin-bottom: 16px;
        
        .avatar-border {
          width: 90px; height: 90px;
          border-radius: 50%;
          padding: 4px;
          background: white;
          box-shadow: 0 8px 20px rgba(0,0,0,0.1);
          
          img {
            width: 100%; height: 100%;
            border-radius: 50%;
            object-fit: cover;
          }
        }
        
        .role-badge {
          position: absolute;
          bottom: 0; right: -10px;
          background: #4f46e5;
          color: white;
          font-size: 10px;
          padding: 4px 10px;
          border-radius: 20px;
          border: 2px solid white;
          font-weight: 600;
          
          &.admin { background: #ef4444; }
        }
      }
      
      .user-info {
        h2 {
          font-size: 20px;
          font-weight: 700;
          color: #1e293b;
          margin: 0 0 4px;
        }
        
        .user-id {
          font-size: 13px;
          color: #94a3b8;
          margin: 0;
        }
      }
    }
    
    .function-list {
      background: white;
      border-radius: 16px;
      padding: 8px 20px;
      box-shadow: 0 4px 15px rgba(0,0,0,0.05);
      
      .list-header {
        font-size: 14px;
        font-weight: 600;
        color: #94a3b8;
        padding: 12px 0 8px;
        border-bottom: 1px solid #f1f5f9;
        margin-bottom: 8px;
      }
      
      .function-item {
        display: flex;
        align-items: center;
        padding: 16px 0;
        cursor: pointer;
        border-bottom: 1px dashed #f1f5f9;
        
        &:last-child { border-bottom: none; }
        
        .icon-box {
          width: 36px; height: 36px;
          border-radius: 10px;
          display: flex; align-items: center; justify-content: center;
          margin-right: 16px;
          font-size: 18px;
          
          &.blue { background: #eff6ff; color: #3b82f6; }
          &.green { background: #ecfdf5; color: #10b981; }
          &.purple { background: #f3e8ff; color: #a855f7; }
          &.orange { background: #fff7ed; color: #f97316; }
          &.cyan { background: #ecfeff; color: #06b6d4; }
          &.red { background: #fef2f2; color: #ef4444; }
        }
        
        .item-title {
          flex: 1;
          font-size: 15px;
          color: #334155;
          font-weight: 500;
        }
        
        .arrow { font-size: 16px; color: #cbd5e1; }
        
        &:hover .arrow { color: #4f46e5; }
        
        &.logout {
          .item-title { color: #ef4444; }
        }
      }
    }
  }
  
  .bottom-nav {
    position: fixed;
    bottom: 20px;
    left: 20px;
    right: 20px;
    height: 64px;
    background: rgba(255, 255, 255, 0.9);
    backdrop-filter: blur(20px);
    border-radius: 20px;
    box-shadow: 0 10px 40px rgba(0,0,0,0.1);
    display: flex;
    justify-content: space-around;
    align-items: center;
    z-index: 100;
    border: 1px solid rgba(255,255,255,0.5);
    
    .nav-item {
      display: flex;
      flex-direction: column;
      align-items: center;
      gap: 4px;
      cursor: pointer;
      color: #94a3b8;
      transition: all 0.3s;
      
      .icon-wrapper {
        font-size: 22px;
        transition: all 0.3s;
      }
      
      span { font-size: 10px; font-weight: 500; }
      
      &.active {
        color: #4f46e5;
        
        .icon-wrapper { transform: translateY(-2px); }
      }
    }
  }
}

@media (max-width: 768px) {
  .bottom-nav {
    bottom: 0; left: 0; right: 0;
    border-radius: 20px 20px 0 0;
    padding-bottom: env(safe-area-inset-bottom);
  }
}
</style>