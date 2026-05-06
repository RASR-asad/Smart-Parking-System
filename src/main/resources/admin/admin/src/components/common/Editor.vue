<template>
  <div class="editor-container">
    <!-- 工具栏 -->
    <div class="editor-toolbar">
      <div class="toolbar-left">
        <span class="toolbar-title">富文本编辑器</span>
      </div>
      <div class="toolbar-right">
        <el-upload
          class="image-upload"
          action="/springbootq6l1n/file/upload"
          name="file"
          :show-file-list="false"
          :on-success="handleImageSuccess"
          :on-error="handleImageError"
          :before-upload="beforeImageUpload"
          accept="image/*"
        >
          <el-button type="primary" size="small" :loading="uploading">
            <el-icon><Picture /></el-icon>
            插入图片
          </el-button>
        </el-upload>
      </div>
    </div>

    <!-- 文本域编辑器 -->
    <div class="editor-wrapper">
      <el-input
        ref="textareaRef"
        type="textarea"
        v-model="editorValue"
        @input="onEditorChange"
        placeholder="请输入内容..."
        class="editor-textarea"
        :rows="15"
      ></el-input>
    </div>

    <!-- 底部信息 -->
    <div class="editor-footer">
      <span class="hint-text">支持插入图片，图片将自动上传到服务器</span>
      <span class="char-count">{{ editorValue?.length || 0 }} 字符</span>
    </div>
  </div>
</template>

<script setup>
import { Picture } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { ref, watch } from 'vue'

const props = defineProps({
  /*编辑器的内容 - Vue3 v-model*/
  modelValue: {
    type: String,
    default: ''
  }
})

const emit = defineEmits(['update:modelValue', 'input'])

// 状态
const editorValue = ref(props.modelValue || '')
const uploading = ref(false)
const textareaRef = ref(null)

// 监听modelValue变化
watch(
  () => props.modelValue,
  (newValue) => {
    editorValue.value = newValue || ''
  }
)

// 方法
const onEditorChange = () => {
  emit("update:modelValue", editorValue.value)
  emit("input", editorValue.value)
}

// 图片上传前
const beforeImageUpload = (file) => {
  const isImage = file.type.startsWith('image/')
  const isLt5M = file.size / 1024 / 1024 < 5

  if (!isImage) {
    ElMessage.error('只能上传图片文件!')
    return false
  }
  if (!isLt5M) {
    ElMessage.error('图片大小不能超过 5MB!')
    return false
  }

  uploading.value = true
  return true
}

// 图片上传成功
const handleImageSuccess = (response, file) => {
  uploading.value = false
  if (response.code === 0) {
    // 获取图片URL
    const imageUrl = response.url || response.file
    if (imageUrl) {
      // 构建完整的图片URL
      const fullUrl = imageUrl.startsWith('http')
        ? imageUrl
        : `http://localhost:8080/springbootq6l1n/${imageUrl}`

      // 在光标位置插入图片
      insertImageAtCursor(fullUrl)
      ElMessage.success('图片插入成功')
    }
  } else {
    ElMessage.error(response.msg || '图片上传失败')
  }
}

// 图片上传失败
const handleImageError = (error, file) => {
  uploading.value = false
  console.error('图片上传失败:', error)
  ElMessage.error('图片上传失败，请重试')
}

// 在光标位置插入图片
const insertImageAtCursor = (imageUrl) => {
  const textarea = textareaRef.value?.$el?.querySelector('textarea')
  if (!textarea) {
    // 如果无法获取textarea，直接在末尾添加
    editorValue.value += `\n<img src="${imageUrl}" style="max-width:100%;" />\n`
    onEditorChange()
    return
  }

  const start = textarea.selectionStart
  const end = textarea.selectionEnd
  const text = editorValue.value

  // 构建图片HTML
  const imageHtml = `<img src="${imageUrl}" style="max-width:100%;" />`

  // 在光标位置插入图片
  const newText = text.substring(0, start) + imageHtml + text.substring(end)
  editorValue.value = newText

  // 更新光标位置
  setTimeout(() => {
    const newPosition = start + imageHtml.length
    textarea.setSelectionRange(newPosition, newPosition)
    textarea.focus()
  }, 0)

  onEditorChange()
}
</script>

<style lang="scss" scoped>
.editor-container {
  width: 100%;
  background: #fff;
  border-radius: 8px;
  border: 1px solid #dcdfe6;
  overflow: hidden;
}

.editor-toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 16px;
  background: #f5f7fa;
  border-bottom: 1px solid #e4e7ed;

  .toolbar-left {
    .toolbar-title {
      font-size: 14px;
      font-weight: 500;
      color: #606266;
    }
  }

  .toolbar-right {
    .image-upload {
      display: inline-block;
    }
  }
}

.editor-wrapper {
  padding: 16px;
}

.editor-textarea {
  :deep(.el-textarea__inner) {
    border: none;
    resize: none;
    font-size: 14px;
    line-height: 1.8;
    color: #303133;
    background-color: transparent;
    min-height: 300px;
    padding: 0;

    &:focus {
      box-shadow: none;
    }
  }
}

.editor-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 16px;
  background: #f5f7fa;
  border-top: 1px solid #e4e7ed;

  .hint-text {
    font-size: 12px;
    color: #909399;
  }

  .char-count {
    font-size: 12px;
    color: #606266;
  }
}
</style>
