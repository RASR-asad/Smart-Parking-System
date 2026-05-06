<template>
	<div class="main-content">
		<!-- 面包屑导航 -->
		<el-breadcrumb class="breadcrumb" separator="/">
			<el-breadcrumb-item :to="{ path: '/' }">首页</el-breadcrumb-item>
			<el-breadcrumb-item>管理员管理</el-breadcrumb-item>
		</el-breadcrumb>

		<!-- 列表页 -->
		<template v-if="showFlag">
			<div class="search-card">
				<div class="search-area">
					<!-- 左侧查询栏 -->
					<div class="search-left">
						<el-input 
							v-model="searchForm.username" 
							placeholder="请输入账号" 
							clearable
							class="search-input-combo"
						>
							<template #append>
								<el-button 
									type="primary" 
									@click="search()"
									class="search-btn-combo"
								>
									<el-icon><Search /></el-icon>
								</el-button>
							</template>
						</el-input>
					</div>
					
					<!-- 右侧功能按钮 -->
					<div class="search-right">

						<el-button 
							type="danger" 
							@click="batchDeleteHandler()"
							:disabled="dataListSelections.length <= 0"
							v-if="isAuth('users','删除')"
							class="action-btn delete-btn"
							plain
						>
							<el-icon><Delete /></el-icon>
							批量删除
						</el-button>
					</div>
				</div>
			</div>
			
			<div class="table-wrapper">
				<el-table class="tables"
					:stripe='true'
					v-if="isAuth('users','查看')"
					:data="dataList"
					v-loading="dataListLoading"
					element-loading-text="数据加载中..."
					element-loading-background="rgba(255, 255, 255, 0.8)"
					@selection-change="selectionChangeHandler"
					empty-text="暂无数据"
				>
					<el-table-column :resizable='true' type="selection" align="center" width="50" fixed="left"></el-table-column>
					<el-table-column :resizable='true' :sortable='false' label="序号" type="index" width="60" align="center" fixed="left" />
					<el-table-column :resizable='true' :sortable='true' prop="username" label="账号" min-width="140" show-overflow-tooltip>
						<template #default="{ row }">
							<span class="username-text">{{row.username}}</span>
						</template>
					</el-table-column>
					<el-table-column :resizable='true' :sortable='false' prop="password" label="密码" width="100" align="center">
						<template #default="{ row }">
							<span class="password-mask">******</span>
						</template>
					</el-table-column>
					<el-table-column :resizable='true' :sortable='false' prop="role" label="角色" width="120" align="center" show-overflow-tooltip>
						<template #default="{ row }">
							<el-tag size="small" type="info" effect="plain">{{row.role}}</el-tag>
						</template>
					</el-table-column>
					<el-table-column min-width="200" label="操作" fixed="right" align="center" class-name="operation-column">
						<template #default="{ row }">
							<div class="operation-btn-row">
								<el-button 
									v-if="isAuth('users','查看')" 
									type="info" 
									size="small"
									plain
									@click="addOrUpdateHandler(row.id,'info')"
									class="action-btn-item"
								>
									<el-icon><View /></el-icon>
									<span>详情</span>
								</el-button>
								<el-button 
									v-if="isAuth('users','修改')" 
									type="primary" 
									size="small"
									plain
									@click="addOrUpdateHandler(row.id)"
									class="action-btn-item"
								>
									<el-icon><Edit /></el-icon>
									<span>修改</span>
								</el-button>
								<el-button 
									v-if="isAuth('users','删除')" 
									type="danger" 
									size="small"
									plain
									@click="deleteHandler(row.id)"
									class="action-btn-item"
								>
									<el-icon><Delete /></el-icon>
									<span>删除</span>
								</el-button>
							</div>
						</template>
					</el-table-column>
				</el-table>
				
				<!-- 空状态 -->
				<el-empty 
					v-if="!dataListLoading && dataList.length === 0" 
					description="暂无数据" 
					:image-size="120"
					class="empty-state"
				>

				</el-empty>
				
				<el-pagination
					@size-change="sizeChangeHandle"
					@current-change="currentChangeHandle"
					:current-page="pageIndex"
					background
					:page-sizes="[10, 20, 30, 50]"
					:page-size="pageSize"
					:layout="layouts.join()"
					:total="totalPage"
					class="pagination"
				></el-pagination>
			</div>
		</template>
		
		<!-- 添加/修改页面 -->
		<add-or-update v-if="addOrUpdateFlag" :parent="this" ref="addOrUpdate"></add-or-update>
	</div>
