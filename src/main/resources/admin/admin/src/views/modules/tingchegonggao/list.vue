<template>
	<div class="main-content">
		<!-- 面包屑导航 -->
		<el-breadcrumb class="breadcrumb" separator="/">
			<el-breadcrumb-item :to="{ path: '/' }">首页</el-breadcrumb-item>
			<el-breadcrumb-item>停车公告</el-breadcrumb-item>
		</el-breadcrumb>

		<!-- 列表页 -->
		<template v-if="showFlag">
			<div class="search-card">
			<el-form class="search-form" :inline="true" :model="searchForm">
				<el-row class="search-row">
					<el-form-item label="标题" class="search-item">
						<el-input 
							v-model="searchForm.biaoti" 
							placeholder="请输入标题" 
							clearable
							class="search-input"
						></el-input>
					</el-form-item>
					<el-form-item class="search-item">
						<el-button 
							type="primary" 
							@click="search()"
							class="search-btn"
						>
							查询
						</el-button>
					</el-form-item>
				</el-row>

				<el-row class="action-row">
					<el-button 
						type="success" 
						@click="addOrUpdateHandler()"
						v-if="isAuth('tingchegonggao','新增')"
						class="action-btn add-btn"
					>
						新增
					</el-button>
					<el-button 
						type="danger" 
						@click="deleteHandler()"
						:disabled="dataListSelections.length <= 0"
						v-if="isAuth('tingchegonggao','删除')"
						class="action-btn delete-btn"
						plain
					>
						删除
					</el-button>
				</el-row>
			</el-form>
		</div>
			
			<div class="table-wrapper">
				<el-table class="tables"
					:stripe='true'
					v-if="isAuth('tingchegonggao','查看')"
					:data="dataList"
					v-loading="dataListLoading"
				@selection-change="selectionChangeHandler">
					<el-table-column :resizable='true' type="selection" align="center" width="60"></el-table-column>
					<el-table-column :resizable='true' :sortable='false' label="序号" type="index" width="70" align="center" />
					<el-table-column :resizable='true' :sortable='true' prop="biaoti" label="标题" min-width="200" show-overflow-tooltip>
						<template #default="{ row }">
							{{row.biaoti}}
						</template>
					</el-table-column>
					<el-table-column :resizable='true' :sortable='false' prop="fengmian" width="100" label="封面">
						<template #default="{ row }">
							<div v-if="row.fengmian" class="image-preview-container">
								<img v-if="row.fengmian.substring(0,4)=='http'" :src="row.fengmian.split(',')[0]" @click="previewImage(row.fengmian.split(',')[0])" class="preview-image">
								<img v-else :src="$base.url+row.fengmian.split(',')[0]" @click="previewImage($base.url+row.fengmian.split(',')[0])" class="preview-image">
								<div class="image-preview-tooltip">
									<img v-if="row.fengmian.substring(0,4)=='http'" :src="row.fengmian.split(',')[0]">
									<img v-else :src="$base.url+row.fengmian.split(',')[0]">
								</div>
							</div>
							<div v-else class="no-image">无图片</div>
						</template>
					</el-table-column>
					<el-table-column :resizable='true' :sortable='false' prop="faburen" label="发布人" min-width="120" show-overflow-tooltip>
						<template #default="{ row }">
							{{row.faburen}}
						</template>
					</el-table-column>
					<el-table-column :resizable='true' :sortable='true' prop="fabushijian" label="发布时间" min-width="180" show-overflow-tooltip>
						<template #default="{ row }">
							{{row.fabushijian}}
						</template>
					</el-table-column>
					<el-table-column min-width="220" label="操作">
						<template #default="{ row }">
							<el-button v-if="isAuth('tingchegonggao','查看')" type="info" size="mini" @click="detailHandler(row.id)" class="action-btn-mini" plain>详情</el-button>
							<el-button v-if="isAuth('tingchegonggao','修改')" type="primary" size="mini" @click="addOrUpdateHandler(row.id)" class="action-btn-mini">修改</el-button>
							<el-button v-if="isAuth('tingchegonggao','删除')" type="danger" size="mini" @click="deleteHandler(row.id)" class="action-btn-mini" plain>删除</el-button>
						</template>
					</el-table-column>
				</el-table>
				<el-pagination
					@size-change="sizeChangeHandle"
					@current-change="currentChangeHandle"
					:current-page="pageIndex"
					background
					:page-sizes="[10, 20, 30, 50]"
					:page-size="pageSize"
					:layout="layouts.join()"
					:total="totalPage"
					prev-text="<"
					next-text=">"
					:hide-on-single-page="true"
					class="pagination"
				></el-pagination>
			</div>
		</template>
		
		<!-- 添加/修改页面  将父组件的search方法传递给子组件-->
		<add-or-update v-if="addOrUpdateFlag" :parent="this" ref="addOrUpdate"></add-or-update>





	</div>
</template>

