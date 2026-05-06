<template>
  <div class="home-container">
    <!-- 欢迎区域 -->
    <div class="welcome-section">
      <h1>欢迎使用 {{$project.projectName}}</h1>
      <p>高效管理停车场，提升运营效率</p>
    </div>
    
    <!-- 数据概览 -->
    <div class="dashboard-section">
      <h2 class="section-title">数据概览</h2>
      <div class="card-grid">
        <el-card class="stat-card" shadow="hover">
          <div class="stat-content">
            <div class="stat-icon parking">
              <i class="el-icon-place"></i>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.totalSpaces }}</div>
              <div class="stat-label">总车位数</div>
            </div>
          </div>
        </el-card>
        
        <el-card class="stat-card" shadow="hover">
          <div class="stat-content">
            <div class="stat-icon vehicle">
              <i class="el-icon-car"></i>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.currentParking }}</div>
              <div class="stat-label">当前停车数</div>
            </div>
          </div>
        </el-card>
        
        <el-card class="stat-card" shadow="hover">
          <div class="stat-content">
            <div class="stat-icon user">
              <i class="el-icon-user"></i>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.totalUsers }}</div>
              <div class="stat-label">注册用户</div>
            </div>
          </div>
        </el-card>
        
        <el-card class="stat-card" shadow="hover">
          <div class="stat-content">
            <div class="stat-icon order">
              <i class="el-icon-document"></i>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.todayBookings }}</div>
              <div class="stat-label">今日预约</div>
            </div>
          </div>
        </el-card>
        
        <el-card class="stat-card" shadow="hover">
          <div class="stat-content">
            <div class="stat-icon income">
              <i class="el-icon-money"></i>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.todayIncome }}元</div>
              <div class="stat-label">今日收入</div>
            </div>
          </div>
        </el-card>
        
        <el-card class="stat-card" shadow="hover">
          <div class="stat-content">
            <div class="stat-icon parking">
              <i class="el-icon-s-data"></i>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.occupancyRate }}%</div>
              <div class="stat-label">车位占用率</div>
            </div>
          </div>
        </el-card>
      </div>
    </div>
    
    <!-- 数据可视化 -->
    <div class="chart-section">
      <h2 class="section-title">数据可视化</h2>
      <div class="chart-grid">
        <el-card shadow="hover" class="chart-item">
          <ChartComponent 
            title="车位使用情况" 
            chartType="pie" 
            :chartData="chartData.parkingUsage" 
            :loading="loading" 
          />
        </el-card>
        <el-card shadow="hover" class="chart-item">
          <ChartComponent 
            title="预约趋势" 
            chartType="line" 
            :chartData="chartData.bookingTrend" 
            :loading="loading" 
          />
        </el-card>
        <el-card shadow="hover" class="chart-item">
          <ChartComponent 
            title="收入统计" 
            chartType="bar" 
            :chartData="chartData.incomeData" 
            :loading="loading" 
          />
        </el-card>
        <el-card shadow="hover" class="chart-item">
          <ChartComponent 
            title="停车场使用率" 
            chartType="bar-horizontal" 
            :chartData="chartData.parkingLotUsage" 
            :loading="loading" 
          />
        </el-card>
        <el-card shadow="hover" class="chart-item full-width">
          <ChartComponent 
            title="用户预约分布" 
            chartType="bar" 
            :chartData="chartData.userBookingDistribution" 
            :loading="loading" 
          />
        </el-card>
      </div>
    </div>
    
    <!-- 最近活动 -->
    <div class="activity-section">
      <h2 class="section-title">最近活动</h2>
      <el-card shadow="hover">
        <el-table :data="recentActivities" style="width: 100%">
          <el-table-column prop="time" label="时间" width="180"></el-table-column>
          <el-table-column prop="type" label="类型" width="120"></el-table-column>
          <el-table-column prop="description" label="描述"></el-table-column>
        </el-table>
      </el-card>
    </div>
    
    <!-- 快捷操作 -->
    <div class="quick-actions">
      <h2 class="section-title">快捷操作</h2>
      <div class="actions-grid">
        <el-card class="action-card" shadow="hover" @click="navigateTo('/tingchechang')">
          <div class="action-content">
            <div class="action-icon parking">
              <i class="el-icon-place"></i>
            </div>
            <div class="action-info">
              <div class="action-title">停车场管理</div>
              <div class="action-desc">添加、编辑、删除停车场</div>
            </div>
          </div>
        </el-card>
        
        <el-card class="action-card" shadow="hover" @click="navigateTo('/yonghu')">
          <div class="action-content">
            <div class="action-icon user">
              <i class="el-icon-user"></i>
            </div>
            <div class="action-info">
              <div class="action-title">用户管理</div>
              <div class="action-desc">管理用户账号和权限</div>
            </div>
          </div>
        </el-card>
        
        <el-card class="action-card" shadow="hover" @click="navigateTo('/cheweiyuyue')">
          <div class="action-content">
            <div class="action-icon order">
              <i class="el-icon-document"></i>
            </div>
            <div class="action-info">
              <div class="action-title">预约管理</div>
              <div class="action-desc">查看和管理预约记录</div>
            </div>
          </div>
        </el-card>
        
        <el-card class="action-card" shadow="hover" @click="navigateTo('/tingchegonggao')">
          <div class="action-content">
            <div class="action-icon notice">
              <i class="el-icon-bell"></i>
            </div>
            <div class="action-info">
              <div class="action-title">公告管理</div>
              <div class="action-desc">发布和管理停车公告</div>
            </div>
          </div>
        </el-card>

        <el-card class="action-card console-card" shadow="hover" @click="navigateTo('/console')">
          <div class="action-content">
            <div class="action-icon console">
              <i class="el-icon-monitor"></i>
            </div>
            <div class="action-info">
              <div class="action-title">智慧中控台</div>
              <div class="action-desc">模拟车辆进出场控制</div>
            </div>
          </div>
        </el-card>
      </div>
    </div>
  </div>
