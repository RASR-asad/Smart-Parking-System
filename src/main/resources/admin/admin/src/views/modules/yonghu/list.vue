<template>
  <div class="user-management">
    <!-- 页面标题 -->
    <div class="page-header">
      <h2>用户管理</h2>
      <p>管理系统用户信息</p>
    </div>
    
    <!-- 搜索和操作区域 -->
    <div class="action-bar">
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="账号">
          <el-input 
            v-model="searchForm.zhanghao" 
            placeholder="请输入账号" 
            clearable
            class="search-input"
          ></el-input>
        </el-form-item>
        <el-form-item>
          <el-button 
            type="primary" 
            @click="search()"
            class="search-btn"
          >
            <i class="el-icon-search"></i> 查询
          </el-button>
        </el-form-item>
      </el-form>
      
      <div class="action-buttons">

        <el-button 
          type="danger" 
          @click="deleteHandler()"
          :disabled="dataListSelections.length <= 0"
          v-if="isAuth('yonghu','删除')"
          class="action-btn delete-btn"
        >
          <i class="el-icon-delete"></i> 批量删除
        </el-button>
      </div>
    </div>
    
    <!-- 数据表格 -->
    <div class="table-container">
      <el-table 
        :data="dataList" 
        v-loading="dataListLoading"
        @selection-change="selectionChangeHandler"
        class="data-table"
        stripe
        border
      >
        <el-table-column type="selection" width="55" align="center"></el-table-column>
        <el-table-column type="index" width="60" label="索引" align="center"></el-table-column>
        <el-table-column prop="zhanghao" label="账号" min-width="120"></el-table-column>
        <el-table-column prop="nicheng" label="昵称" min-width="100"></el-table-column>
        <el-table-column prop="xingbie" label="性别" width="80" align="center"></el-table-column>
        <el-table-column prop="touxiang" label="头像" width="120" align="center">
          <template #default="{ row }">
            <el-avatar 
              v-if="row.touxiang" 
              :size="48"
              :src="row.touxiang.substring(0,4)=='http' ? row.touxiang.split(',')[0] : $base.url+row.touxiang.split(',')[0]"
            ></el-avatar>
            <el-avatar v-else :size="48" icon="el-icon-user"></el-avatar>
          </template>
        </el-table-column>
        <el-table-column prop="lianxidianhua" label="联系电话" min-width="120"></el-table-column>
        <el-table-column prop="chepaihao" label="车牌号" min-width="120"></el-table-column>
        <el-table-column label="操作" width="160" fixed="right">
          <template #default="{ row }">
            <el-button 
              type="primary" 
              size="small" 
              @click="addOrUpdateHandler(row.id)"
              v-if="isAuth('yonghu','修改')"
              class="table-btn edit-btn"
            >
              <i class="el-icon-edit"></i> 修改
            </el-button>
            <el-button 
              type="danger" 
              size="small" 
              @click="deleteHandler(row.id)"
              v-if="isAuth('yonghu','删除')"
              class="table-btn delete-btn"
            >
              <i class="el-icon-delete"></i> 删除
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
        :page-sizes="[10, 20, 30, 50]"
        :page-size="pageSize"
        layout="total, sizes, prev, pager, next, jumper"
        :total="totalPage"
        background
        class="pagination"
      ></el-pagination>
    </div>
    
    <!-- 添加/修改页面 -->
    <add-or-update 
      v-if="addOrUpdateFlag" 
      :parent="this" 
      ref="addOrUpdate"
    ></add-or-update>
  </div>
</template>

<script>
import AddOrUpdate from "./add-or-update";

