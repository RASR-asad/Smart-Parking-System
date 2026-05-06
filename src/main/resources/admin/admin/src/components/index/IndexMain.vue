<template>
  <el-main class="main-container">
    <div class="breadcrumb-bar" v-if="$route.meta.title">
      <el-breadcrumb separator="/">
        <el-breadcrumb-item :to="{ path: '/index' }">首页</el-breadcrumb-item>
        <el-breadcrumb-item v-for="(item, index) in breadList" :key="index">
          {{ item.name }}
        </el-breadcrumb-item>
      </el-breadcrumb>
    </div>
    
    <div class="content-wrapper">
      <router-view v-if="isRouterAlive"></router-view>
    </div>
  </el-main>
</template>

<script>
export default {
  data() {
    return {
      breadList: [],
      isRouterAlive: true
    };
  },
  watch: {
    $route(to, from) {
      this.getBreadcrumb();
    }
  },
  created() {
    this.getBreadcrumb();
  },
  methods: {
    getBreadcrumb() {
      let matched = this.$route.matched.filter(item => item.meta && item.meta.title);
      this.breadList = matched;
    }
  }
};
</script>

<style lang="scss" scoped>
.main-container {
  padding: 0;
  background-color: #f3f4f6;
  min-height: 100%;
  display: flex;
  flex-direction: column;
}

.breadcrumb-bar {
  background: white;
  padding: 16px 24px;
  border-bottom: 1px solid #e5e7eb;
  margin-bottom: 24px;
  box-shadow: 0 1px 2px rgba(0, 0, 0, 0.05);
}

.content-wrapper {
  flex: 1;
  padding: 0 24px 24px;
  
  /* 为所有子页面提供统一的卡片容器样式 */
  :deep(.main-content) {
    background: white;
    border-radius: 12px;
    padding: 24px;
    box-shadow: 0 4px 6px -1px rgba(0, 0, 0, 0.1), 0 2px 4px -1px rgba(0, 0, 0, 0.06);
    min-height: calc(100vh - 140px);
  }
}
</style>
