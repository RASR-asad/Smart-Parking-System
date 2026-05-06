<template>
  <div class="frontend-book">
    <div class="top-header">
      <div class="header-content">
        <div class="back-button" @click="goBack">
          <el-icon><ArrowLeft /></el-icon>
        </div>
        <h1>车位预约</h1>
      </div>
      <div class="header-mesh"></div>
    </div>
    
    <div class="book-content" v-if="!loading">
      <!-- 停车场卡片 -->
      <div class="parking-card">
        <div class="card-header">
          <h3>{{ parkingInfo.name }}</h3>
          <span class="price">¥{{ parkingInfo.price }}<small>/小时</small></span>
        </div>
        <div class="address-row">
          <el-icon><Location /></el-icon>
          <span>{{ parkingInfo.address }}</span>
        </div>
        <div class="status-row">
          <span class="status-badge" :class="{ full: parkingInfo.availableSpaces === 0 }">
            {{ parkingInfo.availableSpaces > 0 ? `空闲 ${parkingInfo.availableSpaces}` : '已满' }}
          </span>
        </div>
      </div>
      
      <!-- 预约表单 -->
      <div class="booking-form-card">
        <div class="form-header">填写信息</div>
        <el-form :model="bookingForm" :rules="rules" ref="bookingForm" label-position="top">
          <el-form-item label="预约日期" prop="bookingDate">
            <el-date-picker
              v-model="bookingForm.bookingDate"
              type="date"
              placeholder="选择日期"
              format="YYYY-MM-DD"
              value-format="YYYY-MM-DD"
              :disabled-date="disabledDate"
              class="full-width"
            />
          </el-form-item>
          
          <div class="form-row">
            <el-form-item label="开始时间" prop="startTime" class="half">
              <el-time-picker
                v-model="bookingForm.startTime"
                placeholder="00:00"
                format="HH:mm"
                value-format="HH:mm"
                class="full-width"
              />
            </el-form-item>
            
            <el-form-item label="结束时间" prop="endTime" class="half">
              <el-time-picker
                v-model="bookingForm.endTime"
                placeholder="00:00"
                format="HH:mm"
                value-format="HH:mm"
                class="full-width"
              />
            </el-form-item>
          </div>
          
          <el-form-item label="车牌号码" prop="carNumber">
            <el-input v-model="bookingForm.carNumber" placeholder="请输入车牌号" prefix-icon="el-icon-truck" />
          </el-form-item>
          
          <el-form-item label="联系电话" prop="contactPhone">
            <el-input v-model="bookingForm.contactPhone" placeholder="请输入手机号码" prefix-icon="el-icon-phone" />
          </el-form-item>
        </el-form>
      </div>
    </div>
    
    <div v-else class="loading-container">
      <el-skeleton :rows="10" animated />
    </div>
    
    <!-- 底部操作栏 -->
    <div class="bottom-action-bar">
      <div class="total-price">
        <span class="label">预计费用</span>
        <span class="value">¥{{ estimatedPrice }}</span>
      </div>
      <el-button type="primary" @click="submitBooking" class="submit-btn" :loading="submitting">
        确认预约
      </el-button>
    </div>
  </div>
</template>

<script>
import { ArrowLeft, Location } from '@element-plus/icons-vue';

