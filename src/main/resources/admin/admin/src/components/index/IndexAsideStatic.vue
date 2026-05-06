<template>
  <div class="menu-preview">
    <!-- 侧边栏头部 -->
    <div class="sidebar-header">
      <div class="logo">
        <svg width="32" height="32" viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
          <path d="M3 12H21" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
          <path d="M3 6H21" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
          <path d="M3 18H21" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
        </svg>
      </div>
      <h3>管理控制台</h3>
    </div>
    
    <!-- 菜单内容 -->
    <el-scrollbar wrap-class="scrollbar-wrapper">
      <el-menu 
        :default-openeds="['1']" 
        :unique-opened="true" 
        class="sidebar-menu"
        default-active="1-1"
      >
        <!-- 智慧中控台 (New) -->
        <el-menu-item index="console" @click="menuHandler('console')" class="console-menu-item">
          <i class="el-icon-monitor"></i>
          <span slot="title">智慧中控台</span>
        </el-menu-item>

        <!-- 个人中心 -->
        <el-submenu index="1" class="menu-category">
          <template #title>
            <div class="menu-title-wrapper">
              <i class="el-icon-user"></i>
              <span>个人中心</span>
            </div>
          </template>
          <el-menu-item index="1-1" @click="menuHandler('updatePassword')">
            <span class="dot"></span>修改密码
          </el-menu-item>
          <el-menu-item index="1-2" @click="menuHandler('center')">
            <span class="dot"></span>个人信息
          </el-menu-item>
        </el-submenu>
        
        <!-- 业务菜单 -->
        <el-submenu 
          v-for="(menu, index) in menuList.backMenu" 
          :key="menu.menu" 
          :index="(index + 2).toString()"
          class="menu-category"
        >
          <template #title>
            <div class="menu-title-wrapper">
              <i :class="icons[index % icons.length]"></i>
              <span>{{ menu.menu }}</span>
            </div>
          </template>
          <el-menu-item 
            v-for="(child, sort) in menu.child" 
            :key="sort" 
            :index="(index + 2) + '-' + sort" 
            @click="menuHandler(child.tableName)"
          >
            <span class="dot"></span>{{ child.menu }}
          </el-menu-item>
        </el-submenu>
      </el-menu>
    </el-scrollbar>
  </div>
</template>

<script>
import router from '@/router/router-static';
import menu from '@/utils/menu';

export default {
  data() {
    return {
      menuList: {},
      role: '',
      icons: [
        'el-icon-s-operation',
        'el-icon-user-solid',
        'el-icon-s-order',
        'el-icon-s-marketing',
        'el-icon-s-shop',
        'el-icon-s-data',
        'el-icon-menu',
        'el-icon-s-grid',
      ]
    }
  },
  mounted() {
    this.initMenu()
  },
  created() {
    // 随机排序图标
    // this.icons.sort(() => 0.5 - Math.random())
  },
  methods: {
    initMenu() {
      const menus = menu.list()
      if (menus) {
        this.menuList = menus
      } else {
        let params = {
          page: 1,
          limit: 1,
          sort: 'id'
        }
        
        this.$http({
          url: "menu/list",
          method: "get",
          params: params
        }).then(({ data }) => {
          if (data && data.code === 0) {
            this.menuList = JSON.parse(data.data.list[0].menujson)
            this.$storage.set("menus", this.menuList)
          } else {
            this.setDefaultMenu()
          }
        }).catch(() => {
          this.setDefaultMenu()
        })
      }
      
      this.role = this.$storage.get('role')
      
      // 确保menuList有值
      if (!this.menuList || !this.menuList.backMenu) {
        this.setDefaultMenu()
      } else {
        // 原有的菜单处理逻辑
        if (Array.isArray(this.menuList)) {
          for (let i = 0; i < this.menuList.length; i++) {
            if (this.menuList[i].roleName == this.role) {
              this.menuList = this.menuList[i]
              break
            }
          }
        }
      }
    },
    
    setDefaultMenu() {
      this.menuList = {
        backMenu: [
          {
            menu: '停车场管理',
            child: [
              { menu: '车位管理', tableName: 'tingchechang' }
            ]
          },
          {
            menu: '用户管理',
            child: [
              { menu: '管理员管理', tableName: 'users' },
              { menu: '用户管理', tableName: 'yonghu' }
            ]
          },
          {
            menu: '预约管理',
            child: [
              { menu: '车位预约', tableName: 'cheweiyuyue' }
            ]
          },
          {
            menu: '评价管理',
            child: [
              { menu: '评价管理', tableName: 'pingjia' }
            ]
          },
          {
            menu: '公告管理',
            child: [
              { menu: '停车公告', tableName: 'tingchegonggao' }
            ]
          }
        ]
      }
    },
    
    menuHandler(name) {
      if (name === 'console') {
        this.$router.push('/console')
      } else {
        let routePath = name ? '/' + name : '/index'
        this.$router.push(routePath)
      }
    },
    
    handleLogout() {
      // 清除本地存储
      this.$storage.clear()
      // 跳转到登录页面
      router.push({ name: 'login' })
    }
  }
}
</script>

