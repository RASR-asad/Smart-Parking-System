import '@/assets/css/style.scss'; // Global styles
import router from '@/router/router-static';
import * as ElementPlusIconsVue from '@element-plus/icons-vue';
import ElementPlus, { ElButton, ElMenu, ElMenuItem, ElScrollbar, ElSubMenu } from 'element-plus';
import 'element-plus/dist/index.css';
import { createApp } from 'vue';
import App from './App.vue';

import api from '@/utils/api';
import base from '@/utils/base';
import http from '@/utils/http.js';
import loadingManager from '@/utils/loading';
import messageManager from '@/utils/message';
import storage from "@/utils/storage";
import { getCurDate, getCurDateTime, isAuth } from '@/utils/utils';
import * as validate from '@/utils/validate.js';
import * as echarts from 'echarts';
import { BarChart, LineChart, PieChart } from 'echarts/charts';
import { DatasetComponent, GridComponent, LegendComponent, TitleComponent, TooltipComponent, TransformComponent } from 'echarts/components';
import { LabelLayout, UniversalTransition } from 'echarts/features';
import { CanvasRenderer } from 'echarts/renderers';
import md5 from 'js-md5';

// 注册必须的组件
echarts.use([
  BarChart,
  LineChart,
  PieChart,
  TitleComponent,
  TooltipComponent,
  LegendComponent,
  GridComponent,
  DatasetComponent,
  TransformComponent,
  LabelLayout,
  UniversalTransition,
  CanvasRenderer
])

// Global Components
import BreadCrumbs from '@/components/common/BreadCrumbs';
import Editor from "@/components/common/Editor";
import ExcelFileUpload from "@/components/common/ExcelFileUpload";
import FileUpload from "@/components/common/FileUpload";
import JsonExcel from 'vue-json-excel';

const app = createApp(App)

// 忽略 ResizeObserver loop 错误
const resizeObserverLoopErr = /ResizeObserver loop completed with undelivered notifications/
const _e = window.console.error
window.console.error = function () {
  const args = Array.from(arguments)
  if (args.length > 0 && resizeObserverLoopErr.test(args[0])) {
    return
  }
  _e.apply(window.console, args)
}

// Register Element Plus Icons
for (const [key, component] of Object.entries(ElementPlusIconsVue)) {
  app.component(key, component)
}

app.use(router)
app.use(ElementPlus)

// Register Element Plus components explicitly
app.component('el-menu', ElMenu)
app.component('el-menu-item', ElMenuItem)
app.component('el-submenu', ElSubMenu)
app.component('el-scrollbar', ElScrollbar)
app.component('el-button', ElButton)

// Global Properties
app.config.globalProperties.$http = http
app.config.globalProperties.$base = base.get()
app.config.globalProperties.$project = base.getProjectName()
app.config.globalProperties.$storage = storage
app.config.globalProperties.$api = api
app.config.globalProperties.$validate = validate
app.config.globalProperties.$md5 = md5
app.config.globalProperties.$echarts = echarts
app.config.globalProperties.isAuth = isAuth
app.config.globalProperties.getCurDateTime = getCurDateTime
app.config.globalProperties.getCurDate = getCurDate

// 注入加载和消息管理工具
app.config.globalProperties.$loading = loadingManager
app.config.globalProperties.$message = messageManager

// Global Components
app.component('bread-crumbs', BreadCrumbs)
app.component('file-upload', FileUpload)
app.component('excel-file-upload', ExcelFileUpload)
app.component('editor', Editor)
app.component('downloadExcel', JsonExcel)

app.mount('#app')