export default {
  components: {
    ArrowLeft,
    Location
  },
  data() {
    return {
      loading: true,
      submitting: false,
      parkingId: null,
      userInfo: null,
      parkingInfo: {
        name: '',
        address: '',
        price: '',
        availableSpaces: 0
      },
      bookingForm: {
        bookingDate: '',
        startTime: '',
        endTime: '',
        carNumber: '',
        contactPhone: ''
      },
      rules: {
        bookingDate: [
          { required: true, message: '请选择预约日期', trigger: 'change' }
        ],
        startTime: [
          { required: true, message: '请选择开始时间', trigger: 'change' }
        ],
        endTime: [
          { required: true, message: '请选择结束时间', trigger: 'change' }
        ],
        carNumber: [
          { required: true, message: '请输入车牌号', trigger: 'blur' }
        ],
        contactPhone: [
          { required: true, message: '请输入手机号码', trigger: 'blur' },
          { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号码', trigger: 'blur' }
        ]
      }
    }
  },
  computed: {
    estimatedPrice() {
      if (!this.bookingForm.bookingDate || !this.bookingForm.startTime || !this.bookingForm.endTime) return 0;
      const start = new Date(`${this.bookingForm.bookingDate} ${this.bookingForm.startTime}`);
      const end = new Date(`${this.bookingForm.bookingDate} ${this.bookingForm.endTime}`);
      if (end <= start) return 0;
      
      const hours = Math.ceil((end - start) / (1000 * 60 * 60));
      return hours * parseInt(this.parkingInfo.price || 0);
    }
  },
  async mounted() {
    // 获取用户信息
    await this.getUserInfo()
    // 获取URL参数中的停车场ID
    this.parkingId = this.$route.query.parkingId
    this.getParkingInfo()
  },
  methods: {
    async getUserInfo() {
      // 从本地存储获取用户信息
      this.userInfo = JSON.parse(localStorage.getItem('userInfo')) || null
      
      // 如果用户信息中没有车牌或电话，尝试从后端 session 获取最新完整信息
      if (this.userInfo && (!this.userInfo.chepaihao || !this.userInfo.lianxidianhua)) {
        try {
          const response = await this.$http({
            url: `${this.$storage.get("sessionTable")}/session`,
            method: "get"
          });
          if (response && response.data && response.data.code === 0) {
            this.userInfo = { ...this.userInfo, ...response.data.data };
            // 同步更新本地缓存，防止下次还需要请求
            localStorage.setItem('userInfo', JSON.stringify(this.userInfo));
          }
        } catch (e) {
          console.error("获取用户完整信息失败:", e);
        }
      }

      // 预填手机号和车牌
      if (this.userInfo) {
        this.bookingForm.contactPhone = this.userInfo.lianxidianhua || '';
        this.bookingForm.carNumber = this.userInfo.chepaihao || '';
      }
    },
    goBack() {
      this.$router.back()
    },
    disabledDate(time) {
      // 禁用过去的日期
      return time.getTime() < Date.now() - 8.64e7
    },
    async getParkingInfo() {
      this.loading = true
      try {
        // 从后端获取停车场信息
        const response = await this.$http({
          url: `tingchechang/info/${this.parkingId}`,
          method: 'get'
        })
        
        if (response && response.data && response.data.code === 0) {
          const data = response.data.data
          this.parkingInfo = {
            name: data.chechangmingcheng,
            address: data.weizhi,
            price: data.xiaoshijiage, // 保持数字用于计算
            availableSpaces: data.kongcheweishu || data.cheweishuliang
          }
        } else {
          this.$message.error('获取停车场信息失败')
        }
      } catch (error) {
        console.error('获取停车场信息失败:', error)
        this.$message.error('获取停车场信息失败，请稍后重试')
      } finally {
        this.loading = false
      }
    },
    async submitBooking() {
      try {
        // 检查用户是否登录
        if (!this.userInfo) {
          this.$message.error('请先登录后再预约')
          this.$router.push('/login')
          return
        }
        
        // 表单验证
        await this.$refs.bookingForm.validate()
        
        this.submitting = true;
        
        // 计算预约时长（小时）
        const startTime = new Date(`${this.bookingForm.bookingDate} ${this.bookingForm.startTime}`)
        const endTime = new Date(`${this.bookingForm.bookingDate} ${this.bookingForm.endTime}`)
        
        if (endTime <= startTime) {
          this.$message.error('结束时间必须晚于开始时间');
          this.submitting = false;
          return;
        }
        
        const yuyueshizhang = Math.ceil((endTime - startTime) / (1000 * 60 * 60)) // 转换为小时
        
        // 提交预约
        const response = await this.$http({
          url: 'cheweiyuyue/save',
          method: 'post',
          data: {
            chechangbianhao: this.parkingId,
            chechangmingcheng: this.parkingInfo.name,
            weizhi: this.parkingInfo.address,
            xiaoshijiage: parseInt(this.parkingInfo.price),
            yuyueshijian: `${this.bookingForm.bookingDate} ${this.bookingForm.startTime}:00`,
            yuyueshizhang: yuyueshizhang,
            zongfeiyong: yuyueshizhang * parseInt(this.parkingInfo.price),
            zhanghao: this.userInfo.username,
            nicheng: this.userInfo.nicheng || this.userInfo.username,
            chepaihao: this.bookingForm.carNumber,
            ispay: '未支付'
          }
        })
        
        if (response && response.data && response.data.code === 0) {
          this.$message.success('预约成功')
          // 重新获取停车场信息以更新空车位数量
          await this.getParkingInfo()
          // 跳转到预约管理页面
          this.$router.push('/frontend/booking')
        } else {
          this.$message.error('预约失败，请稍后重试')
        }
      } catch (error) {
        if (error.message !== 'Validation failed') {
          console.error('提交预约失败:', error)
          this.$message.error('提交预约失败，请稍后重试')
        }
      } finally {
        this.submitting = false;
      }
    }
  }
}
</script>

<style lang="scss" scoped>
.frontend-book {
  min-height: 100vh;
  background-color: #f8fafc;
  padding-bottom: 100px;
  font-family: 'PingFang SC', 'Helvetica Neue', Helvetica, 'Hiragino Sans GB', 'Microsoft YaHei', Arial, sans-serif;
  
  .top-header {
    position: relative;
    background: linear-gradient(135deg, #0f172a 0%, #1e293b 100%);
    padding: 20px 24px 60px;
    border-radius: 0 0 30px 30px;
    overflow: hidden;
    color: white;
    box-shadow: 0 10px 30px rgba(15, 23, 42, 0.2);
    
    .header-mesh {
      position: absolute;
      top: 0; left: 0; right: 0; bottom: 0;
      background: radial-gradient(circle at 80% 20%, rgba(79, 70, 229, 0.4), transparent 40%),
                  radial-gradient(circle at 20% 80%, rgba(14, 165, 233, 0.4), transparent 40%);
      opacity: 0.6;
      pointer-events: none;
    }
    
    .header-content {
      position: relative;
      z-index: 2;
      display: flex;
      align-items: center;
      justify-content: center;
      
      .back-button {
        position: absolute;
        left: 0;
        width: 36px;
        height: 36px;
        background: rgba(255,255,255,0.2);
        border-radius: 12px;
        display: flex;
        align-items: center;
        justify-content: center;
        cursor: pointer;
        backdrop-filter: blur(5px);
        transition: all 0.3s;
        
        &:hover { background: rgba(255,255,255,0.3); }
        .el-icon { font-size: 20px; }
      }
      
      h1 {
        font-size: 18px;
        font-weight: 600;
        margin: 0;
        letter-spacing: 1px;
      }
    }
  }
  
  .book-content {
    padding: 0 20px;
    margin-top: -40px;
    position: relative;
    z-index: 5;
    display: flex;
    flex-direction: column;
    gap: 16px;
    
    .parking-card {
      background: white;
      border-radius: 16px;
      padding: 20px;
      box-shadow: 0 4px 15px rgba(0,0,0,0.05);
      
      .card-header {
        display: flex;
        justify-content: space-between;
        align-items: center;
        margin-bottom: 8px;
        
        h3 { font-size: 18px; font-weight: 700; color: #1e293b; margin: 0; }
        .price { color: #ef4444; font-size: 18px; font-weight: 700; small { font-size: 12px; color: #94a3b8; } }
      }
      
      .address-row {
        display: flex;
        align-items: center;
        gap: 6px;
        color: #64748b;
        font-size: 13px;
        margin-bottom: 16px;
      }
      
      .status-badge {
        background: #ecfdf5;
        color: #10b981;
        padding: 4px 10px;
        border-radius: 6px;
        font-size: 12px;
        font-weight: 500;
        
        &.full { background: #fef2f2; color: #ef4444; }
      }
    }
    
    .booking-form-card {
      background: white;
      border-radius: 16px;
      padding: 20px;
      box-shadow: 0 4px 15px rgba(0,0,0,0.05);
      
      .form-header {
        font-size: 15px;
        font-weight: 600;
        color: #1e293b;
        margin-bottom: 20px;
        border-left: 4px solid #4f46e5;
        padding-left: 10px;
      }
      
      .full-width { width: 100%; }
      
      .form-row {
        display: flex;
        gap: 16px;
        .half { flex: 1; }
      }
      
      :deep(.el-form-item__label) {
        padding-bottom: 4px;
        font-size: 13px;
        color: #64748b;
      }
      
      :deep(.el-input__wrapper) {
        box-shadow: none;
        background: #f8fafc;
        border: 1px solid #e2e8f0;
        border-radius: 8px;
        padding: 4px 12px;
        
        &.is-focus {
          border-color: #4f46e5;
          box-shadow: 0 0 0 1px #4f46e5;
        }
      }
    }
  }
  
  .bottom-action-bar {
    position: fixed;
    bottom: 0; left: 0; right: 0;
    background: white;
    padding: 16px 24px;
    box-shadow: 0 -4px 20px rgba(0,0,0,0.05);
    display: flex;
    justify-content: space-between;
    align-items: center;
    z-index: 100;
    
    .total-price {
      display: flex;
      flex-direction: column;
      
      .label { font-size: 11px; color: #94a3b8; }
      .value { color: #ef4444; font-size: 22px; font-weight: 700; }
    }
    
    .submit-btn {
      background: linear-gradient(135deg, #4f46e5 0%, #0ea5e9 100%);
      border: none;
      height: 44px;
      padding: 0 40px;
      border-radius: 22px;
      font-size: 16px;
      font-weight: 600;
      box-shadow: 0 4px 15px rgba(79, 70, 229, 0.3);
      
      &:hover { transform: translateY(-2px); }
    }
  }
  
  .loading-container {
    padding: 20px;
    margin-top: 100px;
  }
}
</style>