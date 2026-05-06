<template>
  <div class="console-container">
    <div class="header">
      <div class="title">
        <i class="el-icon-monitor"></i> 智慧停车中控台
      </div>
      <div class="time">{{ currentTime }}</div>
    </div>
    
    <div class="content-grid">
      <!-- 左侧：车辆入场控制 -->
      <div class="panel entry-panel">
        <div class="panel-header">
          <h3><i class="el-icon-download"></i> 车辆入场模拟</h3>
        </div>
        <div class="panel-body">
          <div class="form-group">
            <label>选择停车场</label>
            <el-select v-model="entryForm.parkingId" placeholder="请选择停车场" class="full-width">
              <el-option 
                v-for="item in parkingList" 
                :key="item.id" 
                :label="item.chechangmingcheng + ' (剩余:' + (item.kongcheweishu || 0) + ')'" 
                :value="item.id">
              </el-option>
            </el-select>
          </div>
          <div class="form-group">
            <label>车牌号码</label>
            <el-input v-model="entryForm.plateNumber" placeholder="例如：11111" class="full-width">
              <template #prepend>豫A</template>
            </el-input>
          </div>
          <div class="action-btn">
            <el-button type="primary" class="glow-btn" :loading="loading.entry" @click="handleEntry">
              模拟入场
            </el-button>
          </div>
        </div>
      </div>
      
      <!-- 中间：实时状态与日志 -->
      <div class="panel status-panel">
        <div class="panel-header">
          <h3><i class="el-icon-data-line"></i> 系统实时日志</h3>
        </div>
        <div class="panel-body log-container" ref="logContainer">
          <div v-for="(log, index) in logs" :key="index" class="log-item" :class="log.type">
            <span class="log-time">[{{ log.time }}]</span>
            <span class="log-content">{{ log.message }}</span>
          </div>
          <div v-if="logs.length === 0" class="empty-log">暂无活动日志...</div>
        </div>
      </div>
      
      <!-- 右侧：车辆出场控制 -->
      <div class="panel exit-panel">
        <div class="panel-header">
          <h3><i class="el-icon-upload2"></i> 车辆出场模拟</h3>
        </div>
        <div class="panel-body">
          <div class="form-group">
            <label>车牌号码</label>
            <el-input v-model="exitForm.plateNumber" placeholder="例如：11111" class="full-width">
              <template #prepend>豫A</template>
            </el-input>
          </div>
          <div class="fee-display" v-if="exitResult">
            <div class="fee-item">
              <span>停车时长：</span>
              <strong>{{ exitResult.duration }} 小时</strong>
            </div>
            <div class="fee-item">
              <span>应付金额：</span>
              <strong class="price">¥ {{ exitResult.fee }}</strong>
            </div>
          </div>
          <div class="action-btn">
            <el-button type="success" class="glow-btn-success" :loading="loading.exit" @click="handleExit">
              模拟出场结算
            </el-button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