</template>

<script>
import { Delete, Edit, Plus, Search, View } from '@element-plus/icons-vue';
import AddOrUpdate from "./add-or-update";
export default {
  components: {
    AddOrUpdate,
    Search,
    Plus,
    Delete,
    View,
    Edit
  },
  data() {
    return {
      searchForm: {
        key: ""
      },
      form:{},
      dataList: [],
      pageIndex: 1,
      pageSize: 10,
      totalPage: 0,
      dataListLoading: false,
      dataListSelections: [],
      showFlag: true,
      sfshVisiable: false,
      shForm: {},
      chartVisiable: false,
      chartVisiable1: false,
      chartVisiable2: false,
      chartVisiable3: false,
      chartVisiable4: false,
      chartVisiable5: false,
      addOrUpdateFlag:false,
      layouts: ["total","prev","pager","next","sizes","jumper"],
    };
  },
  created() {
    this.init();
    this.getDataList();
    this.contentStyleChange()
  },
  mounted() {
  },
  filters: {
    htmlfilter: function (val) {
      return val.replace(/<[^>]*>/g).replace(/undefined/g,'');
    }
  },
  methods: {
    contentStyleChange() {
      this.contentPageStyleChange()
    },
    contentPageStyleChange(){
      let arr = []
    },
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
      if(this.searchForm.username!='' && this.searchForm.username!=undefined){
        params['username'] = '%' + this.searchForm.username + '%'
      }
      this.$http({
        url: "users/page",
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
    addOrUpdateHandler(id,type) {
      this.showFlag = false;
      this.addOrUpdateFlag = true;
      if(type!='info'){
        type = 'else';
      }
      this.$nextTick(() => {
        if(this.$refs.addOrUpdate) {
          this.$refs.addOrUpdate.init(id,type);
        }
      });
    },
    // 下载
    download(file){
      window.open(`${file}`)
    },
    // 批量删除
    batchDeleteHandler() {
      if (this.dataListSelections.length === 0) {
        this.$message.warning('请至少选择一条记录');
        return;
      }
      this.$confirm(`确定批量删除选中的 ${this.dataListSelections.length} 条记录?`, "提示", {
        confirmButtonText: "确定",
        cancelButtonText: "取消",
        type: "warning"
      }).then(() => {
        this.executeDelete();
      }).catch(() => {
        // 捕获取消操作
      });
    },
    // 删除
    deleteHandler(id) {
      var ids = id
        ? [Number(id)]
        : this.dataListSelections.map(item => {
            return Number(item.id);
          });
      this.$confirm(`确定删除该记录?`, "提示", {
        confirmButtonText: "确定",
        cancelButtonText: "取消",
        type: "warning"
      }).then(() => {
        this.executeDelete(ids);
      }).catch(() => {
        // 捕获取消操作
      });
    },
    // 执行删除
    executeDelete(ids) {
      this.$http({
        url: "users/delete",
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
      });
    },
  }
};
</script>

<style lang="scss" scoped>
// 面包屑导航
.breadcrumb {
	padding: 16px 24px;
	background: white;
	box-shadow: 0 1px 4px rgba(0, 0, 0, 0.05);
	margin-bottom: 16px;
	font-size: 14px;
}

// 搜索卡片
.search-card {
	background: white;
	border-radius: 8px;
	padding: 20px 24px;
	box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
	margin-bottom: 16px;

	.search-area {
		display: flex;
		justify-content: space-between;
		align-items: center;
		flex-wrap: wrap;
		gap: 16px;
	}

	.search-left {
		flex: 1;
		min-width: 280px;
	}

	.search-right {
		display: flex;
		gap: 12px;
		align-items: center;
	}

	.search-input-combo {
		width: 320px;
		max-width: 100%;

		:deep(.el-input__wrapper) {
			border-radius: 4px 0 0 4px;
		}

		:deep(.el-input-group__append) {
			padding: 0;
			background: transparent;
			border: none;
		}
	}

	.search-btn-combo {
		border-radius: 0 4px 4px 0;
		margin: 0;
		padding: 0 16px;
		height: 100%;
		background: #165DFF;
		border-color: #165DFF;

		&:hover {
			background: #2b6aff;
			border-color: #2b6aff;
		}
	}

	.action-btn {
		border-radius: 4px;
		padding: 0 16px;
		transition: all 0.2s ease;
		display: flex;
		align-items: center;
		gap: 6px;

		&:hover {
			transform: translateY(-1px);
			box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
		}

		&.add-btn {
			background: #00B42A;
			border-color: #00B42A;
			color: white;

			&:hover {
				background: #00c92f;
				border-color: #00c92f;
			}
		}

		&.delete-btn {
			border-color: #F53F3F;
			color: #F53F3F;
			background: white;

			&:hover {
				background: #fff5f5;
			}

			&:disabled {
				opacity: 0.5;
			}
		}
	}
}

// 表格容器
.table-wrapper {
	background: white;
	border-radius: 8px;
	box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
	padding: 20px 24px;
	margin-bottom: 20px;

	.tables {
		width: 100%;
		font-size: 14px;

		:deep(.el-table__header-wrapper) {
			thead {
				tr {
					th {
						padding: 14px 12px;
						background: #f2f3f5;
						font-weight: 600;
						color: #1d2129;
						font-size: 14px;
						border-bottom: 1px solid #e5e6eb;

						.cell {
							line-height: 22px;
						}
					}
				}
			}
		}

		:deep(.el-table__body-wrapper) {
			tbody {
				tr {
					td {
						padding: 14px 12px;
						border-bottom: 1px solid #f2f3f5;
						font-size: 14px;
						color: #4e5969;
					}

					&:hover {
						td {
							background: #f7f8fa;
						}
					}
				}

				tr.el-table__row--striped {
					td {
						background: #fafbfc;
					}
				}
			}
		}

		// 操作列样式
		:deep(.operation-column) {
			.cell {
				padding: 8px;
				white-space: nowrap;
				overflow: visible;
			}
		}
	}

	// 空状态
	.empty-state {
		padding: 60px 0;
	}
}

// 用户名样式
.username-text {
	font-weight: 500;
	color: #1d2129;
}

// 密码掩码
.password-mask {
	color: #86909c;
	font-size: 13px;
	letter-spacing: 1px;
}

// 操作按钮行 - 三个按钮并排排列
.operation-btn-row {
	display: flex !important;
	justify-content: center;
	align-items: center;
	gap: 8px;
	flex-wrap: nowrap;
	white-space: nowrap;
	width: 100%;

	:deep(.el-button) {
		margin: 0;
	}
}

.action-btn-item {
	display: inline-flex !important;
	align-items: center;
	justify-content: center;
	gap: 4px;
	padding: 6px 12px;
	border-radius: 4px;
	transition: all 0.2s ease;
	font-size: 13px;
	line-height: 1;

	:deep(.el-icon) {
		font-size: 14px;
		margin-right: 2px;
	}

	&:hover {
		transform: translateY(-1px);
		box-shadow: 0 2px 8px rgba(0, 0, 0, 0.15);
	}
}

// 分页
.pagination {
	margin-top: 20px;
	display: flex;
	justify-content: flex-end;
	padding-top: 16px;
	border-top: 1px solid #f2f3f5;
}

// 响应式设计
@media (max-width: 768px) {
	.search-card {
		padding: 16px;

		.search-area {
			flex-direction: column;
			align-items: stretch;
		}

		.search-left {
			min-width: auto;
		}

		.search-input-combo {
			width: 100%;
		}

		.search-right {
			justify-content: flex-end;
		}
	}

	.table-wrapper {
		padding: 16px;
		overflow-x: auto;

		.tables {
			min-width: 600px;
		}
	}
}
</style>
