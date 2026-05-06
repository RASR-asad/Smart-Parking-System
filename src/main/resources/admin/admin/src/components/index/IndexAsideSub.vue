<template>
  <el-submenu v-if="menu.list && menu.list.length >= 1" :index="menu.menuId + ''">
    <template #title>
      <span class="menu-title">{{ menu.name }}</span>
    </template>
    <sub-menu
      v-for="item in menu.list"
      :key="item.menuId"
      :menu="item"
      :dynamicMenuRoutes="dynamicMenuRoutes"
    ></sub-menu>
  </el-submenu>
  <el-menu-item 
    v-else 
    :index="menu.menuId + ''" 
    @click="gotoRouteHandle(menu)"
    class="menu-item"
  >
    <span class="menu-text">{{ menu.name }}</span>
  </el-menu-item>
</template>

<script setup>
import { useRouter } from 'vue-router'
import SubMenu from "./IndexAsideSub"

const props = defineProps({
  menu: {
    type: Object,
    required: true
  },
  dynamicMenuRoutes: {
    type: Array,
    required: true
  }
})

const router = useRouter()

// 通过menuId与动态(菜单)路由进行匹配跳转至指定路由
const gotoRouteHandle = (menu) => {
  var route = props.dynamicMenuRoutes.filter(
    item => item.meta.menuId === menu.menuId
  );
  if (route.length >= 1) {
    if (route[0].component != null) {
      router.replace({ name: route[0].name });
    } else {
      router.push({ name: "404" });
    }
  }
}
</script>

<style lang="scss" scoped>
.menu-title {
  font-size: 14px;
  font-weight: 400;
  color: #606266;
  transition: all 0.3s ease;
  display: flex;
  align-items: center;
  padding: 8px 16px;
  border-radius: 8px;
  
  &:hover {
    color: #409eff;
    background-color: #ecf5ff;
  }
}

.menu-item {
  transition: all 0.3s ease;
  
  &:hover {
    background-color: #ecf5ff !important;
  }
  
  :deep(.el-menu-item__content) {
    font-size: 14px;
    color: #606266;
    transition: all 0.3s ease;
    
    &:hover {
      color: #409eff;
    }
  }
  
  :deep(.el-menu-item.is-active .el-menu-item__content) {
    color: #409eff;
    font-weight: 500;
  }
}

// 子菜单样式
:deep(.el-sub-menu__title) {
  margin: 0 16px;
  border-radius: 8px;
  transition: all 0.3s ease;
  
  &:hover {
    background-color: #ecf5ff !important;
  }
  
  span {
    font-size: 14px;
    color: #606266;
    transition: all 0.3s ease;
    
    &:hover {
      color: #409eff;
    }
  }
}

:deep(.el-sub-menu .el-menu) {
  background-color: transparent;
  
  .menu-item {
    padding-left: 48px !important;
  }
}

// 响应式设计
@media (max-width: 768px) {
  .menu-title {
    font-size: 13px;
    padding: 6px 12px;
  }
  
  :deep(.el-menu-item__content) {
    font-size: 13px;
  }
  
  :deep(.el-sub-menu__title) {
    margin: 0 12px;
    
    span {
      font-size: 13px;
    }
  }
}

@media (max-width: 480px) {
  .menu-title {
    font-size: 12px;
    padding: 4px 8px;
  }
  
  :deep(.el-menu-item__content) {
    font-size: 12px;
  }
  
  :deep(.el-sub-menu__title) {
    margin: 0 8px;
    
    span {
      font-size: 12px;
    }
  }
}
</style>