<script>
import AddOrUpdate from "./add-or-update";
export default {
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
      tingchegonggaoCrossAddOrUpdateFlag: false,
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
  components: {
    AddOrUpdate,
  },
  methods: {

    contentStyleChange() {
      this.contentPageStyleChange()
    },
    // 分页
    contentPageStyleChange(){
      let arr = []

      // if(this.contents.pageTotal) arr.push('total')
      // if(this.contents.pageSizes) arr.push('sizes')
      // if(this.contents.pagePrevNext){
      //   arr.push('prev')
      //   if(this.contents.pagePager) arr.push('pager')
      //   arr.push('next')
      // }
      // if(this.contents.pageJumper) arr.push('jumper')
      // this.layouts = arr.join()
      // this.contents.pageEachNum = 10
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
           if(this.searchForm.biaoti!='' && this.searchForm.biaoti!=undefined){
            params['biaoti'] = '%' + this.searchForm.biaoti + '%'
          }
    params['sort'] = 'fabushijian';
    params['order'] = 'desc';
      this.$http({
        url: "tingchegonggao/page",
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
    // 查看详情
    detailHandler(id) {
      this.showFlag = false;
      this.addOrUpdateFlag = true;
      this.$nextTick(() => {
        if(this.$refs.addOrUpdate) {
          this.$refs.addOrUpdate.init(id,'info');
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
        ? [Number(id)]
        : this.dataListSelections.map(item => {
            return Number(item.id);
          });
      this.$confirm(`确定进行[${id ? "删除" : "批量删除"}]操作?`, "提示", {
        confirmButtonText: "确定",
        cancelButtonText: "取消",
        type: "warning"
      }).then(() => {
        this.$http({
          url: "tingchegonggao/delete",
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
      }).catch(() => {
        // 捕获取消操作，防止报错
      });
    },
    // 图片预览
    previewImage(url) {
      this.$alert(`<img src="${url}" style="width: 100%; height: auto;" />`, '图片预览', {
        dangerouslyUseHTMLString: true,
        customClass: 'image-preview-dialog',
        confirmButtonText: '关闭'
      });
    },


  }

};
</script>
<style lang="scss" scoped>
	// 面包屑导航
	.breadcrumb {
		padding: 15px 20px;
		background: white;
		box-shadow: 0 2px 4px rgba(0, 0, 0, 0.05);
		margin-bottom: 20px;
	}

	// 搜索卡片
	.search-card {
		background: white;
		border-radius: 8px;
		padding: 20px;
		box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
		margin-bottom: 20px;

		.search-form {
			.search-row {
				margin-bottom: 15px;
			}

			.action-row {
				margin-top: 15px;
			}

			.search-item {
				margin-right: 15px;
			}

			.search-input,
			.search-select {
				width: 200px;
			}

			.search-btn {
				padding: 0 24px;
			}

			.action-btn {
				margin-right: 10px;
				border-radius: 4px;
				padding: 0 16px;

				&.add-btn {
					background: #00B42A;
					color: white;
					border: none;
				}

				&.delete-btn {
					border: 1px solid #F53F3F;
					color: #F53F3F;
					background: white;
				}
			}
		}
	}

	// 表格容器
	.table-wrapper {
		background: white;
		border-radius: 8px;
		box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
		padding: 20px;
		margin-bottom: 20px;

		.tables {
			width: 100%;
			font-size: 14px;

			:deep(.el-table__header-wrapper) {
				head {
					tr {
						th {
							padding: 16px 8px;
							border-bottom: 1px solid #e4e7ed;
							background: #f7f8fa;
							font-weight: 600;
						}
					}
				}
			}

			:deep(.el-table__body-wrapper) {
				tbody {
					tr {
						td {
							padding: 16px 8px;
							border-bottom: 1px solid #f0f2f5;
						}

						&:hover {
							td {
								background: #f5f7fa;
							}
						}
					}
				}
			}
		}
	}

	// 图片预览
	.image-preview-container {
		position: relative;
		display: inline-block;

		.preview-image {
			width: 60px;
			height: 60px;
			object-fit: cover;
			border-radius: 4px;
			cursor: pointer;
			transition: transform 0.2s;

			&:hover {
				transform: scale(1.05);
			}
		}

		.image-preview-tooltip {
			position: absolute;
			top: -10px;
			left: 100%;
			margin-left: 10px;
			width: 200px;
			background: white;
			border-radius: 4px;
			box-shadow: 0 2px 12px rgba(0, 0, 0, 0.15);
			padding: 8px;
			z-index: 1000;
			display: none;
			pointer-events: none;

			img {
				width: 100%;
				height: auto;
				border-radius: 4px;
			}

			&::before {
				content: '';
				position: absolute;
				top: 50%;
				left: -8px;
				margin-top: -8px;
				width: 0;
				height: 0;
				border-top: 8px solid transparent;
				border-right: 8px solid white;
				border-bottom: 8px solid transparent;
			}
		}

		&:hover .image-preview-tooltip {
			display: block;
		}
	}

	.no-image {
		width: 60px;
		height: 60px;
		display: flex;
		align-items: center;
		justify-content: center;
		background: #f5f7fa;
		border-radius: 4px;
		color: #909399;
		font-size: 12px;
	}

	// 状态标签
	.status-tag {
		border-radius: 12px;
		padding: 2px 10px;
		font-size: 12px;
	}

	// 总费用
	.total-fee {
		color: #F53F3F;
		font-weight: 600;
	}

	// 操作按钮
	.action-btn-mini {
		margin-right: 8px;
		border-radius: 4px;
	}

	// 分页
	.pagination {
		margin-top: 20px;
		display: flex;
		justify-content: flex-end;
	}

	// 图片预览对话框
	.image-preview-dialog {
		width: 80%;
		max-width: 800px;

		.el-dialog__body {
			padding: 20px;
		}
	}

	// 响应式设计
	@media (max-width: 768px) {
		.search-card {
			padding: 15px;

			.search-form {
				.search-input,
				.search-select {
					width: 150px;
				}
			}
		}

		.table-wrapper {
			padding: 15px;
			overflow-x: auto;
		}
	}
</style>
