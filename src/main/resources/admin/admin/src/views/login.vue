<template>
  <div class="login-container" @mousemove="handleMouseMove">
    <!-- 动态背景 -->
    <div class="background-mesh">
      <div class="mesh-gradient mesh-1"></div>
      <div class="mesh-gradient mesh-2"></div>
      <div class="mesh-gradient mesh-3"></div>
    </div>
    
    <!-- 粒子效果 -->
    <div class="particles">
      <div v-for="i in 30" :key="i" class="particle" :style="getParticleStyle(i)"></div>
    </div>
    
    <div class="login-card-wrapper" :style="cardTransform">
      <div class="login-card">
        <div class="card-left">
          <div class="brand-showcase">
            <div class="logo-circle">
              <el-icon class="logo-icon"><Promotion /></el-icon>
            </div>
            <h1 class="brand-title">智慧停车</h1>
            <p class="brand-slogan">智慧停车场管理系统</p>
            <div class="feature-list">
              <div class="feature-item">
                <el-icon><Monitor /></el-icon>
                <span>实时监控</span>
              </div>
              <div class="feature-item">
                <el-icon><DataLine /></el-icon>
                <span>数据分析</span>
              </div>
              <div class="feature-item">
                <el-icon><Service /></el-icon>
                <span>便捷服务</span>
              </div>
            </div>
          </div>
        </div>
        
        <div class="card-right">
          <div class="login-header">
            <h2 class="welcome-text">欢迎登录</h2>
            <p class="welcome-sub">请选择角色并输入账号密码</p>
          </div>

          <el-form 
            ref="loginForm" 
            :model="rulesForm" 
            :rules="loginRules"
            class="login-form"
            @submit.prevent="login"
          >
            <!-- 角色选择 -->
            <el-form-item v-if="roles.length > 1" prop="role" class="role-selector">
              <div class="role-tabs">
                <div 
                  v-for="item in roles" 
                  :key="item.roleName" 
                  class="role-tab"
                  :class="{ active: rulesForm.role === item.roleName }"
                  @click="rulesForm.role = item.roleName"
                >
                  <span class="role-name">{{ item.roleName }}</span>
                  <div class="active-indicator" v-if="rulesForm.role === item.roleName"></div>
                </div>
              </div>
            </el-form-item>

            <el-form-item prop="username">
              <div class="input-group" :class="{ focused: inputFocused === 'username' }">
                <el-icon class="input-icon"><User /></el-icon>
                <el-input
                  v-model="rulesForm.username"
                  placeholder="请输入用户名"
                  class="custom-input"
                  @focus="inputFocused = 'username'"
                  @blur="inputFocused = ''"
                  @keyup.enter="login"
                />
              </div>
            </el-form-item>

            <el-form-item prop="password">
              <div class="input-group" :class="{ focused: inputFocused === 'password' }">
                <el-icon class="input-icon"><Lock /></el-icon>
                <el-input
                  v-model="rulesForm.password"
                  type="password"
                  placeholder="请输入密码"
                  show-password
                  class="custom-input"
                  @focus="inputFocused = 'password'"
                  @blur="inputFocused = ''"
                  @keyup.enter="login"
                />
              </div>
            </el-form-item>

            <el-button
              type="primary"
              class="submit-btn"
              :loading="loading"
              @click="login"
            >
              {{ loading ? '正在登录...' : '立即登录' }}
              <el-icon class="btn-icon" v-if="!loading"><ArrowRight /></el-icon>
            </el-button>

            <div class="form-footer">
              <span class="no-account">还没有账号？</span>
              <span class="register-link" @click="register('yonghu')">立即注册</span>
            </div>
          </el-form>
        </div>
      </div>
    </div>
    
    <!-- 自定义反馈弹窗 (无Check图标) -->
    <transition name="slide-down">
      <div v-if="feedback.show" class="feedback-toast" :class="feedback.type">
        <div class="feedback-content">
          <!-- 仅在非成功状态下显示图标 -->
          <el-icon v-if="feedback.type !== 'success'" class="feedback-icon">
            <Warning v-if="feedback.type === 'warning'" />
            <CircleCloseFilled v-if="feedback.type === 'error'" />
          </el-icon>
          <span class="feedback-message">{{ feedback.message }}</span>
        </div>
      </div>
    </transition>
  </div>
</template>

<script>
import menu from "@/utils/menu";
import {
    ArrowRight,
    CircleCloseFilled,
    DataLine,
    Loading,
    Lock,
    Monitor,
    Promotion,
    Service,
    User,
    Warning
} from '@element-plus/icons-vue';