<style lang="scss" scoped>
.menu-preview {
  display: flex;
  flex-direction: column;
  height: 100%;
  background: #ffffff;
  color: #374151;
  border-right: 1px solid #f3f4f6;
  
  .sidebar-header {
    display: flex;
    align-items: center;
    padding: 24px;
    
    .logo {
      width: 40px;
      height: 40px;
      background: #4f46e5;
      border-radius: 10px;
      display: flex;
      justify-content: center;
      align-items: center;
      color: white;
      margin-right: 12px;
      box-shadow: 0 4px 12px rgba(79, 70, 229, 0.3);
      
      svg {
        width: 20px;
        height: 20px;
      }
    }
    
    h3 {
      font-size: 16px;
      font-weight: 700;
      margin: 0;
      color: #1f2937;
      letter-spacing: 0.5px;
    }
  }
  
  .el-scrollbar {
    flex: 1;
    
    :deep(.scrollbar-wrapper) {
      overflow-x: hidden;
    }
  }
  
  .sidebar-menu {
    background: transparent;
    border: none;
    padding: 0 16px;
    
    :deep(.el-submenu) {
      margin-bottom: 8px;
      
      .el-submenu__title {
        height: 48px;
        line-height: 48px;
        border-radius: 8px;
        color: #4b5563;
        padding-left: 12px !important;
        
        &:hover {
          background-color: #f3f4f6;
          color: #111827;
        }
        
        .menu-title-wrapper {
          display: flex;
          align-items: center;
          
          i {
            font-size: 18px;
            margin-right: 10px;
            color: #9ca3af;
            transition: color 0.3s;
          }
          
          span {
            font-size: 14px;
            font-weight: 500;
          }
        }
      }
      
      &.is-opened .el-submenu__title {
        color: #4f46e5;
        background-color: #eef2ff;
        
        i {
          color: #4f46e5;
        }
      }
    }
    
    :deep(.el-menu-item) {
      height: 40px;
      line-height: 40px;
      margin: 4px 0;
      border-radius: 8px;
      color: #6b7280;
      padding-left: 44px !important;
      font-size: 13px;
      display: flex;
      align-items: center;
      
      &:hover {
        color: #4f46e5;
        background-color: transparent;
        
        .dot {
          background-color: #4f46e5;
          transform: scale(1.2);
        }
      }
      
      &.is-active {
        color: #4f46e5;
        background-color: transparent;
        font-weight: 600;
        
        .dot {
          background-color: #4f46e5;
          box-shadow: 0 0 0 2px rgba(79, 70, 229, 0.2);
        }
      }
      
      .dot {
        width: 6px;
        height: 6px;
        border-radius: 50%;
        background-color: #d1d5db;
        margin-right: 12px;
        transition: all 0.3s;
      }
    }
  }
}
</style>