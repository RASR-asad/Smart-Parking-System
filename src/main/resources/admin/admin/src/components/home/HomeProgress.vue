<template>
  <div class="progress-container">
    <div class="progress-header">
      <h3 class="progress-title">数据统计</h3>
    </div>
    <div class="progress-list">
      <div class="progress-item">
        <div class="progress-info">
          <h4 class="progress-name">月访问量</h4>
          <p class="progress-desc">同上期增长</p>
        </div>
        <el-progress
          class="progress-bar"
          :text-inside="true"
          :stroke-width="24"
          :percentage="20"
          status="success"
        ></el-progress>
      </div>
      <div class="progress-item">
        <div class="progress-info">
          <h4 class="progress-name">月用户量</h4>
          <p class="progress-desc">同上期增长</p>
        </div>
        <el-progress
          class="progress-bar"
          :text-inside="true"
          :stroke-width="24"
          :percentage="50"
          status="success"
        ></el-progress>
      </div>
      <div class="progress-item">
        <div class="progress-info">
          <h4 class="progress-name">月收入</h4>
          <p class="progress-desc">同上期减少</p>
        </div>
        <el-progress
          class="progress-bar"
          :text-inside="true"
          :stroke-width="24"
          :percentage="28"
          status="exception"
        ></el-progress>
      </div>
    </div>
  </div>
</template>

<script setup>
// Vue 3 Composition API
</script>

<style lang="scss" scoped>
.progress-container {
  background: linear-gradient(135deg, #ffffff 0%, #f8f9fa 100%);
  border-radius: 12px;
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.08);
  overflow: hidden;
  transition: all 0.3s ease;
  
  &:hover {
    box-shadow: 0 8px 24px rgba(0, 0, 0, 0.12);
  }
}

.progress-header {
  padding: 20px 24px;
  border-bottom: 1px solid #ebeef5;
  background: linear-gradient(135deg, #409eff 0%, #67c23a 100%);
  color: #ffffff;
}

.progress-title {
  font-size: 18px;
  font-weight: 500;
  margin: 0;
}

.progress-list {
  padding: 24px;
}

.progress-item {
  margin-bottom: 32px;
  animation: fade-in 0.6s ease-out;
  
  &:last-child {
    margin-bottom: 0;
  }
}

@keyframes fade-in {
  from {
    opacity: 0;
    transform: translateY(20px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.progress-info {
  margin-bottom: 16px;
}

.progress-name {
  font-size: 16px;
  font-weight: 500;
  color: #303133;
  margin: 0 0 8px 0;
}

.progress-desc {
  font-size: 14px;
  color: #909399;
  margin: 0;
}

.progress-bar {
  transition: all 0.3s ease;
  
  :deep(.el-progress-bar) {
    border-radius: 12px;
    overflow: hidden;
  }
  
  :deep(.el-progress-bar__inner) {
    border-radius: 12px;
    background: linear-gradient(90deg, #409eff 0%, #67c23a 100%);
    transition: all 1s ease;
  }
  
  :deep(.el-progress__text) {
    font-size: 14px;
    font-weight: 500;
    color: #ffffff;
    text-shadow: 0 1px 2px rgba(0, 0, 0, 0.2);
  }
  
  :deep(.el-progress--exception .el-progress-bar__inner) {
    background: linear-gradient(90deg, #f56c6c 0%, #e6a23c 100%);
  }
  
  &:hover {
    transform: scale(1.02);
  }
}

/* 响应式设计 */
@media (max-width: 768px) {
  .progress-container {
    border-radius: 8px;
  }
  
  .progress-header {
    padding: 16px 20px;
  }
  
  .progress-title {
    font-size: 16px;
  }
  
  .progress-list {
    padding: 20px;
  }
  
  .progress-item {
    margin-bottom: 24px;
  }
  
  .progress-name {
    font-size: 14px;
  }
  
  .progress-desc {
    font-size: 12px;
  }
  
  .progress-bar {
    :deep(.el-progress__text) {
      font-size: 12px;
    }
  }
}

@media (max-width: 480px) {
  .progress-header {
    padding: 12px 16px;
  }
  
  .progress-list {
    padding: 16px;
  }
  
  .progress-item {
    margin-bottom: 20px;
  }
  
  .progress-bar {
    :deep(.el-progress-bar) {
      height: 20px !important;
    }
  }
}
</style>
