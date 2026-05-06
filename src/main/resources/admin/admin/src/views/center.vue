<template>
  <div class="center-container">
    <div class="center-card">
      <h2 class="card-title">个人信息</h2>
      <el-form
        class="center-form"
        ref="ruleForm"
        :model="ruleForm"
        label-position="top"
      >  
        <el-row :gutter="24">
          <el-col :span="12" v-if="flag=='yonghu'">
            <el-form-item label="账号" prop="zhanghao">
              <el-input v-model="ruleForm.zhanghao" readonly placeholder="账号" clearable class="form-input"></el-input>
            </el-form-item>
          </el-col>
          <el-col :span="12" v-if="flag=='yonghu'">
            <el-form-item label="昵称" prop="nicheng">
              <el-input v-model="ruleForm.nicheng" placeholder="昵称" clearable class="form-input"></el-input>
            </el-form-item>
          </el-col>
          <el-col :span="12" v-if="flag=='yonghu'">
            <el-form-item label="性别" prop="xingbie">
              <el-select v-model="ruleForm.xingbie" placeholder="请选择性别" class="form-select">
                <el-option
                    v-for="(item,index) in yonghuxingbieOptions"
                    v-bind:key="index"
                    :label="item"
                    :value="item">
                </el-option>
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12" v-if="flag=='yonghu'">
            <el-form-item label="头像" prop="touxiang">
              <file-upload
              tip="点击上传头像"
              action="file/upload"
              :limit="3"
              :multiple="true"
              :fileUrls="ruleForm.touxiang?ruleForm.touxiang:''"
              @change="yonghutouxiangUploadChange"
              ></file-upload>
            </el-form-item>
          </el-col>
          <el-col :span="12" v-if="flag=='yonghu'">
            <el-form-item label="联系电话" prop="lianxidianhua">
              <el-input v-model="ruleForm.lianxidianhua" placeholder="联系电话" clearable class="form-input"></el-input>
            </el-form-item>
          </el-col>
          <el-col :span="12" v-if="flag=='yonghu'">
            <el-form-item label="车牌号" prop="chepaihao">
              <el-input v-model="ruleForm.chepaihao" placeholder="车牌号" clearable class="form-input"></el-input>
            </el-form-item>
          </el-col>
          <!-- 管理员个人信息 -->
          <el-col :span="12" v-if="flag=='users'">
            <el-form-item label="用户ID" prop="id">
              <el-input v-model="ruleForm.id" readonly placeholder="用户ID" class="form-input"></el-input>
            </el-form-item>
          </el-col>
          <el-col :span="12" v-if="flag=='users'">
            <el-form-item label="用户名" prop="username">
              <el-input v-model="ruleForm.username" placeholder="用户名" class="form-input"></el-input>
            </el-form-item>
          </el-col>
          <el-col :span="12" v-if="flag=='users'">
            <el-form-item label="密码" prop="password">
              <el-input v-model="ruleForm.password" placeholder="密码" show-password class="form-input"></el-input>
            </el-form-item>
          </el-col>
          <el-col :span="12" v-if="flag=='users'">
            <el-form-item label="角色" prop="role">
              <el-input v-model="ruleForm.role" readonly placeholder="角色" class="form-input">
                <template #suffix>
                  <el-tag size="small" type="info">{{ruleForm.role}}</el-tag>
                </template>
              </el-input>
            </el-form-item>
          </el-col>
          <el-col :span="12" v-if="flag=='users'">
            <el-form-item label="新增时间" prop="addtime">
              <el-input v-model="ruleForm.addtime" readonly placeholder="新增时间" class="form-input">
                <template #prefix>
                  <el-icon><Clock /></el-icon>
                </template>
              </el-input>
            </el-form-item>
          </el-col>
          <el-col :span="12" v-if="flag=='users'">
            <el-form-item class="form-button-col" label=" ">
              <el-button type="primary" class="update-btn" @click="onUpdateHandler">修改</el-button>
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item class="form-button" v-if="flag=='yonghu'">
          <el-button type="primary" class="update-btn" @click="onUpdateHandler">修改</el-button>
        </el-form-item>
      </el-form>
    </div>
  </div>
</template>
<script>
// 数字，邮件，手机，url，身份证校验
import { isMobile } from "@/utils/validate";
import { Clock } from '@element-plus/icons-vue';

