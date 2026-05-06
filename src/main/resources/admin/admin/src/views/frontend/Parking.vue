<template>
  <div class="frontend-parking">
    <!-- 顶部导航 -->
    <div class="top-header">
      <div class="header-content">
        <h1>停车场</h1>
      </div>
      <div class="header-mesh"></div>
    </div>
    
    <div class="main-content">
      <!-- 筛选和排序 -->
      <div class="filter-section">
        <div class="filter-row">
          <div class="filter-item">
            <span class="label">价格</span>
            <el-select v-model="priceRange" placeholder="不限" clearable @change="handleFilterChange" size="small">
              <el-option label="全部" value=""></el-option>
              <el-option label="5元以下" value="0-5"></el-option>
              <el-option label="5-10元" value="5-10"></el-option>
              <el-option label="10-20元" value="10-20"></el-option>
              <el-option label="20元以上" value="20-999"></el-option>
            </el-select>
          </div>
          <div class="filter-item">
            <span class="label">类型</span>
            <el-select v-model="parkingType" placeholder="不限" clearable @change="handleFilterChange" size="small">
              <el-option label="全部" value=""></el-option>
              <el-option label="地上" value="地上"></el-option>
              <el-option label="地下" value="地下"></el-option>
            </el-select>
          </div>
        </div>
        <div class="filter-row second">
          <div class="filter-item sort">
            <span class="label">排序</span>
            <el-radio-group v-model="sortBy" size="small" @change="handleFilterChange">
              <el-radio-button label="price">价格</el-radio-button>
              <el-radio-button label="distance">距离</el-radio-button>
            </el-radio-group>
          </div>
          <div class="reset-btn" @click="resetFilters">
            <el-icon><RefreshLeft /></el-icon>
          </div>
        </div>
      </div>
      
      <!-- 停车场列表 -->
      <div class="parking-list">
        <el-skeleton :loading="loading" animated>
          <template #template>
            <div class="parking-card skeleton-item">
              <div class="skeleton-image"></div>
              <div class="parking-info">
                <div class="skeleton-title"></div>
                <div class="skeleton-text"></div>
                <div class="skeleton-text"></div>
              </div>
            </div>
          </template>
        </el-skeleton>
        
        <div v-if="!loading && parkingList.length === 0" class="empty-list">
          <el-empty description="暂无停车场信息"></el-empty>
        </div>
        
        <div v-else-if="!loading" class="parking-card" v-for="(parking, index) in parkingList" :key="index" @click="goToDetail(parking.id)">
          <div class="card-image">
            <img :src="parking.image" :alt="parking.name">
            <div class="status-tag" :class="{ full: parking.availableSpaces === 0 }">
              {{ parking.availableSpaces > 0 ? `空闲 ${parking.availableSpaces}` : '已满' }}
            </div>
          </div>
          <div class="card-info">
            <div class="info-header">
              <h3>{{ parking.name }}</h3>
              <span class="price">¥{{ parking.price }}<small>/小时</small></span>
            </div>
            <div class="info-address">
              <el-icon><Location /></el-icon>
              <span>{{ parking.address }}</span>
            </div>
            <div class="info-tags">
              <span class="tag type">{{ parking.chechangleixing || '标准' }}</span>
              <span class="tag reviews">{{ parking.reviews }}条评价</span>
            </div>
            <button class="book-btn" @click.stop="bookParking(parking.id)">
              <el-icon><Van /></el-icon> 预订
            </button>
          </div>
        </div>
      </div>
    </div>
    
    <!-- 底部导航 -->
    <div class="bottom-nav">
      <div class="nav-item" @click="navigateTo('/frontend/home')">
        <div class="icon-wrapper"><el-icon><House /></el-icon></div>
        <span>首页</span>
      </div>
      <div class="nav-item active" @click="navigateTo('/frontend/parking')">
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
</template>