export default {
  data() {
    return {
      searchForm: {
        zhanghao: ""
      },
      form: {},
      dataList: [],
      pageIndex: 1,
      pageSize: 10,
      totalPage: 0,
      dataListLoading: false,
      dataListSelections: [],
      showFlag: true,
      addOrUpdateFlag: false
    };
  },
  created() {
    this.init();
    this.getDataList();
  },
  mounted() {
  },
  filters: {
    htmlfilter: function (val) {
      return val.replace(/<[^>]*>/g).replace(/undefined/g,'');
    }
  },
  components: {
    AddOrUpdate,
  },
  methods: {
    init () {
    },
    search() {
      this.pageIndex = 1;
      this.getDataList();
    },

    // 获取数据列表
    getDataList() {
      this.dataListLoading = true;
      let params = {
        page: this.pageIndex,
        limit: this.pageSize,
        sort: 'id',
        order: 'desc',
      }
      if(this.searchForm.zhanghao!='' && this.searchForm.zhanghao!=undefined){
        params['zhanghao'] = '%' + this.searchForm.zhanghao + '%'
      }
      this.$http({
        url: "yonghu/page",
        method: "get",
        params: params
      }).then(({ data }) => {
        if (data && data.code === 0) {
          this.dataList = data.data.list;
          this.totalPage = data.data.total;
        } else {
          this.dataList = [];
          this.totalPage = 0;
        }
        this.dataListLoading = false;
      }).catch(() => {
        this.dataList = [];
        this.totalPage = 0;
        this.dataListLoading = false;
      });
    },
    // 每页数
    sizeChangeHandle(val) {
      this.pageSize = val;
      this.pageIndex = 1;
      this.getDataList();
    },
    // 当前页
    currentChangeHandle(val) {
      this.pageIndex = val;
      this.getDataList();
    },
    // 多选
    selectionChangeHandler(val) {
      this.dataListSelections = val;
    },
    // 添加/修改
    addOrUpdateHandler(id, type) {
      this.showFlag = false;
      this.addOrUpdateFlag = true;
      if(type!='info'){
        type = 'else';
      }
      this.$nextTick(() => {
        if(this.$refs.addOrUpdate) {
          this.$refs.addOrUpdate.init(id, type);
        }
      });
    },
    // 下载
    download(file){
      window.open(`${file}`)
    },
    // 删除
    deleteHandler(id) {
      var ids = id
        ? [id]
        : this.dataListSelections.map(item => {
            return item.id;
          });
      this.$confirm(`确定进行[${id ? "删除" : "批量删除"}]操作?`, "提示", {
        confirmButtonText: "确定",
        cancelButtonText: "取消",
        type: "warning"
      }).then(() => {
        this.$http({
          url: "yonghu/delete",
          method: "post",
          data: ids
        }).then(({ data }) => {
          if (data && data.code === 0) {
            this.$message({
              message: "操作成功",
              type: "success",
              duration: 1500,
              onClose: () => {
                this.search();
              }
            });
          } else {
            this.$message.error(data.msg);
          }
        }).catch(() => {
          this.$message.error('操作失败，请重试');
        });
      }).catch(() => {
        // 捕获取消操作，防止报错
      });
    }
  }
};
</script>

<style lang="scss" scoped>
.user-management {
  background: white;
  border-radius: 8px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
  padding: 20px;
  
  .page-header {
    margin-bottom: 24px;
    
    h2 {
      font-size: 20px;
      font-weight: bold;
      color: #303133;
      margin: 0 0 8px 0;
    }
    
    p {
      font-size: 14px;
      color: #909399;
      margin: 0;
    }
  }
  
  .action-bar {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 20px;
    
    .search-form {
      display: flex;
      align-items: center;
      
      .search-input {
        width: 240px;
        margin-right: 12px;
      }
      
      .search-btn {
        display: flex;
        align-items: center;
        
        i {
          margin-right: 4px;
        }
      }
    }
    
    .action-buttons {
      display: flex;
      gap: 12px;
      
      .action-btn {
        display: flex;
        align-items: center;
        
        i {
          margin-right: 4px;
        }
      }
    }
  }
  
  .table-container {
    margin-bottom: 20px;
    
    .data-table {
      width: 100%;
      
      :deep(.el-table__header-wrapper th) {
        background-color: #f5f7fa;
        font-weight: 500;
        color: #303133;
      }
      
      :deep(.el-table__body-wrapper tr:hover) {
        background-color: #f5f7fa;
      }
      
      :deep(.el-table__body-wrapper tr.el-table__row--striped) {
        background-color: #fafafa;
      }
      
      .table-btn {
        margin-right: 8px;
        
        &:last-child {
          margin-right: 0;
        }
      }
    }
  }
  
  .pagination-container {
    display: flex;
    justify-content: flex-end;
    
    .pagination {
      margin: 0;
    }
  }
}

/* 响应式设计 */
@media (max-width: 768px) {
  .user-management {
    padding: 15px;
    
    .action-bar {
      flex-direction: column;
      align-items: flex-start;
      gap: 12px;
      
      .search-form {
        width: 100%;
        
        .search-input {
          width: 100%;
          margin-right: 0;
          margin-bottom: 8px;
        }
      }
      
      .action-buttons {
        width: 100%;
        justify-content: flex-start;
      }
    }
    
    .table-container {
      overflow-x: auto;
    }
  }
}
</style>