<template>
	<div class="main-content">
		<!-- 面包屑导航 -->
		<el-breadcrumb class="breadcrumb" separator="/">
			<el-breadcrumb-item :to="{ path: '/' }">首页</el-breadcrumb-item>
			<el-breadcrumb-item>车位管理</el-breadcrumb-item>
		</el-breadcrumb>

		<!-- 列表页 -->
		<template v-if="showFlag">
			<div class="search-card">
			<el-form class="search-form" :inline="true" :model="searchForm">
				<el-row class="search-row">
					<el-form-item label="车场名称" class="search-item">
						<el-input 
							v-model="searchForm.chechangmingcheng" 
							placeholder="请输入车场名称" 
							clearable
							class="search-input"
						></el-input>
					</el-form-item>
					<el-form-item label="车场类型" class="search-item">
						<el-select 
							v-model="searchForm.chechangleixing" 
							placeholder="请选择车场类型" 
							clearable
							class="search-select"
						>
							<el-option label="地上" value="地上"></el-option>
							<el-option label="地下" value="地下"></el-option>
							<el-option label="立体" value="立体"></el-option>
						</el-select>
					</el-form-item>
					<el-form-item label="车位状态" class="search-item">
						<el-select 
							v-model="searchForm.cheweizhuangtai" 
							placeholder="请选择车位状态" 
							clearable
							class="search-select"
						>
							<el-option label="可用" value="可用"></el-option>
							<el-option label="已满" value="已满"></el-option>
							<el-option label="维护" value="维护"></el-option>
						</el-select>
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
						v-if="isAuth('tingchechang','新增')"
						class="action-btn add-btn"
					>
						新增
					</el-button>
					<el-button 
						type="danger" 
						@click="deleteHandler()"
						:disabled="dataListSelections.length <= 0"
						v-if="isAuth('tingchechang','删除')"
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
					v-if="isAuth('tingchechang','查看')"
					:data="dataList"
					v-loading="dataListLoading"
					@selection-change="selectionChangeHandler">
					<el-table-column :resizable='true' type="selection" align="center" width="60"></el-table-column>
					<el-table-column :resizable='true' :sortable='false' label="序号" type="index" width="70" align="center" />
					<el-table-column :resizable='true' :sortable='true' prop="chechangbianhao" label="车场编号" min-width="140" show-overflow-tooltip>
						<template #default="{ row }">
							{{row.chechangbianhao}}
						</template>
					</el-table-column>
					<el-table-column :resizable='true' :sortable='true' prop="chechangmingcheng" label="车场名称" min-width="180" show-overflow-tooltip>
						<template #default="{ row }">
							{{row.chechangmingcheng}}
						</template>
					</el-table-column>
					<el-table-column :resizable='true' :sortable='true' prop="chechangleixing" label="车场类型" min-width="120">
						<template #default="{ row }">
							{{row.chechangleixing}}
						</template>
					</el-table-column>
					<el-table-column :resizable='true' :sortable='false' prop="tupian" label="图片" min-width="120" align="center">
						<template #default="{ row }">
							<div v-if="row.tupian" class="image-cell">
								<div class="image-preview-container">
									<img 
										v-if="row.tupian.substring(0,4)=='http'" 
										:src="row.tupian.split(',')[0]" 
										@click="previewImage(row.tupian.split(',')[0])"
										class="preview-image"
									>
									<img 
										v-else-if="row.tupian.startsWith('upload/')"
										:src="$base.url+row.tupian.split(',')[0]" 
										@click="previewImage($base.url+row.tupian.split(',')[0])"
										class="preview-image"
									>
                                    <img 
										v-else
										:src="$base.url+'upload/'+row.tupian.split(',')[0]" 
										@click="previewImage($base.url+'upload/'+row.tupian.split(',')[0])"
										class="preview-image"
									>
									<div class="image-preview-tooltip">
										<img 
											v-if="row.tupian.substring(0,4)=='http'" 
											:src="row.tupian.split(',')[0]"
										>
										<img 
											v-else-if="row.tupian.startsWith('upload/')"
											:src="$base.url+row.tupian.split(',')[0]"
										>
                                        <img 
											v-else
											:src="$base.url+'upload/'+row.tupian.split(',')[0]"
										>
									</div>
								</div>
							</div>
							<div v-else class="no-image">无图片</div>
						</template>
					</el-table-column>
					<el-table-column :resizable='true' :sortable='true' prop="cheweishuliang" label="车位数量" min-width="110" align="center">
						<template #default="{ row }">
							<span class="number-cell">{{row.cheweishuliang}}</span>
						</template>
					</el-table-column>
					<el-table-column :resizable='true' :sortable='true' prop="cheweizhuangtai" label="车位状态" min-width="120" align="center">
						<template #default="{ row }">
							<el-tag 
								:type="row.cheweizhuangtai === '空闲' ? 'success' : row.cheweizhuangtai === '已满' ? 'danger' : 'warning'" 
								size="small"
								class="status-tag"
							>
								{{row.cheweizhuangtai}}
							</el-tag>
						</template>
					</el-table-column>
					<el-table-column :resizable='true' :sortable='true' prop="xiaoshijiage" label="小时价格" min-width="120" align="center">
						<template #default="{ row }">
							<span class="price-cell">¥{{row.xiaoshijiage}}</span>
						</template>
					</el-table-column>
					<el-table-column :resizable='true' :sortable='true' prop="baoyuejiage" label="包月价格" min-width="120" align="center">
						<template #default="{ row }">
							<span class="price-cell monthly">¥{{row.baoyuejiage}}</span>
						</template>
					</el-table-column>
					<el-table-column :resizable='true' :sortable='false' prop="weizhi" label="位置" min-width="180" show-overflow-tooltip>
						<template #default="{ row }">
							{{row.weizhi}}
						</template>
					</el-table-column>
					<el-table-column :resizable='true' :sortable='true' prop="isHot" label="是否热门" min-width="100" align="center">
						<template #default="{ row }">
							<el-switch
								v-model="row.isHot"
								:active-value="1"
								:inactive-value="0"
								@change="handleIsHotChange(row)"
							>
							</el-switch>
						</template>
					</el-table-column>
					<el-table-column :resizable='true' :sortable='false' prop="zixundianhua" label="咨询电话" min-width="140" align="center">
						<template #default="{ row }">
							{{row.zixundianhua}}
						</template>
					</el-table-column>
					<el-table-column label="操作" min-width="280" align="center">
						<template #default="{ row }">
							<div class="action-buttons">
								<el-button class="action-btn view-btn" v-if=" isAuth('tingchechang','查看')" type="primary" size="small" @click="addOrUpdateHandler(row.id,'info')">详情</el-button>
								<el-button class="action-btn reserve-btn" v-if="isAuth('tingchechang','确认预约')" type="success" size="small" @click="cheweiyuyueCrossAddOrUpdateHandler(row,'cross','','','')">预约</el-button>
								<el-button class="action-btn edit-btn" v-if=" isAuth('tingchechang','修改')" type="warning" size="small" @click="addOrUpdateHandler(row.id)">修改</el-button>
								<el-button class="action-btn delete-btn" v-if="isAuth('tingchechang','删除') " type="danger" size="small" @click="deleteHandler(row.id)">删除</el-button>
							</div>
						</template>
					</el-table-column>
				</el-table>
			</div>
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
			></el-pagination>
		</template>
		
		<!-- 添加/修改页面  将父组件的search方法传递给子组件-->
		<add-or-update v-if="addOrUpdateFlag" :parent="this" ref="addOrUpdate"></add-or-update>

		<cheweiyuyue-cross-add-or-update v-if="cheweiyuyueCrossAddOrUpdateFlag" :parent="this" ref="cheweiyuyueCrossaddOrUpdate"></cheweiyuyue-cross-add-or-update>
	</div>
