<template>
  <div class="frontend-booking">
    <div class="top-header">
      <div class="header-content">
        <div class="back-button" @click="goBack">
          <el-icon><ArrowLeft /></el-icon>
        </div>
        <h1>我的预约</h1>
      </div>
      <div class="header-mesh"></div>
    </div>
    
    <div class="booking-content" v-if="!loading">
      <!-- 状态筛选 -->
      <div class="filter-tabs">
        <div 
          class="tab-item" 
          v-for="status in statusList" 
          :key="status.value"
          :class="{ active: activeStatus === status.value }"
          @click="handleStatusChange(status.value)"
        >
          {{ status.label }}
        </div>
      </div>
      
      <!-- 预约列表 -->
      <div class="booking-list">
        <div v-if="filteredBookings.length === 0" class="empty-list">
          <el-empty description="暂无预约记录" />
        </div>
        
        <div 
          v-else 
          class="booking-card" 
          v-for="(item, index) in filteredBookings" 
          :key="index"
          @click="viewDetail(item.id)"
        >
          <div class="card-header">
            <span class="parking-name">{{ item.chechangmingcheng }}</span>
            <span class="status-tag" :class="getStatusClass(item.yuyuezhuangtai)">
              {{ item.yuyuezhuangtai }}
            </span>
          </div>
          
          <div class="card-body">
            <div class="info-row">
              <el-icon><Calendar /></el-icon>
              <span>{{ formatTime(item.yuyueshijian) }}</span>
            </div>
            <div class="info-row">
              <el-icon><Timer /></el-icon>
              <span>{{ item.yuyueshizhang }}小时</span>
            </div>
            <div class="info-row">
              <el-icon><Money /></el-icon>
              <span class="price">¥{{ item.zongfeiyong }}</span>
            </div>
          </div>
          
          <div class="card-footer" v-if="item.yuyuezhuangtai === '正常'">
            <div class="button-group">
              <el-button type="danger" size="small" round plain @click.stop="cancelBooking(item)">取消预约</el-button>
            </div>
          </div>
        </div>
      </div>
    </div>
    
    <div v-else class="loading-container">
      <el-skeleton :rows="10" animated />
    </div>
  </div>
</template>

<script>
import { ArrowLeft, Calendar, Money, Timer } from '@element-plus/icons-vue';

export default {
  components: {
    ArrowLeft,
    Calendar,
    Timer,
    Money
  },
  data() {
    return {
      loading: true,
      activeStatus: '',
      statusList: [
        { label: '全部', value: '' },
        { label: '预约中', value: '正常' },
        { label: '已取消', value: '已取消' }
      ],
      bookingList: []
    }
  },
  computed: {
    filteredBookings() {
      if (!this.activeStatus) return this.bookingList;
      return this.bookingList.filter(item => item.yuyuezhuangtai === this.activeStatus);
    }
  },
  mounted() {
    this.getBookingList()
  },
  methods: {
    goBack() {
      this.$router.back()
    },
    handleStatusChange(status) {
      this.activeStatus = status;
    },
    getStatusClass(status) {
      if (status === '正常') return 'success';
      if (status === '已取消') return 'info';
      return 'warning';
    },
    formatTime(time) {
      return time ? time.substring(0, 16) : '';
    },
    async getBookingList() {
      this.loading = true
      try {
        const userInfo = JSON.parse(localStorage.getItem('userInfo'))
        if (!userInfo) {
          this.$router.push('/login')
          return
        }
        
        const response = await this.$http({
          url: 'cheweiyuyue/list',
          method: 'get',
          params: {
            zhanghao: userInfo.username,
            sort: 'addtime',
            order: 'desc'
          }
        })
        
        if (response && response.data && response.data.code === 0) {
          this.bookingList = response.data.data.list || []
        }
      } catch (error) {
        console.error('获取预约列表失败:', error)
      } finally {
        this.loading = false
      }
    },
    viewDetail(id) {
      this.$router.push(`/frontend/booking-detail?id=${id}`)
    },
    cancelBooking(item) {
      this.$confirm('确定要取消该预约吗？取消后不可恢复。', '取消确认', {
        confirmButtonText: '确定取消',
        cancelButtonText: '暂不取消',
        type: 'warning'
      }).then(async () => {
        try {
          const response = await this.$http({
            url: 'cheweiyuyue/cancel',
            method: 'post',
            data: [item.id]
          })
          
          if (response && response.data && response.data.code === 0) {
            this.$message.success('预约已取消')
            this.getBookingList()
          } else {
            this.$message.error('取消失败: ' + response.data.msg)
          }
        } catch (error) {
          console.error('取消预约出错:', error)
          this.$message.error('系统错误，请稍后重试')
        }
      }).catch(() => {})
    }
  }
}
</script>

<style lang="scss" scoped>
.frontend-booking {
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
    
    .filter-tabs {
      display: flex;
      background: white;
      padding: 6px;
      border-radius: 12px;
      margin-bottom: 20px;
      box-shadow: 0 4px 15px rgba(0,0,0,0.05);
      
      .tab-item {
        flex: 1;
        text-align: center;
        padding: 8px 0;
        font-size: 13px;
        color: #64748b;
        border-radius: 8px;
        cursor: pointer;
        transition: all 0.3s;
        
        &.active {
          background: #eff6ff;
          color: #4f46e5;
          font-weight: 600;
        }
      }
    }
    
    .booking-list {
      display: flex;
      flex-direction: column;
      gap: 16px;
      
      .booking-card {
        background: white;
        border-radius: 16px;
        padding: 16px;
        box-shadow: 0 4px 15px rgba(0,0,0,0.05);
        cursor: pointer;
        transition: all 0.3s;
        
        &:hover {
          transform: translateY(-2px);
          box-shadow: 0 8px 25px rgba(0,0,0,0.08);
        }
        
        .card-header {
          display: flex;
          justify-content: space-between;
          align-items: center;
          margin-bottom: 12px;
          padding-bottom: 12px;
          border-bottom: 1px dashed #f1f5f9;
          
          .parking-name {
            font-size: 16px;
            font-weight: 600;
            color: #1e293b;
          }
          
          .status-tag {
            font-size: 11px;
            padding: 2px 8px;
            border-radius: 4px;
            
            &.success { background: #ecfdf5; color: #10b981; }
            &.warning { background: #fff7ed; color: #f97316; }
            &.info { background: #f1f5f9; color: #94a3b8; }
          }
        }
        
        .card-body {
          display: flex;
          flex-direction: column;
          gap: 8px;
          
          .info-row {
            display: flex;
            align-items: center;
            gap: 8px;
            font-size: 13px;
            color: #64748b;
            
            .price { color: #ef4444; font-weight: 600; font-size: 15px; }
          }
        }
        
        .card-footer {
            margin-top: 16px;
            padding-top: 12px;
            border-top: 1px solid #f1f5f9;
            display: flex;
            justify-content: space-between;
            align-items: center;
            
            .countdown {
              font-size: 12px;
              color: #ef4444;
            }
            
            .button-group {
              display: flex;
              gap: 8px;
            }
          }
      }
    }
  }
  
  .loading-container {
    padding: 20px;
    margin-top: 100px;
  }
  
  .empty-list {
    padding: 60px 0;
  }
}
</style>