<template>
  <div class="main-content">
    <!-- 添加查询面板 -->
    <div class="search-panel">
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-row :gutter="20">
          <el-col :span="6">
            <el-form-item label="预约编号">
              <el-input 
                v-model="searchForm.yuyuebianhao" 
                placeholder="请输入预约编号"
                clearable
              />
            </el-form-item>
          </el-col>
          <el-col :span="6">
            <el-form-item label="车场名称">
              <el-input 
                v-model="searchForm.chechangmingcheng" 
                placeholder="请输入车场名称"
                clearable
              />
            </el-form-item>
          </el-col>
          <el-col :span="6">
            <el-form-item label="预约状态">
              <el-select 
                v-model="searchForm.yuyuezhuangtai" 
                placeholder="请选择预约状态"
                clearable
              >
                <el-option label="正常" value="正常" />
                <el-option label="已取消" value="已取消" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="6">
            <el-form-item>
              <el-button type="primary" @click="getDataList()" class="search-btn">
                <el-icon><Search /></el-icon>查询
              </el-button>
              <el-button @click="resetSearch()" class="reset-btn">重置</el-button>
            </el-form-item>
          </el-col>
        </el-row>

				<el-row class="action-row">
					<el-button 
						type="danger" 
						@click="deleteHandler()"
						:disabled="dataListSelections.length <= 0"
						v-if="isAuth('cheweiyuyue','删除')"
						class="action-btn delete-btn"
						plain
					>
						删除
					</el-button>
				</el-row>
			</el-form>
		</div>

    <!-- 数据表格 -->
    <div class="table-container">
      <el-table
        :data="dataList"
        border
        v-loading="dataListLoading"
        @selection-change="selectionChangeHandler"
        style="width: 100%"
        class="data-table"
      >
        <el-table-column
          type="selection"
          header-align="center"
          align="center"
          width="50"
        />
        <el-table-column
          label="索引"
          type="index"
          width="70"
          header-align="center"
          align="center"
        />
        <el-table-column
          label="预约编号"
          prop="yuyuebianhao"
          header-align="center"
          align="center"
          min-width="120"
        />
        <el-table-column
          label="车场编号"
          prop="chechangbianhao"
          header-align="center"
          align="center"
          min-width="100"
        />
        <el-table-column
          label="车场名称"
          prop="chechangmingcheng"
          header-align="center"
          align="center"
          min-width="120"
        />
        <el-table-column
          label="图片"
          prop="tupian"
          header-align="center"
          align="center"
          width="120"
        >
          <template #default="scope">
            <div v-if="scope.row.tupian">
              <el-image
                :src="scope.row.tupian.split(',')[0]"
                style="width: 80px; height: 60px"
                fit="cover"
                :preview-src-list="scope.row.tupian.split(',')"
              />
            </div>
            <div v-else>无图片</div>
          </template>
        </el-table-column>
        <el-table-column
          label="位置"
          prop="weizhi"
          header-align="center"
          align="center"
          min-width="150"
        />
        <el-table-column
          label="小时价格"
          prop="xiaoshijiage"
          header-align="center"
          align="center"
          min-width="100"
        />
        <el-table-column
          label="预约时间"
          prop="yuyueshijian"
          header-align="center"
          align="center"
          min-width="160"
        />
        <el-table-column
          label="预约时长"
          prop="yuyueshizhang"
          header-align="center"
          align="center"
          min-width="100"
        />
        <el-table-column
          label="总费用"
          prop="zongfeiyong"
          header-align="center"
          align="center"
          min-width="100"
        />
        <el-table-column
          label="账号"
          prop="zhanghao"
          header-align="center"
          align="center"
          min-width="120"
        />
        <el-table-column
          label="昵称"
          prop="nicheng"
          header-align="center"
          align="center"
          min-width="100"
        />
        <el-table-column
          label="车牌号"
          prop="chepaihao"
          header-align="center"
          align="center"
          min-width="100"
        />
        <el-table-column
          label="预约状态"
          prop="yuyuezhuangtai"
          header-align="center"
          align="center"
          min-width="100"
        >
          <template #default="scope">
            <el-tag :type="scope.row.yuyuezhuangtai === '正常' ? 'success' : 'info'">
              {{ scope.row.yuyuezhuangtai }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column
          label="操作"
          header-align="center"
          align="center"
          width="180"
          fixed="right"
        >
          <template #default="scope">
            <el-button 
              type="warning" 
              size="small" 
              @click="cancelHandler(scope.row.id)"
              v-if="isAuth('cheweiyuyue','取消') && scope.row.yuyuezhuangtai === '正常'"
              class="operation-btn"
            >
              取消
            </el-button>
            <el-button 
              type="primary" 
              size="small" 
              @click="addOrUpdateHandler(scope.row.id)"
              v-if="isAuth('cheweiyuyue','修改')"
              class="operation-btn"
            >
              修改
            </el-button>
            <el-button
              type="danger"
              size="small"
              @click="deleteHandler(scope.row.id)"
              v-if="isAuth('cheweiyuyue','删除')"
              class="operation-btn"
            >
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <!-- 分页 -->
    <div class="pagination-container">
      <el-pagination
        @size-change="sizeChangeHandle"
        @current-change="currentChangeHandle"
        :current-page="pageIndex"
        :page-sizes="[10, 20, 50, 100]"
        :page-size="pageSize"
        :total="totalPage"
        layout="total, sizes, prev, pager, next, jumper"
        background
      />
    </div>

    <!-- 添加/修改弹窗 -->
    <AddOrUpdate
      ref="addOrUpdateRef"
      :parent="this"
      @refreshDataList="getDataList"
    />
  </div>
</template>

<script>
import { Search } from '@element-plus/icons-vue';
import AddOrUpdate from './add-or-update';

export default {
  components: {
    AddOrUpdate,
    Search
  },
  data() {
    return {
      searchForm: {
        yuyuebianhao: '',
        chechangmingcheng: '',
        yuyuezhuangtai: ''
      },
      dataList: [],
      pageIndex: 1,
      pageSize: 10,
      totalPage: 0,
      dataListLoading: false,
      dataListSelections: [],
      addOrUpdateVisible: false
    }
  },
  mounted() {
    this.getDataList()
  },
  methods: {
    // 获取数据列表
    async getDataList() {
      this.dataListLoading = true
      try {
        const params = {
          page: this.pageIndex,
          limit: this.pageSize
        }
        // 只添加有值的搜索条件
        if (this.searchForm.yuyuebianhao) {
          params.yuyuebianhao = this.searchForm.yuyuebianhao
        }
        if (this.searchForm.chechangmingcheng) {
          params.chechangmingcheng = this.searchForm.chechangmingcheng
        }
        if (this.searchForm.yuyuezhuangtai) {
          params.yuyuezhuangtai = this.searchForm.yuyuezhuangtai
        }
        const response = await this.$http({
          url: 'cheweiyuyue/page',
          method: 'get',
          params: params
        })
        
        if (response && response.data && response.data.code === 0) {
          const data = response.data.data
          this.dataList = data.list
          this.totalPage = data.total
        } else {
          this.dataList = []
          this.totalPage = 0
          if (response && response.data && response.data.code === 401) {
            this.$message.error('请先登录')
          }
        }
      } catch (error) {
        console.error('获取数据失败:', error)
        this.dataList = []
        this.totalPage = 0
        this.$message.error('获取数据失败，请稍后重试')
      } finally {
        this.dataListLoading = false
      }
    },
    // 每页数
    sizeChangeHandle(val) {
      this.pageSize = val
      this.pageIndex = 1
      this.getDataList()
    },
    // 当前页
    currentChangeHandle(val) {
      this.pageIndex = val
      this.getDataList()
    },
    // 多选
    selectionChangeHandler(val) {
      this.dataListSelections = val
    },
    // 添加/修改
    addOrUpdateHandler(id) {
      this.addOrUpdateVisible = true
      this.$nextTick(() => {
        this.$refs.addOrUpdateRef.init(id, 'edit')
      })
    },
    // 取消预约
    cancelHandler(id) {
      this.$confirm(
        `确定要取消该预约吗？取消后车位将自动释放。`,
        '提示',
        {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        }
      ).then(() => {
        this.$http({
          url: 'cheweiyuyue/cancel',
          method: 'post',
          data: [id]
        }).then(({ data }) => {
          if (data && data.code === 0) {
            this.$message({
              message: '取消成功',
              type: 'success',
              duration: 1500,
              onClose: () => {
                this.getDataList()
              }
            })
          } else {
            this.$message.error(data.msg)
          }
        })
      })
    },
    // 删除
    deleteHandler(id) {
      var ids = id ? [id] : this.dataListSelections.map(item => item.id)
      this.$confirm(
        `确定对[id=${ids.join(',')}]进行[${id ? '删除' : '批量删除'}]操作?`,
        '提示',
        {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        }
      ).then(() => {
        this.$http({
          url: 'cheweiyuyue/delete',
          method: 'post',
          data: ids
        }).then(({ data }) => {
          if (data && data.code === 0) {
            this.$message({
              message: '操作成功',
              type: 'success',
              duration: 1500,
              onClose: () => {
                this.getDataList()
              }
            })
          } else {
            this.$message.error(data.msg)
          }
        })
      })
    },
    // 重置搜索
    resetSearch() {
      this.searchForm = {
        yuyuebianhao: '',
        chechangmingcheng: '',
        yuyuezhuangtai: ''
      }
      this.getDataList()
    },
  }
}
</script>

<style lang="scss" scoped>
.main-content {
  padding: 20px;
  background-color: #f5f7fa;
  min-height: calc(100vh - 60px);
}

.search-panel {
  background: #fff;
  padding: 20px;
  border-radius: 8px;
  margin-bottom: 20px;
  box-shadow: 0 2px 12px 0 rgba(0,0,0,0.05);

  .search-form {
    .el-form-item {
      margin-bottom: 15px;
      margin-right: 0;
    }

    .el-input,
    .el-select {
      width: 100%;
    }
  }

  .search-btn,
  .reset-btn {
    padding: 10px 20px;
    font-size: 14px;
    border-radius: 4px;
    transition: all 0.3s;

    &:hover {
      transform: translateY(-1px);
      box-shadow: 0 2px 8px rgba(0,0,0,0.15);
    }
  }

  .action-row {
    margin-top: 15px;
    padding-top: 15px;
    border-top: 1px solid #ebeef5;

    .action-btn {
      padding: 10px 20px;
      font-size: 14px;
      border-radius: 4px;
      transition: all 0.3s;
      margin-right: 10px;

      &:hover {
        transform: translateY(-1px);
        box-shadow: 0 2px 8px rgba(0,0,0,0.15);
      }

      i {
        margin-right: 5px;
      }

      &.add-btn {
        background: linear-gradient(135deg, #67c23a 0%, #85ce61 100%);
        border: none;

        &:hover {
          background: linear-gradient(135deg, #85ce61 0%, #67c23a 100%);
        }
      }

      &.delete-btn {
        &:hover {
          background-color: #f56c6c;
          color: #fff;
        }
      }
    }
  }
}

.table-container {
  background: #fff;
  padding: 20px;
  border-radius: 8px;
  margin-bottom: 20px;
  box-shadow: 0 2px 12px 0 rgba(0,0,0,0.05);

  .data-table {
    .el-table__header {
      th {
        background-color: #f5f7fa;
        color: #606266;
        font-weight: 600;
        padding: 12px 0;
      }
    }

    .el-table__row {
      transition: all 0.3s;

      &:hover {
        background-color: #f5f7fa;
      }
    }

    .operation-btn {
      padding: 6px 12px;
      font-size: 12px;
      border-radius: 4px;
      transition: all 0.3s;

      &:hover {
        transform: scale(1.05);
      }
    }
  }
}

.pagination-container {
  background: #fff;
  padding: 15px 20px;
  border-radius: 8px;
  box-shadow: 0 2px 12px 0 rgba(0,0,0,0.05);
  display: flex;
  justify-content: flex-end;

  .el-pagination {
    .el-pagination__total {
      color: #606266;
    }

    .el-pagination__sizes {
      .el-input__inner {
        border-radius: 4px;
      }
    }

    .el-pager {
      li {
        border-radius: 4px;
        transition: all 0.3s;

        &:hover {
          transform: scale(1.1);
        }

        &.active {
          background-color: #409eff;
          color: #fff;
        }
      }
    }
  }
}
</style>