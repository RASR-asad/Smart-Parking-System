<template>
  <div class="password-container">
    <div class="password-card">
      <h2 class="card-title">修改密码</h2>
      <el-form
        class="password-form"
        ref="ruleForm"
        :rules="rules"
        :model="ruleForm"
        label-position="top"
      >
        <el-form-item label="原密码" prop="password">
          <el-input 
            v-model="ruleForm.password" 
            show-password
            class="form-input"
            placeholder="请输入原密码"
          >
            <template #prefix>
              <svg width="18" height="18" viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
                <path d="M12 15C15.866 15 19 11.866 19 8C19 4.13401 15.866 1 12 1C8.13401 1 5 4.13401 5 8C5 11.866 8.13401 15 12 15Z" stroke="#64748B" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
                <path d="M12 15C12 15 15 21 15 21H9C9 21 12 15 12 15Z" stroke="#64748B" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
              </svg>
            </template>
          </el-input>
        </el-form-item>
        <el-form-item label="新密码" prop="newpassword">
          <el-input 
            v-model="ruleForm.newpassword" 
            show-password
            class="form-input"
            placeholder="请输入新密码"
            @input="checkPasswordStrength"
          >
            <template #prefix>
              <svg width="18" height="18" viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
                <path d="M12 15C15.866 15 19 11.866 19 8C19 4.13401 15.866 1 12 1C8.13401 1 5 4.13401 5 8C5 11.866 8.13401 15 12 15Z" stroke="#64748B" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
                <path d="M12 15C12 15 15 21 15 21H9C9 21 12 15 12 15Z" stroke="#64748B" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
              </svg>
            </template>
          </el-input>
          <div class="password-strength" v-if="ruleForm.newpassword">
            <div class="strength-bar">
              <div 
                class="strength-level" 
                :class="['level-' + passwordStrength]"
                :style="{ width: passwordStrength * 33.33 + '%' }"
              ></div>
            </div>
            <div class="strength-text">{{ passwordStrengthText }}</div>
          </div>
        </el-form-item>
        <el-form-item label="确认密码" prop="repassword">
          <el-input 
            v-model="ruleForm.repassword" 
            show-password
            class="form-input"
            placeholder="请再次输入新密码"
          >
            <template #prefix>
              <svg width="18" height="18" viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
                <path d="M12 15C15.866 15 19 11.866 19 8C19 4.13401 15.866 1 12 1C8.13401 1 5 4.13401 5 8C5 11.866 8.13401 15 12 15Z" stroke="#64748B" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
                <path d="M12 15C12 15 15 21 15 21H9C9 21 12 15 12 15Z" stroke="#64748B" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
              </svg>
            </template>
          </el-input>
        </el-form-item>
        <el-form-item class="form-button">
          <el-button 
            type="primary" 
            class="update-btn" 
            @click="onUpdateHandler"
            :loading="loading"
          >
            确认修改
          </el-button>
        </el-form-item>
      </el-form>
    </div>
  </div>
</template>
<script>
export default {
  data() {
    return {
      loading: false,
      ruleForm: {
        password: '',
        newpassword: '',
        repassword: ''
      },
      user: {},
      passwordStrength: 0,
      passwordStrengthText: '',
      rules: {
        password: [
          {
            required: true,
            message: "原密码不能为空",
            trigger: "blur"
          }
        ],
        newpassword: [
          {
            required: true,
            message: "新密码不能为空",
            trigger: "blur"
          },
          {
            min: 6,
            message: "新密码长度不能少于6位",
            trigger: "blur"
          }
        ],
        repassword: [
          {
            required: true,
            message: "确认密码不能为空",
            trigger: "blur"
          },
          {
            validator: (rule, value, callback) => {
              if (value !== this.ruleForm.newpassword) {
                callback(new Error('两次输入的密码不一致'))
              } else {
                callback()
              }
            },
            trigger: "blur"
          }
        ]
      }
    };
  },
  mounted() {
    this.$http({
      url: `${this.$storage.get("sessionTable")}/session`,
      method: "get"
    }).then(({ data }) => {
      if (data && data.code === 0) {
        this.user = data.data;
      } else {
        this.$message.error(data.msg);
      }
    });
  },
  methods: {
    onLogout() {
      this.$storage.remove("Token");
      this.$router.replace({ name: "login" });
    },
    // 检查密码强度
    checkPasswordStrength() {
      const password = this.ruleForm.newpassword;
      let strength = 0;
      
      // 长度检查
      if (password.length >= 6) strength++;
      // 包含数字
      if (/\d/.test(password)) strength++;
      // 包含字母
      if (/[a-zA-Z]/.test(password)) strength++;
      // 包含特殊字符
      if (/[^a-zA-Z0-9]/.test(password)) strength++;
      
      this.passwordStrength = Math.min(strength, 3);
      
      switch (this.passwordStrength) {
        case 0:
          this.passwordStrengthText = "";
          break;
        case 1:
          this.passwordStrengthText = "弱";
          break;
        case 2:
          this.passwordStrengthText = "中";
          break;
        case 3:
          this.passwordStrengthText = "强";
          break;
      }
    },
    // 修改密码
    onUpdateHandler() {
      this.$refs["ruleForm"].validate(valid => {
        if (valid) {
          this.loading = true;
          var password = "";
          if (this.user.mima) {
            password = this.user.mima;
          } else if (this.user.password) {
            password = this.user.password;
          }
          if (this.ruleForm.password != password) {
            this.$message.error("原密码错误");
            this.loading = false;
            return;
          }
          this.user.password = this.ruleForm.newpassword;
          this.user.mima = this.ruleForm.newpassword;
          this.$http({
            url: `${this.$storage.get("sessionTable")}/update`,
            method: "post",
            data: this.user
          }).then(({ data }) => {
            this.loading = false;
            if (data && data.code === 0) {
              this.$message({
                message: "修改密码成功,下次登录系统生效",
                type: "success",
                duration: 1500,
                onClose: () => {
                  this.ruleForm = {
                    password: '',
                    newpassword: '',
                    repassword: ''
                  };
                  this.passwordStrength = 0;
                  this.passwordStrengthText = '';
                }
              });
            } else {
              this.$message.error(data.msg);
            }
          }).catch(() => {
            this.loading = false;
          });
        }
      });
    }
  }
};
</script>
<style lang="scss" scoped>
.password-container {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 80vh;
  padding: 20px;
  background-color: #F5F7FA;
}

