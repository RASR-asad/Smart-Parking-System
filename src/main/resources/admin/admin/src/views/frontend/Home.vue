<template>
  <div class="frontend-home">
    <!-- 顶部导航 (带动态背景) -->
    <div class="top-header">
      <div class="header-content">
        <div class="brand">
          <el-icon class="brand-icon"><Promotion /></el-icon>
          <h1>慧泊停车</h1>
        </div>
        <div class="nav-actions">
          <div class="notification-icon" @click="viewNotifications">
            <el-icon><Bell /></el-icon>
            <span class="notification-badge" v-if="unreadCount > 0">{{ unreadCount }}</span>
          </div>
          <div class="logout-btn" v-if="userInfo" @click="handleLogout">
            <el-icon><SwitchButton /></el-icon>
          </div>
        </div>
      </div>
      <!-- 装饰背景 -->
      <div class="header-mesh"></div>
    </div>
    
    <div class="main-content">
      <!-- 搜索区域 -->
      <div class="search-section">
        <div class="search-wrapper">
          <el-icon class="search-icon"><Search /></el-icon>
          <input
            v-model="searchQuery"
            placeholder="查找附近的停车场..."
            @keyup.enter="handleSearch"
            class="custom-search-input"
          />
          <button @click="handleSearch" class="search-btn">搜索</button>
        </div>
      </div>
      
      <!-- 停车场预览 (轮播) -->
      <div class="section-container">
        <div class="slideshow-wrapper">
          <div class="slide" v-for="(slide, index) in slides" :key="index" :class="{ active: currentSlide === index }">
            <img :src="slide.image" :alt="slide.title" class="slideshow-image">
            <div class="slide-overlay">
              <div class="slide-content">
                <h3>{{ slide.title }}</h3>
              </div>
            </div>
          </div>
          <div class="slide-indicators">
            <span class="indicator" v-for="(slide, index) in slides" :key="index" :class="{ active: currentSlide === index }" @click="currentSlide = index"></span>
          </div>
        </div>
        
        <div class="quick-actions">
          <div class="action-card primary" @click="navigateTo('/frontend/parking')">
            <div class="icon-box"><el-icon><Van /></el-icon></div>
            <span class="action-text">立即预订</span>
            <el-icon class="arrow"><ArrowRight /></el-icon>
          </div>
          <div class="action-card secondary" @click="viewAnnouncements">
            <div class="icon-box"><el-icon><DataBoard /></el-icon></div>
            <span class="action-text">系统公告</span>
            <el-icon class="arrow"><ArrowRight /></el-icon>
          </div>
        </div>
      </div>
      
      <!-- 热门停车场 -->
      <div class="section-container hot-section">
        <div class="section-header">
          <h2>热门推荐</h2>
          <span class="more" @click="navigateTo('/frontend/parking')">查看全部 <el-icon><ArrowRight /></el-icon></span>
        </div>
        
        <div class="parking-grid">
          <div class="parking-card" v-for="(parking, index) in hotParkingList" :key="index" @click="navigateTo('/frontend/parking')">
            <div class="card-image">
              <img :src="parking.image" :alt="parking.name">
              <div class="status-tag" :class="{ full: parking.availableSpaces === 0 }">
                {{ parking.availableSpaces > 0 ? `剩${parking.availableSpaces}位` : '已满' }}
              </div>
            </div>
            <div class="card-info">
              <h3>{{ parking.name }}</h3>
              <div class="info-row address">
                <el-icon><Location /></el-icon>
                <span>{{ parking.address }}</span>
              </div>
              <div class="info-row bottom">
                <span class="price">¥{{ parking.price }}<small>/小时</small></span>
                <span class="reviews">{{ parking.reviews }}条评价</span>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
    
    <!-- 底部导航 -->
    <div class="bottom-nav">
      <div class="nav-item active" @click="navigateTo('/frontend/home')">
        <div class="icon-wrapper"><el-icon><House /></el-icon></div>
        <span>首页</span>
      </div>
      <div class="nav-item" @click="navigateTo('/frontend/parking')">
        <div class="icon-wrapper"><el-icon><Grid /></el-icon></div>
        <span>停车场</span>
      </div>
      <div class="nav-item" @click="navigateTo('/frontend/profile')">
        <div class="icon-wrapper"><el-icon><UserFilled /></el-icon></div>
        <span>我的</span>
      </div>
      <div class="nav-item" v-if="userInfo && userInfo.role === '管理员'" @click="navigateTo('/index')">
        <div class="icon-wrapper"><el-icon><Tools /></el-icon></div>
        <span>管理</span>
      </div>
    </div>
  </div>

  <!-- 公告弹窗 -->
  <el-dialog
    v-model="announcementDialogVisible"
    title="停车公告"
    width="80%"
    :close-on-click-modal="false"
    class="announcement-dialog"
  >
    <!-- 公告列表 -->
    <div v-if="!currentAnnouncement" class="announcement-list">
      <div v-if="announcementList.length === 0" class="empty-announcement">
        <el-empty description="暂无公告" />
      </div>
      <div v-else>
        <div
          v-for="item in announcementList"
          :key="item.id"
          class="announcement-item"
          @click="viewAnnouncementDetail(item)"
        >
          <div class="announcement-header">
            <h3 class="announcement-title">{{ item.biaoti }}</h3>
            <span class="announcement-time">{{ item.fabushijian }}</span>
          </div>
          <div class="announcement-preview">
            <img v-if="item.fengmian" :src="item.fengmian.split(',')[0].startsWith('http') ? item.fengmian.split(',')[0] : 'http://localhost:8080/springbootq6l1n/' + item.fengmian.split(',')[0]" class="announcement-cover" />
            <div class="announcement-brief" v-html="item.gonggaoneirong ? item.gonggaoneirong.substring(0, 100) + '...' : '暂无内容'"></div>
          </div>
          <div class="announcement-footer">
            <span class="announcement-author">发布人: {{ item.faburen }}</span>
            <el-button type="primary" size="small" text>查看详情</el-button>
          </div>
        </div>
      </div>
    </div>

    <!-- 公告详情 -->
    <div v-else class="announcement-detail">
      <el-button type="info" size="small" @click="backToAnnouncementList" class="back-btn">
        <el-icon><ArrowLeft /></el-icon> 返回列表
      </el-button>
      <h2 class="detail-title">{{ currentAnnouncement.biaoti }}</h2>
      <div class="detail-meta">
        <span>发布人: {{ currentAnnouncement.faburen }}</span>
        <span>发布时间: {{ currentAnnouncement.fabushijian }}</span>
      </div>
      <div v-if="currentAnnouncement.fengmian" class="detail-cover">
        <img :src="currentAnnouncement.fengmian.split(',')[0].startsWith('http') ? currentAnnouncement.fengmian.split(',')[0] : 'http://localhost:8080/springbootq6l1n/' + currentAnnouncement.fengmian.split(',')[0]" />
      </div>
      <div class="detail-content" v-html="currentAnnouncement.gonggaoneirong || '暂无内容'"></div>
    </div>
  </el-dialog>
