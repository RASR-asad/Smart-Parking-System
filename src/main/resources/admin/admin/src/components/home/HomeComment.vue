<template>
  <div class="comment-container">
    <div class="comment-header">
      <h3 class="comment-title">用户留言</h3>
      <span class="comment-count">{{ list.length }} 条留言</span>
    </div>
    <div class="comment-list">
      <div 
        v-for="(item, index) in list"  
        :key="index" 
        class="comment-item"
        :class="{ 'last-item': index === list.length - 1 }"
      >
        <div class="comment-avatar">
          <el-image
            class="avatar-img"
            :src="item.avator"
            fit="cover"
          ></el-image>
        </div>
        <div class="comment-content">
          <div class="comment-meta">
            <span class="comment-author">{{ item.name }}</span>
            <span class="comment-time">{{ item.createTime }}</span>
          </div>
          <div class="comment-text">{{ item.content }}</div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue';

const list = ref([
  {
    name: "MaskLin",
    avator: "https://fuss10.elemecdn.com/e/5d/4a731a90594a4af544c0c25941171jpeg.jpeg",
    content: "你以为只要长得漂亮就有男生喜欢？你以为只要有了钱漂亮妹子就自己贴上来了？你以为学霸就能找到好工作？我告诉你吧，这些都是真的！",
    createTime: "5月02日 00:00"
  },
  {
    name: "MaskLin",
    avator: "https://fuss10.elemecdn.com/e/5d/4a731a90594a4af544c0c25941171jpeg.jpeg",
    content: "作者太帅了",
    createTime: "5月04日 00:00"
  },
  {
    name: "MaskLin",
    avator: "https://fuss10.elemecdn.com/e/5d/4a731a90594a4af544c0c25941171jpeg.jpeg",
    content: "作者太帅了",
    createTime: "5月04日 00:00"
  },
  {
    name: "MaskLin",
    avator: "https://fuss10.elemecdn.com/e/5d/4a731a90594a4af544c0c25941171jpeg.jpeg",
    content: "作者太帅了",
    createTime: "5月04日 00:00"
  }
])
</script>

<style lang="scss" scoped>
.comment-container {
  background: linear-gradient(135deg, #ffffff 0%, #f8f9fa 100%);
  border-radius: 12px;
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.08);
  overflow: hidden;
  transition: all 0.3s ease;
  
  &:hover {
    box-shadow: 0 8px 24px rgba(0, 0, 0, 0.12);
  }
}

.comment-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px 24px;
  border-bottom: 1px solid #ebeef5;
  background: linear-gradient(135deg, #409eff 0%, #67c23a 100%);
  color: #ffffff;
}

.comment-title {
  font-size: 18px;
  font-weight: 500;
  margin: 0;
}

.comment-count {
  font-size: 14px;
  opacity: 0.9;
  background-color: rgba(255, 255, 255, 0.2);
  padding: 4px 12px;
  border-radius: 12px;
}

.comment-list {
  padding: 20px;
}

.comment-item {
  display: flex;
  margin-bottom: 24px;
  padding-bottom: 24px;
  border-bottom: 1px solid #ebeef5;
  transition: all 0.3s ease;
  animation: slide-in 0.5s ease-out;
  
  &:hover {
    transform: translateX(8px);
  }
  
  &.last-item {
    margin-bottom: 0;
    padding-bottom: 0;
    border-bottom: none;
  }
}

@keyframes slide-in {
  from {
    opacity: 0;
    transform: translateX(-20px);
  }
  to {
    opacity: 1;
    transform: translateX(0);
  }
}

.comment-avatar {
  margin-right: 16px;
  flex-shrink: 0;
}

.avatar-img {
  width: 56px;
  height: 56px;
  border-radius: 50%;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  transition: all 0.3s ease;
  
  &:hover {
    transform: scale(1.05);
    box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
  }
}

.comment-content {
  flex: 1;
}

.comment-meta {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.comment-author {
  font-size: 16px;
  font-weight: 500;
  color: #303133;
}

.comment-time {
  font-size: 12px;
  color: #909399;
}

.comment-text {
  font-size: 14px;
  line-height: 1.6;
  color: #606266;
  background-color: #f8f9fa;
  padding: 16px;
  border-radius: 8px;
  border-left: 4px solid #409eff;
  transition: all 0.3s ease;
  
  &:hover {
    background-color: #ecf5ff;
  }
}

/* 响应式设计 */
@media (max-width: 768px) {
  .comment-container {
    border-radius: 8px;
  }
  
  .comment-header {
    padding: 16px 20px;
  }
  
  .comment-title {
    font-size: 16px;
  }
  
  .comment-list {
    padding: 16px;
  }
  
  .comment-item {
    margin-bottom: 20px;
    padding-bottom: 20px;
  }
  
  .avatar-img {
    width: 48px;
    height: 48px;
  }
  
  .comment-text {
    padding: 12px;
    font-size: 13px;
  }
}

@media (max-width: 480px) {
  .comment-header {
    padding: 12px 16px;
  }
  
  .comment-list {
    padding: 12px;
  }
  
  .comment-item {
    margin-bottom: 16px;
    padding-bottom: 16px;
  }
  
  .avatar-img {
    width: 40px;
    height: 40px;
  }
  
  .comment-author {
    font-size: 14px;
  }
  
  .comment-text {
    padding: 10px;
    font-size: 12px;
  }
}
</style>
