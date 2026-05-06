<template>
  <div class="frontend-booking-detail">
    <div class="top-header">
      <div class="header-content">
        <div class="back-button" @click="goBack">
          <el-icon><ArrowLeft /></el-icon>
        </div>
        <h1>预约详情</h1>
      </div>
      <div class="header-mesh"></div>
    </div>
    
    <div class="booking-content" v-if="!loading">
      <!-- 状态卡片 -->
      <div class="status-card">
        <div class="status-icon" :class="getStatusClass(bookingInfo.status)">
          <el-icon v-if="bookingInfo.status === '已确认'"><Select /></el-icon>
          <el-icon v-else-if="bookingInfo.status === '待确认'"><Timer /></el-icon>
          <el-icon v-else><Close /></el-icon>
        </div>
        <h2>{{ bookingInfo.status }}</h2>
        <p class="status-desc">{{ getStatusDesc(bookingInfo.status) }}</p>
      </div>
      
      <!-- 预约信息 -->
      <div class="info-card">
        <div class="card-header">预约信息</div>
        <div class="info-list">
          <div class="info-row">
            <span class="label">预约时间</span>
            <span class="value">{{ bookingInfo.date }} {{ bookingInfo.time }}</span>
          </div>
          <div class="info-row">
            <span class="label">车牌号码</span>
            <span class="value highlight">{{ bookingInfo.carNumber }}</span>
          </div>
          <div class="info-row">
            <span class="label">预约时长</span>
            <span class="value">{{ bookingInfo.duration }}小时</span>
          </div>
          <div class="info-row">
            <span class="label">总费用</span>
            <span class="value price">¥{{ bookingInfo.totalPrice }}</span>
          </div>
        </div>
      </div>
      
      <!-- 停车场信息 -->
      <div class="info-card">
        <div class="card-header">停车场信息</div>
        <div class="parking-preview">
          <div class="parking-icon">
            <el-icon><Location /></el-icon>
          </div>
          <div class="parking-details">
            <h3>{{ bookingInfo.parkingName }}</h3>
            <p>{{ bookingInfo.parkingAddress }}</p>
          </div>
        </div>
      </div>
      
      <!-- 操作按钮 -->
      <div class="action-area">
        <el-button 
          v-if="bookingInfo.status === '已取消'" 
          type="info" 
          plain 
          class="action-btn" 
          @click="deleteBooking"
        >
          删除记录
        </el-button>
      </div>
    </div>
    
    <div v-else class="loading-container">
      <el-skeleton :rows="10" animated />
    </div>
  </div>
</template>

<script>
import {
    ArrowLeft,
    Bell,
    Calendar,
    Close,
    InfoFilled,
    Location,
    Money,
    Position,
    PriceTag,
    Select,
    Timer,
    User
} from '@element-plus/icons-vue';

export default {
  components: {
    ArrowLeft,
    Calendar,
    Timer,
    Position,
    InfoFilled,
    Money,
    User,
    Bell,
    Location,
    PriceTag,
    Select,
    Close
  },
  data() {
    return {
      loading: true,
      bookingId: null,
      bookingInfo: {
        date: '',
        time: '',
        parkingName: '',
        parkingAddress: '',
        carNumber: '',
        duration: 0,
        totalPrice: 0,
        pricePerHour: 0,
        username: '',
        status: ''
      }
    }
  },
  mounted() {
    // 获取URL参数中的预约ID
    this.bookingId = this.$route.query.id || this.$route.query.bookingId
    if (this.bookingId) {
      this.getBookingDetail()
    } else {
      this.$message.error('参数错误')
      this.goBack()
    }
  },
  methods: {
    goBack() {
      this.$router.back()
    },
    getStatusClass(status) {
      if (status === '正常') return 'success';
      if (status === '已取消') return 'info';
      return 'warning';
    },
    getStatusDesc(status) {
      if (status === '正常') return '您的预约已确认，请准时入场';
      return '该预约已取消';
    },
    async getBookingDetail() {
      this.loading = true
      try {
        // 从后端获取预约详情
        const response = await this.$http({
          url: `cheweiyuyue/info/${this.bookingId}`,
          method: 'get'
        })
        
        if (response && response.data && response.data.code === 0) {
          const data = response.data.data
          
          // 处理日期和时间
          const bookingTime = new Date(data.yuyueshijian)
          const date = bookingTime.toISOString().split('T')[0]
          const time = bookingTime.toTimeString().substring(0, 5)
          
          this.bookingInfo = {
            date: date,
            time: time,
            parkingName: data.chechangmingcheng,
            parkingAddress: data.weizhi,
            carNumber: data.chepaihao,
            duration: data.yuyueshizhang,
            totalPrice: data.zongfeiyong,
            pricePerHour: data.xiaoshijiage,
            username: data.zhanghao,
            status: data.yuyuezhuangtai
          }
        } else {
          this.$message.error('获取预约详情失败')
        }
      } catch (error) {
        console.error('获取预约详情失败:', error)
        this.$message.error('获取预约详情失败，请稍后重试')
      } finally {
        this.loading = false
      }
    },
    async cancelBooking() {
      try {
        const response = await this.$http({
          url: `cheweiyuyue/delete`, // 注意：这里通常应该是 update 状态，但如果后端逻辑是直接删除或有特定cancel接口需调整
          method: 'post',
          data: [this.bookingId]
        })
        
        // 如果后端支持软删除/取消状态更新，建议使用 update 接口
        // 这里假设直接删除或后端有处理
        
        if (response && response.data && response.data.code === 0) {
          this.$message.success('预约已取消')
          this.goBack()
        } else {
          this.$message.error('取消预约失败')
        }
      } catch (error) {
        console.error('取消预约失败:', error)
      }
    },
    async deleteBooking() {
      try {
        const response = await this.$http({
          url: `cheweiyuyue/delete`,
          method: 'post',
          data: [this.bookingId]
        })
        
        if (response && response.data && response.data.code === 0) {
          this.$message.success('删除成功')
          this.goBack()
        } else {
          this.$message.error('删除失败')
        }
      } catch (error) {
        console.error('删除失败:', error)
      }
    }
  }
}
</script>