export default {
  components: {
    User, Lock, Loading, Monitor, DataLine, Service, 
    Promotion, ArrowRight, Warning, CircleCloseFilled
  },
  data() {
    return {
      baseUrl: this.$base.url,
      rulesForm: {
        username: "",
        password: "",
        role: "",
      },
      menus: [],
      roles: [],
      tableName: "",
      loading: false,
      inputFocused: '',
      cursorX: 0,
      cursorY: 0,
      feedback: {
        show: false,
        type: 'success',
        message: ''
      },
      loginRules: {
        username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
        password: [{ required: true, message: '请输入密码', trigger: 'blur' }],
        role: [{ required: true, message: '请选择角色', trigger: 'change' }]
      }
    };
  },
  computed: {
    cardTransform() {
      const x = (this.cursorX - window.innerWidth / 2) / 50;
      const y = (this.cursorY - window.innerHeight / 2) / 50;
      return {
        transform: `perspective(1000px) rotateY(${x}deg) rotateX(${-y}deg)`
      };
    }
  },
  mounted() {
    let menus = menu.list();
    this.menus = menus;
    for (let i = 0; i < this.menus.length; i++) {
      if (this.menus[i].hasBackLogin == '是') {
        this.roles.push(this.menus[i])
      }
    }
    if (this.roles.length > 0) {
      this.rulesForm.role = this.roles[0].roleName;
    }
  },
  methods: {
    handleMouseMove(event) {
      this.cursorX = event.clientX;
      this.cursorY = event.clientY;
    },
    getParticleStyle(index) {
      const size = Math.random() * 4 + 2;
      return {
        width: `${size}px`,
        height: `${size}px`,
        left: `${Math.random() * 100}%`,
        top: `${Math.random() * 100}%`,
        animationDelay: `${Math.random() * 5}s`,
        animationDuration: `${Math.random() * 10 + 10}s`,
        opacity: Math.random() * 0.5 + 0.1
      };
    },
    showFeedback(type, message) {
      this.feedback = { show: true, type, message };
      setTimeout(() => {
        this.feedback.show = false;
      }, 2000);
    },
    register(tableName) {
      this.$storage.set("loginTable", tableName);
      this.$storage.set("pageFlag", "register");
      this.$router.push({ path: '/register' })
    },
    login() {
      this.$refs.loginForm.validate((valid) => {
        if (valid) {
          this.loading = true;
          if (this.roles.length > 1) {
            let menus = this.menus;
            for (let i = 0; i < menus.length; i++) {
              if (menus[i].roleName == this.rulesForm.role) {
                this.tableName = menus[i].tableName;
              }
            }
          } else {
            this.tableName = this.roles[0].tableName;
            this.rulesForm.role = this.roles[0].roleName;
          }

          this.$http({
            url: `${this.tableName}/login?username=${this.rulesForm.username}&password=${this.rulesForm.password}`,
            method: "post"
          }).then(async ({ data }) => {
            this.loading = false;
            if (data && data.code === 0) {
              this.showFeedback('success', '登录成功'); // 纯文字，无图标
              
              this.$storage.set("Token", data.token);
              this.$storage.set("role", this.rulesForm.role);
              this.$storage.set("sessionTable", this.tableName);
              this.$storage.set("adminName", this.rulesForm.username);
              
              let nicheng = this.rulesForm.username;
              let userInfo = {
                username: this.rulesForm.username,
                role: this.rulesForm.role,
                nicheng: nicheng
              };

              if (this.tableName === 'yonghu') {
                try {
                  const userResponse = await this.$http({
                    url: `yonghu/list`,
                    method: 'get',
                    params: { zhanghao: this.rulesForm.username }
                  });
                  if (userResponse?.data?.code === 0) {
                    const userList = userResponse.data.data.list || [];
                    if (userList.length > 0) {
                      const fullUser = userList[0];
                      nicheng = fullUser.nicheng || this.rulesForm.username;
                      userInfo = {
                        ...fullUser, // 包含所有字段：chepaihao, lianxidianhua 等
                        username: this.rulesForm.username,
                        role: this.rulesForm.role,
                        nicheng: nicheng
                      };
                    }
                  }
                } catch (e) { console.error(e); }
              }
              
              localStorage.setItem('userInfo', JSON.stringify(userInfo));
              
              setTimeout(() => {
                this.$router.replace({ path: "/frontend/home" });
              }, 1000);
            } else {
              this.showFeedback('error', data.msg || '登录失败');
            }
          }).catch(() => {
            this.loading = false;
            this.showFeedback('error', '网络错误，请稍后重试');
          });
        }
      });
    }
  }
};
</script>

