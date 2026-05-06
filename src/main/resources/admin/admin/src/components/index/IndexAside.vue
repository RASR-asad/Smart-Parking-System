<template>
  <el-aside class="index-aside" width="240px">
    <div class="index-aside-inner">
      <div class="aside-header">
        <div class="logo">
          <i class="el-icon-s-grid"></i>
        </div>
        <h3 class="system-name">停车场管理系统</h3>
      </div>
      <el-menu 
        default-active="1"
        class="aside-menu"
        background-color="#ffffff"
        text-color="#606266"
        active-text-color="#409eff"
        router
      >
        <el-menu-item @click="menuHandler('/')" index="1" class="menu-item">
          <template #title>
            <i class="el-icon-s-home menu-icon"></i>
            <span class="menu-text">首页</span>
          </template>
        </el-menu-item>
        <sub-menu
          v-for="menu in menuList"
          :key="menu.menuId"
          :menu="menu"
          :dynamicMenuRoutes="dynamicMenuRoutes"
        ></sub-menu>
      </el-menu>
    </div>
  </el-aside>
</template>

<script setup>
import SubMenu from "@/components/index/IndexAsideSub"
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'

const router = useRouter()
const menuList = ref([])
const dynamicMenuRoutes = ref([])

onMounted(() => {
  // 获取动态菜单数据并且渲染
  menuList.value = JSON.parse(sessionStorage.getItem("menuList") || "[]")
  dynamicMenuRoutes.value = JSON.parse(
    sessionStorage.getItem("dynamicMenuRoutes") || "[]"
  )
})

const menuHandler = (path) => {
  router.push({ path: path })
}
</script>

<style lang="scss" scoped>
.index-aside {
  margin-top: 0;
  background: linear-gradient(135deg, #ffffff 0%, #f8f9fa 100%);
  box-shadow: 2px 0 8px rgba(0, 0, 0, 0.08);
  transition: all 0.3s ease;
  
  .index-aside-inner {
    width: 100%;
    height: 100vh;
    overflow-y: auto;
    display: flex;
    flex-direction: column;
  }
}

.aside-header {
  padding: 24px 0;
  text-align: center;
  border-bottom: 1px solid #ebeef5;
  margin-bottom: 16px;
}

.logo {
  width: 60px;
  height: 60px;
  margin: 0 auto 16px;
  background: linear-gradient(135deg, #409eff 0%, #67c23a 100%);
  border-radius: 12px;
  display: flex;
  justify-content: center;
  align-items: center;
  font-size: 32px;
  color: white;
  box-shadow: 0 4px 12px rgba(64, 158, 255, 0.3);
  transition: all 0.3s ease;
  
  &:hover {
    transform: scale(1.05);
    box-shadow: 0 6px 16px rgba(64, 158, 255, 0.4);
  }
}

.system-name {
  font-size: 16px;
  font-weight: bold;
  color: #303133;
  margin: 0;
}

.aside-menu {
  flex: 1;
  border-right: none;
  
  .menu-item {
    margin: 0 16px;
    border-radius: 8px;
    margin-bottom: 8px;
    transition: all 0.3s ease;
    
    &:hover {
      background-color: #ecf5ff !important;
    }
    
    &.is-active {
      background-color: #ecf5ff !important;
    }
  }
  
  .menu-icon {
    font-size: 18px;
    margin-right: 12px;
  }
  
  .menu-text {
    font-size: 14px;
    font-weight: 400;
  }
  
  :deep(.el-sub-menu__title) {
    margin: 0 16px;
    border-radius: 8px;
    transition: all 0.3s ease;
    
    &:hover {
      background-color: #ecf5ff !important;
    }
    
    &.is-active {
      background-color: #ecf5ff !important;
    }
  }
  
  :deep(.el-sub-menu .el-menu) {
    background-color: transparent;
    
    .menu-item {
      margin: 0 24px;
    }
  }
}

/* 自定义滚动条 */
.index-aside-inner::-webkit-scrollbar {
  width: 6px;
}

.index-aside-inner::-webkit-scrollbar-track {
  background: #f1f1f1;
  border-radius: 3px;
}

.index-aside-inner::-webkit-scrollbar-thumb {
  background: #c1c1c1;
  border-radius: 3px;
  transition: all 0.3s ease;
}

.index-aside-inner::-webkit-scrollbar-thumb:hover {
  background: #a8a8a8;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .index-aside {
    width: 200px !important;
  }
  
  .system-name {
    font-size: 14px;
  }
  
  .logo {
    width: 50px;
    height: 50px;
    font-size: 28px;
  }
}
</style>

