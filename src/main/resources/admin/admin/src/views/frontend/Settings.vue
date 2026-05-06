<template>
  <div class="frontend-settings">
    <!-- 顶部导航 -->
    <div class="top-nav">
      <div class="back-button" @click="goBack">
        <el-icon><ArrowLeft /></el-icon>
        <span>返回</span>
      </div>
      <h1>设置</h1>
      <div class="placeholder"></div>
    </div>

    <!-- 设置列表 -->
    <div class="settings-list">
      <!-- 个人资料 -->
      <div class="settings-group">
        <div class="group-title">个人资料</div>
        <div class="settings-item" @click="showProfileDialog = true">
          <div class="item-left">
            <el-icon><User /></el-icon>
            <span>编辑资料</span>
          </div>
          <div class="item-right">
            <el-icon><ArrowRight /></el-icon>
          </div>
        </div>
      </div>

      <!-- 账号安全 -->
      <div class="settings-group">
        <div class="group-title">账号安全</div>
        <div class="settings-item" @click="showPasswordDialog = true">
          <div class="item-left">
            <el-icon><Lock /></el-icon>
            <span>修改密码</span>
          </div>
          <div class="item-right">
            <el-icon><ArrowRight /></el-icon>
          </div>
        </div>
      </div>

      <!-- 通知设置 -->
      <div class="settings-group">
        <div class="group-title">通知设置</div>
        <div class="settings-item">
          <div class="item-left">
            <el-icon><Bell /></el-icon>
            <span>消息通知</span>
          </div>
          <div class="item-right">
            <el-switch v-model="notificationEnabled" @change="handleNotificationChange" />
          </div>
        </div>
        <div class="settings-item">
          <div class="item-left">
            <el-icon><Message /></el-icon>
            <span>预约提醒</span>
          </div>
          <div class="item-right">
            <el-switch v-model="bookingReminderEnabled" @change="handleBookingReminderChange" />
          </div>
        </div>
      </div>

      <!-- 隐私设置 -->
      <div class="settings-group">
        <div class="group-title">隐私设置</div>
        <div class="settings-item">
          <div class="item-left">
            <el-icon><View /></el-icon>
            <span>公开个人信息</span>
          </div>
          <div class="item-right">
            <el-switch v-model="profilePublic" @change="handleProfilePublicChange" />
          </div>
        </div>
      </div>

      <!-- 关于 -->
      <div class="settings-group">
        <div class="group-title">关于</div>
        <div class="settings-item" @click="navigateTo('/frontend/about')">
          <div class="item-left">
            <el-icon><InfoFilled /></el-icon>
            <span>关于我们</span>
          </div>
          <div class="item-right">
            <el-icon><ArrowRight /></el-icon>
          </div>
        </div>
        <div class="settings-item">
          <div class="item-left">
            <el-icon><Document /></el-icon>
            <span>用户协议</span>
          </div>
          <div class="item-right">
            <el-icon><ArrowRight /></el-icon>
          </div>
        </div>
        <div class="settings-item">
          <div class="item-left">
            <el-icon><Shield /></el-icon>
            <span>隐私政策</span>
          </div>
          <div class="item-right">
            <el-icon><ArrowRight /></el-icon>
          </div>
        </div>
      </div>

      <!-- 退出登录 -->
      <div class="settings-group">
        <div class="settings-item logout-item" @click="handleLogout">
          <div class="item-left">
            <el-icon><SwitchButton /></el-icon>
            <span>退出登录</span>
          </div>
        </div>
      </div>
    </div>

    <!-- 修改密码弹窗 -->
    <el-dialog
      v-model="showPasswordDialog"
      title="修改密码"
      width="90%"
      :close-on-click-modal="false"
      class="password-dialog"
    >
      <el-form :model="passwordForm" :rules="passwordRules" ref="passwordFormRef" label-width="100px">
        <el-form-item label="原密码" prop="oldPassword">
          <el-input
            v-model="passwordForm.oldPassword"
            type="password"
            placeholder="请输入原密码"
            show-password
          />
        </el-form-item>
        <el-form-item label="新密码" prop="newPassword">
          <el-input
            v-model="passwordForm.newPassword"
            type="password"
            placeholder="请输入新密码"
            show-password
          />
        </el-form-item>
        <el-form-item label="确认密码" prop="confirmPassword">
          <el-input
            v-model="passwordForm.confirmPassword"
            type="password"
            placeholder="请再次输入新密码"
            show-password
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showPasswordDialog = false">取消</el-button>
        <el-button type="primary" @click="handlePasswordChange" :loading="passwordLoading">确认修改</el-button>
      </template>
    </el-dialog>

    <!-- 编辑个人资料弹窗 -->
    <el-dialog
      v-model="showProfileDialog"
      :title="isAdmin ? '编辑管理员资料' : '编辑个人资料'"
      width="90%"
      :close-on-click-modal="false"
      class="profile-dialog"
    >
      <el-form :model="profileForm" :rules="isAdmin ? adminProfileRules : profileRules" ref="profileFormRef" label-width="100px">
        <!-- 管理员表单 -->
        <template v-if="isAdmin">
          <el-form-item label="头像">
            <div class="avatar-container">
              <div v-if="profileForm.touxiang" class="avatar-preview-container">
                <img :src="profileForm.touxiang" class="avatar-preview" @error="handleAvatarError" />
                <div class="avatar-remove" @click="removeAvatar">
                  <el-icon><Delete /></el-icon>
                </div>
              </div>
              <div v-else class="preset-avatars">
                <div class="avatar-grid">
                  <div 
                    v-for="(avatar, index) in presetAvatars" 
                    :key="index" 
                    class="avatar-item"
                    @click="selectAvatar(avatar)"
                  >
                    <img :src="avatar" :alt="'头像' + (index + 1)" />
                  </div>
                </div>
              </div>
            </div>
          </el-form-item>
          <el-form-item label="用户名" prop="username">
            <el-input
              v-model="profileForm.username"
              placeholder="请输入用户名"
              maxlength="20"
            />
          </el-form-item>
          <el-form-item label="密码" prop="password">
            <el-input
              v-model="profileForm.password"
              type="password"
              placeholder="请输入密码（留空表示保持不变）"
              show-password
              maxlength="20"
            />
          </el-form-item>
        </template>
        
        <!-- 普通用户表单 -->
        <template v-else>
          <el-form-item label="头像">
            <div class="avatar-container">
              <div v-if="profileForm.touxiang" class="avatar-preview-container">
                <img :src="profileForm.touxiang" class="avatar-preview" @error="handleAvatarError" />
                <div class="avatar-remove" @click="removeAvatar">
                  <el-icon><Delete /></el-icon>
                </div>
              </div>
              <div v-else class="preset-avatars">
                <div class="avatar-grid">
                  <div 
                    v-for="(avatar, index) in presetAvatars" 
                    :key="index" 
                    class="avatar-item"
                    @click="selectAvatar(avatar)"
                  >
                    <img :src="avatar" :alt="'头像' + (index + 1)" />
                  </div>
                </div>
              </div>
            </div>
          </el-form-item>
          <el-form-item label="昵称" prop="nicheng">
            <el-input
              v-model="profileForm.nicheng"
              placeholder="请输入昵称"
              maxlength="20"
            />
          </el-form-item>
          <el-form-item label="性别" prop="xingbie">
            <el-radio-group v-model="profileForm.xingbie">
              <el-radio label="男">男</el-radio>
              <el-radio label="女">女</el-radio>
            </el-radio-group>
          </el-form-item>
          <el-form-item label="联系电话" prop="lianxidianhua">
            <el-input
              v-model="profileForm.lianxidianhua"
              placeholder="请输入联系电话"
              maxlength="11"
            />
          </el-form-item>
          <el-form-item label="车牌号" prop="chepaihao">
            <el-input
              v-model="profileForm.chepaihao"
              placeholder="请输入车牌号"
              maxlength="10"
            />
          </el-form-item>
        </template>
      </el-form>
      <template #footer>
        <el-button @click="showProfileDialog = false">取消</el-button>
        <el-button type="primary" @click="handleProfileUpdate" :loading="profileLoading">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import {
    ArrowLeft,
    ArrowRight,
    Bell,
    Document,
    InfoFilled,
    Lock,
    Message,
    Plus,
    SwitchButton,
    User,
    View
} from '@element-plus/icons-vue';