</template>

<script>
import ChartComponent from '@/components/ChartComponent.vue';
import router from '@/router/router-static';

export default {
  components: {
    ChartComponent
  },
  data() {
    return {
      loading: false,
      stats: {
        totalSpaces: 0,
        currentParking: 0,
        totalUsers: 0,
        todayBookings: 0,
        todayIncome: 0,
        occupancyRate: 0
      },
      chartData: {
        parkingUsage: {
          seriesData: []
        },
        bookingTrend: {
          xData: [],
          seriesData: []
        },
        incomeData: {
          xData: [],
          seriesData: []
        },
        parkingLotUsage: {
          xData: [],
          seriesData: []
        },
        userBookingDistribution: {
          xData: [],
          seriesData: []
        }
      },
      recentActivities: [],
      parkingList: [],
      bookingList: []
    };
  },
  mounted() {
    this.getStats();
    this.getRecentActivities();
    this.fetchChartData();
    this.init();
  },
  methods: {
    init(){
        if(this.$storage.get('Token') && this.$storage.get('sessionTable')){
        this.$http({
            url: `${this.$storage.get('sessionTable')}/session`,
            method: "get"
        }).then(({ data }) => {
            if (data && data.code != 0) {
            router.push({ name: 'login' })
            }
        }).catch((error) => {
            console.error('Session check failed:', error);
            router.push({ name: 'login' });
        });
        }
    },
    async getStats() {
      try {
        console.log('开始获取统计数据...');
        
        const [parkingResponse, bookingResponse, userResponse] = await Promise.all([
          this.$http({ url: 'tingchechang/lists', method: 'get' }),
          this.$http({ url: 'cheweiyuyue/list', method: 'get' }),
          this.$http({ url: 'yonghu/page', method: 'get', params: { page: 1, limit: 1 } })
        ]);
        
        console.log('停车场响应:', parkingResponse);
        console.log('预约响应:', bookingResponse);
        console.log('用户响应:', userResponse);
        
        if (parkingResponse && parkingResponse.data && parkingResponse.data.code === 0) {
          this.parkingList = parkingResponse.data.data || [];
          this.stats.totalSpaces = this.parkingList.reduce((sum, item) => sum + (item.cheweishuliang || 0), 0);
          console.log('停车场列表:', this.parkingList);
          console.log('总车位数:', this.stats.totalSpaces);
        }
        
        if (bookingResponse && bookingResponse.data && bookingResponse.data.code === 0) {
          this.bookingList = bookingResponse.data.data.list || [];
          console.log('预约列表:', this.bookingList);
          
          const now = new Date();
          const today = new Date(now.getFullYear(), now.getMonth(), now.getDate());
          
          let currentParking = 0;
          let todayBookings = 0;
          let todayIncome = 0;
          
          this.bookingList.forEach(booking => {
            const bookingTime = new Date(booking.yuyueshijian);
            const endTime = new Date(bookingTime.getTime() + booking.yuyueshizhang * 60 * 60 * 1000);
            
            if (now >= bookingTime && now <= endTime && booking.ispay !== '已取消') {
              currentParking++;
            }
            
            if (bookingTime >= today && booking.ispay === '已支付') {
              todayBookings++;
              todayIncome += booking.zongfeiyong || 0;
            }
          });
          
          this.stats.currentParking = currentParking;
          this.stats.todayBookings = todayBookings;
          this.stats.todayIncome = todayIncome;
          
          if (this.stats.totalSpaces > 0) {
            this.stats.occupancyRate = Math.round((currentParking / this.stats.totalSpaces) * 100);
          }
          
          console.log('统计数据:', this.stats);
        }
        
        if (userResponse && userResponse.data && userResponse.data.code === 0) {
          this.stats.totalUsers = userResponse.data.data.total || 0;
        }
      } catch (error) {
        console.error('获取统计数据失败:', error);
        this.$message.error('获取统计数据失败');
      }
    },
    async getRecentActivities() {
      try {
        const response = await this.$http({ url: 'cheweiyuyue/list', method: 'get' });
        if (response && response.data && response.data.code === 0) {
          const bookingList = response.data.data.list || [];
          const sortedBookings = bookingList.sort((a, b) => new Date(b.addtime) - new Date(a.addtime)).slice(0, 5);
          
          this.recentActivities = sortedBookings.map(booking => ({
            time: new Date(booking.addtime).toLocaleString('zh-CN'),
            type: booking.ispay === '已支付' ? '预约' : '待支付',
            description: `用户${booking.zhanghao}预约了${booking.chechangmingcheng}的车位`
          }));
        }
      } catch (error) {
        console.error('获取最近活动失败:', error);
        this.recentActivities = [
          { time: '2026-03-04 15:30', type: '预约', description: '用户张三预约了车位A12' },
          { time: '2026-03-04 14:20', type: '停车', description: '车辆粤A12345进入停车场' },
          { time: '2026-03-04 13:15', type: '离开', description: '车辆粤B67890离开停车场' },
          { time: '2026-03-04 12:00', type: '缴费', description: '用户李四缴纳停车费20元' },
          { time: '2026-03-04 11:45', type: '预约', description: '用户王五预约了车位B08' }
        ];
      }
    },
    async fetchChartData() {
      this.loading = true;
      try {
        const response = await this.$http({ url: 'chart/allData', method: 'get' });
        
        if (response && response.data && response.data.code === 0) {
          const chartDataFromApi = response.data.data;
          
          // 更新车位使用情况
          this.chartData.parkingUsage = {
            seriesData: chartDataFromApi.parkingUsage.seriesData
          };
          
          // 更新预约趋势
          this.chartData.bookingTrend = {
            xData: chartDataFromApi.bookingTrend.xData,
            seriesData: chartDataFromApi.bookingTrend.seriesData
          };
          
          // 更新收入统计
          this.chartData.incomeData = {
            xData: chartDataFromApi.incomeData.xData,
            seriesData: chartDataFromApi.incomeData.seriesData
          };
          
          // 更新停车场使用率
          this.chartData.parkingLotUsage = {
            xData: chartDataFromApi.parkingLotUsage.xData,
            seriesData: chartDataFromApi.parkingLotUsage.seriesData
          };
          
          // 更新用户预约分布
          this.chartData.userBookingDistribution = {
            xData: chartDataFromApi.userBookingDistribution.xData,
            seriesData: chartDataFromApi.userBookingDistribution.seriesData
          };
          
          // 更新统计数据
          this.stats.totalSpaces = chartDataFromApi.parkingUsage.totalSpaces;
          this.stats.currentParking = chartDataFromApi.parkingUsage.usedSpaces;
          this.stats.occupancyRate = Math.round(chartDataFromApi.parkingUsage.usageRate);
        }
      } catch (error) {
        console.error('获取图表数据失败:', error);
        // 使用模拟数据
        this.useMockData();
      } finally {
        this.loading = false;
      }
    },
    useMockData() {
      // 模拟车位使用情况
      this.chartData.parkingUsage = {
        seriesData: [
          { value: 85, name: '已使用' },
          { value: 115, name: '空闲' }
        ]
      };
      
      // 模拟预约趋势
      this.chartData.bookingTrend = {
        xData: ['2023-02-11', '2023-02-12', '2023-02-13', '2023-02-14', '2023-02-15', '2023-02-16', '2023-02-17'],
        seriesData: [12, 15, 10, 18, 20, 16, 22]
      };
      
      // 模拟收入统计
      this.chartData.incomeData = {
        xData: ['2022-09', '2022-10', '2022-11', '2022-12', '2023-01', '2023-02'],
        seriesData: [12000, 15000, 18000, 22000, 19000, 25000]
      };
      
      // 模拟停车场使用率
      this.chartData.parkingLotUsage = {
        xData: ['停车场A', '停车场B', '停车场C', '停车场D'],
        seriesData: [65, 45, 80, 30]
      };
      
      // 模拟用户预约分布
      this.chartData.userBookingDistribution = {
        xData: ['user1', 'user2', 'user3', 'user4', 'user5'],
        seriesData: [5, 3, 7, 2, 4]
      };
    },
    navigateTo(path) {
      this.$router.push(path);
    }
  }
};
</script>

