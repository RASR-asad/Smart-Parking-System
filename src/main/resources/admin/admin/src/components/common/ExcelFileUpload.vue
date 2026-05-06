<template>
  <div class="excel-upload-container">
    <!-- 上传文件组件 -->
    <el-upload
      ref="upload"
      :action="getActionUrl"
      list-type="text"
      accept=".xls,.xlsx"
      :limit="limit"
      :headers="myHeaders"
      :file-list="fileList"
      :on-exceed="handleExceed"
      :on-preview="handleUploadPreview"
      :on-remove="handleRemove"
      :on-success="handleUploadSuccess"
      :on-error="handleUploadErr"
      :before-upload="handleBeforeUpload"
      class="excel-upload-component"
    >
      <el-button type="primary" class="upload-button">
        <i class="el-icon-upload"></i>
        导入Excel文件
      </el-button>
      <template #tip>
        <div class="upload-tip">{{ tip }}</div>
      </template>
    </el-upload>
  </div>
</template>

<script setup>
import storage from "@/utils/storage"
import { ElMessage } from 'element-plus'
import { computed, getCurrentInstance, onMounted, ref, watch } from 'vue'

const props = defineProps({
  tip: String,
  action: String,
  limit: Number,
  multiple: Boolean,
  fileUrls: String
})

const emit = defineEmits(['change'])

// 状态
const upload = ref(null)
const fileList = ref([])
const fileUrlList = ref([])
const myHeaders = ref({})

// 获取全局属性
const { proxy } = getCurrentInstance()

// 计算属性
const getActionUrl = computed(() => {
  const baseName = proxy.$base?.name || 'springbootq6l1n'
  return `/${baseName}/` + props.action
})

// 初始化
const init = () => {
  if (props.fileUrls) {
    fileUrlList.value = props.fileUrls.split(",")
    let fileArray = []
    fileUrlList.value.forEach((item, index) => {
      var url = item
      var name = index
      var file = {
        name: name,
        url: url
      }
      fileArray.push(file)
    })
    setFileList(fileArray)
  }
}

// 上传前处理
const handleBeforeUpload = (file) => {
  // 可以在这里添加文件类型和大小的验证
  const isExcel = file.type === 'application/vnd.ms-excel' || file.type === 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet'
  const isLt2M = file.size / 1024 / 1024 < 10
  
  if (!isExcel) {
    ElMessage.error('只能上传Excel文件!')
    return false
  }
  if (!isLt2M) {
    ElMessage.error('文件大小不能超过10MB!')
    return false
  }
  return true
}

// 上传成功处理
const handleUploadSuccess = (res, file, fileList) => {
  if (res && res.code === 0) {
    fileList[fileList.length - 1]["url"] = "upload/" + file.response.file
    setFileList(fileList)
    emit("change", fileUrlList.value.join(","))
    ElMessage.success('文件导入成功')
  } else {
    ElMessage.error(res.msg || '导入失败')
  }
}

// 上传失败处理
const handleUploadErr = (err, file, fileList) => {
  ElMessage.error("文件导入失败")
}

// 移除文件处理
const handleRemove = (file, fileList) => {
  setFileList(fileList)
  emit("change", fileUrlList.value.join(","))
}

// 预览文件处理
const handleUploadPreview = (file) => {
  // Excel文件预览逻辑
  window.open(file.url, '_blank')
}

// 超出限制处理
const handleExceed = (files, fileList) => {
  ElMessage.warning(`最多上传${props.limit}个文件`)
}

// 设置文件列表
const setFileList = (list) => {
  var fileArray = []
  var fileUrlArray = []
  // 有些文件不是公开的，所以需要携带token信息做权限校验
  var token = storage.get("token")
  const baseUrl = proxy.$base?.url || 'http://localhost:8080/springbootq6l1n/'
  list.forEach((item, index) => {
    var url = item.url.split("?")[0]
    if(!url.startsWith("http")) {
      url = baseUrl + url
    }
    var name = item.name
    var file = {
      name: name,
      url: url + "?token=" + token
    }
    fileArray.push(file)
    fileUrlArray.push(url)
  })
  fileList.value = fileArray
  fileUrlList.value = fileUrlArray
}

// 监听fileUrls变化
watch(
  () => props.fileUrls,
  () => {
    init()
  },
  { deep: true }
)

// 组件挂载
onMounted(() => {
  init()
  myHeaders.value = {
    'Token': storage.get("Token")
  }
})
</script>

<style lang="scss" scoped>
.excel-upload-container {
  width: 100%;
}

.excel-upload-component {
  :deep(.el-upload-list__item) {
    border-radius: 8px;
    overflow: hidden;
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
    transition: all 0.3s ease;
    background: linear-gradient(135deg, #f5f7fa 0%, #c3cfe2 100%);
    
    &:hover {
      box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
      transform: translateY(-2px);
    }
  }
  
  :deep(.el-upload-list__item-name) {
    color: #303133;
    font-weight: 500;
  }
  
  :deep(.el-upload-list__item-status-label) {
    color: #67c23a;
  }
  
  :deep(.el-upload-list__item-actions) {
    opacity: 0;
    transition: all 0.3s ease;
    
    &:hover {
      opacity: 1;
    }
  }
  
  :deep(.el-upload-list__item-action) {
    color: #409eff;
    
    &:hover {
      color: #66b1ff;
    }
  }
}

.upload-button {
  background: linear-gradient(135deg, #409eff 0%, #67c23a 100%);
  border: none;
  border-radius: 8px;
  padding: 10px 24px;
  font-size: 14px;
  font-weight: 500;
  transition: all 0.3s ease;
  
  &:hover {
    transform: translateY(-2px);
    box-shadow: 0 4px 12px rgba(64, 158, 255, 0.3);
  }
  
  &:active {
    transform: translateY(-1px);
  }
}

.upload-tip {
  color: #909399;
  font-size: 12px;
  margin-top: 12px;
  text-align: left;
  padding: 8px 16px;
  background-color: #f5f7fa;
  border-radius: 4px;
  border-left: 4px solid #409eff;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .upload-button {
    padding: 8px 20px;
    font-size: 12px;
  }
}

@media (max-width: 480px) {
  .upload-button {
    width: 100%;
  }
  
  .upload-tip {
    font-size: 11px;
    padding: 6px 12px;
  }
}
</style>