</template>

<script>
import {
    ArrowLeft,
    ArrowRight,
    Bell,
    DataBoard,
    Grid,
    House,
    Location,
    Promotion,
    Search,
    SwitchButton,
    Tools,
    UserFilled,
    Van
} from '@element-plus/icons-vue';

export default {
  components: {
    Bell, House, Grid, UserFilled, Tools, ArrowLeft,
    Promotion, SwitchButton, Search, Van, ArrowRight,
    DataBoard, Location
  },
  data() {
    return {
      userInfo: null,
      unreadCount: 0,
      searchQuery: '',
      hotParkingList: [],
      notifications: [],
      currentSlide: 0,
      announcementDialogVisible: false,
      announcementList: [],
      currentAnnouncement: null,
      slides: [
        {
          title: '智能停车场管理系统',
          image: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=modern%20parking%20lot%20with%20smart%20technology&image_size=landscape_16_9'
        },
        {
          title: '便捷的车位预约服务',
          image: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=car%20parking%20reservation%20system&image_size=landscape_16_9'
        },
        {
          title: '安全可靠的停车环境',
          image: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=secure%20parking%20facility%20with%20surveillance&image_size=landscape_16_9'
        }
      ]
    }
  },
  mounted() {
    this.getUserInfo();
    this.getHotParkingList();
    this.getNotifications();
    
    // 自动切换轮播图
    this.slideInterval = setInterval(() => {
      this.currentSlide = (this.currentSlide + 1) % this.slides.length;
    }, 3000);
  },
  beforeUnmount() {
    // 清除定时器
    if (this.slideInterval) {
      clearInterval(this.slideInterval);
    }
  },
  methods: {
    getUserInfo() {
      // 从本地存储获取用户信息
      this.userInfo = JSON.parse(localStorage.getItem('userInfo')) || null;
    },
    navigateTo(path) {
      this.$router.push(path);
    },
    handleLogout() {
      localStorage.removeItem('userInfo');
      this.$router.push('/login');
    },
    handleSearch() {
      if (this.searchQuery.trim()) {
        // 跳转到停车场列表页面，并携带搜索参数
        this.$router.push({
          path: '/frontend/parking',
          query: { search: this.searchQuery.trim() }
        });
      } else {
        this.$message.info('请输入搜索关键词');
      }
    },
    viewNotifications() {
      // 跳转到消息通知页面
      this.$router.push('/frontend/notification');
      // 清除未读消息数
      this.unreadCount = 0;
    },
    async getHotParkingList() {
      try {
        console.log('开始获取热门停车场列表');
        
        // 并行获取停车场数据和评论数据
        const [parkingResponse, reviewsResponse] = await Promise.all([
          this.$http({
            url: 'tingchechang/page',
            method: 'get',
            params: {
              page: 1,
              limit: 3,
              isHot: 1, // 只获取标记为热门的停车场
              sort: 'id',
              order: 'desc'
            }
          }),
          this.$http({
            url: 'pingjia/list',
            method: 'get'
          })
        ]);

        let allReviews = [];
        if (reviewsResponse && reviewsResponse.data && reviewsResponse.data.code === 0) {
          allReviews = reviewsResponse.data.data.list || [];
        }

        if (parkingResponse && parkingResponse.data && parkingResponse.data.code === 0) {
          const list = parkingResponse.data.data.list;
          if (!list || list.length === 0) {
             console.log('未获取到停车场数据');
             this.hotParkingList = [];
             return;
          }
          this.hotParkingList = list.map(item => {
            let imageUrl = '';
            if (item.tupian) {
              const firstImage = item.tupian.split(',')[0];
              imageUrl = firstImage.substring(0, 4) === 'http' ? firstImage : this.$base.url + firstImage;
            } else {
              // 如果没有图片，使用默认图片
              imageUrl = 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=modern%20parking%20lot&image_size=square';
            }
            
            // 直接使用后端返回的空车位数
            const availableSpaces = (item.kongcheweishu !== undefined && item.kongcheweishu !== null) ? item.kongcheweishu : (item.cheweishuliang || 0);
            
            // 计算评论数
            const reviewsCount = allReviews.filter(review => review.chechangid === item.id).length;

            return {
              id: item.id,
              name: item.chechangmingcheng || '未知停车场',
              address: item.weizhi || '未知地址',
              availableSpaces: availableSpaces,
              price: item.xiaoshijiage || 0,
              reviews: reviewsCount, 
              image: imageUrl
            };
          });
          
          console.log('处理后的热门停车场列表:', this.hotParkingList);
        }
      } catch (error) {
        console.error('获取停车场列表失败:', error);
      }
    },
    // 获取当前用户的已读状态存储key
    getReadNotificationsKey() {
      const userInfo = JSON.parse(localStorage.getItem('userInfo')) || null
      const username = userInfo ? userInfo.username : 'guest'
      return `readNotifications_${username}`
    },
    async getNotifications() {
      try {
        console.log('开始获取通知数据');
        
        // 获取用户信息
        const userInfo = JSON.parse(localStorage.getItem('userInfo')) || null
        const isAdmin = userInfo && userInfo.role === '管理员'
        
        // 并行获取停车公告和预约消息
        const [gonggaoResponse, yuyueResponse] = await Promise.all([
          this.$http({ url: 'tingchegonggao/lists', method: 'get' }),
          this.$http({ url: 'cheweiyuyue/list', method: 'get' })
        ]);
        
        console.log('公告响应:', gonggaoResponse);
        console.log('预约响应:', yuyueResponse);
        
        // 从localStorage获取已读状态（使用用户特定的key）
        const readNotificationsKey = this.getReadNotificationsKey()
        const readNotifications = JSON.parse(localStorage.getItem(readNotificationsKey) || '[]');
        let unreadCount = 0;
        
        // 计算未读公告数
        if (gonggaoResponse && gonggaoResponse.data && gonggaoResponse.data.code === 0) {
          const gonggaoList = gonggaoResponse.data.data || [];
          gonggaoList.forEach(item => {
            if (!readNotifications.includes(`gonggao_${item.id}`)) {
              unreadCount++;
            }
          });
        }
        
        // 计算未读预约消息数
        if (yuyueResponse && yuyueResponse.data && yuyueResponse.data.code === 0) {
          const yuyueList = yuyueResponse.data.data.list || [];
          yuyueList.forEach(item => {
            // 管理员和普通用户都只计算自己的预约
            if (userInfo && item.zhanghao === userInfo.username && !readNotifications.includes(`yuyue_${item.id}`)) {
              unreadCount++;
            }
          });
        }
        
        this.unreadCount = unreadCount;
        console.log('未读消息数:', this.unreadCount);
      } catch (error) {
        console.error('获取通知失败:', error);
      }
    },
    // 查看公告列表
    async viewAnnouncements() {
      try {
        const response = await this.$http({ url: 'tingchegonggao/lists', method: 'get' });
        if (response && response.data && response.data.code === 0) {
          this.announcementList = response.data.data || [];
          this.announcementDialogVisible = true;
          this.currentAnnouncement = null;
        } else {
          this.$message.error('获取公告列表失败');
        }
      } catch (error) {
        console.error('获取公告列表失败:', error);
        this.$message.error('获取公告列表失败');
      }
    },
    // 查看公告详情
    viewAnnouncementDetail(item) {
      this.currentAnnouncement = item;
    },
    // 返回公告列表
    backToAnnouncementList() {
      this.currentAnnouncement = null;
    }
  }
}
</script>

