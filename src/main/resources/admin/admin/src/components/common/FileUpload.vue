<template>
  <div class="file-upload-container">
    <!-- 上传文件组件 -->
    <el-upload
      ref="upload"
      :action="getActionUrl"
      list-type="picture-card"
      :multiple="multiple"
      :limit="limit"
      :headers="myHeaders"
      :file-list="fileList"
      :on-exceed="handleExceed"
      :on-preview="handleUploadPreview"
      :on-remove="handleRemove"
      :on-success="handleUploadSuccess"
      :on-error="handleUploadErr"
      :before-upload="handleBeforeUpload"
      class="upload-component"
    >
      <div class="upload-plus">
        <i class="el-icon-plus"></i>
        <span class="upload-text">上传</span>
      </div>
      <template #tip>
        <div class="upload-tip">{{ tip }}</div>
      </template>
    </el-upload>
    <el-dialog 
      v-model="dialogVisible" 
      size="large" 
      append-to-body
      class="image-dialog"
    >
      <img width="100%" :src="dialogImageUrl" alt="预览图片" class="preview-image">
    </el-dialog>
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
const dialogVisible = ref(false)
const dialogImageUrl = ref("")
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
  return true
}

// 上传成功处理
const handleUploadSuccess = (res, file, fileList) => {
  if (res && res.code === 0) {
    fileList[fileList.length - 1]["url"] = "upload/" + file.response.file
    setFileList(fileList)
    emit("change", fileUrlList.value.join(","))
    ElMessage.success('文件上传成功')
  } else {
    ElMessage.error(res.msg || '上传失败')
  }
}

// 上传失败处理
const handleUploadErr = (err, file, fileList) => {
  ElMessage.error("文件上传失败")
}

// 移除文件处理
const handleRemove = (file, fileList) => {
  setFileList(fileList)
  emit("change", fileUrlList.value.join(","))
}

// 预览文件处理
const handleUploadPreview = (file) => {
  dialogImageUrl.value = file.url
  dialogVisible.value = true
}

// 超出限制处理
const handleExceed = (files, fileList) => {
  ElMessage.warning(`最多上传${props.limit}张图片`)
}

// 设置文件列表
const setFileList = (list) => {
  var fileArray = []
  var fileUrlArray = []
  // 有些图片不是公开的，所以需要携带token信息做权限校验
  var token = storage.get("token")
  const baseUrl = proxy.$base?.url || 'http://localhost:8080/springbootq6l1n/'
  list.forEach((item, index) => {
    var url = item.url.split("?")[0]
    var name = item.name;
    var fullUrl = url;
    var relativeUrl = url;

    if(url.startsWith("http")) {
      if (url.startsWith(baseUrl)) {
        relativeUrl = url.substring(baseUrl.length);
      } else {
        relativeUrl = url;
      }
    } else {
      relativeUrl = url;
      fullUrl = baseUrl + url;
    }
    
    var file = {
      name: name,
      url: fullUrl
    }
    fileArray.push(file)
    fileUrlArray.push(relativeUrl)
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
.file-upload-container {
  width: 100%;
}

.upload-component {
  :deep(.el-upload-list__item) {
    border-radius: 8px;
    overflow: hidden;
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
    transition: all 0.3s ease;
    
    &:hover {
      box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
      transform: translateY(-2px);
    }
  }
  
  :deep(.el-upload-list__item-actions) {
    background-color: rgba(0, 0, 0, 0.6);
    opacity: 0;
    transition: all 0.3s ease;
    
    &:hover {
      opacity: 1;
    }
  }
  
  :deep(.el-upload-list__item-action) {
    color: #ffffff;
    
    &:hover {
      color: #409eff;
    }
  }
}

.upload-plus {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  width: 100%;
  height: 100%;
  background: linear-gradient(135deg, #f5f7fa 0%, #c3cfe2 100%);
  border: 2px dashed #d9d9d9;
  border-radius: 8px;
  transition: all 0.3s ease;
  cursor: pointer;
  
  &:hover {
    border-color: #409eff;
    background: linear-gradient(135deg, #ecf5ff 0%, #d6eaff 100%);
  }
  
  i {
    font-size: 28px;
    color: #909399;
    margin-bottom: 8px;
    transition: all 0.3s ease;
  }
  
  &:hover i {
    color: #409eff;
  }
}

.upload-text {
  font-size: 14px;
  color: #909399;
  transition: all 0.3s ease;
}

.upload-plus:hover .upload-text {
  color: #409eff;
}

.upload-tip {
  color: #909399;
  font-size: 12px;
  margin-top: 12px;
  text-align: center;
  padding: 8px 16px;
  background-color: #f5f7fa;
  border-radius: 4px;
  border-left: 4px solid #409eff;
}

.image-dialog {
  :deep(.el-dialog__header) {
    background: linear-gradient(135deg, #409eff 0%, #67c23a 100%);
    color: #ffffff;
    border-radius: 8px 8px 0 0;
  }
  
  :deep(.el-dialog__title) {
    color: #ffffff;
    font-weight: 500;
  }
  
  :deep(.el-dialog__headerbtn .el-dialog__close) {
    color: #ffffff;
    
    &:hover {
      color: rgba(255, 255, 255, 0.8);
    }
  }
  
  :deep(.el-dialog__body) {
    padding: 20px;
    overflow: hidden;
  }
}

.preview-image {
  border-radius: 4px;
  max-height: 70vh;
  object-fit: contain;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .upload-plus {
    height: 120px;
  }
  
  .upload-plus i {
    font-size: 24px;
  }
}

@media (max-width: 480px) {
  .upload-plus {
    height: 100px;
  }
  
  .upload-plus i {
    font-size: 20px;
  }
  
  .upload-text {
    font-size: 12px;
  }
}
</style>
