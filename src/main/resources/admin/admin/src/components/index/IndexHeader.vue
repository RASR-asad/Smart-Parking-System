<template>
  <div class="navbar">
    <!-- 左侧标题 -->
    <div class="navbar-left">
      <div class="navbar-brand">
        <div class="brand-logo">
          <svg width="24" height="24" viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
            <path d="M3 12H21" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
            <path d="M3 6H21" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
            <path d="M3 18H21" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
          </svg>
        </div>
        <h1 class="navbar-title">智慧停车场管理系统</h1>
      </div>
    </div>
    
    <!-- 右侧用户信息 -->
    <div class="navbar-right">
      <div class="user-info" @click="toggleUserMenu">
        <div class="user-avatar">
          <img v-if="userAvatar" :src="userAvatar" alt="用户头像" @error="handleAvatarError">
          <i v-else class="el-icon-user"></i>
        </div>
        <span class="user-name">{{ this.$storage.get('role') || '管理员' }} {{ this.$storage.get('adminName') || 'admin' }}</span>
        <i class="el-icon-arrow-down"></i>
      </div>
      
      <!-- 用户下拉菜单 -->
      <div v-if="userMenuVisible" class="user-menu">
        <div class="menu-item" @click="goToFrontendHome">
          <i class="el-icon-s-home"></i>
          <span>返回首页</span>
        </div>
        <div class="menu-item" @click="goToProfile">
          <i class="el-icon-user-solid"></i>
          <span>个人信息</span>
        </div>
        <div class="menu-item" @click="goToPassword">
          <i class="el-icon-lock"></i>
          <span>修改密码</span>
        </div>
        <div class="menu-divider"></div>
        <div class="menu-item logout-item" @click="onLogout">
          <i class="el-icon-switch-button"></i>
          <span>退出登录</span>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
export default {
  data() {
    return {
      dialogVisible: false,
      ruleForm: {},
      user: {},
      userMenuVisible: false,
      userAvatar: ''
    };
  },
  created() {
    // 点击外部关闭下拉菜单
    document.addEventListener('click', this.handleClickOutside);
  },
  mounted() {
    let sessionTable = this.$storage.get("sessionTable")
    if (sessionTable) {
      this.$http({
        url: sessionTable + '/session',
        method: "get"
      }).then(({
        data
      }) => {
        if (data && data.code === 0) {
          this.user = data.data;
          this.$storage.set('userid', data.data.id);
          // 设置用户头像
          if (data.data.touxiang) {
            this.userAvatar = `http://localhost:8080/springbootq6l1n/${data.data.touxiang}`;
          }
        } else {
          let message = this.$message
          message.error(data.msg);
        }
      }).catch(() => {
        // 忽略错误，使用默认值
      });
    }
  },
  beforeUnmount() {
    document.removeEventListener('click', this.handleClickOutside);
  },
  methods: {
    toggleUserMenu() {
      this.userMenuVisible = !this.userMenuVisible;
    },
    handleClickOutside(event) {
      if (!event.target.closest('.navbar-right')) {
        this.userMenuVisible = false;
      }
    },
    goToFrontendHome() {
      this.userMenuVisible = false;
      this.$router.push('/frontend/home');
    },
    goToProfile() {
      this.userMenuVisible = false;
      this.$router.push('/center');
    },
    goToPassword() {
      this.userMenuVisible = false;
      this.$router.push('/updatePassword');
    },
    onLogout() {
      let storage = this.$storage;
      let router = this.$router;
      storage.clear();
      router.replace({
        name: "login"
      });
    },
    onIndexTap() {
      window.location.href = `${this.$base.indexUrl}`;
    },
    handleAvatarError() {
      // 头像加载失败时清空头像，显示默认图标
      this.userAvatar = '';
    }
  }
};
</script>

<style lang="scss" scoped>
.navbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  height: 64px;
  background: #ffffff;
  padding: 0 24px;
  box-shadow: 0 1px 4px rgba(0, 21, 41, 0.08);
  position: relative;
  z-index: 1000;
  
  .navbar-left {
    .navbar-brand {
      display: flex;
      align-items: center;
      
      .brand-logo {
        margin-right: 12px;
        color: #4f46e5;
        font-size: 24px;
        display: flex;
        align-items: center;
      }
      
      .navbar-title {
        font-size: 18px;
        font-weight: 600;
        color: #1f2937;
        margin: 0;
        letter-spacing: 0.5px;
      }
    }
  }
  
  .navbar-right {
    position: relative;
    
    .user-info {
      display: flex;
      align-items: center;
      cursor: pointer;
      padding: 6px 12px;
      border-radius: 8px;
      transition: all 0.2s ease;
      
      &:hover {
        background-color: #f3f4f6;
      }
      
      .user-avatar {
        width: 32px;
        height: 32px;
        border-radius: 50%;
        background: #e0e7ff;
        display: flex;
        justify-content: center;
        align-items: center;
        color: #4f46e5;
        font-size: 16px;
        margin-right: 8px;
        overflow: hidden;
        border: 1px solid #e5e7eb;
        
        img {
          width: 100%;
          height: 100%;
          object-fit: cover;
        }
      }
      
      .user-name {
        font-size: 14px;
        font-weight: 500;
        color: #374151;
        margin-right: 6px;
      }
      
      .el-icon-arrow-down {
        font-size: 12px;
        color: #9ca3af;
      }
    }
    
    .user-menu {
      position: absolute;
      top: 100%;
      right: 0;
      margin-top: 8px;
      background: white;
      border-radius: 12px;
      box-shadow: 0 10px 25px -5px rgba(0, 0, 0, 0.1), 0 8px 10px -6px rgba(0, 0, 0, 0.1);
      min-width: 160px;
      z-index: 1000;
      overflow: hidden;
      border: 1px solid #f3f4f6;
      animation: slide-down 0.2s ease-out;
      
      @keyframes slide-down {
        from {
          opacity: 0;
          transform: translateY(-10px) scale(0.98);
        }
        to {
          opacity: 1;
          transform: translateY(0) scale(1);
        }
      }
      
      .menu-item {
        display: flex;
        align-items: center;
        padding: 10px 16px;
        cursor: pointer;
        transition: all 0.2s ease;
        font-size: 14px;
        color: #4b5563;
        
        &:hover {
          background: #f9fafb;
          color: #4f46e5;
          
          i {
            color: #4f46e5;
          }
        }
        
        i {
          font-size: 16px;
          margin-right: 10px;
          color: #9ca3af;
          transition: color 0.2s ease;
        }
      }
      
      .menu-divider {
        height: 1px;
        background: #f3f4f6;
        margin: 4px 0;
      }
      
      .logout-item {
        &:hover {
          background: #fef2f2;
          color: #ef4444;
          
          i {
            color: #ef4444;
          }
        }
      }
    }
  }
}

/* 响应式设计 */
@media (max-width: 768px) {
  .navbar {
    padding: 0 16px;
    
    .navbar-left .navbar-brand .navbar-title {
      font-size: 16px;
    }
    
    .navbar-right .user-info .user-name {
      display: none;
    }
  }
}
</style>