<style lang="scss" scoped>
.login-container {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background-color: #0f172a;
  position: relative;
  overflow: hidden;
  font-family: 'PingFang SC', 'Helvetica Neue', Helvetica, 'Hiragino Sans GB', 'Microsoft YaHei', Arial, sans-serif;
}

/* 动态网格背景 */
.background-mesh {
  position: absolute;
  width: 100%;
  height: 100%;
  z-index: 0;
  
  .mesh-gradient {
    position: absolute;
    border-radius: 50%;
    filter: blur(80px);
    opacity: 0.6;
    animation: float 20s infinite ease-in-out;
  }
  
  .mesh-1 {
    top: -10%;
    left: -10%;
    width: 50vw;
    height: 50vw;
    background: radial-gradient(circle, #4f46e5, transparent);
  }
  
  .mesh-2 {
    bottom: -10%;
    right: -10%;
    width: 60vw;
    height: 60vw;
    background: radial-gradient(circle, #0ea5e9, transparent);
    animation-delay: -5s;
  }
  
  .mesh-3 {
    top: 40%;
    left: 40%;
    width: 30vw;
    height: 30vw;
    background: radial-gradient(circle, #8b5cf6, transparent);
    animation-delay: -10s;
  }
}

@keyframes float {
  0%, 100% { transform: translate(0, 0) scale(1); }
  50% { transform: translate(30px, -30px) scale(1.1); }
}

/* 粒子 */
.particles {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  z-index: 1;
  pointer-events: none;
}

.particle {
  position: absolute;
  background: rgba(255, 255, 255, 0.4);
  border-radius: 50%;
  animation: particleRise linear infinite;
}

@keyframes particleRise {
  from { transform: translateY(100vh); opacity: 0; }
  50% { opacity: 0.5; }
  to { transform: translateY(-20vh); opacity: 0; }
}

/* 卡片容器 */
.login-card-wrapper {
  z-index: 10;
  width: 900px;
  max-width: 95%;
  transition: transform 0.1s ease-out;
}

.login-card {
  display: flex;
  background: rgba(255, 255, 255, 0.1);
  backdrop-filter: blur(20px);
  border: 1px solid rgba(255, 255, 255, 0.2);
  border-radius: 24px;
  overflow: hidden;
  box-shadow: 0 25px 50px -12px rgba(0, 0, 0, 0.5);
  min-height: 550px;
}

/* 左侧品牌区 */
.card-left {
  flex: 1;
  background: linear-gradient(135deg, rgba(79, 70, 229, 0.8), rgba(14, 165, 233, 0.8));
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 40px;
  position: relative;
  overflow: hidden;
  
  &::after {
    content: '';
    position: absolute;
    top: 0;
    left: 0;
    right: 0;
    bottom: 0;
    background: url('data:image/svg+xml;base64,PHN2ZyB4bWxucz0iaHR0cDovL3d3dy53My5vcmcvMjAwMC9zdmciIHdpZHRoPSI0MCIgaGVpZ2h0PSI0MCIgdmlld0JveD0iMCAwIDQwIDQwIj48ZyBmaWxsLXJ1bGU9ImV2ZW5vZGQiPjxwYXRoIGQ9Ik0wIDQwaDQwVjBIMHY0MHptMjAgMjBoMjBWMjBIMjB2MjB6TTAgMjBoMjBWMEgwdjIwek0yMCAwaDIwdjIwSDIwVjB6IiBmaWxsPSIjZmZmIiBmaWxsLW9wYWNpdHk9IjAuMDUiLz48L2c+PC9zdmc+');
    opacity: 0.3;
  }
}

.brand-showcase {
  text-align: center;
  color: white;
  z-index: 2;
  
  .logo-circle {
    width: 80px;
    height: 80px;
    background: rgba(255, 255, 255, 0.2);
    border-radius: 50%;
    display: flex;
    align-items: center;
    justify-content: center;
    margin: 0 auto 24px;
    backdrop-filter: blur(10px);
    box-shadow: 0 0 20px rgba(255, 255, 255, 0.2);
    
    .logo-icon {
      font-size: 40px;
    }
  }
  
  .brand-title {
    font-size: 32px;
    font-weight: 700;
    margin: 0 0 8px;
    letter-spacing: 2px;
  }
  
  .brand-slogan {
    font-size: 14px;
    opacity: 0.8;
    margin-bottom: 40px;
    text-transform: uppercase;
    letter-spacing: 4px;
  }
  
  .feature-list {
    display: flex;
    justify-content: center;
    gap: 30px;
    
    .feature-item {
      display: flex;
      flex-direction: column;
      align-items: center;
      gap: 8px;
      
      .el-icon {
        font-size: 24px;
        background: rgba(255, 255, 255, 0.15);
        padding: 12px;
        border-radius: 12px;
      }
      
      span {
        font-size: 12px;
        opacity: 0.9;
      }
    }
  }
}

/* 右侧表单区 */
.card-right {
  flex: 1.2;
  background: rgba(255, 255, 255, 0.95);
  padding: 50px;
  display: flex;
  flex-direction: column;
  justify-content: center;
}

.login-header {
  margin-bottom: 32px;
  
  .welcome-text {
    font-size: 28px;
    color: #1e293b;
    margin: 0 0 8px;
  }
  
  .welcome-sub {
    color: #64748b;
    font-size: 14px;
  }
}

.role-selector {
  margin-bottom: 24px;
  
  .role-tabs {
    display: flex;
    gap: 16px;
    border-bottom: 1px solid #e2e8f0;
    padding-bottom: 8px;
    
    .role-tab {
      cursor: pointer;
      padding: 8px 12px;
      position: relative;
      color: #64748b;
      transition: all 0.3s;
      
      &:hover { color: #4f46e5; }
      
      &.active {
        color: #4f46e5;
        font-weight: 600;
      }
      
      .active-indicator {
        position: absolute;
        bottom: -9px;
        left: 0;
        width: 100%;
        height: 2px;
        background: #4f46e5;
        border-radius: 2px;
      }
    }
  }
}

.input-group {
  display: flex;
  align-items: center;
  border: 1px solid #e2e8f0;
  border-radius: 12px;
  padding: 4px 12px;
  transition: all 0.3s;
  background: #f8fafc;
  
  &.focused {
    border-color: #4f46e5;
    background: #fff;
    box-shadow: 0 0 0 4px rgba(79, 70, 229, 0.1);
  }
  
  .input-icon {
    font-size: 20px;
    color: #94a3b8;
    margin-right: 8px;
  }
  
  .custom-input {
    :deep(.el-input__wrapper) {
      box-shadow: none !important;
      background: transparent;
      padding: 0;
    }
    
    :deep(.el-input__inner) {
      height: 40px;
      font-size: 15px;
    }
  }
}

.submit-btn {
  width: 100%;
  height: 48px;
  border-radius: 12px;
  font-size: 16px;
  font-weight: 600;
  margin-top: 24px;
  background: linear-gradient(135deg, #4f46e5 0%, #0ea5e9 100%);
  border: none;
  transition: all 0.3s;
  
  &:hover {
    transform: translateY(-2px);
    box-shadow: 0 10px 20px rgba(79, 70, 229, 0.3);
  }
  
  .btn-icon { margin-left: 8px; }
}

.form-footer {
  margin-top: 24px;
  text-align: center;
  font-size: 14px;
  
  .no-account { color: #94a3b8; }
  
  .register-link {
    color: #4f46e5;
    cursor: pointer;
    font-weight: 600;
    margin-left: 8px;
    &:hover { text-decoration: underline; }
  }
}

/* 反馈弹窗 */
.feedback-toast {
  position: fixed;
  top: 30px;
  left: 50%;
  transform: translateX(-50%);
  z-index: 9999;
  
  .feedback-content {
    background: rgba(255, 255, 255, 0.9);
    backdrop-filter: blur(10px);
    padding: 12px 24px;
    border-radius: 50px;
    box-shadow: 0 10px 30px rgba(0,0,0,0.1);
    display: flex;
    align-items: center;
    gap: 10px;
    border: 1px solid rgba(255,255,255,0.5);
  }
  
  &.success .feedback-content {
    color: #059669;
    background: #ecfdf5;
    border-color: #a7f3d0;
  }
  
  &.error .feedback-content {
    color: #dc2626;
    background: #fef2f2;
    border-color: #fecaca;
  }
  
  .feedback-message {
    font-weight: 500;
    font-size: 15px;
  }
}

.slide-down-enter-active,
.slide-down-leave-active {
  transition: all 0.4s cubic-bezier(0.34, 1.56, 0.64, 1);
}

.slide-down-enter-from,
.slide-down-leave-to {
  opacity: 0;
  transform: translate(-50%, -20px);
}

@media (max-width: 768px) {
  .login-card {
    flex-direction: column;
    min-height: auto;
  }
  
  .card-left {
    padding: 30px;
    
    .brand-slogan { margin-bottom: 20px; }
  }
  
  .card-right { padding: 30px; }
}
</style>