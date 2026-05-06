<template>
  <div class="register-container" @mousemove="handleMouseMove">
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
    
    <div class="register-card-wrapper" :style="cardTransform">
      <div class="register-card">
        <!-- 左侧品牌区 -->
        <div class="card-left">
          <div class="brand-showcase">
            <div class="logo-circle">
              <el-icon class="logo-icon"><Plus /></el-icon>
            </div>
            <h1 class="brand-title">加入智慧停车</h1>
            <p class="brand-slogan">开启您的便捷停车之旅</p>
            <div class="feature-list">
              <div class="feature-item">
                <el-icon><User /></el-icon>
                <span>专属账户</span>
              </div>
              <div class="feature-item">
                <el-icon><Van /></el-icon>
                <span>车辆管理</span>
              </div>
              <div class="feature-item">
                <el-icon><TrendCharts /></el-icon>
                <span>消费记录</span>
              </div>
            </div>
            <div class="login-link-container">
              <p class="has-account">已有账号？</p>
              <el-button class="login-btn-ghost" @click="close">
                <el-icon><Back /></el-icon> 返回登录
              </el-button>
            </div>
          </div>
        </div>
        
        <!-- 右侧表单区 -->
        <div class="card-right">
          <div class="register-header">
            <h2 class="form-title">注册新用户</h2>
            <p class="form-sub">请填写以下信息完成注册</p>
          </div>

          <el-form 
            ref="rgsForm" 
            :model="ruleForm" 
            class="register-form"
            label-width="0"
          >
            <!-- 账号 -->
            <el-form-item v-if="tableName=='yonghu'" class="form-item">
              <div class="input-group" :class="{ focused: inputFocused === 'zhanghao' }">
                <el-icon class="input-icon"><User /></el-icon>
                <el-input
                  v-model="ruleForm.zhanghao"
                  placeholder="请输入账号"
                  class="custom-input"
                  @focus="inputFocused = 'zhanghao'"
                  @blur="inputFocused = ''"
                />
              </div>
            </el-form-item>
            
            <!-- 密码 -->
            <div class="form-row">
              <el-form-item v-if="tableName=='yonghu'" class="form-item half">
                <div class="input-group" :class="{ focused: inputFocused === 'mima' }">
                  <el-icon class="input-icon"><Lock /></el-icon>
                  <el-input
                    v-model="ruleForm.mima"
                    type="password"
                    placeholder="设置密码"
                    show-password
                    class="custom-input"
                    @focus="inputFocused = 'mima'"
                    @blur="inputFocused = ''"
                  />
                </div>
              </el-form-item>
              
              <el-form-item v-if="tableName=='yonghu'" class="form-item half">
                <div class="input-group" :class="{ focused: inputFocused === 'mima2' }">
                  <el-icon class="input-icon"><Lock /></el-icon>
                  <el-input
                    v-model="ruleForm.mima2"
                    type="password"
                    placeholder="确认密码"
                    show-password
                    class="custom-input"
                    @focus="inputFocused = 'mima2'"
                    @blur="inputFocused = ''"
                  />
                </div>
              </el-form-item>
            </div>

            <!-- 昵称与性别 -->
            <div class="form-row">
               <el-form-item v-if="tableName=='yonghu'" class="form-item half">
                <div class="input-group" :class="{ focused: inputFocused === 'nicheng' }">
                  <el-icon class="input-icon"><Postcard /></el-icon>
                  <el-input
                    v-model="ruleForm.nicheng"
                    placeholder="用户昵称"
                    class="custom-input"
                    @focus="inputFocused = 'nicheng'"
                    @blur="inputFocused = ''"
                  />
                </div>
              </el-form-item>
              
              <el-form-item v-if="tableName=='yonghu'" class="form-item half">
                <div class="input-group" :class="{ focused: inputFocused === 'xingbie' }">
                  <el-icon class="input-icon"><Male /></el-icon>
                  <el-select 
                    v-model="ruleForm.xingbie" 
                    placeholder="选择性别" 
                    class="custom-select"
                    popper-class="custom-select-dropdown"
                    @focus="inputFocused = 'xingbie'"
                    @blur="inputFocused = ''"
                  >
                    <el-option
                      v-for="(item,index) in yonghuxingbieOptions"
                      :key="index"
                      :label="item"
                      :value="item">
                    </el-option>
                  </el-select>
                </div>
              </el-form-item>
            </div>
            
            <!-- 电话与车牌 -->
            <div class="form-row">
              <el-form-item v-if="tableName=='yonghu'" class="form-item half">
                <div class="input-group" :class="{ focused: inputFocused === 'lianxidianhua' }">
                  <el-icon class="input-icon"><Iphone /></el-icon>
                  <el-input
                    v-model="ruleForm.lianxidianhua"
                    placeholder="手机号码"
                    maxlength="11"
                    class="custom-input"
                    @focus="inputFocused = 'lianxidianhua'"
                    @blur="inputFocused = ''"
                  />
                </div>
              </el-form-item>
              
              <el-form-item v-if="tableName=='yonghu'" class="form-item half">
                <div class="input-group" :class="{ focused: inputFocused === 'chepaihao' }">
                  <el-icon class="input-icon"><Van /></el-icon>
                  <el-input
                    v-model="ruleForm.chepaihao"
                    placeholder="车牌号码"
                    maxlength="10"
                    class="custom-input"
                    @focus="inputFocused = 'chepaihao'"
                    @blur="inputFocused = ''"
                  />
                </div>
              </el-form-item>
            </div>
            
            <!-- 头像选择 -->
            <el-form-item v-if="tableName=='yonghu'" class="form-item avatar-section">
              <div class="avatar-label">设置头像</div>
              
              <div class="avatar-tabs">
                <div 
                  class="avatar-tab" 
                  :class="{ active: avatarMode === 'preset' }"
                  @click="avatarMode = 'preset'"
                >
                  <el-icon><Picture /></el-icon> 推荐头像
                </div>
                <div 
                  class="avatar-tab" 
                  :class="{ active: avatarMode === 'upload' }"
                  @click="avatarMode = 'upload'"
                >
                  <el-icon><Upload /></el-icon> 自定义上传
                </div>
              </div>
              
              <!-- 预设头像 -->
              <div v-if="avatarMode === 'preset'" class="preset-grid">
                 <div 
                    v-for="(avatar, index) in presetAvatars" 
                    :key="index" 
                    class="preset-item"
                    :class="{ selected: ruleForm.touxiang === avatar }"
                    @click="selectAvatar(avatar)"
                  >
                    <img :src="avatar" alt="avatar" />
                    <div class="selected-overlay" v-if="ruleForm.touxiang === avatar">
                      <el-icon><Check /></el-icon>
                    </div>
                  </div>
              </div>
              
              <!-- 上传头像 -->
              <div v-if="avatarMode === 'upload'" class="upload-area">
                 <file-upload
                    tip="点击此处上传您的个性头像"
                    action="file/upload"
                    :limit="1"
                    :multiple="false"
                    :fileUrls="ruleForm.touxiang?ruleForm.touxiang:''"
                    @change="yonghutouxiangUploadChange"
                ></file-upload>
              </div>
            </el-form-item>

            <el-button
              type="primary"
              class="submit-btn"
              :loading="loading"
              @click="register"
            >
              {{ loading ? '正在注册...' : '立即注册' }}
              <el-icon class="btn-icon" v-if="!loading"><ArrowRight /></el-icon>
            </el-button>

          </el-form>
        </div>
      </div>
    </div>
    
    <!-- 自定义反馈弹窗 -->
    <transition name="slide-down">
      <div v-if="feedback.show" class="feedback-toast" :class="feedback.type">
        <div class="feedback-content">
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
import {
    ArrowRight, Back,
    Check,
    CircleCloseFilled,
    Iphone,
    Lock,
    Male,
    Picture,
    Plus,
    Postcard,
    TrendCharts,
    Upload,
    User,
    Van,
    Warning
} from '@element-plus/icons-vue';

