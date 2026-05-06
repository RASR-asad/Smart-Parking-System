<template>
  <div class="frontend-parking-detail">
    <!-- 顶部导航 -->
    <div class="top-header">
      <div class="header-content">
        <div class="back-button" @click="goBack">
          <el-icon><ArrowLeft /></el-icon>
        </div>
        <h1>停车场详情</h1>
      </div>
      <div class="header-mesh"></div>
    </div>
    
    <div class="detail-content" v-if="!loading">
      <!-- 停车场图片 -->
      <div class="parking-image-wrapper">
        <img :src="parkingInfo.image" :alt="parkingInfo.name" class="main-image"/>
        <div class="image-overlay">
          <div class="status-badge">
             {{ parkingInfo.availableSpaces > 0 ? `空闲 ${parkingInfo.availableSpaces}` : '已满' }}
          </div>
        </div>
      </div>
      
      <!-- 停车场基本信息 -->
      <div class="info-card main-info">
        <div class="title-row">
          <h3>{{ parkingInfo.name }}</h3>
          <span class="price">¥{{ parkingInfo.price }}<small>/小时</small></span>
        </div>
        <div class="address-row">
          <el-icon><Location /></el-icon>
          <span>{{ parkingInfo.address }}</span>
        </div>
        
        <div class="stats-grid">
          <div class="stat-item">
            <div class="label">空车位</div>
            <div class="value highlight">{{ parkingInfo.availableSpaces }}</div>
          </div>
          <div class="stat-item">
            <div class="label">评分</div>
            <div class="value">{{ parkingInfo.rating || '暂无' }}</div>
          </div>
          <div class="stat-item">
            <div class="label">类型</div>
            <div class="value">{{ parkingInfo.parkingType || '标准' }}</div>
          </div>
        </div>
      </div>
      
      <!-- 停车场设施 -->
      <div class="info-card">
        <div class="card-header">
          <h3>配套设施</h3>
        </div>
        <div class="facilities-grid">
          <div class="facility-item" v-for="(facility, index) in facilities" :key="index">
            <div class="icon-box">
              <el-icon :class="facility.icon"><component :is="getFacilityIcon(facility.icon)" /></el-icon>
            </div>
            <span class="name">{{ facility.name }}</span>
          </div>
        </div>
      </div>
      
      <!-- 停车场详情 -->
      <div class="info-card">
        <div class="card-header">
          <h3>详细信息</h3>
        </div>
        <div class="detail-list">
          <div class="detail-row">
            <span class="label">营业时间</span>
            <span class="value">{{ parkingInfo.businessHours }}</span>
          </div>
          <div class="detail-row">
            <span class="label">支付方式</span>
            <span class="value">{{ parkingInfo.paymentMethods }}</span>
          </div>
          <div class="detail-row">
            <span class="label">联系电话</span>
            <span class="value">{{ parkingInfo.contactPhone }}</span>
          </div>
          <div class="description-text">
            <p>{{ parkingInfo.description }}</p>
          </div>
        </div>
      </div>
      
      <!-- 停车场评价 -->
      <div class="info-card reviews-section">
        <div class="card-header">
          <h3>用户评价</h3>
          <span class="review-count">({{ reviews.length }})</span>
        </div>
        
        <div class="reviews-list">
          <div v-if="reviews.length === 0" class="empty-reviews">
            <el-empty description="暂无评价" :image-size="80" />
          </div>
          
          <div class="review-item" v-for="(review, index) in reviews" :key="index">
            <div class="review-header">
              <div class="user-info">
                <div class="avatar">
                  <img v-if="review.userAvatar" :src="review.userAvatar" @error="handleAvatarError">
                  <span v-else>{{ review.userName.charAt(0) }}</span>
                </div>
                <div class="meta">
                  <span class="name">{{ review.userName }}</span>
                  <span class="time">{{ review.reviewTime }}</span>
                </div>
              </div>
              <el-button 
                v-if="canDeleteReview(review)" 
                type="danger" 
                link
                size="small" 
                @click="deleteReview(review)"
              >
                删除
              </el-button>
            </div>
            <div class="review-content">{{ review.content }}</div>
          </div>
        </div>
        
        <div class="add-review-box">
          <h4>发表评价</h4>
          <el-form :model="reviewForm" :rules="reviewRules" ref="reviewForm">
            <el-form-item prop="content">
              <el-input 
                v-model="reviewForm.content" 
                type="textarea" 
                placeholder="分享您的停车体验..." 
                :rows="3"
                resize="none"
              />
            </el-form-item>
            <el-button type="primary" @click="submitReview" class="submit-btn" :loading="submitting">
              提交评价
            </el-button>
          </el-form>
        </div>
      </div>
    </div>
    
    <div v-else class="loading-container">
      <el-skeleton :rows="10" animated />
    </div>
    
    <!-- 底部固定按钮 -->
    <div class="bottom-action-bar">
      <div class="price-info">
        <span class="label">总价</span>
        <span class="price">¥{{ parkingInfo.price }}<small>/小时</small></span>
      </div>
      <el-button type="primary" class="book-btn" @click="bookParking">
        立即预约
      </el-button>
    </div>
  </div>