export default {
  components: {
    ArrowLeft,
    Lock,
    Bell,
    Message,
    View,
    InfoFilled,
    Document,
    Shield: Lock, // Use Lock as fallback for Shield
    SwitchButton,
    ArrowRight,
    User,
    Plus
  },
  data() {
    // 密码确认验证
    const validateConfirmPassword = (rule, value, callback) => {
      if (value !== this.passwordForm.newPassword) {
        callback(new Error('两次输入的密码不一致'))
      } else {
        callback()
      }
    }

    return {
      // 设置开关
      notificationEnabled: true,
      bookingReminderEnabled: true,
      profilePublic: false,

      // 密码修改
      showPasswordDialog: false,
      passwordLoading: false,
      passwordForm: {
        oldPassword: '',
        newPassword: '',
        confirmPassword: ''
      },
      passwordRules: {
        oldPassword: [
          { required: true, message: '请输入原密码', trigger: 'blur' }
        ],
        newPassword: [
          { required: true, message: '请输入新密码', trigger: 'blur' },
          { min: 6, message: '密码长度不能少于6位', trigger: 'blur' }
        ],
        confirmPassword: [
          { required: true, message: '请再次输入新密码', trigger: 'blur' },
          { validator: validateConfirmPassword, trigger: 'blur' }
        ]
      },

      // 个人资料编辑
      showProfileDialog: false,
      profileLoading: false,
      isAdmin: false,
      profileForm: {
        id: '',
        username: '',
        password: '',
        zhanghao: '',
        nicheng: '',
        xingbie: '男',
        touxiang: '',
        lianxidianhua: '',
        chepaihao: ''
      },
      // 预设头像列表
      presetAvatars: [
        'https://randomuser.me/api/portraits/men/1.jpg',
        'https://randomuser.me/api/portraits/women/1.jpg',
        'https://randomuser.me/api/portraits/men/2.jpg',
        'https://randomuser.me/api/portraits/women/2.jpg',
        'https://randomuser.me/api/portraits/men/3.jpg',
        'https://randomuser.me/api/portraits/women/3.jpg'
      ],
      // 管理员表单规则
      adminProfileRules: {
        username: [
          { required: true, message: '请输入用户名', trigger: 'blur' },
          { min: 2, max: 20, message: '用户名长度在2-20个字符之间', trigger: 'blur' }
        ],
        password: [
          { min: 6, message: '密码长度不能少于6位', trigger: 'blur' }
        ]
      },
      // 普通用户表单规则
      profileRules: {
        nicheng: [
          { required: true, message: '请输入昵称', trigger: 'blur' },
          { min: 2, max: 20, message: '昵称长度在2-20个字符之间', trigger: 'blur' }
        ],
        xingbie: [
          { required: true, message: '请选择性别', trigger: 'change' }
        ],
        lianxidianhua: [
          { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号码', trigger: 'blur' }
        ],
        chepaihao: [
          { required: true, message: '请输入车牌号', trigger: 'blur' },
          { pattern: /^[京津沪渝冀豫云辽黑湘皖鲁新苏浙赣鄂桂甘晋蒙陕吉闽贵粤青藏川宁琼使领][A-Z][A-Z0-9]{5,6}$/, message: '请输入正确的车牌号', trigger: 'blur' }
        ]
      }
    }
  },
  mounted() {
    this.loadSettings()
    this.loadUserInfo()
  },
  methods: {
    // 加载用户信息
    async loadUserInfo() {
      try {
        const userInfo = JSON.parse(localStorage.getItem('userInfo')) || null
        if (!userInfo || !userInfo.username) {
          return
        }

        const role = userInfo.role || '用户'
        this.isAdmin = role === '管理员'
        let response

        if (this.isAdmin) {
          // 管理员从users表获取信息
          response = await this.$http({
            url: 'users/session',
            method: 'get'
          })

          if (response && response.data && response.data.code === 0) {
            const userDetail = response.data.data
            this.profileForm = {
              id: userDetail.id,
              username: userDetail.username,
              password: '', // 密码留空，保持不变
              touxiang: userDetail.touxiang || ''
            }
          }
        } else {
          // 普通用户从yonghu表获取信息
          response = await this.$http({
            url: 'yonghu/list',
            method: 'get',
            params: {
              zhanghao: userInfo.username
            }
          })

          if (response && response.data && response.data.code === 0) {
            const userList = response.data.data.list || []
            if (userList.length > 0) {
              const userDetail = userList[0]
              this.profileForm = {
                id: userDetail.id,
                zhanghao: userDetail.zhanghao,
                nicheng: userDetail.nicheng || '',
                xingbie: userDetail.xingbie || '男',
                touxiang: userDetail.touxiang ? (userDetail.touxiang.substring(0, 4) === 'http' ? userDetail.touxiang : this.$base.url + userDetail.touxiang) : '',
                lianxidianhua: userDetail.lianxidianhua || '',
                chepaihao: userDetail.chepaihao || ''
              }
            }
          }
        }
      } catch (error) {
        console.error('加载用户信息失败:', error)
      }
    },

    // 选择头像
    selectAvatar(avatar) {
      this.profileForm.touxiang = avatar
      this.$message.success('头像选择成功')
    },

    // 删除头像
    removeAvatar() {
      this.profileForm.touxiang = ''
      this.$message.success('头像已移除')
    },

    // 头像加载错误处理
    handleAvatarError(event) {
      console.error('头像加载失败，路径:', this.profileForm.touxiang)
      // 隐藏加载失败的图片，避免显示破损图标
      if (event && event.target) {
        event.target.style.display = 'none'
      }
    },

    // 保存个人资料
    async handleProfileUpdate() {
      try {
        await this.$refs.profileFormRef.validate()

        this.profileLoading = true

        const userInfo = JSON.parse(localStorage.getItem('userInfo')) || {}
        const role = userInfo.role || '用户'
        let url = 'yonghu/update'
        let updateData = { ...this.profileForm }

        if (this.isAdmin) {
          // 管理员使用users表的接口，只提交users表有的字段
          url = 'users/update'
          updateData = {
            id: this.profileForm.id,
            username: this.profileForm.username,
            touxiang: this.profileForm.touxiang
          }
          
          // 如果用户输入了密码，则更新密码
          if (this.profileForm.password && this.profileForm.password.trim()) {
            updateData.password = this.profileForm.password
            // 更新本地存储中的密码
            userInfo.password = this.profileForm.password
          }
        } else {
          // 普通用户使用yonghu表的接口
          // 头像现在使用完整URL，不需要处理路径
          // if (updateData.touxiang && updateData.touxiang.startsWith(this.$base.url)) {
          //   updateData.touxiang = updateData.touxiang.replace(this.$base.url, '')
          // }
        }

        const response = await this.$http({
          url: url,
          method: 'post',
          data: updateData
        })

        if (response && response.data && response.data.code === 0) {
        this.$message.success('个人资料更新成功')
        this.showProfileDialog = false

        // 更新本地存储的用户信息
        if (!this.isAdmin) {
          userInfo.nicheng = this.profileForm.nicheng
        } else {
          // 更新本地存储中的用户名
          userInfo.username = this.profileForm.username
        }
        localStorage.setItem('userInfo', JSON.stringify(userInfo))

        // 重新加载用户信息
        await this.loadUserInfo()
        
        // 跳转到个人中心页面，显示更新后的头像
        setTimeout(() => {
          this.$router.push('/frontend/profile')
        }, 1000)
      } else {
          this.$message.error(response.data.msg || '个人资料更新失败')
        }
      } catch (error) {
        console.error('更新个人资料失败:', error)
        this.$message.error('更新个人资料失败，请稍后重试')
      } finally {
        this.profileLoading = false
      }
    },

    // 返回上一页
    goBack() {
      this.$router.back()
    },

    // 页面跳转
    navigateTo(path) {
      this.$router.push(path)
    },

    // 加载设置
    loadSettings() {
      const settings = JSON.parse(localStorage.getItem('userSettings') || '{}')
      this.notificationEnabled = settings.notificationEnabled !== false
      this.bookingReminderEnabled = settings.bookingReminderEnabled !== false
      this.profilePublic = settings.profilePublic === true
    },

    // 保存设置
    saveSettings() {
      const settings = {
        notificationEnabled: this.notificationEnabled,
        bookingReminderEnabled: this.bookingReminderEnabled,
        profilePublic: this.profilePublic
      }
      localStorage.setItem('userSettings', JSON.stringify(settings))
    },

    // 消息通知开关
    handleNotificationChange(value) {
      this.saveSettings()
      this.$message.success(value ? '已开启消息通知' : '已关闭消息通知')
    },

    // 预约提醒开关
    handleBookingReminderChange(value) {
      this.saveSettings()
      this.$message.success(value ? '已开启预约提醒' : '已关闭预约提醒')
    },

    // 个人信息公开开关
    handleProfilePublicChange(value) {
      this.saveSettings()
      this.$message.success(value ? '已公开个人信息' : '已隐藏个人信息')
    },

    // 修改密码
    handlePasswordChange() {
      this.$refs.passwordFormRef.validate(async (valid) => {
        if (!valid) return

        this.passwordLoading = true
        try {
          const userInfo = JSON.parse(localStorage.getItem('userInfo')) || {}
          const role = userInfo.role || '用户'
          const url = role === '管理员' ? 'users/updatePassword' : 'yonghu/updatePassword'

          const response = await this.$http({
            url: url,
            method: 'post',
            data: {
              oldPassword: this.passwordForm.oldPassword,
              newPassword: this.passwordForm.newPassword
            }
          })

          if (response && response.data && response.data.code === 0) {
            this.$message.success('密码修改成功，请重新登录')
            this.showPasswordDialog = false
            // 清除登录状态
            localStorage.removeItem('userInfo')
            localStorage.removeItem('Token')
            // 跳转到登录页
            setTimeout(() => {
              this.$router.push('/login')
            }, 1500)
          } else {
            this.$message.error(response?.data?.msg || '密码修改失败')
          }
        } catch (error) {
          console.error('修改密码失败:', error)
          this.$message.error('修改密码失败，请检查原密码是否正确')
        } finally {
          this.passwordLoading = false
        }
      })
    },

    // 退出登录
    handleLogout() {
      this.$confirm('确定要退出登录吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        localStorage.removeItem('userInfo')
        localStorage.removeItem('Token')
        this.$message.success('已退出登录')
        this.$router.push('/login')
      }).catch(() => {})
    }
  }
}
</script>

