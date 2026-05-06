<template>
  <div class="main-content">
    <!-- 标题栏 -->
    <div class="breadcrumb">
      <el-breadcrumb separator="/">
        <el-breadcrumb-item>评价管理</el-breadcrumb-item>
      </el-breadcrumb>
    </div>

    <!-- 搜索区域 -->
    <div class="search-form">
      <el-form :inline="true" :model="searchForm" class="demo-form-inline">
        <el-form-item label="停车场">
          <el-input v-model="searchForm.chechangmingcheng" placeholder="请输入停车场名称" clearable></el-input>
        </el-form-item>
        <el-form-item label="用户账号">
          <el-input v-model="searchForm.zhanghao" placeholder="请输入用户账号" clearable></el-input>
        </el-form-item>
        <el-form-item label="评分">
          <el-select v-model="searchForm.pingfen" placeholder="请选择评分" clearable>
            <el-option label="1星" :value="1"></el-option>
            <el-option label="2星" :value="2"></el-option>
            <el-option label="3星" :value="3"></el-option>
            <el-option label="4星" :value="4"></el-option>
            <el-option label="5星" :value="5"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </div>

    <!-- 数据表格 -->
    <div class="data-table">
      <el-table
        v-loading="loading"
        :data="tableData"
        border
        style="width: 100%"
        @selection-change="handleSelectionChange"
      >
        <el-table-column type="selection" width="55"></el-table-column>
        <el-table-column prop="id" label="ID" width="80"></el-table-column>
        <el-table-column prop="chechangmingcheng" label="停车场" min-width="150"></el-table-column>
        <el-table-column prop="zhanghao" label="用户账号" min-width="120"></el-table-column>
        <el-table-column prop="nicheng" label="用户昵称" min-width="120"></el-table-column>
        <el-table-column prop="pingfen" label="评分" width="150">
          <template #default="scope">
            <el-rate v-model="scope.row.pingfen" disabled show-score text-color="#ff9900"></el-rate>
          </template>
        </el-table-column>
        <el-table-column prop="neirong" label="评价内容" min-width="200" show-overflow-tooltip></el-table-column>
        <el-table-column prop="pingjiashijian" label="评价时间" width="180"></el-table-column>
        <el-table-column label="操作" width="180" fixed="right" align="center">
          <template #default="scope">
            <div class="action-buttons">
              <el-button type="primary" size="small" @click="handleView(scope.row)">查看</el-button>
              <el-button type="danger" size="small" @click="handleDelete(scope.row)">删除</el-button>
            </div>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <!-- 分页 -->
    <div class="pagination">
      <el-pagination
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
        :current-page="page"
        :page-sizes="[10, 20, 50, 100]"
        :page-size="limit"
        layout="total, sizes, prev, pager, next, jumper"
        :total="total"
      ></el-pagination>
    </div>

    <!-- 查看详情弹窗 -->
    <el-dialog
      v-model="dialogVisible"
      title="评价详情"
      width="60%"
      :close-on-click-modal="false"
    >
      <div class="detail-content" v-if="currentRow">
        <div class="detail-item">
          <span class="label">停车场：</span>
          <span class="value">{{ currentRow.chechangmingcheng }}</span>
        </div>
        <div class="detail-item">
          <span class="label">用户账号：</span>
          <span class="value">{{ currentRow.zhanghao }}</span>
        </div>
        <div class="detail-item">
          <span class="label">用户昵称：</span>
          <span class="value">{{ currentRow.nicheng }}</span>
        </div>
        <div class="detail-item">
          <span class="label">评分：</span>
          <span class="value">
            <el-rate v-model="currentRow.pingfen" disabled show-score text-color="#ff9900"></el-rate>
          </span>
        </div>
        <div class="detail-item">
          <span class="label">评价时间：</span>
          <span class="value">{{ currentRow.pingjiashijian }}</span>
        </div>
        <div class="detail-item">
          <span class="label">评价内容：</span>
        </div>
        <div class="detail-content-text">
          {{ currentRow.neirong }}
        </div>
      </div>
      <template #footer>
        <el-button @click="dialogVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script>
export default {
  data() {
    return {
      loading: false,
      tableData: [],
      total: 0,
      page: 1,
      limit: 10,
      searchForm: {
        chechangmingcheng: '',
        zhanghao: '',
        pingfen: null
      },
      selectedRows: [],
      dialogVisible: false,
      currentRow: null
    }
  },
  mounted() {
    this.getList()
  },
  methods: {
    // 获取列表数据
    async getList() {
      this.loading = true
      try {
        const params = {
          page: this.page,
          limit: this.limit,
          ...this.searchForm
        }
        const response = await this.$http({
          url: 'pingjia/page',
          method: 'get',
          params: params
        })
        if (response && response.data && response.data.code === 0) {
          this.tableData = response.data.data.list || []
          this.total = response.data.data.total || 0
        } else {
          this.$message.error(response?.data?.msg || '获取数据失败')
        }
      } catch (error) {
        console.error('获取评价列表失败:', error)
        this.$message.error('获取评价列表失败')
      } finally {
        this.loading = false
      }
    },
    // 搜索
    handleSearch() {
      this.page = 1
      this.getList()
    },
    // 重置
    handleReset() {
      this.searchForm = {
        chechangmingcheng: '',
        zhanghao: '',
        pingfen: null
      }
      this.page = 1
      this.getList()
    },
    // 分页大小变化
    handleSizeChange(val) {
      this.limit = val
      this.getList()
    },
    // 页码变化
    handleCurrentChange(val) {
      this.page = val
      this.getList()
    },
    // 选择变化
    handleSelectionChange(val) {
      this.selectedRows = val
    },
    // 查看详情
    handleView(row) {
      this.currentRow = row
      this.dialogVisible = true
    },
    // 删除
    handleDelete(row) {
      this.$confirm('确定要删除这条评价吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(async () => {
        try {
          const response = await this.$http({
            url: `pingjia/delete`,
            method: 'post',
            data: [row.id]
          })
          if (response && response.data && response.data.code === 0) {
            this.$message.success('删除成功')
            this.getList()
          } else {
            this.$message.error(response?.data?.msg || '删除失败')
          }
        } catch (error) {
          console.error('删除评价失败:', error)
          this.$message.error('删除失败')
        }
      }).catch(() => {})
    }
  }
}
</script>

<style lang="scss" scoped>
.main-content {
  padding: 20px;

  .breadcrumb {
    margin-bottom: 20px;
  }

  .search-form {
    background: #fff;
    padding: 20px;
    border-radius: 4px;
    margin-bottom: 20px;
  }

  .data-table {
    background: #fff;
    padding: 20px;
    border-radius: 4px;
    margin-bottom: 20px;
  }

  .pagination {
    background: #fff;
    padding: 20px;
    border-radius: 4px;
    text-align: right;
  }

  .action-buttons {
    display: flex;
    justify-content: center;
    gap: 10px;
  }
}

.detail-content {
  .detail-item {
    display: flex;
    margin-bottom: 15px;

    .label {
      width: 100px;
      color: #606266;
      font-weight: 500;
    }

    .value {
      flex: 1;
      color: #303133;
    }
  }

  .detail-content-text {
    padding: 15px;
    background: #f5f7fa;
    border-radius: 4px;
    line-height: 1.8;
    color: #606266;
    min-height: 100px;
  }
}
</style>