<style lang="scss" scoped>
.home-container {
  padding: 20px;
  background: #f5f7fa;
  min-height: calc(100vh - 60px);
}

.welcome-section {
  text-align: center;
  padding: 30px 0;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 12px;
  margin-bottom: 24px;
  color: white;
  
  h1 {
    font-size: 28px;
    margin-bottom: 8px;
    font-weight: 600;
  }
  
  p {
    font-size: 16px;
    opacity: 0.9;
  }
}

.dashboard-section {
  margin-bottom: 24px;
}

.section-title {
  font-size: 20px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 16px;
  padding-left: 12px;
  border-left: 4px solid #409eff;
}

.card-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(280px, 1fr));
  gap: 16px;
}

.stat-card {
  transition: all 0.3s ease;
  
  &:hover {
    transform: translateY(-4px);
    box-shadow: 0 8px 24px rgba(0, 0, 0, 0.12);
  }
}

.stat-content {
  display: flex;
  align-items: center;
  padding: 8px;
}

.stat-icon {
  width: 60px;
  height: 60px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 16px;
  
  i {
    font-size: 28px;
    color: white;
  }
  
  &.parking {
    background: linear-gradient(135deg, #409eff, #79bbff);
  }
  
  &.vehicle {
    background: linear-gradient(135deg, #67c23a, #95d475);
  }
  
  &.user {
    background: linear-gradient(135deg, #e6a23c, #eebe77);
  }
  
  &.order {
    background: linear-gradient(135deg, #f56c6c, #f89898);
  }
  
  &.income {
    background: linear-gradient(135deg, #909399, #b1b3b8);
  }
}

.action-card.console-card {
  .action-icon.console {
    background: linear-gradient(135deg, #38bdf8, #0ea5e9);
  }
  
  &:hover {
    box-shadow: 0 8px 24px rgba(14, 165, 233, 0.2);
  }
}

.stat-info {
  flex: 1;
}

.stat-value {
  font-size: 28px;
  font-weight: 700;
  color: #303133;
  margin-bottom: 4px;
}

.stat-label {
  font-size: 14px;
  color: #909399;
}

.chart-section {
  margin-bottom: 24px;
}

.chart-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(400px, 1fr));
  gap: 16px;
}

.chart-item {
  height: 400px;
  
  &.full-width {
    grid-column: 1 / -1;
  }
}

.activity-section {
  margin-bottom: 24px;
}

.quick-actions {
  margin-bottom: 24px;
}

.actions-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));
  gap: 16px;
}

.action-card {
  cursor: pointer;
  transition: all 0.3s ease;
  
  &:hover {
    transform: translateY(-4px);
    box-shadow: 0 8px 24px rgba(0, 0, 0, 0.12);
  }
}

.action-content {
  display: flex;
  align-items: center;
  padding: 8px;
}

.action-icon {
  width: 50px;
  height: 50px;
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 16px;
  
  i {
    font-size: 24px;
    color: white;
  }
  
  &.parking {
    background: linear-gradient(135deg, #409eff, #79bbff);
  }
  
  &.user {
    background: linear-gradient(135deg, #67c23a, #95d475);
  }
  
  &.order {
    background: linear-gradient(135deg, #e6a23c, #eebe77);
  }
  
  &.notice {
    background: linear-gradient(135deg, #f56c6c, #f89898);
  }

  &.console {
    background: linear-gradient(135deg, #38bdf8, #0ea5e9);
  }
}

.action-info {
  flex: 1;
}

.action-title {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 4px;
}

.action-desc {
  font-size: 13px;
  color: #909399;
}

@media (max-width: 768px) {
  .card-grid {
    grid-template-columns: 1fr;
  }
  
  .chart-grid {
    grid-template-columns: 1fr;
  }
  
  .chart-item.full-width {
    grid-column: 1;
  }
  
  .actions-grid {
    grid-template-columns: 1fr;
  }
}
</style>
