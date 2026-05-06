<template>
  <div class="main-container">
    <!-- 顶部导航栏 -->
    <index-header class="top-header"></index-header>
    
    <div class="body-container">
      <!-- 侧边栏 -->
      <index-aside class="sidebar"></index-aside>
      
      <!-- 主内容区 -->
      <index-main class="main-content"></index-main>
    </div>
  </div>
</template>

<script>
import IndexHeader from '@/components/index/IndexHeader'
import IndexAside from '@/components/index/IndexAsideStatic'
import IndexMain from '@/components/index/IndexMain'

export default {
  components: {
    IndexHeader,
    IndexAside,
    IndexMain
  }
}
</script>

<style lang="scss" scoped>
.main-container {
  display: flex;
  flex-direction: column;
  height: 100vh;
  overflow: hidden;
  
  .top-header {
    flex-shrink: 0;
    z-index: 1001;
  }
  
  .body-container {
    flex: 1;
    display: flex;
    overflow: hidden;
    
    .sidebar {
      width: 240px;
      flex-shrink: 0;
      overflow-y: auto;
      background: white;
      z-index: 1000;
      transition: width 0.3s ease;
      
      /* 隐藏侧边栏滚动条但保留功能 */
      &::-webkit-scrollbar {
        width: 0;
        background: transparent;
      }
    }
    
    .main-content {
      flex: 1;
      overflow-y: auto;
      background: #f3f4f6;
      position: relative;
      
      /* 自定义滚动条 */
      &::-webkit-scrollbar {
        width: 6px;
        height: 6px;
      }
      
      &::-webkit-scrollbar-thumb {
        background: #d1d5db;
        border-radius: 3px;
        
        &:hover {
          background: #9ca3af;
        }
      }
      
      &::-webkit-scrollbar-track {
        background: transparent;
      }
    }
  }
}

/* 响应式调整 */
@media (max-width: 768px) {
  .body-container {
    .sidebar {
      width: 0 !important; /* 移动端默认隐藏侧边栏，实际项目中可加toggle功能 */
    }
  }
}
</style>