export default {
  components: {
    User, Lock, Iphone, Van, Postcard, Male, Plus, 
    Picture, Upload, Check, ArrowRight, Back, Warning, 
    CircleCloseFilled, TrendCharts
  },
  data() {
    return {
      tableName: "",
      pageFlag: "",
      ruleForm: {
        zhanghao: "",
        mima: "",
        mima2: "",
        nicheng: "",
        xingbie: "",
        lianxidianhua: "",
        chepaihao: "",
        touxiang: ""
      },
      yonghuxingbieOptions: [],
      presetAvatars: [
        'https://randomuser.me/api/portraits/men/1.jpg',
        'https://randomuser.me/api/portraits/women/1.jpg',
        'https://randomuser.me/api/portraits/men/2.jpg',
        'https://randomuser.me/api/portraits/women/2.jpg',
        'https://randomuser.me/api/portraits/men/3.jpg',
        'https://randomuser.me/api/portraits/women/3.jpg'
      ],
      avatarMode: 'preset', // preset | upload
      loading: false,
      inputFocused: '',
      cursorX: 0,
      cursorY: 0,
      feedback: {
        show: false,
        type: 'success',
        message: ''
      }
    };
  },
  computed: {
    cardTransform() {
      const x = (this.cursorX - window.innerWidth / 2) / 60;
      const y = (this.cursorY - window.innerHeight / 2) / 60;
      return {
        transform: `perspective(1000px) rotateY(${x}deg) rotateX(${-y}deg)`
      };
    }
  },
  mounted() {
    this.pageFlag = this.$storage.get("pageFlag");
    this.tableName = this.$storage.get("loginTable");
    this.yonghuxingbieOptions = "男,女".split(',');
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
    close() {
      this.$router.push({ path: "/login" });
    },
    selectAvatar(avatar) {
      this.ruleForm.touxiang = avatar;
    },
    yonghutouxiangUploadChange(fileUrls) {
      this.ruleForm.touxiang = fileUrls;
    },
    register() {
      if (!this.ruleForm.zhanghao) {
        this.showFeedback('error', '账号不能为空');
        return;
      }
      if (!this.ruleForm.mima) {
        this.showFeedback('error', '密码不能为空');
        return;
      }
      if (this.ruleForm.mima !== this.ruleForm.mima2) {
        this.showFeedback('error', '两次密码输入不一致');
        return;
      }
      if (!this.ruleForm.nicheng) {
        this.showFeedback('error', '请输入昵称');
        return;
      }
      if (this.ruleForm.lianxidianhua && !this.$validate.isMobile(this.ruleForm.lianxidianhua)) {
        this.showFeedback('error', '手机号格式不正确');
        return;
      }

      this.loading = true;
      this.$http({
        url: `${this.tableName}/register`,
        method: "post",
        data: this.ruleForm
      }).then(({ data }) => {
        this.loading = false;
        if (data && data.code === 0) {
          this.showFeedback('success', '注册成功，即将跳转登录');
          setTimeout(() => {
            this.$router.replace({ path: "/login" });
          }, 1500);
        } else {
          this.showFeedback('error', data.msg || '注册失败');
        }
      }).catch(() => {
        this.loading = false;
        this.showFeedback('error', '网络错误，请稍后重试');
      });
    }
  }
};
</script>