<style lang="scss" scoped>
.frontend-settings {
  min-height: 100vh;
  background-color: #f5f7fa;

  .top-nav {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 16px 24px;
    background: #2196F3;
    color: white;

    .back-button {
      display: flex;
      align-items: center;
      gap: 8px;
      cursor: pointer;
      font-size: 16px;
    }

    h1 {
      font-size: 18px;
      font-weight: 600;
      margin: 0;
    }

    .placeholder {
      width: 60px;
    }
  }

  .settings-list {
    padding: 16px;

    .settings-group {
      margin-bottom: 16px;
      background: white;
      border-radius: 12px;
      overflow: hidden;

      .group-title {
        padding: 12px 16px;
        font-size: 14px;
        color: #909399;
        background-color: #f5f7fa;
        font-weight: 500;
      }

      .settings-item {
        display: flex;
        justify-content: space-between;
        align-items: center;
        padding: 16px;
        border-bottom: 1px solid #ebeef5;
        cursor: pointer;
        transition: background-color 0.3s;

        &:last-child {
          border-bottom: none;
        }

        &:hover {
          background-color: #f5f7fa;
        }

        .item-left {
          display: flex;
          align-items: center;
          gap: 12px;
          font-size: 16px;
          color: #303133;

          .el-icon {
            font-size: 20px;
            color: #409EFF;
          }
        }

        .item-right {
          display: flex;
          align-items: center;
          color: #c0c4cc;
        }
      }

      .logout-item {
        justify-content: center;

        .item-left {
          color: #f56c6c;

          .el-icon {
            color: #f56c6c;
          }
        }
      }
    }
  }
}