<style lang="scss" scoped>
.frontend-booking-detail {
  min-height: 100vh;
  background-color: #f8fafc;
  padding-bottom: 40px;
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
  
  .booking-content {
    padding: 0 20px;
    margin-top: -40px;
    position: relative;
    z-index: 5;
    display: flex;
    flex-direction: column;
    gap: 16px;
    
    .status-card {
      background: white;
      border-radius: 20px;
      padding: 24px;
      text-align: center;
      box-shadow: 0 10px 30px rgba(0,0,0,0.08);
      display: flex;
      flex-direction: column;
      align-items: center;
      
      .status-icon {
        width: 60px; height: 60px;
        border-radius: 50%;
        display: flex; align-items: center; justify-content: center;
        font-size: 30px;
        margin-bottom: 12px;
        
        &.success { background: #ecfdf5; color: #10b981; }
        &.warning { background: #fff7ed; color: #f97316; }
        &.info { background: #f1f5f9; color: #94a3b8; }
      }
      
      h2 {
        font-size: 20px;
        font-weight: 700;
        color: #1e293b;
        margin: 0 0 4px;
      }
      
      .status-desc {
        font-size: 13px;
        color: #64748b;
        margin: 0;
      }
    }
    
    .info-card {
      background: white;
      border-radius: 16px;
      padding: 20px;
      box-shadow: 0 4px 15px rgba(0,0,0,0.05);
      
      .card-header {
        font-size: 15px;
        font-weight: 600;
        color: #1e293b;
        margin-bottom: 16px;
        border-left: 4px solid #4f46e5;
        padding-left: 10px;
      }
      
      .info-list {
        .info-row {
          display: flex;
          justify-content: space-between;
          padding: 12px 0;
          border-bottom: 1px dashed #f1f5f9;
          font-size: 14px;
          
          &:last-child { border-bottom: none; padding-bottom: 0; }
          
          .label { color: #64748b; }
          .value { 
            color: #334155; font-weight: 500;
            &.highlight { color: #4f46e5; }
            &.price { color: #ef4444; font-size: 16px; font-weight: 700; }
          }
        }
      }
      
      .parking-preview {
        display: flex;
        gap: 16px;
        align-items: center;
        background: #f8fafc;
        padding: 16px;
        border-radius: 12px;
        
        .parking-icon {
          width: 48px; height: 48px;
          background: white;
          border-radius: 12px;
          display: flex; align-items: center; justify-content: center;
          font-size: 24px;
          color: #4f46e5;
          box-shadow: 0 2px 8px rgba(0,0,0,0.05);
        }
        
        .parking-details {
          flex: 1;
          h3 { font-size: 15px; font-weight: 600; color: #1e293b; margin: 0 0 4px; }
          p { font-size: 12px; color: #64748b; margin: 0; line-height: 1.4; }
        }
      }
    }
    
    .action-area {
      margin-top: 10px;
      
      .action-btn {
        width: 100%;
        height: 44px;
        border-radius: 12px;
        font-weight: 600;
      }
    }
  }
  
  .loading-container {
    padding: 20px;
    margin-top: 100px;
  }
}
</style>