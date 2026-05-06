<template>
  <div class="card-container">
    <div class="card-header">
      <span class="card-title">{{title}}</span>
      <el-tag size="small" :type="titleTag" class="title-tag">{{titleUnit}}</el-tag>
    </div>
    <div class="card-content">
      <span class="content-value">{{content}}</span>
      <span class="content-unit">{{contentUnit}}</span>
    </div>
    <div class="card-footer">
      <span class="footer-title">{{bottomTitle}}</span>
      <div class="footer-info">
        <span class="footer-content">{{bottomContent}}</span>
        <i :class="bottomIcon" class="footer-icon"></i>
      </div>
    </div>
  </div>
</template>

<script setup>
import { defineProps } from 'vue';

const props = defineProps({
  title: String,
  titleTag: String,
  titleUnit: String,
  content: String,
  contentUnit: String,
  bottomTitle: String,
  bottomContent: String,
  bottomIcon: String
})
</script>

<style lang="scss" scoped>
.card-container {
  background: linear-gradient(135deg, #ffffff 0%, #f8f9fa 100%);
  border-radius: 12px;
  padding: 24px;
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.08);
  transition: all 0.3s ease;
  margin-right: 16px;
  margin-bottom: 16px;
  position: relative;
  overflow: hidden;
  
  &:before {
    content: '';
    position: absolute;
    top: 0;
    left: 0;
    width: 4px;
    height: 100%;
    background: linear-gradient(135deg, #409eff 0%, #67c23a 100%);
    border-radius: 4px 0 0 4px;
  }
  
  &:hover {
    transform: translateY(-4px);
    box-shadow: 0 8px 24px rgba(0, 0, 0, 0.12);
  }
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.card-title {
  font-size: 14px;
  font-weight: 500;
  color: #606266;
}

.title-tag {
  border-radius: 4px;
  font-size: 12px;
  padding: 2px 8px;
}

.card-content {
  display: flex;
  align-items: baseline;
  justify-content: center;
  margin-bottom: 20px;
}

.content-value {
  font-size: 36px;
  font-weight: bold;
  color: #303133;
  line-height: 1;
  margin-right: 8px;
}

.content-unit {
  font-size: 16px;
  color: #909399;
}

.card-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-top: 16px;
  border-top: 1px solid #ebeef5;
}

.footer-title {
  font-size: 12px;
  color: #909399;
}

.footer-info {
  display: flex;
  align-items: center;
  font-size: 12px;
  color: #409eff;
}

.footer-content {
  margin-right: 4px;
}

.footer-icon {
  font-size: 14px;
  transition: transform 0.3s ease;
}

.card-container:hover .footer-icon {
  transform: translateX(4px);
}

/* 响应式设计 */
@media (max-width: 768px) {
  .card-container {
    margin-right: 0;
    padding: 20px;
  }
  
  .content-value {
    font-size: 28px;
  }
}

@media (max-width: 480px) {
  .card-container {
    padding: 16px;
  }
  
  .content-value {
    font-size: 24px;
  }
  
  .card-header {
    margin-bottom: 16px;
  }
  
  .card-content {
    margin-bottom: 16px;
  }
}
</style>