<style lang="scss" scoped>
.register-container {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background-color: #0f172a;
  position: relative;
  overflow: hidden;
  font-family: 'PingFang SC', 'Helvetica Neue', Helvetica, 'Hiragino Sans GB', 'Microsoft YaHei', Arial, sans-serif;
  padding: 20px;
}

/* 动态背景与粒子 (复用 Login 样式) */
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
  .mesh-1 { top: -10%; left: -10%; width: 50vw; height: 50vw; background: radial-gradient(circle, #4f46e5, transparent); }
  .mesh-2 { bottom: -10%; right: -10%; width: 60vw; height: 60vw; background: radial-gradient(circle, #0ea5e9, transparent); animation-delay: -5s; }
  .mesh-3 { top: 40%; left: 40%; width: 30vw; height: 30vw; background: radial-gradient(circle, #8b5cf6, transparent); animation-delay: -10s; }
}

@keyframes float {
  0%, 100% { transform: translate(0, 0) scale(1); }
  50% { transform: translate(30px, -30px) scale(1.1); }
}

.particles {
  position: absolute;
  top: 0; left: 0; width: 100%; height: 100%; z-index: 1; pointer-events: none;
}
.particle {
  position: absolute; background: rgba(255, 255, 255, 0.4); border-radius: 50%; animation: particleRise linear infinite;
}
@keyframes particleRise {
  from { transform: translateY(100vh); opacity: 0; }
  50% { opacity: 0.5; }
  to { transform: translateY(-20vh); opacity: 0; }
}

/* 注册卡片 */
.register-card-wrapper {
  z-index: 10;
  width: 1000px;
  max-width: 95%;
  transition: transform 0.1s ease-out;
}

.register-card {
  display: flex;
  background: rgba(255, 255, 255, 0.1);
  backdrop-filter: blur(20px);
  border: 1px solid rgba(255, 255, 255, 0.2);
  border-radius: 24px;
  overflow: hidden;
  box-shadow: 0 25px 50px -12px rgba(0, 0, 0, 0.5);
  min-height: 600px;
}

/* 左侧品牌区 */
.card-left {
  flex: 0.8;
  background: linear-gradient(135deg, rgba(79, 70, 229, 0.9), rgba(14, 165, 233, 0.9));
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 40px;
  position: relative;
  overflow: hidden;
  
  &::after {
    content: '';
    position: absolute;
    top: 0; left: 0; right: 0; bottom: 0;
    background: url('data:image/svg+xml;base64,PHN2ZyB4bWxucz0iaHR0cDovL3d3dy53My5vcmcvMjAwMC9zdmciIHdpZHRoPSI0MCIgaGVpZ2h0PSI0MCIgdmlld0JveD0iMCAwIDQwIDQwIj48ZyBmaWxsLXJ1bGU9ImV2ZW5vZGQiPjxwYXRoIGQ9Ik0wIDQwaDQwVjBIMHY0MHptMjAgMjBoMjBWMjBIMjB2MjB6TTAgMjBoMjBWMEgwdjIwek0yMCAwaDIwdjIwSDIwVjB6IiBmaWxsPSIjZmZmIiBmaWxsLW9wYWNpdHk9IjAuMDUiLz48L2c+PC9zdmc+');
    opacity: 0.3;
  }
}

.brand-showcase {
  text-align: center;
  color: white;
  z-index: 2;
  width: 100%;
  
  .logo-circle {
    width: 70px; height: 70px;
    background: rgba(255, 255, 255, 0.2);
    border-radius: 50%;
    display: flex; align-items: center; justify-content: center;
    margin: 0 auto 20px;
    backdrop-filter: blur(10px);
    
    .logo-icon { font-size: 32px; }
  }
  
  .brand-title { font-size: 28px; font-weight: 700; margin: 0 0 8px; letter-spacing: 2px; }
  .brand-slogan { font-size: 14px; opacity: 0.8; margin-bottom: 40px; }
  
  .feature-list {
    display: flex; justify-content: center; gap: 20px; margin-bottom: 60px;
    
    .feature-item {
      display: flex; flex-direction: column; align-items: center; gap: 8px;
      .el-icon { font-size: 20px; background: rgba(255, 255, 255, 0.15); padding: 10px; border-radius: 10px; }
      span { font-size: 12px; opacity: 0.9; }
    }
  }
  
  .login-link-container {
    border-top: 1px solid rgba(255,255,255,0.2);
    padding-top: 30px;
    
    .has-account { font-size: 14px; opacity: 0.8; margin-bottom: 12px; }
    
    .login-btn-ghost {
      background: transparent; border: 1px solid white; color: white;
      border-radius: 20px; padding: 8px 24px;
      &:hover { background: rgba(255,255,255,0.1); }
    }
  }
}

/* 右侧表单区 */
.card-right {
  flex: 1.2;
  background: rgba(255, 255, 255, 0.95);
  padding: 40px;
  overflow-y: auto;
  max-height: 80vh;
  
  &::-webkit-scrollbar { width: 6px; }
  &::-webkit-scrollbar-thumb { background: #cbd5e1; border-radius: 3px; }
}

.register-header {
  margin-bottom: 30px;
  .form-title { font-size: 24px; color: #1e293b; margin: 0 0 6px; }
  .form-sub { color: #64748b; font-size: 14px; }
}

.register-form {
  .form-row {
    display: flex; gap: 16px;
    .half { flex: 1; }
  }
  
  .form-item { margin-bottom: 20px; }
}

.input-group {
  display: flex; align-items: center;
  border: 1px solid #e2e8f0; border-radius: 12px;
  padding: 4px 12px; transition: all 0.3s; background: #f8fafc;
  
  &.focused {
    border-color: #4f46e5; background: #fff;
    box-shadow: 0 0 0 4px rgba(79, 70, 229, 0.1);
  }
  
  .input-icon { font-size: 18px; color: #94a3b8; margin-right: 8px; }
  
  .custom-input {
    :deep(.el-input__wrapper) { box-shadow: none !important; background: transparent; padding: 0; }
    :deep(.el-input__inner) { height: 36px; font-size: 14px; }
  }
  
  .custom-select {
    width: 100%;
    :deep(.el-input__wrapper) { box-shadow: none !important; background: transparent; padding: 0; }
    :deep(.el-input__inner) { height: 36px; }
  }
}

/* 头像部分 */
.avatar-section {
  .avatar-label { font-size: 14px; color: #64748b; margin-bottom: 12px; font-weight: 500; }
  
  .avatar-tabs {
    display: flex; gap: 12px; margin-bottom: 16px;
    
    .avatar-tab {
      flex: 1; text-align: center; padding: 10px;
      border: 1px solid #e2e8f0; border-radius: 10px;
      cursor: pointer; color: #64748b; font-size: 13px;
      transition: all 0.3s; display: flex; align-items: center; justify-content: center; gap: 6px;
      
      &.active { border-color: #4f46e5; color: #4f46e5; background: #eef2ff; }
      &:hover:not(.active) { border-color: #cbd5e1; background: #f8fafc; }
    }
  }
  
  .preset-grid {
    display: grid; grid-template-columns: repeat(6, 1fr); gap: 10px;
    .preset-item {
      width: 100%; aspect-ratio: 1; border-radius: 50%; overflow: hidden;
      cursor: pointer; border: 2px solid transparent; position: relative;
      transition: all 0.2s;
      
      img { width: 100%; height: 100%; object-fit: cover; }
      
      &:hover { transform: scale(1.1); }
      &.selected { border-color: #4f46e5; transform: scale(1.1); }
      
      .selected-overlay {
        position: absolute; inset: 0; background: rgba(79, 70, 229, 0.4);
        display: flex; align-items: center; justify-content: center;
        color: white; font-size: 16px;
      }
    }
  }
  
  .upload-area {
    border: 2px dashed #e2e8f0; border-radius: 12px; padding: 20px;
    text-align: center; background: #f8fafc;
    :deep(.el-upload-list) { margin-top: 10px; }
  }
}

.submit-btn {
  width: 100%; height: 48px; border-radius: 12px;
  font-size: 16px; font-weight: 600; margin-top: 10px;
  background: linear-gradient(135deg, #4f46e5 0%, #0ea5e9 100%);
  border: none; transition: all 0.3s;
  
  &:hover { transform: translateY(-2px); box-shadow: 0 10px 20px rgba(79, 70, 229, 0.3); }
  .btn-icon { margin-left: 8px; }
}

/* 反馈弹窗 */
.feedback-toast {
  position: fixed; top: 30px; left: 50%; transform: translateX(-50%); z-index: 9999;
  
  .feedback-content {
    background: rgba(255, 255, 255, 0.9); backdrop-filter: blur(10px);
    padding: 12px 24px; border-radius: 50px;
    box-shadow: 0 10px 30px rgba(0,0,0,0.1);
    display: flex; align-items: center; gap: 10px;
    border: 1px solid rgba(255,255,255,0.5);
  }
  
  &.success .feedback-content { color: #059669; background: #ecfdf5; border-color: #a7f3d0; }
  &.error .feedback-content { color: #dc2626; background: #fef2f2; border-color: #fecaca; }
  .feedback-message { font-weight: 500; font-size: 15px; }
}

.slide-down-enter-active, .slide-down-leave-active { transition: all 0.4s cubic-bezier(0.34, 1.56, 0.64, 1); }
.slide-down-enter-from, .slide-down-leave-to { opacity: 0; transform: translate(-50%, -20px); }

@media (max-width: 768px) {
  .register-card { flex-direction: column; min-height: auto; }
  .card-left { padding: 30px; }
  .card-right { padding: 30px; max-height: none; }
  .preset-grid { grid-template-columns: repeat(4, 1fr) !important; }
  .form-row { flex-direction: column; gap: 0; }
}
</style>