export default {
  data() {
    return {
      currentTime: '',
      timer: null,
      parkingList: [],
      entryForm: {
        parkingId: '',
        plateNumber: ''
      },
      exitForm: {
        plateNumber: ''
      },
      exitResult: null,
      loading: {
        entry: false,
        exit: false
      },
      logs: []
    };
  },
  mounted() {
    this.startTimer();
    this.getParkingList();
    this.addLog('system', '系统初始化完成，等待指令...');
    this.addLog('info', '连接硬件接口成功 (模拟)');
  },
  beforeDestroy() { // Vue 2
    if (this.timer) clearInterval(this.timer);
  },
  beforeUnmount() { // Vue 3 compatibility
    if (this.timer) clearInterval(this.timer);
  },
  methods: {
    startTimer() {
      this.updateTime();
      this.timer = setInterval(this.updateTime, 1000);
    },
    updateTime() {
      const now = new Date();
      this.currentTime = now.toLocaleString();
    },
    async getParkingList() {
      try {
        const { data } = await this.$http({
          url: "tingchechang/page",
          method: "get",
          params: { page: 1, limit: 100 }
        });
        if (data && data.code === 0) {
          this.parkingList = data.data.list;
        }
      } catch (e) {
        this.addLog('error', '获取停车场列表失败');
      }
    },
    addLog(type, message) {
      const now = new Date();
      const timeStr = `${now.getHours().toString().padStart(2, '0')}:${now.getMinutes().toString().padStart(2, '0')}:${now.getSeconds().toString().padStart(2, '0')}`;
      this.logs.unshift({ type, message, time: timeStr });
      if (this.logs.length > 50) this.logs.pop();
    },
    async handleEntry() {
      if (!this.entryForm.parkingId || !this.entryForm.plateNumber) {
        this.$message.warning('请选择停车场并输入车牌号');
        return;
      }
      
      const fullPlate = this.entryForm.plateNumber.startsWith('豫A') ? this.entryForm.plateNumber : '豫A' + this.entryForm.plateNumber;
      this.loading.entry = true;
      this.addLog('info', `识别到车辆 ${fullPlate} 接近入口...`);
      
      // 模拟硬件延迟
      setTimeout(async () => {
        try {
          // 1. 查找停车场信息
          const parkingLot = this.parkingList.find(p => p.id === this.entryForm.parkingId);
          if (!parkingLot) throw new Error('停车场不存在');
          
          if (parkingLot.kongcheweishu <= 0) {
             this.addLog('error', `车辆 ${fullPlate} 入场失败：车位已满`);
             this.$message.error('车位已满，无法入场');
             this.loading.entry = false;
             return;
          }

          // 2. 创建预约记录 (作为入场记录)
          // 注意：这里我们模拟一个“已支付”状态的记录，或者创建一个新的状态“使用中”
          // 为了简化，我们创建一个“已预约”记录，模拟入场
          const record = {
            yuyuebianhao: new Date().getTime().toString(),
            chechangbianhao: parkingLot.id, // 这里必须存ID，因为后端 Controller 使用 selectById
            chechangmingcheng: parkingLot.chechangmingcheng,
            // cheweizhuangtai: '已使用', // 数据库中没有这个字段，去掉
            tupian: parkingLot.tupian,
            weizhi: parkingLot.weizhi,
            xiaoshijiage: parkingLot.xiaoshijiage,
            yuyueshijian: new Date().toLocaleString('zh-CN', { hour12: false }).replace(/\//g, '-'), // 格式化时间
            yuyueshizhang: 0, // 暂未结算
            zongfeiyong: 0,
            chepaihao: fullPlate,
            ispay: '未支付', // 使用标准状态
            zhanghao: 'admin_sim', // 模拟用户
            nicheng: '临时用户',
            yuyuezhuangtai: '正常' // 必填字段
          };
          
          // 调用后端保存接口 (如果有)
          await this.$http({
            url: "cheweiyuyue/save",
            method: "post",
            data: record
          });

          // 3. 更新车位数量
          // 这里为了演示，我们只在前端模拟更新，或者调用 update 接口
          // 实际应该调用后端接口减少车位，这里假设 save 会触发或者手动触发
          // 模拟：
          parkingLot.kongcheweishu--;
          
          this.addLog('success', `车辆 ${fullPlate} 入场成功！道闸已开启`);
          this.addLog('system', `停车场 [${parkingLot.chechangmingcheng}] 剩余车位: ${parkingLot.kongcheweishu}`);
          this.$message.success('模拟入场成功');
          
          // 刷新列表以获取最新数据
          // this.getParkingList(); 
          
        } catch (e) {
          console.error(e);
          this.addLog('error', `车辆 ${fullPlate} 入场处理异常`);
        } finally {
          this.loading.entry = false;
        }
      }, 1500);
    },
    async handleExit() {
      if (!this.exitForm.plateNumber) {
        this.$message.warning('请输入车牌号');
        return;
      }
      
      const fullPlate = this.exitForm.plateNumber.startsWith('豫A') ? this.exitForm.plateNumber : '豫A' + this.exitForm.plateNumber;
      this.loading.exit = true;
      this.exitResult = null;
      this.addLog('info', `识别到车辆 ${fullPlate} 接近出口...`);
      
      setTimeout(async () => {
        try {
          // 1. 查找该车辆的最后一条“入场中”或“已预约”记录
          const { data } = await this.$http({
            url: "cheweiyuyue/page",
            method: "get",
            params: {
              page: 1,
              limit: 1,
              chepaihao: fullPlate,
              ispay: '未支付', // 查找未支付的记录
              sort: 'id',
              order: 'desc'
            }
          });
          
          if (data && data.code === 0 && data.data.list.length > 0) {
            const lastRecord = data.data.list[0];
            
            // 模拟计算费用
            const duration = (Math.random() * 5 + 1).toFixed(1); // 随机 1-6 小时
            const pricePerHour = lastRecord.xiaoshijiage || 10;
            const fee = (duration * pricePerHour).toFixed(2);
            
            this.exitResult = {
              duration,
              fee
            };
            
            // 更新记录状态
            lastRecord.ispay = '已支付';
            lastRecord.yuyuezhuangtai = '已出场'; // 标记为已出场，方便图表统计过滤
            lastRecord.zongfeiyong = fee;
            lastRecord.yuyueshizhang = duration;
            
            await this.$http({
              url: "cheweiyuyue/update",
              method: "post",
              data: lastRecord
            });
            
            this.addLog('success', `车辆 ${fullPlate} 出场成功！停车时长 ${duration}h, 费用 ¥${fee}`);
            this.addLog('system', `道闸已开启，祝您一路顺风`);
            this.$message.success(`出场成功，收费 ${fee} 元`);
            
            // 恢复车位 (后端逻辑已补齐，此处更新前端显示)
             const parkingLot = this.parkingList.find(p => p.id === lastRecord.chechangbianhao);
             if (parkingLot) {
                 parkingLot.kongcheweishu++;
                 this.addLog('system', `停车场 [${parkingLot.chechangmingcheng}] 车位已释放`);
             }

          } else {
            this.addLog('warning', `未找到车辆 ${fullPlate} 的入场记录`);
            this.$message.warning('未找到入场记录');
          }
        } catch (e) {
          console.error(e);
          this.addLog('error', `车辆 ${fullPlate} 出场处理异常`);
        } finally {
          this.loading.exit = false;
        }
      }, 1500);
    }
  }
};
</script>

<style scoped>
.console-container {
  background-color: #0b1120;
  min-height: calc(100vh - 60px);
  padding: 20px;
  color: #e2e8f0;
  font-family: 'Consolas', 'Monaco', monospace;
}

.header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
  padding-bottom: 16px;
  border-bottom: 1px solid #1e293b;
}