export default {
  components: {
    Clock
  },
  data() {
    return {
      ruleForm: {},
      flag: '',
      usersFlag: false,
      yonghuxingbieOptions: [],
    };
  },
  mounted() {
    var table = this.$storage.get("sessionTable");
    this.flag = table;
    this.$http({
      url: `${this.$storage.get("sessionTable")}/session`,
      method: "get"
    }).then(({ data }) => {
      if (data && data.code === 0) {
        console.log('获取到的管理员信息:', data.data);
        this.ruleForm = data.data;
      } else {
        this.$message.error(data.msg);
      }
    });
    this.yonghuxingbieOptions = "男,女".split(',')
  },
  methods: {
    yonghutouxiangUploadChange(fileUrls) {
        this.ruleForm.touxiang = fileUrls;
    },
    onUpdateHandler() {
      if((!this.ruleForm.zhanghao)&& 'yonghu'==this.flag){
        this.$message.error('账号不能为空');
        return
      }
      if((!this.ruleForm.mima)&& 'yonghu'==this.flag){
        this.$message.error('密码不能为空');
        return
      }
        if(this.ruleForm.touxiang!=null && this.$base && this.$base.url) {
                this.ruleForm.touxiang = this.ruleForm.touxiang.replace(new RegExp(this.$base.url,"g"),"");
        }
      if( 'yonghu' ==this.flag && this.ruleForm.lianxidianhua&&(!isMobile(this.ruleForm.lianxidianhua))){
        this.$message.error(`联系电话应输入手机格式`);
        return
      }
      if('users'==this.flag && this.ruleForm.username.trim().length<1) {
	this.$message.error(`用户名不能为空`);
        return	
      }
      if('users'==this.flag && (!this.ruleForm.password || this.ruleForm.password.trim().length<1)) {
	this.$message.error(`密码不能为空`);
        return	
      }
      console.log('提交的管理员信息:', this.ruleForm);
      this.$http({
        url: `${this.$storage.get("sessionTable")}/update`,
        method: "post",
        data: this.ruleForm
      }).then(({ data }) => {
        console.log('修改信息响应:', data);
        if (data && data.code === 0) {
          this.$message({
            message: "修改信息成功",
            type: "success",
            duration: 1500,
            onClose: () => {
              // 重新加载用户信息
              this.$http({
                url: `${this.$storage.get("sessionTable")}/session`,
                method: "get"
              }).then(({ data }) => {
                if (data && data.code === 0) {
                  console.log('重新获取的管理员信息:', data.data);
                  this.ruleForm = data.data;
                }
              });
            }
          });
        } else {
          this.$message.error(data.msg);
        }
      });
    }
  }
};
</script>
<style lang="scss" scoped>
.center-container {
  min-height: 80vh;
  padding: 32px;
  background-color: #F5F7FA;
  display: flex;
  justify-content: center;
  align-items: flex-start;
}

.center-card {
  width: 100%;
  max-width: 800px;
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
  margin-bottom: 24px;
  background: linear-gradient(135deg, #409EFF 0%, #67C23A 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.center-form {
  width: 100%;
  
  .el-form-item {
    width: 100%;
    margin-bottom: 24px;
    
    .el-form-item__content {
      width: 100%;
      margin-left: 0 !important;
    }
  }
  
  .el-form-item__label {
    font-size: 14px;
    font-weight: 500;
    color: #303133;
    margin-bottom: 8px;
  }
}

.form-input {
  transition: all 0.3s ease;
  width: 100%;
  display: block;
  
  :deep(.el-input) {
    width: 100%;
    display: block;
  }
  
  :deep(.el-input__wrap) {
    width: 100%;
  }
  
  :deep(.el-input__inner) {
    height: 48px;
    font-size: 14px;
    color: #303133;
    border: none;
    border-bottom: 1px solid #E4E7ED;
    border-radius: 0;
    transition: all 0.3s ease;
    padding: 0 16px;
    background-color: transparent;
    width: 100%;
    box-sizing: border-box;
  }
  
  :deep(.el-input__inner:focus) {
    border-bottom: 2px solid #2196F3;
    box-shadow: 0 2px 8px rgba(33, 150, 243, 0.15);
  }
  
  :deep(.el-input__inner::placeholder) {
    color: #C0C4CC;
  }
}

.form-select {
  transition: all 0.3s ease;
  width: 100%;
  display: block;
  
  :deep(.el-input) {
    width: 100%;
    display: block;
  }
  
  :deep(.el-input__wrap) {
    width: 100%;
  }
  
  :deep(.el-input__inner) {
    height: 48px;
    font-size: 14px;
    color: #303133;
    border: none;
    border-bottom: 1px solid #E4E7ED;
    border-radius: 0;
    transition: all 0.3s ease;
    padding: 0 16px;
    background-color: transparent;
    width: 100%;
    box-sizing: border-box;
  }
  
  :deep(.el-input__inner:focus) {
    border-bottom: 2px solid #2196F3;
    box-shadow: 0 2px 8px rgba(33, 150, 243, 0.15);
  }
  
  :deep(.el-input__inner::placeholder) {
    color: #C0C4CC;
  }
}

.form-button-col {
  display: flex;
  align-items: flex-end;
  margin-bottom: 24px;
}

.form-button {
  margin-top: 32px;
  margin-bottom: 0;
  display: flex;
  justify-content: center;
}

.update-btn {
  height: 48px;
  font-size: 16px;
  font-weight: 600;
  background-color: #2196F3;
  border: none;
  border-radius: 8px;
  transition: all 0.3s ease;
  color: #FFFFFF;
  padding: 0 32px;
}

.update-btn:hover:not(:disabled) {
  background-color: #1976D2;
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(33, 150, 243, 0.3);
}

.update-btn:active:not(:disabled) {
  transform: translateY(0);
  box-shadow: 0 2px 8px rgba(33, 150, 243, 0.3);
}

.update-btn:disabled {
  background-color: #BBDEFB;
  cursor: not-allowed;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .center-container {
    padding: 16px;
  }
  
  .center-card {
    padding: 24px;
  }
  
  .card-title {
    font-size: 18px;
    margin-bottom: 20px;
  }
  
  .center-form .el-form-item {
    margin-bottom: 20px;
  }
  
  .form-input :deep(.el-input__inner) {
    height: 44px;
  }
  
  .form-select :deep(.el-input__inner) {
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
  .center-container {
    padding: 12px;
  }
  
  .center-card {
    padding: 20px;
  }
  
  .card-title {
    font-size: 16px;
    margin-bottom: 16px;
  }
  
  .center-form .el-form-item {
    margin-bottom: 16px;
  }
  
  .center-form .el-form-item__label {
    font-size: 13px;
  }
  
  .form-input :deep(.el-input__inner) {
    height: 40px;
    font-size: 13px;
  }
  
  .form-select :deep(.el-input__inner) {
    height: 40px;
    font-size: 13px;
  }
  
  .update-btn {
    height: 40px;
    font-size: 14px;
    padding: 0 24px;
  }
  
  .form-button {
    margin-top: 20px;
  }
}
</style>
