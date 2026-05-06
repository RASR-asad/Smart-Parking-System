<template>
  <div class="breadcrumb-container">
    <el-breadcrumb class="breadcrumb" separator="">
      <transition-group name="breadcrumb">
        <el-breadcrumb-item v-for="(item, index) in levelList" :key="item.path">
          <span v-if="item.redirect === 'noRedirect' || index === levelList.length - 1" class="no-redirect">
            {{ item.name }}
          </span>
          <a v-else @click.prevent="handleLink(item)" class="breadcrumb-link">
            {{ item.name }}
          </a>
          <span v-if="index < levelList.length - 1" class="breadcrumb-separator">
            <i class="el-icon-arrow-right"></i>
          </span>
        </el-breadcrumb-item>
      </transition-group>
    </el-breadcrumb>
  </div>
</template>

<script setup>
import { onMounted, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'

const router = useRouter()
const route = useRoute()
const levelList = ref([])

const getBreadcrumb = () => {
  // only show routes with meta.title
  let matched = route.matched.filter(item => item.meta)
  matched = [{ path: '/index', meta: { title: '首页' } }].concat(matched)
  levelList.value = matched.filter(item => item.meta)
}

const handleLink = (item) => {
  const { redirect, path } = item
  if (redirect) {
    router.push(redirect)
    return
  }
  router.push(path)
}

watch(
  () => route,
  () => {
    getBreadcrumb()
  },
  { deep: true }
)

onMounted(() => {
  getBreadcrumb()
})
</script>

<style lang="scss" scoped>
.breadcrumb-container {
  background: linear-gradient(135deg, #409eff 0%, #67c23a 100%);
  border-radius: 8px;
  margin: 16px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
  overflow: hidden;
}

.breadcrumb {
  padding: 12px 20px;
  display: flex;
  align-items: center;
  flex-wrap: wrap;
}

.breadcrumb-list {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
}

.breadcrumb-link {
  color: rgba(255, 255, 255, 0.9);
  text-decoration: none;
  font-size: 14px;
  transition: all 0.3s ease;
  padding: 4px 8px;
  border-radius: 4px;
  
  &:hover {
    color: #ffffff;
    background-color: rgba(255, 255, 255, 0.1);
    transform: translateY(-1px);
  }
}

.no-redirect {
  color: #ffffff;
  font-size: 14px;
  font-weight: 500;
  padding: 4px 8px;
  border-radius: 4px;
}

.breadcrumb-separator {
  margin: 0 8px;
  color: rgba(255, 255, 255, 0.7);
  font-size: 12px;
  display: flex;
  align-items: center;
}

/* 动画效果 */
.breadcrumb-enter-active,
.breadcrumb-leave-active {
  transition: all 0.3s ease;
}

.breadcrumb-enter-from,
.breadcrumb-leave-to {
  opacity: 0;
  transform: translateX(10px);
}

/* 响应式设计 */
@media (max-width: 768px) {
  .breadcrumb-container {
    margin: 12px;
  }
  
  .breadcrumb {
    padding: 10px 16px;
  }
  
  .breadcrumb-link,
  .no-redirect {
    font-size: 12px;
  }
  
  .breadcrumb-separator {
    margin: 0 6px;
  }
}

@media (max-width: 480px) {
  .breadcrumb-container {
    margin: 8px;
  }
  
  .breadcrumb {
    padding: 8px 12px;
  }
}
</style>