.password-card {
  width: 100%;
  max-width: 500px;
  padding: 32px;
  background-color: #FFFFFF;
  border-radius: 12px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.05);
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

.card-title {
  font-size: 20px;
  font-weight: 600;
  color: #303133;
  text-align: center;
  margin-bottom: 24px;
  background: linear-gradient(135deg, #409EFF 0%, #67C23A 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.password-form {
  width: 100%;
}

.password-form .el-form-item {
  margin-bottom: 20px;
}

.password-form .el-form-item__label {
  font-size: 14px;
  font-weight: 500;
  color: #303133;
  margin-bottom: 8px;
}

.form-input {
  transition: all 0.3s ease;
}

.form-input :deep(.el-input__inner) {
  height: 48px;
  font-size: 14px;
  color: #303133;
  border: none;
  border-bottom: 1px solid #E4E7ED;
  border-radius: 0;
  transition: all 0.3s ease;
  padding: 0 16px;
  background-color: transparent;
}

.form-input :deep(.el-input__inner:focus) {
  border-bottom: 1px solid #409EFF;
  box-shadow: 0 2px 8px rgba(64, 158, 255, 0.15);
}

.form-input :deep(.el-input__prefix) {
  padding-right: 12px;
}

.form-input :deep(.el-input__prefix svg) {
  transition: color 0.3s ease;
}

.form-input:focus-within :deep(.el-input__prefix svg) {
  color: #409EFF;
}

.form-input :deep(.el-input__suffix) {
  padding-left: 12px;
}

.form-input :deep(.el-input__suffix .el-button) {
  color: #64748B;
  transition: color 0.3s ease;
}

.form-input :deep(.el-input__suffix .el-button:hover) {
  color: #409EFF;
}

.password-strength {
  margin-top: 8px;
}

.strength-bar {
  width: 100%;
  height: 4px;
  background-color: #F5F7FA;
  border-radius: 2px;
  overflow: hidden;
  margin-bottom: 4px;
}

.strength-level {
  height: 100%;
  transition: all 0.3s ease;
  border-radius: 2px;
}

.strength-level.level-1 {
  background-color: #F56C6C;
}

.strength-level.level-2 {
  background-color: #E6A23C;
}

.strength-level.level-3 {
  background: linear-gradient(135deg, #409EFF 0%, #67C23A 100%);
}

.strength-text {
  font-size: 12px;
  color: #64748B;
  text-align: right;
}

.form-button {
  margin-top: 32px;
  margin-bottom: 0;
  display: flex;
  justify-content: center;
}

.update-btn {
  width: 100%;
  height: 48px;
  font-size: 16px;
  font-weight: 600;
  background: linear-gradient(135deg, #409EFF 0%, #67C23A 100%);
  border: none;
  border-radius: 8px;
  transition: all 0.3s ease;
  color: #FFFFFF;
}

.update-btn:hover:not(:disabled) {
  opacity: 0.9;
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(64, 158, 255, 0.3);
}

.update-btn:active:not(:disabled) {
  transform: translateY(0);
  box-shadow: 0 2px 8px rgba(64, 158, 255, 0.3);
}

.update-btn:disabled {
  background-color: #C0C4CC;
  cursor: not-allowed;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .password-container {
    padding: 16px;
  }
  
  .password-card {
    padding: 24px;
    max-width: 450px;
  }
  
  .card-title {
    font-size: 18px;
    margin-bottom: 20px;
  }
  
  .password-form .el-form-item {
    margin-bottom: 16px;
  }
  
  .form-input :deep(.el-input__inner) {
    height: 44px;
  }
  
  .update-btn {
    height: 44px;
    font-size: 15px;
  }
  
  .form-button {
    margin-top: 24px;
  }
}

@media (max-width: 480px) {
  .password-container {
    padding: 12px;
  }
  
  .password-card {
    padding: 20px;
  }
  
  .card-title {
    font-size: 16px;
    margin-bottom: 16px;
  }
  
  .password-form .el-form-item {
    margin-bottom: 14px;
  }
  
  .password-form .el-form-item__label {
    font-size: 13px;
  }
  
  .form-input :deep(.el-input__inner) {
    height: 40px;
    font-size: 13px;
  }
  
  .password-strength {
    margin-top: 6px;
  }
  
  .strength-bar {
    height: 3px;
  }
  
  .strength-text {
    font-size: 11px;
  }
  
  .update-btn {
    height: 40px;
    font-size: 14px;
  }
  
  .form-button {
    margin-top: 20px;
  }
}

@media (max-width: 360px) {
  .password-card {
    padding: 16px;
  }
  
  .card-title {
    font-size: 15px;
  }
  
  .form-input :deep(.el-input__inner) {
    padding: 0 12px;
  }
  
  .form-input :deep(.el-input__prefix) {
    padding-right: 8px;
  }
  
  .form-input :deep(.el-input__suffix) {
    padding-left: 8px;
  }
  
  .update-btn {
    height: 38px;
  }
}
</style>
