<template>
  <div class="login-container">
    <div class="login-box">
      <div class="login-header">
        <div class="logo">
          <svg width="40" height="40" viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
            <path d="M12 2L2 7L12 12L22 7L12 2Z" stroke="#2563EB" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
            <path d="M2 17L12 22L22 17" stroke="#2563EB" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
            <path d="M2 12L12 17L22 12" stroke="#2563EB" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
          </svg>
        </div>
        <h2>停车场管理系统</h2>
      </div>
      <el-form :model="loginForm" label-position="top" class="login-form" :rules="rules" ref="loginFormRef">
        <el-form-item label="账号" prop="username">
          <el-input 
            v-model="loginForm.username" 
            placeholder="请输入账号"
            prefix-icon="el-icon-user"
            size="large"
            class="form-input"
            @blur="validateField('username')"
          >
            <template #prefix>
              <svg width="18" height="18" viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
                <path d="M16 7C16 9.20914 14.2091 11 12 11C9.79086 11 8 9.20914 8 7C8 4.79086 9.79086 3 12 3C14.2091 3 16 4.79086 16 7Z" stroke="#64748B" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
                <path d="M20 21V19C20 17.9391 19.5786 16.9217 18.8284 16.1716C18.0783 15.4214 17.0609 15 16 15H8C6.93913 15 5.92172 15.4214 5.17157 16.1716C4.42143 16.9217 4 17.9391 4 19V21" stroke="#64748B" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
              </svg>
            </template>
          </el-input>
        </el-form-item>
        <el-form-item label="密码" prop="password">
          <el-input 
            v-model="loginForm.password" 
            type="password" 
            placeholder="请输入密码"
            show-password
            size="large"
            class="form-input"
            @blur="validateField('password')"
          >
            <template #prefix>
              <svg width="18" height="18" viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
                <path d="M12 15C15.866 15 19 11.866 19 8C19 4.13401 15.866 1 12 1C8.13401 1 5 4.13401 5 8C5 11.866 8.13401 15 12 15Z" stroke="#64748B" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
                <path d="M12 15C12 15 15 21 15 21H9C9 21 12 15 12 15Z" stroke="#64748B" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
              </svg>
            </template>
            <template #append>
              <el-button :icon="loginForm.showPassword ? 'el-icon-view' : 'el-icon-view-off'" @click="loginForm.showPassword = !loginForm.showPassword"></el-button>
            </template>
          </el-input>
        </el-form-item>
        <div class="form-footer">
          <div class="remember-me">
            <el-checkbox v-model="loginForm.remember" class="custom-checkbox">记住密码</el-checkbox>
          </div>
          <div class="forgot-password">
            <a href="#" class="forgot-link">忘记密码</a>
          </div>
        </div>
        <el-form-item>
          <el-button 
            type="primary" 
            class="login-btn" 
            @click="handleLogin"
            size="large"
            :loading="loading"
            :disabled="!loginForm.username || !loginForm.password"
          >
            <span v-if="!loading">登录</span>
            <span v-else class="loading-text">
              <span class="loading-dots">
                <span class="dot"></span>
                <span class="dot"></span>
                <span class="dot"></span>
              </span>
              登录中
            </span>
          </el-button>
        </el-form-item>
      </el-form>
    </div>
    <div class="login-footer">
      <p>© 2026 停车场管理系统 版权所有</p>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import http from '@/utils/http'

const router = useRouter()
const loginFormRef = ref(null)
const loginForm = reactive({
  username: 'admin',
  password: 'admin',
  remember: false,
  showPassword: false
})
const loading = ref(false)