</template>

<script>
import cheweiyuyueCrossAddOrUpdate from "../cheweiyuyue/add-or-update";
import AddOrUpdate from "./add-or-update";
export default {
  data() {
    return {
      searchForm: {
        key: "",
        chechangleixing: "",
        cheweizhuangtai: ""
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
      cheweiyuyueCrossAddOrUpdateFlag: false,
      tingchechangCrossAddOrUpdateFlag: false,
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
    cheweiyuyueCrossAddOrUpdate,
  },
  methods: {
    contentStyleChange() {
      this.contentPageStyleChange()
    },
    // 分页
    contentPageStyleChange(){
      let arr = []
    },

    // 切换热门状态
    handleIsHotChange(row) {
      this.$http({
        url: `tingchechang/update`,
        method: "post",
        data: row
      }).then(({ data }) => {
        if (data && data.code === 0) {
          this.$message({
            message: "操作成功",
            type: "success",
            duration: 1500,
            onClose: () => {
              this.getDataList();
            }
          });
        } else {
          this.$message.error(data.msg);
          // 恢复状态
          row.isHot = row.isHot === 1 ? 0 : 1;
        }
      });
    },

    cheweiyuyueCrossAddOrUpdateHandler(row,type,crossOptAudit,statusColumnName,tips,statusColumnValue){
      this.showFlag = false;
      this.addOrUpdateFlag = false;
      this.cheweiyuyueCrossAddOrUpdateFlag = true;
      this.$storage.set('crossObj',row);
      this.$storage.set('crossTable','tingchechang');
      this.$storage.set('statusColumnName',statusColumnName);
      this.$storage.set('statusColumnValue',statusColumnValue);
      this.$storage.set('tips',tips);
	if(statusColumnName!=''&&!statusColumnName.startsWith("[")) {
		var obj = this.$storage.getObj('crossObj');
		for (var o in obj){
		  if(o==statusColumnName && obj[o]==statusColumnValue){
		    this.$message({
		      message: tips,
		      type: "success",
		      duration: 1500,
		      onClose: () => {
			this.getDataList();
		      }
		    });
		      this.showFlag = true;
		      this.cheweiyuyueCrossAddOrUpdateFlag = false;
			return;
		  }
		}
	}
      this.$nextTick(() => {
      this.$refs.cheweiyuyueCrossaddOrUpdate.init(row.id,type);
      });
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
           if(this.searchForm.chechangmingcheng!='' && this.searchForm.chechangmingcheng!=undefined){
            params['chechangmingcheng'] = '%' + this.searchForm.chechangmingcheng + '%'
          }
           if(this.searchForm.cheweixiangqing!='' && this.searchForm.cheweixiangqing!=undefined){
            params['cheweixiangqing'] = '%' + this.searchForm.cheweixiangqing + '%'
          }
           if(this.searchForm.chechangleixing!='' && this.searchForm.chechangleixing!=undefined){
            params['chechangleixing'] = this.searchForm.chechangleixing
          }
           if(this.searchForm.cheweizhuangtai!='' && this.searchForm.cheweizhuangtai!=undefined){
            params['cheweizhuangtai'] = this.searchForm.cheweizhuangtai
          }
      this.$http({
        url: "tingchechang/page",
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
          url: "tingchechang/delete",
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
      if (!url) return;
      this.$alert(`<img src="${url}" style="width: 100%; max-height: 500px; object-fit: contain;">`, '图片预览', {
        dangerouslyUseHTMLString: true,
        customClass: 'image-preview-dialog',
        showConfirmButton: false,
        showCancelButton: true,
        cancelButtonText: '关闭',
        center: true
      }).catch(() => {});
    },
  }
};
</script>
<style lang="scss" scoped>
.main-content {
	padding: 20px;
	background-color: #f5f7fa;
	min-height: calc(100vh - 60px);
	width: 100%;
	box-sizing: border-box;
}

// 面包屑导航
.breadcrumb {
	margin-bottom: 20px;
	font-size: 14px;
	color: #606266;
	
	:deep(.el-breadcrumb__item) {
		&:last-child {
			.el-breadcrumb__inner {
				color: #165DFF;
				font-weight: 500;
			}
		}
	}
}

// 搜索卡片
.search-card {
	background: white;
	border-radius: 8px;
	box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
	padding: 20px;
	margin-bottom: 20px;
	transition: all 0.3s ease;
	
	&:hover {
		box-shadow: 0 6px 16px rgba(0, 0, 0, 0.12);
	}
	
	.search-form {
		width: 100%;
		
		.search-row {
			display: flex;
			align-items: center;
			flex-wrap: wrap;
			margin-bottom: 16px;
			
			.search-item {
				margin-right: 20px;
				margin-bottom: 10px;
				
				.el-form-item__label {
					font-size: 14px;
					font-weight: 500;
					color: #303133;
					margin-right: 12px;
				}
			}
		}
		
		.action-row {
			display: flex;
			align-items: center;
			
			.action-btn {
						margin-right: 12px;
						padding: 0 20px;
						height: 36px;
						font-size: 14px;
						font-weight: 500;
						border-radius: 20px;
						transition: all 0.3s ease;
						
						&:hover {
							transform: translateY(-2px);
							box-shadow: 0 4px 8px rgba(0, 0, 0, 0.15);
						}
						
						&.add-btn {
							background-color: #00B42A;
							border-color: #00B42A;
							
							&:hover {
								background-color: #00a027;
								border-color: #00a027;
							}
						}
						
						&.delete-btn {
							&:hover {
								background-color: rgba(245, 63, 63, 0.1);
							}
						}
					}
		}
	}
}

// 搜索输入框
.search-input {
	width: 220px;
	
	:deep(.el-input__inner) {
		height: 36px;
		font-size: 14px;
		color: #303133;
		border: 1px solid #dcdfe6;
		border-radius: 4px;
		padding: 0 12px;
		transition: all 0.3s ease;
		
		&:focus {
			border-color: #165DFF;
			box-shadow: 0 0 0 2px rgba(22, 93, 255, 0.2);
		}
	}
}

// 搜索选择框
.search-select {
	width: 220px;
	
	:deep(.el-select) {
		width: 100%;
		
		.el-input {
			width: 100%;
			
			.el-input__inner {
				height: 36px;
				font-size: 14px;
				color: #303133;
				border: 1px solid #dcdfe6;
				border-radius: 4px;
				padding: 0 12px;
				transition: all 0.3s ease;
				
				&:focus {
					border-color: #165DFF;
					box-shadow: 0 0 0 2px rgba(22, 93, 255, 0.2);
				}
			}
		}
	}
}

// 查询按钮
.search-btn {
	height: 36px;
	padding: 0 20px;
	font-size: 14px;
	font-weight: 500;
	background-color: #165DFF;
	border-color: #165DFF;
	border-radius: 4px;
	transition: all 0.3s ease;
	
	&:hover {
		background-color: #0e4fd8;
		border-color: #0e4fd8;
		transform: translateY(-2px);
		box-shadow: 0 4px 12px rgba(22, 93, 255, 0.3);
	}
}

// 表格容器
.table-wrapper {
	background: white;
	border-radius: 8px;
	box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
	margin-bottom: 20px;
	padding: 16px;
	width: 100%;
}

// 表格样式
.tables {
	width: 100%;
	font-size: 14px;
	
	:deep(.el-table__header-wrapper) {
		thead {
			tr {
				th {
					background-color: #f5f7fa;
					font-weight: 600;
					color: #303133;
					border-bottom: 1px solid #e4e7ed;
					padding: 16px 8px;
					font-size: 14px;
					
					.cell {
						line-height: 1.4;
						white-space: nowrap;
					}
				}
			}
		}
	}
	
	:deep(.el-table__body-wrapper) {
		tbody {
			tr {
				&:hover {
					td {
						background-color: #f0f7ff !important;
					}
				}
				
				td {
					padding: 16px 8px;
					border-bottom: 1px solid #f0f2f5;
					font-size: 14px;
					
					.cell {
						line-height: 1.5;
					}
				}
			}
		}
	}
	
	// 数字列右对齐
	:deep(.el-table-column--number) {
		text-align: right;
	}
	
	// 价格单元格右对齐
	.price-cell {
		display: block;
		text-align: right;
	}
	
	// 车位数量右对齐
	.number-cell {
		display: block;
		text-align: right;
	}
	
	// 图片单元格
	.image-cell {
		width: 60px;
		height: 40px;
		overflow: hidden;
		border-radius: 4px;
		margin: 0 auto;
	}
	
	// 图片预览容器
	.image-preview-container {
		position: relative;
		display: inline-block;
		
		.preview-image {
			width: 60px;
			height: 40px;
			object-fit: cover;
			cursor: pointer;
			border-radius: 4px;
			transition: all 0.3s ease;
			
			&:hover {
				transform: scale(1.1);
			}
		}
		
		.image-preview-tooltip {
			position: absolute;
			top: -10px;
			left: 100%;
			margin-left: 10px;
			z-index: 1000;
			background: rgba(0, 0, 0, 0.8);
			padding: 8px;
			border-radius: 8px;
			box-shadow: 0 4px 12px rgba(0, 0, 0, 0.3);
			opacity: 0;
			visibility: hidden;
			transition: all 0.3s ease;
			
			&::before {
				content: '';
				position: absolute;
				left: -8px;
				top: 50%;
				transform: translateY(-50%);
				border-width: 8px;
				border-style: solid;
				border-color: transparent rgba(0, 0, 0, 0.8) transparent transparent;
			}
			
			img {
				max-width: 200px;
				max-height: 150px;
				border-radius: 4px;
			}
		}
		
		&:hover .image-preview-tooltip {
			opacity: 1;
			visibility: visible;
			top: -15px;
		}
	}
	
	.no-image {
		color: #909399;
		font-size: 13px;
	}
	
	// 数字单元格
	.number-cell {
		font-weight: 600;
		color: #165DFF;
		font-size: 14px;
	}
	
	// 价格单元格
	.price-cell {
		font-weight: 600;
		color: #F53F3F;
		font-size: 14px;
		
		&.monthly {
			color: #FF7D00;
		}
	}
	
	// 状态标签
	.status-tag {
		border-radius: 12px;
		padding: 2px 10px;
		font-size: 12px;
		font-weight: 500;
	}

	// 操作按钮组
	.action-buttons {
		display: flex;
		justify-content: center;
		gap: 8px;
		flex-wrap: nowrap;
		
		.action-btn {
			padding: 0 12px;
			height: 32px;
			font-size: 13px;
			border-radius: 16px;
			transition: all 0.3s ease;
			margin: 0;
			
			&:hover {
				transform: translateY(-1px);
				box-shadow: 0 2px 6px rgba(0, 0, 0, 0.15);
			}
			
			&.view-btn {
				background-color: #165DFF;
				border-color: #165DFF;
				
				&:hover {
					background-color: #0e4fd8;
					border-color: #0e4fd8;
				}
			}
			
			&.reserve-btn {
				background-color: #00B42A;
				border-color: #00B42A;
				
				&:hover {
					background-color: #00a027;
					border-color: #00a027;
				}
			}
			
			&.edit-btn {
				background-color: #FF7D00;
				border-color: #FF7D00;
				
				&:hover {
					background-color: #e66e00;
					border-color: #e66e00;
				}
			}
			
			&.delete-btn {
				background-color: transparent;
				border-color: #F53F3F;
				color: #F53F3F;
				
				&:hover {
					background-color: rgba(245, 63, 63, 0.1);
				}
			}
		}
	}
}

// 分页样式
.el-pagination {
	background: white;
	border-radius: 8px;
	box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
	padding: 16px;
	margin-top: 20px;
	
	:deep(.el-pagination__total) {
		color: #606266;
	}
	
	:deep(.el-pager .number) {
		border-radius: 4px;
		transition: all 0.3s ease;
		
		&:hover {
			background-color: #ecf5ff;
			color: #165DFF;
		}
		
		&.active {
			background-color: #165DFF;
			color: white;
		}
	}
	
	:deep(.btn-prev),
	:deep(.btn-next) {
		border-radius: 4px;
		transition: all 0.3s ease;
		
		&:hover:not(:disabled) {
			color: #165DFF;
		}
	}
}

// 图片预览对话框
.image-preview-dialog {
	.el-dialog__body {
		padding: 20px;
		text-align: center;
		
		img {
			max-width: 100%;
			max-height: 80vh;
			border-radius: 8px;
		}
	}
}

// 响应式设计
@media (max-width: 1400px) {
	.tables {
		font-size: 13px;
		
		:deep(.el-table__header-wrapper) {
			thead {
				tr {
					th {
						padding: 12px 6px;
						font-size: 13px;
					}
				}
			}
		}
		
		:deep(.el-table__body-wrapper) {
			tbody {
				tr {
					td {
						padding: 10px 6px;
						font-size: 13px;
					}
				}
			}
		}
		
		.action-buttons {
			.action-btn {
				padding: 0 8px;
				height: 28px;
				font-size: 12px;
			}
		}
	}
}

@media (max-width: 1200px) {
	.main-content {
		padding: 16px;
	}
	
	.search-card {
		padding: 16px;
	}
	
	.table-wrapper {
		padding: 12px;
	}
}

@media (max-width: 768px) {
	.main-content {
		padding: 12px;
	}
	
	.search-card {
		padding: 12px;
		
		.search-form {
			.search-row {
				.search-item {
					margin-right: 12px;
					
					.el-form-item__label {
						font-size: 13px;
						margin-right: 8px;
					}
				}
			}
		}
	}
	
	.search-input {
		width: 180px;
		
		:deep(.el-input__inner) {
			height: 34px;
			font-size: 13px;
		}
	}
	
	.search-btn,
	.action-btn {
		height: 34px;
		padding: 0 16px;
		font-size: 13px;
	}
	
	.table-wrapper {
		padding: 8px;
	}
}
</style>