<style lang="scss" scoped>
.frontend-home {
  min-height: 100vh;
  background-color: #f8fafc;
  padding-bottom: 70px;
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
      justify-content: space-between;
      align-items: center;
      
      .brand {
        display: flex;
        align-items: center;
        gap: 12px;
        
        .brand-icon {
          font-size: 24px;
          background: rgba(255,255,255,0.2);
          padding: 8px;
          border-radius: 12px;
          backdrop-filter: blur(5px);
        }
        
        h1 {
          font-size: 28px;
          font-weight: 900;
          margin: 0;
          letter-spacing: 2px;
          color: #ffffff;
          text-shadow: 0 2px 10px rgba(0, 0, 0, 0.8), 0 0 20px rgba(125, 211, 252, 0.6);
        }
      }
      
      .nav-actions {
        display: flex;
        gap: 16px;
        
        .notification-icon, .logout-btn {
          width: 40px;
          height: 40px;
          background: rgba(255,255,255,0.1);
          border-radius: 12px;
          display: flex;
          align-items: center;
          justify-content: center;
          cursor: pointer;
          transition: all 0.3s;
          backdrop-filter: blur(5px);
          font-size: 20px;
          
          &:hover {
            background: rgba(255,255,255,0.2);
            transform: translateY(-2px);
          }
        }
        
        .notification-badge {
          position: absolute;
          top: -5px; right: -5px;
          background: #ef4444;
          color: white;
          border-radius: 10px;
          padding: 2px 6px;
          font-size: 10px;
          border: 2px solid #0f172a;
        }
      }
    }
  }
  
  .main-content {
    padding: 0 20px;
    margin-top: -40px;
    position: relative;
    z-index: 5;
  }
  
  .search-section {
    margin-bottom: 24px;
    
    .search-wrapper {
      background: white;
      padding: 8px;
      border-radius: 16px;
      display: flex;
      align-items: center;
      box-shadow: 0 10px 25px rgba(0,0,0,0.08);
      
      .search-icon {
        font-size: 20px;
        color: #94a3b8;
        margin: 0 12px;
      }
      
      .custom-search-input {
        flex: 1;
        border: none;
        outline: none;
        font-size: 15px;
        color: #1e293b;
        background: transparent;
        height: 40px;
        
        &::placeholder {
          color: #94a3b8;
        }
      }
      
      .search-btn {
        background: #4f46e5;
        color: white;
        border: none;
        padding: 10px 20px;
        border-radius: 12px;
        font-weight: 600;
        cursor: pointer;
        transition: all 0.3s;
        
        &:hover {
          background: #4338ca;
          transform: translateY(-1px);
        }
      }
    }
  }
  
  .section-container {
    margin-bottom: 24px;
    
    .section-header {
      display: flex;
      justify-content: space-between;
      align-items: flex-end;
      margin-bottom: 16px;
      padding: 0 4px;
      
      h2 {
        font-size: 18px;
        font-weight: 700;
        color: #1e293b;
        margin: 0;
      }
      
      .more {
        font-size: 13px;
        color: #64748b;
        display: flex;
        align-items: center;
        gap: 4px;
        cursor: pointer;
        
        &:hover { color: #4f46e5; }
      }
    }
  }
  
  /* 轮播图样式 */
  .slideshow-wrapper {
    position: relative;
    height: 180px;
    border-radius: 20px;
    overflow: hidden;
    box-shadow: 0 8px 20px rgba(0,0,0,0.1);
    margin-bottom: 20px;
    
    .slide {
      position: absolute;
      top: 0; left: 0; width: 100%; height: 100%;
      opacity: 0;
      transition: opacity 0.6s ease;
      
      &.active { opacity: 1; }
      
      .slideshow-image {
        width: 100%; height: 100%; object-fit: cover;
      }
      
      .slide-overlay {
        position: absolute;
        bottom: 0; left: 0; right: 0;
        background: linear-gradient(to top, rgba(0,0,0,0.7), transparent);
        padding: 40px 20px 20px;
        
        .slide-content h3 {
          color: white;
          font-size: 16px;
          margin: 0;
          font-weight: 600;
        }
      }
    }
    
    .slide-indicators {
      position: absolute;
      bottom: 12px; right: 16px;
      display: flex; gap: 6px;
      
      .indicator {
        width: 6px; height: 6px;
        border-radius: 50%;
        background: rgba(255,255,255,0.4);
        cursor: pointer;
        transition: all 0.3s;
        
        &.active {
          width: 16px;
          border-radius: 10px;
          background: white;
        }
      }
    }
  }
  
  /* 快捷操作 */
  .quick-actions {
    display: grid;
    grid-template-columns: 1fr 1fr;
    gap: 16px;
    
    .action-card {
      padding: 16px;
      border-radius: 16px;
      display: flex;
      align-items: center;
      gap: 12px;
      cursor: pointer;
      transition: all 0.3s;
      position: relative;
      overflow: hidden;
      
      &.primary {
        background: linear-gradient(135deg, #4f46e5 0%, #6366f1 100%);
        color: white;
        box-shadow: 0 8px 16px rgba(79, 70, 229, 0.25);
        
        .icon-box { background: rgba(255,255,255,0.2); }
      }
      
      &.secondary {
        background: white;
        color: #1e293b;
        box-shadow: 0 4px 15px rgba(0,0,0,0.05);
        
        .icon-box { background: #f1f5f9; color: #4f46e5; }
      }
      
      &:hover { transform: translateY(-3px); }
      
      .icon-box {
        width: 40px; height: 40px;
        border-radius: 10px;
        display: flex; align-items: center; justify-content: center;
        font-size: 20px;
      }
      
      .action-text { font-weight: 600; font-size: 15px; flex: 1; }
      .arrow { font-size: 16px; opacity: 0.7; }
    }
  }
  
  /* 热门卡片 */
  .parking-grid {
    display: grid;
    gap: 16px;
    
    .parking-card {
      background: white;
      border-radius: 16px;
      overflow: hidden;
      box-shadow: 0 4px 15px rgba(0,0,0,0.05);
      display: flex;
      cursor: pointer;
      transition: all 0.3s;
      
      &:hover {
        transform: translateY(-2px);
        box-shadow: 0 8px 25px rgba(0,0,0,0.08);
      }
      
      .card-image {
        width: 110px;
        height: 110px;
        position: relative;
        
        img { width: 100%; height: 100%; object-fit: cover; }
        
        .status-tag {
          position: absolute;
          top: 8px; left: 8px;
          background: rgba(16, 185, 129, 0.9);
          color: white;
          font-size: 10px;
          padding: 2px 6px;
          border-radius: 6px;
          backdrop-filter: blur(4px);
          
          &.full { background: rgba(239, 68, 68, 0.9); }
        }
      }
      
      .card-info {
        flex: 1;
        padding: 12px 16px;
        display: flex;
        flex-direction: column;
        justify-content: center;
        
        h3 {
          font-size: 16px;
          color: #1e293b;
          margin: 0 0 8px;
          font-weight: 600;
        }
        
        .info-row {
          display: flex;
          align-items: center;
          gap: 6px;
          color: #64748b;
          font-size: 13px;
          margin-bottom: 8px;
          
          &.bottom {
            margin-top: auto;
            margin-bottom: 0;
            justify-content: space-between;
          }
          
          .price {
            color: #ef4444;
            font-weight: 700;
            font-size: 18px;
            
            small { font-size: 12px; font-weight: normal; color: #94a3b8; }
          }
          
          .reviews { font-size: 12px; }
        }
      }
    }
  }
  
  /* 底部导航 */
  .bottom-nav {
    position: fixed;
    bottom: 20px;
    left: 20px;
    right: 20px;
    height: 64px;
    background: rgba(255, 255, 255, 0.9);
    backdrop-filter: blur(20px);
    border-radius: 20px;
    box-shadow: 0 10px 40px rgba(0,0,0,0.1);
    display: flex;
    justify-content: space-around;
    align-items: center;
    z-index: 100;
    border: 1px solid rgba(255,255,255,0.5);
    
    .nav-item {
      display: flex;
      flex-direction: column;
      align-items: center;
      gap: 4px;
      cursor: pointer;
      color: #94a3b8;
      transition: all 0.3s;
      
      .icon-wrapper {
        font-size: 22px;
        transition: all 0.3s;
      }
      
      span { font-size: 10px; font-weight: 500; }
      
      &.active {
        color: #4f46e5;
        
        .icon-wrapper { transform: translateY(-2px); }
      }
    }
  }
}

@media (max-width: 768px) {
  .slideshow-wrapper { height: 160px; }
  .parking-grid .parking-card {
    flex-direction: column;
    
    .card-image { width: 100%; height: 140px; }
  }
  
  .bottom-nav {
    bottom: 0; left: 0; right: 0;
    border-radius: 20px 20px 0 0;
    padding-bottom: env(safe-area-inset-bottom);
  }
}

/* 公告弹窗美化 */
.announcement-dialog {
  :deep(.el-dialog) {
    border-radius: 20px;
    overflow: hidden;
  }
  
  :deep(.el-dialog__header) {
    margin: 0;
    padding: 20px;
    background: #f8fafc;
    border-bottom: 1px solid #e2e8f0;
  }
}
</style>