<script>
import dataSync from '@/utils/dataSync';
import { Grid, House, Location, RefreshLeft, Tools, UserFilled, Van } from '@element-plus/icons-vue';

export default {
  components: {
    House,
    Grid,
    UserFilled,
    Tools,
    RefreshLeft,
    Location,
    Van
  },
  data() {
    return {
      userInfo: null,
      sortBy: 'price',
      priceRange: '',
      ratingFilter: '',
      parkingType: '',
      parkingList: [],
      loading: false,
      searchQuery: '',
      allParkingList: []
    }
  },
  mounted() {
    this.getUserInfo();
    this.initDataSync();
    // 获取URL参数中的搜索关键词
    this.searchQuery = this.$route.query.search || '';
    this.getParkingList();
  },
  beforeUnmount() {
    // 清理订阅
    if (this.unsubscribe) {
      this.unsubscribe();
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
    bookParking(parkingId) {
      // 预订车位逻辑
      this.$router.push(`/frontend/book?parkingId=${parkingId}`);
    },
    initDataSync() {
      // 订阅停车场数据变化
      this.unsubscribe = dataSync.subscribe('parkingList', (data) => {
        if (data) {
          this.parkingList = this.processParkingData(data.list);
        }
      });
    },
    async processParkingData(list) {
      // 先获取所有预约数据
      let allBookings = [];
      try {
        const response = await this.$http({
          url: 'cheweiyuyue/list',
          method: 'get'
        });
        if (response && response.data && response.data.code === 0) {
          allBookings = response.data.data.list || [];
        }
      } catch (error) {
        console.error('获取预约数据失败:', error);
      }

      // 获取所有评论数据
      let allReviews = [];
      try {
        const response = await this.$http({
          url: 'pingjia/list',
          method: 'get'
        });
        if (response && response.data && response.data.code === 0) {
          allReviews = response.data.data.list || [];
        }
      } catch (error) {
        console.error('获取评论数据失败:', error);
      }
      
      const now = new Date();
      return list.map(item => {
        // 直接使用后端返回的空车位数
        const availableSpaces = item.kongcheweishu || item.cheweishuliang || 0;
        
        // 处理图片路径
        let image = item.tupian ? (item.tupian.substring(0, 4) === 'http' ? item.tupian.split(',')[0] : this.$base.url + item.tupian.split(',')[0]) : 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=modern%20parking%20lot&image_size=square';
        
        // 计算评论数
        const reviewsCount = allReviews.filter(review => review.chechangid === item.id).length;

        return {
          id: item.id,
          name: item.chechangmingcheng,
          address: item.weizhi,
          availableSpaces: availableSpaces,
          price: item.xiaoshijiage + '元',
          reviews: reviewsCount, 
          image: image,
          chechangleixing: item.chechangleixing, // 车位类型
          xiaoshijiage: item.xiaoshijiage, // 价格数字
        };
      });
    },
    async getParkingList() {
      this.loading = true;
      try {
        let params = {
          page: 1,
          limit: 100,
          sort: 'id',
          order: 'desc'
        };
        
        // 添加搜索参数
        if (this.searchQuery) {
          params.keyword = this.searchQuery;
        }
        
        // 添加价格范围筛选
        if (this.priceRange) {
          const [minPrice, maxPrice] = this.priceRange.split('-').map(Number);
          if (minPrice !== undefined && maxPrice !== undefined) {
            params.xiaoshijiage_min = minPrice;
            params.xiaoshijiage_max = maxPrice;
          }
        }
        
        // 添加评分筛选
        if (this.ratingFilter) {
          params.pingfen_min = this.ratingFilter;
        }
        
        // 添加车位类型筛选
        if (this.parkingType) {
          params.chechangleixing = this.parkingType;
        }
        
        // 根据排序方式调整参数
        if (this.sortBy === 'price') {
          params.sort = 'xiaoshijiage';
        } else if (this.sortBy === 'rating') {
          params.sort = 'id';
        } else if (this.sortBy === 'distance') {
          params.sort = 'id';
        }
        
        // 使用数据同步工具获取数据
        const data = await dataSync.syncData('parkingList', async (params) => {
          return this.$http({
            url: "tingchechang/page",
            method: "get",
            params: params
          });
        }, params);
        
        if (data) {
          this.allParkingList = data.list || [];
          this.parkingList = await this.processParkingData(this.allParkingList);
        } else {
          this.parkingList = [];
        }
      } catch (error) {
        console.error('获取停车场数据失败:', error);
        this.parkingList = [];
        this.$message.error('获取停车场数据失败，请稍后重试');
      } finally {
        this.loading = false;
      }
    },
    
    // 处理筛选变化
    handleFilterChange() {
      this.applyFilters();
    },
    
    // 应用筛选
    async applyFilters() {
      this.loading = true;
      try {
        let filteredList = [...this.allParkingList];
        
        // 价格筛选
        if (this.priceRange) {
          const parts = this.priceRange.split('-');
          const minPrice = parseInt(parts[0]);
          const maxPrice = parseInt(parts[1]);
          
          filteredList = filteredList.filter(item => {
            const price = parseInt(item.xiaoshijiage);
            if (!isNaN(minPrice) && !isNaN(maxPrice)) {
              return price >= minPrice && price <= maxPrice;
            }
            return true;
          });
        }
        
        // 车位类型筛选
        if (this.parkingType) {
          filteredList = filteredList.filter(item => {
            return item.chechangleixing === this.parkingType;
          });
        }
        
        // 排序
        if (this.sortBy === 'price') {
          filteredList.sort((a, b) => parseInt(a.xiaoshijiage) - parseInt(b.xiaoshijiage));
        } else if (this.sortBy === 'distance') {
          filteredList.sort((a, b) => a.id - b.id);
        }
        
        this.parkingList = await this.processParkingData(filteredList);
      } catch (error) {
        console.error('应用筛选失败:', error);
        this.$message.error('筛选失败，请稍后重试');
      } finally {
        this.loading = false;
      }
    },
    
    // 重置筛选
    resetFilters() {
      this.priceRange = '';
      this.parkingType = '';
      this.sortBy = 'price';
      this.getParkingList();
      this.$message.success('已重置筛选条件');
    },
    bookParking(parkingId) {
      this.$router.push(`/frontend/book?parkingId=${parkingId}`)
    },
    goToDetail(parkingId) {
      this.$router.push(`/frontend/parking-detail?parkingId=${parkingId}`)
    }
  },
  watch: {
    // 监听排序方式变化，重新获取数据
    sortBy() {
      this.getParkingList();
    }
  }
}
</script>

<style lang="scss" scoped>
.frontend-parking {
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
      text-align: center;
      
      h1 {
        font-size: 20px;
        font-weight: 600;
        margin: 0;
        letter-spacing: 1px;
      }
    }
  }
  
  .main-content {
    padding: 0 20px;
    margin-top: -40px;
    position: relative;
    z-index: 5;
  }
  
  /* 筛选区域 */
  .filter-section {
    background: white;
    border-radius: 16px;
    padding: 16px;
    box-shadow: 0 8px 20px rgba(0,0,0,0.08);
    margin-bottom: 24px;
    
    .filter-row {
      display: flex;
      gap: 12px;
      margin-bottom: 12px;
      
      &.second {
        margin-bottom: 0;
        align-items: center;
      }
      
      .filter-item {
        flex: 1;
        display: flex;
        flex-direction: column;
        gap: 4px;
        
        &.sort {
          flex-direction: row;
          align-items: center;
          gap: 8px;
        }
        
        .label {
          font-size: 12px;
          color: #64748b;
          font-weight: 500;
        }
      }
      
      .reset-btn {
        width: 32px;
        height: 32px;
        display: flex;
        align-items: center;
        justify-content: center;
        background: #f1f5f9;
        border-radius: 8px;
        cursor: pointer;
        color: #64748b;
        transition: all 0.3s;
        
        &:hover {
          background: #e2e8f0;
          color: #ef4444;
        }
      }
    }
    
    :deep(.el-input__wrapper) {
      box-shadow: none !important;
      background: #f8fafc;
      border: 1px solid #e2e8f0;
      border-radius: 8px;
    }
    
    :deep(.el-radio-button__inner) {
      border: none;
      background: #f8fafc;
      border-radius: 8px;
      margin-right: 4px;
      padding: 6px 12px;
      font-size: 12px;
    }
    
    :deep(.el-radio-button__original-radio:checked + .el-radio-button__inner) {
      background: #4f46e5;
      color: white;
      box-shadow: none;
    }
  }
  
  /* 停车场列表 */
  .parking-list {
    display: flex;
    flex-direction: column;
    gap: 16px;
    
    .parking-card {
      background: white;
      border-radius: 16px;
      overflow: hidden;
      box-shadow: 0 4px 15px rgba(0,0,0,0.05);
      display: flex;
      cursor: pointer;
      transition: all 0.3s;
      height: 120px;
      
      &:hover {
        transform: translateY(-2px);
        box-shadow: 0 8px 25px rgba(0,0,0,0.08);
      }
      
      .card-image {
        width: 120px;
        height: 100%;
        position: relative;
        flex-shrink: 0;
        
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
        padding: 12px;
        display: flex;
        flex-direction: column;
        justify-content: space-between;
        
        .info-header {
          display: flex;
          justify-content: space-between;
          align-items: flex-start;
          
          h3 {
            font-size: 16px;
            color: #1e293b;
            margin: 0;
            font-weight: 600;
            overflow: hidden;
            text-overflow: ellipsis;
            white-space: nowrap;
            max-width: 120px;
          }
          
          .price {
            color: #ef4444;
            font-weight: 700;
            font-size: 16px;
            small { font-size: 12px; font-weight: normal; color: #94a3b8; }
          }
        }
        
        .info-address {
          display: flex;
          align-items: center;
          gap: 4px;
          color: #64748b;
          font-size: 12px;
          
          .el-icon { flex-shrink: 0; }
          span {
            overflow: hidden;
            text-overflow: ellipsis;
            white-space: nowrap;
            max-width: 180px;
          }
        }
        
        .info-tags {
          display: flex;
          gap: 6px;
          
          .tag {
            font-size: 10px;
            padding: 2px 6px;
            border-radius: 4px;
            
            &.type { background: #eff6ff; color: #3b82f6; }
            &.reviews { background: #f8fafc; color: #94a3b8; }
          }
        }
        
        .book-btn {
          align-self: flex-end;
          background: #4f46e5;
          color: white;
          border: none;
          padding: 6px 12px;
          border-radius: 8px;
          font-size: 12px;
          font-weight: 500;
          display: flex;
          align-items: center;
          gap: 4px;
          cursor: pointer;
          transition: all 0.3s;
          
          &:hover { background: #4338ca; }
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
  
  /* 骨架屏 */
  .skeleton-item {
    .skeleton-image {
      width: 120px;
      height: 100%;
      background: #f1f5f9;
    }
    
    .parking-info {
      flex: 1;
      padding: 12px;
      display: flex;
      flex-direction: column;
      gap: 8px;
      
      .skeleton-title { height: 20px; width: 60%; background: #f1f5f9; border-radius: 4px; }
      .skeleton-text { height: 16px; width: 80%; background: #f1f5f9; border-radius: 4px; }
    }
  }
  
  .empty-list {
    padding: 60px 0;
    display: flex;
    justify-content: center;
  }
}

@media (max-width: 768px) {
  .bottom-nav {
    bottom: 0; left: 0; right: 0;
    border-radius: 20px 20px 0 0;
    padding-bottom: env(safe-area-inset-bottom);
  }
}
</style>