</template>

<script>
import { ArrowLeft, Bicycle, Clock, Lightning, Location, Money, Star, Top, User, Van, VideoCamera, View } from '@element-plus/icons-vue';

export default {
  components: {
    ArrowLeft, Money, Star, View, Location, Van, Clock, VideoCamera, Lightning, Bicycle, Top, User
  },
  data() {
    return {
      loading: true,
      submitting: false,
      parkingId: null,
      parkingInfo: {
        name: '',
        address: '',
        price: '',
        rating: '0',
        availableSpaces: 0,
        image: '',
        description: '',
        parkingType: '',
        businessHours: '',
        paymentMethods: '',
        contactPhone: ''
      },
      facilities: [
        { name: '24小时开放', icon: 'Clock', description: '全天候为您提供服务' },
        { name: '监控覆盖', icon: 'VideoCamera', description: '全方位安全监控' },
        { name: '充电桩', icon: 'Lightning', description: '支持新能源汽车充电' },
        { name: '洗车服务', icon: 'Van', description: '专业洗车服务' },
        { name: '电梯直达', icon: 'Top', description: '便捷的电梯通道' },
        { name: '残疾人车位', icon: 'User', description: '无障碍停车位' }
      ],
      reviews: [
        {
          userName: '张三',
          reviewTime: '2026-03-01',
          rating: 5,
          content: '停车场环境很好，车位充足，价格合理，非常推荐！'
        },
        {
          userName: '李四',
          reviewTime: '2026-02-28',
          rating: 4,
          content: '位置很方便，就是高峰期有点拥挤，总体来说不错。'
        }
      ],
      reviewForm: {
        rating: 5, // 默认给5分，后端可能需要这个字段
        content: ''
      },
      reviewRules: {
        content: [
          { required: true, message: '请输入评价内容', trigger: 'blur' },
          { min: 10, message: '评价内容至少10个字符', trigger: 'blur' }
        ]
      }
    }
  },
  mounted() {
    // 获取URL参数中的停车场ID
    this.parkingId = this.$route.query.parkingId
    this.getParkingInfo()
  },
  methods: {
    getFacilityIcon(iconName) {
      return iconName;
    },
    goBack() {
      this.$router.back()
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
          // 处理图片路径
          let image = data.tupian ? (data.tupian.substring(0, 4) === 'http' ? data.tupian.split(',')[0] : this.$base.url + data.tupian.split(',')[0]) : 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=modern%20parking%20lot&image_size=landscape_16_9'
          
          this.parkingInfo = {
            name: data.chechangmingcheng,
            address: data.weizhi,
            price: data.xiaoshijiage + '元',
            rating: 0, // 初始评分为0，后续从评价数据计算
            availableSpaces: data.kongcheweishu || data.cheweishuliang,
            image: image,
            description: data.miaoshu || '本停车场位于交通便利的地段，提供优质的停车服务。停车场设施齐全，环境整洁，配备专业安保人员24小时值班，确保您的爱车安全。',
            parkingType: data.chechangleixing || '地上',
            businessHours: '00:00-24:00',
            paymentMethods: '微信支付、支付宝、现金',
            contactPhone: '400-123-4567'
          }
          
          // 获取停车场评价
          await this.getReviews()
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
    async getReviews() {
      try {
        // 从后端获取评价数据
        const response = await this.$http({
          url: `pingjia/bychechang/${this.parkingId}`,
          method: 'get'
        })
        
        console.log('评价响应:', response)
        
        if (response && response.data && response.data.code === 0) {
          const reviewList = response.data.data
          
          // 为每个评价获取用户头像
          this.reviews = await Promise.all(reviewList.map(async (item) => {
            let userAvatar = ''
            try {
              // 根据用户账号获取用户信息，包括头像
              const userResponse = await this.$http({
                url: 'yonghu/list',
                method: 'get',
                params: {
                  zhanghao: item.zhanghao
                }
              })
              
              if (userResponse && userResponse.data && userResponse.data.code === 0) {
                const userList = userResponse.data.data.list || []
                if (userList.length > 0) {
                  const userDetail = userList[0]
                  if (userDetail.touxiang) {
                    userAvatar = userDetail.touxiang.startsWith('http') ? userDetail.touxiang : `${this.$base.url}${userDetail.touxiang}`
                  }
                }
              }
            } catch (error) {
              console.error('获取用户头像失败:', error)
            }
            
            return {
              id: item.id,
              userName: item.nicheng,
              reviewTime: item.pingjiashijian ? new Date(item.pingjiashijian).toISOString().split('T')[0] : new Date(item.addtime).toISOString().split('T')[0],
              rating: item.pingfen,
              content: item.neirong,
              userAvatar: userAvatar
            }
          }))
          
          // 计算平均评分
          if (this.reviews.length > 0) {
            const totalRating = this.reviews.reduce((sum, review) => sum + review.rating, 0)
            this.parkingInfo.rating = (totalRating / this.reviews.length).toFixed(1)
          } else {
            this.parkingInfo.rating = '4.5' // 默认评分
          }
        }
      } catch (error) {
        console.error('获取评价失败:', error)
      }
    },
    bookParking() {
      // 跳转到预约页面
      this.$router.push(`/frontend/book?parkingId=${this.parkingId}`)
    },
    async submitReview() {
      try {
        // 表单验证
        await this.$refs.reviewForm.validate()
        
        // 获取用户信息
        const userInfo = JSON.parse(localStorage.getItem('userInfo')) || null
        if (!userInfo) {
          this.$message.error('请先登录后再评价')
          this.$router.push('/login')
          return
        }
        
        // 提交评价到后端
        const response = await this.$http({
          url: 'pingjia/add',
          method: 'post',
          data: {
            chechangid: this.parkingId,
            zhanghao: userInfo.username,
            nicheng: userInfo.nicheng || userInfo.username,
            pingfen: this.reviewForm.rating,
            neirong: this.reviewForm.content
          }
        })
        
        if (response && response.data && response.data.code === 0) {
          this.$message.success('评价提交成功')
          // 重置表单
          this.$refs.reviewForm.resetFields()
          // 重新获取评价列表
          await this.getReviews()
        } else {
          // 优先显示后端返回的错误信息（如敏感词提示）
          this.$message.error(response.data.msg || '评价提交失败，请稍后重试')
        }
      } catch (error) {
        if (error.message !== 'Validation failed') {
          console.error('提交评价失败:', error)
          // 尝试获取后端返回的错误信息
          const errorMsg = error.response && error.response.data && error.response.data.msg 
            ? error.response.data.msg 
            : '提交评价失败，请稍后重试';
          this.$message.error(errorMsg)
        }
      }
    },
    // 判断当前用户是否可以删除该评论
    canDeleteReview(review) {
      const userInfo = JSON.parse(localStorage.getItem('userInfo')) || null
      if (!userInfo) {
        return false
      }
      // 管理员可以删除所有评论，普通用户只能删除自己的评论
      return userInfo.role === '管理员' || review.userName === userInfo.nicheng || review.userName === userInfo.username
    },
    // 删除评论
    async deleteReview(review) {
      try {
        await this.$confirm('确定要删除这条评价吗？', '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        })
        
        const response = await this.$http({
          url: 'pingjia/delete',
          method: 'post',
          data: [review.id]
        })
        
        if (response && response.data && response.data.code === 0) {
          this.$message.success('删除成功')
          // 重新获取评价列表
          await this.getReviews()
        } else {
          this.$message.error(response.data.msg || '删除失败，请稍后重试')
        }
      } catch (error) {
        if (error !== 'cancel') {
          console.error('删除评价失败:', error)
          this.$message.error('删除失败，请稍后重试')
        }
      }
    },
    // 处理头像加载失败
    handleAvatarError(event) {
      // 头像加载失败时，清空头像路径，显示默认字母
      event.target.style.display = 'none'
    }
  }
}
</script>

<style lang="scss" scoped>
.frontend-parking-detail {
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
  
  .detail-content {
    padding: 0 20px;
    margin-top: -40px;
    position: relative;
    z-index: 5;
    display: flex;
    flex-direction: column;
    gap: 16px;
    
    .parking-image-wrapper {
      border-radius: 20px;
      overflow: hidden;
      box-shadow: 0 8px 25px rgba(0,0,0,0.1);
      position: relative;
      height: 220px;
      
      .main-image { width: 100%; height: 100%; object-fit: cover; }
      
      .image-overlay {
        position: absolute;
        top: 0; left: 0; right: 0; bottom: 0;
        background: linear-gradient(to bottom, rgba(0,0,0,0.2), transparent, rgba(0,0,0,0.6));
        pointer-events: none;
        
        .status-badge {
          position: absolute;
          top: 12px; right: 12px;
          background: rgba(16, 185, 129, 0.9);
          color: white;
          padding: 4px 10px;
          border-radius: 20px;
          font-size: 12px;
          backdrop-filter: blur(4px);
          font-weight: 500;
        }
      }
    }
    
    .info-card {
      background: white;
      border-radius: 16px;
      padding: 20px;
      box-shadow: 0 4px 15px rgba(0,0,0,0.05);
      
      &.main-info {
        padding-bottom: 24px;
        
        .title-row {
          display: flex;
          justify-content: space-between;
          align-items: flex-start;
          margin-bottom: 8px;
          
          h3 { font-size: 20px; font-weight: 700; color: #1e293b; margin: 0; }
          .price { color: #ef4444; font-size: 20px; font-weight: 700; small { font-size: 12px; color: #94a3b8; } }
        }
        
        .address-row {
          display: flex;
          align-items: center;
          gap: 6px;
          color: #64748b;
          font-size: 13px;
          margin-bottom: 20px;
        }
        
        .stats-grid {
          display: grid;
          grid-template-columns: repeat(3, 1fr);
          gap: 12px;
          
          .stat-item {
            background: #f8fafc;
            border-radius: 12px;
            padding: 12px;
            text-align: center;
            
            .label { font-size: 12px; color: #94a3b8; margin-bottom: 4px; }
            .value { 
              font-size: 16px; font-weight: 600; color: #1e293b;
              &.highlight { color: #4f46e5; }
            }
          }
        }
      }
      
      .card-header {
        display: flex;
        justify-content: space-between;
        align-items: center;
        margin-bottom: 16px;
        padding-bottom: 12px;
        border-bottom: 1px solid #f1f5f9;
        
        h3 { font-size: 16px; font-weight: 600; color: #1e293b; margin: 0; }
        .review-count { font-size: 14px; color: #94a3b8; }
      }
      
      /* 设施 */
      .facilities-grid {
        display: grid;
        grid-template-columns: repeat(4, 1fr);
        gap: 16px;
        
        .facility-item {
          display: flex;
          flex-direction: column;
          align-items: center;
          gap: 8px;
          
          .icon-box {
            width: 40px; height: 40px;
            background: #f0f9ff;
            color: #0ea5e9;
            border-radius: 12px;
            display: flex; align-items: center; justify-content: center;
            font-size: 20px;
          }
          
          .name { font-size: 11px; color: #64748b; text-align: center; }
        }
      }
      
      /* 详情列表 */
      .detail-list {
        .detail-row {
          display: flex;
          justify-content: space-between;
          padding: 10px 0;
          border-bottom: 1px dashed #e2e8f0;
          font-size: 14px;
          
          &:last-child { border-bottom: none; }
          
          .label { color: #94a3b8; }
          .value { color: #334155; font-weight: 500; }
        }
        
        .description-text {
          margin-top: 16px;
          font-size: 14px;
          color: #64748b;
          line-height: 1.6;
          background: #f8fafc;
          padding: 12px;
          border-radius: 8px;
        }
      }
      
      /* 评价 */
      &.reviews-section {
        .reviews-list {
          margin-bottom: 20px;
          
          .review-item {
            padding-bottom: 16px;
            margin-bottom: 16px;
            border-bottom: 1px solid #f1f5f9;
            
            &:last-child { border-bottom: none; margin-bottom: 0; }
            
            .review-header {
              display: flex;
              justify-content: space-between;
              margin-bottom: 8px;
              
              .user-info {
                display: flex;
                gap: 10px;
                
                .avatar {
                  width: 36px; height: 36px;
                  border-radius: 50%;
                  background: #e2e8f0;
                  overflow: hidden;
                  display: flex; align-items: center; justify-content: center;
                  font-size: 14px; color: #64748b;
                  
                  img { width: 100%; height: 100%; object-fit: cover; }
                }
                
                .meta {
                  display: flex; flex-direction: column; justify-content: center;
                  .name { font-size: 14px; font-weight: 500; color: #1e293b; }
                  .time { font-size: 11px; color: #94a3b8; }
                }
              }
            }
            
            .review-content {
              font-size: 14px; color: #475569; line-height: 1.5; padding-left: 46px;
            }
          }
        }
        
        .add-review-box {
          background: #f8fafc;
          padding: 16px;
          border-radius: 12px;
          
          h4 { font-size: 14px; margin: 0 0 12px; color: #1e293b; }
          
          .submit-btn {
            width: 100%;
            margin-top: 12px;
            background: #4f46e5;
            border: none;
            border-radius: 8px;
            
            &:hover { background: #4338ca; }
          }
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
    
    .price-info {
      display: flex;
      flex-direction: column;
      
      .label { font-size: 11px; color: #94a3b8; }
      .price { color: #ef4444; font-size: 22px; font-weight: 700; small { font-size: 12px; color: #94a3b8; } }
    }
    
    .book-btn {
      background: linear-gradient(135deg, #4f46e5 0%, #0ea5e9 100%);
      border: none;
      height: 44px;
      padding: 0 32px;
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