const rules = {
  username: [
    { required: true, message: '请输入账号', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' }
  ]
}

const validateField = (field) => {
  if (loginFormRef.value) {
    loginFormRef.value.validateField(field)
  }
}

const handleLogin = () => {
  if (loginFormRef.value) {
    loginFormRef.value.validate((valid) => {
      if (valid) {
        try {
          loading.value = true
          // 真正的登录请求
          http.post('users/login', {
            username: loginForm.username,
            password: loginForm.password
          }).then(({ data }) => {
            loading.value = false
            if (data && data.code === 0) {
              // 存储Token
              localStorage.setItem('Token', JSON.stringify(data.token))
              // 登录成功后跳转到首页
              router.push('/home')
            } else {
              alert(data.msg || '登录失败')
            }
          }).catch((error) => {
            loading.value = false
            console.error('登录失败:', error)
            alert('登录失败，请检查网络连接')
          })
        } catch (error) {
          loading.value = false
          console.error('登录失败:', error)
          alert('登录失败，请检查网络连接')
        }
      }
    })
  }
}
</script>

<style scoped>
.login-container {
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  height: 100vh;
  background: linear-gradient(135deg, #F8FAFC 0%, #E2E8F0 100%);
  font-family: Inter, -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif;
}

.login-box {
  width: 420px;
  padding: 48px;
  background-color: #FFFFFF;
  border-radius: 12px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.05);
  margin-bottom: 32px;
  animation: slide-in 0.6s ease-out;
}

@keyframes slide-in {
  from {
    opacity: 0;
    transform: translateY(-20px) scale(0.98);
  }
  to {
    opacity: 1;
    transform: translateY(0) scale(1);
  }
}

.login-header {
  text-align: center;
  margin-bottom: 32px;
}

.logo {
  display: flex;
  justify-content: center;
  margin-bottom: 16px;
}

.login-header h2 {
  font-size: 24px;
  font-weight: 600;
  color: #2563EB;
  margin: 0;
  letter-spacing: 0.5px;
}

.login-form {
  width: 100%;
}

.login-form .el-form-item {
  margin-bottom: 20px;
}

.login-form .el-form-item__label {
  font-size: 14px;
  font-weight: 500;
  color: #1E293B;
  margin-bottom: 8px;
}

.form-input {
  position: relative;
  transition: all 0.3s ease;
}

.form-input :deep(.el-input__inner) {
  height: 48px;
  font-size: 14px;
  color: #1E293B;
  border: none;
  border-bottom: 1px solid #E2E8F0;
  border-radius: 0;
  transition: all 0.3s ease;
  padding: 0 16px;
  background-color: transparent;
}

.form-input :deep(.el-input__inner:focus) {
  border-bottom: 1px solid #2563EB;
  box-shadow: none;
}

.form-input :deep(.el-input__prefix) {
  padding-right: 12px;
}

.form-input :deep(.el-input__prefix svg) {
  transition: color 0.3s ease;
}

.form-input:focus-within :deep(.el-input__prefix svg) {
  color: #0EA5E9;
}

.form-input :deep(.el-input__suffix) {
  padding-left: 12px;
}

.form-input :deep(.el-input__suffix .el-button) {
  color: #64748B;
  transition: color 0.3s ease;
}

.form-input :deep(.el-input__suffix .el-button:hover) {
  color: #0EA5E9;
}

.form-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
}

.remember-me {
  display: flex;
  align-items: center;
}

.custom-checkbox {
  font-size: 12px;
  color: #64748B;
  
  :deep(.el-checkbox__label) {
    font-size: 12px;
    color: #64748B;
  }
  
  :deep(.el-checkbox__input.is-checked .el-checkbox__inner) {
    background-color: #2563EB;
    border-color: #2563EB;
  }
  
  :deep(.el-checkbox__input.is-focus .el-checkbox__inner) {
    box-shadow: 0 0 0 3px rgba(37, 99, 235, 0.1);
  }
}

.forgot-password {
  font-size: 12px;
}

.forgot-link {
  color: #0EA5E9;
  text-decoration: none;
  transition: color 0.3s ease;
  
  &:hover {
    color: #0284c7;
  }
}

.login-btn {
  width: 100%;
  height: 48px;
  font-size: 16px;
  font-weight: 600;
  color: #FFFFFF;
  background-color: #2563EB;
  border: none;
  border-radius: 8px;
  transition: all 0.3s ease;
  position: relative;
  overflow: hidden;
}

.login-btn:hover:not(:disabled) {
  background-color: #1d4ed8;
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(37, 99, 235, 0.3);
}

.login-btn:active:not(:disabled) {
  transform: translateY(0);
  box-shadow: 0 2px 8px rgba(37, 99, 235, 0.3);
}

.login-btn:disabled {
  background-color: #93c5fd;
  cursor: not-allowed;
}

.loading-text {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
}

.loading-dots {
  display: flex;
  gap: 4px;
}

.loading-dots .dot {
  width: 6px;
  height: 6px;
  border-radius: 50%;
  background-color: #FFFFFF;
  animation: loading-pulse 1.4s infinite ease-in-out both;
}

.loading-dots .dot:nth-child(1) {
  animation-delay: -0.32s;
}

.loading-dots .dot:nth-child(2) {
  animation-delay: -0.16s;
}

@keyframes loading-pulse {
  0%, 80%, 100% {
    transform: scale(0);
  }
  40% {
    transform: scale(1);
  }
}

.login-footer {
  text-align: center;
  font-size: 12px;
  color: #64748B;
  margin-top: auto;
  padding-bottom: 32px;
}

.login-footer p {
  margin: 0;
  line-height: 1.4;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .login-box {
    width: calc(100% - 32px);
    max-width: 420px;
    padding: 36px;
  }
  
  .login-header h2 {
    font-size: 20px;
  }
}

@media (max-width: 480px) {
  .login-box {
    padding: 24px;
  }
  
  .login-header {
    margin-bottom: 24px;
  }
  
  .login-form .el-form-item {
    margin-bottom: 16px;
  }
  
  .form-footer {
    margin-bottom: 20px;
  }
}
</style>