.title {
  font-size: 24px;
  font-weight: bold;
  color: #38bdf8;
  display: flex;
  align-items: center;
  gap: 12px;
}

.time {
  font-size: 18px;
  color: #94a3b8;
}

.content-grid {
  display: grid;
  grid-template-columns: 1fr 1.5fr 1fr;
  gap: 20px;
  height: calc(100vh - 160px);
}

.panel {
  background-color: #1e293b;
  border-radius: 8px;
  border: 1px solid #334155;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.panel-header {
  background-color: #0f172a;
  padding: 16px;
  border-bottom: 1px solid #334155;
}

.panel-header h3 {
  margin: 0;
  font-size: 16px;
  color: #e2e8f0;
  display: flex;
  align-items: center;
  gap: 8px;
}

.panel-body {
  padding: 20px;
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.form-group label {
  display: block;
  margin-bottom: 8px;
  color: #94a3b8;
  font-size: 14px;
}

.full-width {
  width: 100%;
}

.action-btn {
  margin-top: auto;
  text-align: center;
}

.glow-btn {
  width: 100%;
  height: 48px;
  font-size: 16px;
  background: linear-gradient(135deg, #0ea5e9 0%, #0284c7 100%);
  border: none;
  box-shadow: 0 0 15px rgba(14, 165, 233, 0.4);
}

.glow-btn:hover {
  box-shadow: 0 0 25px rgba(14, 165, 233, 0.6);
}

.glow-btn-success {
  width: 100%;
  height: 48px;
  font-size: 16px;
  background: linear-gradient(135deg, #22c55e 0%, #16a34a 100%);
  border: none;
  box-shadow: 0 0 15px rgba(34, 197, 94, 0.4);
}

.glow-btn-success:hover {
  box-shadow: 0 0 25px rgba(34, 197, 94, 0.6);
}

.log-container {
  background-color: #000;
  overflow-y: auto;
  font-family: 'Courier New', Courier, monospace;
  padding: 10px;
}

.log-item {
  margin-bottom: 8px;
  font-size: 13px;
  line-height: 1.4;
  border-bottom: 1px dashed #333;
  padding-bottom: 4px;
}

.log-time {
  color: #64748b;
  margin-right: 8px;
}

.log-item.info .log-content { color: #38bdf8; }
.log-item.success .log-content { color: #4ade80; }
.log-item.error .log-content { color: #f87171; }
.log-item.warning .log-content { color: #fbbf24; }
.log-item.system .log-content { color: #94a3b8; }

.empty-log {
  color: #475569;
  text-align: center;
  margin-top: 40px;
}

.fee-display {
  background-color: #0f172a;
  padding: 16px;
  border-radius: 8px;
  border: 1px solid #334155;
  margin-bottom: 20px;
}

.fee-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
  color: #cbd5e1;
}

.fee-item:last-child {
  margin-bottom: 0;
  padding-top: 8px;
  border-top: 1px dashed #334155;
}

.price {
  color: #facc15;
  font-size: 20px;
}

/* 适配 Element UI 深色模式 */
:deep(.el-input__inner), 
:deep(.el-select .el-input__inner) {
  background-color: #0f172a !important;
  border-color: #334155 !important;
  color: #e2e8f0 !important;
}

:deep(.el-input-group__prepend) {
  background-color: #1e293b !important;
  border-color: #334155 !important;
  color: #94a3b8 !important;
}

/* 滚动条美化 */
.log-container::-webkit-scrollbar {
  width: 6px;
}
.log-container::-webkit-scrollbar-track {
  background: #0f172a;
}
.log-container::-webkit-scrollbar-thumb {
  background: #334155;
  border-radius: 3px;
}
</style>