.password-dialog {
  .el-form {
    padding: 20px 0;
  }
}

.profile-dialog {
  .el-form {
    padding: 20px 0;
  }

  .avatar-container {
    width: 100%;
  }

  .avatar-preview-container {
    width: 100px;
    height: 100px;
    border-radius: 50%;
    overflow: hidden;
    position: relative;
    border: 2px solid #409eff;
    box-shadow: 0 4px 12px rgba(64, 158, 255, 0.3);
    
    .avatar-preview {
      width: 100%;
      height: 100%;
      border-radius: 50%;
      object-fit: cover;
      display: block;
    }
    
    .avatar-remove {
      position: absolute;
      top: 0;
      right: 0;
      width: 30px;
      height: 30px;
      background: rgba(245, 108, 108, 0.8);
      border-radius: 50%;
      display: flex;
      align-items: center;
      justify-content: center;
      cursor: pointer;
      transition: all 0.3s ease;
      
      &:hover {
        background: rgba(245, 108, 108, 1);
        transform: scale(1.1);
      }
      
      .el-icon {
        color: white;
        font-size: 16px;
      }
    }
  }

  // 预设头像样式
  .preset-avatars {
    width: 100%;
    margin-top: 10px;
  }

  .avatar-grid {
    display: grid;
    grid-template-columns: repeat(3, 1fr);
    gap: 16px;
  }

  .avatar-item {
    width: 80px;
    height: 80px;
    border-radius: 50%;
    overflow: hidden;
    border: 2px solid #d9d9d9;
    cursor: pointer;
    transition: all 0.3s ease;
    
    &:hover {
      border-color: #409eff;
      transform: scale(1.05);
      box-shadow: 0 4px 12px rgba(64, 158, 255, 0.3);
    }
    
    img {
      width: 100%;
      height: 100%;
      object-fit: cover;
    }
  }
}
</style>