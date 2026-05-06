import { createRouter, createWebHashHistory } from 'vue-router'
//1.创建组件
import NotFound from '@/views/404'
import center from '@/views/center'
import Console from '@/views/console/index'
import Home from '@/views/home'
import Index from '@/views/index'
import Login from '@/views/login'
import cheweiyuyue from '@/views/modules/cheweiyuyue/list'
import pingjia from '@/views/modules/pingjia/list'
import tingchechang from '@/views/modules/tingchechang/list'
import tingchegonggao from '@/views/modules/tingchegonggao/list'
import users from '@/views/modules/users/list'
import yonghu from '@/views/modules/yonghu/list'
import register from '@/views/register'
import UpdatePassword from '@/views/update-password'
// 前端页面
import FrontendAbout from '@/views/frontend/About'
import FrontendBook from '@/views/frontend/Book'
import FrontendBooking from '@/views/frontend/Booking'
import FrontendHome from '@/views/frontend/Home'
import FrontendNotification from '@/views/frontend/Notification'
import FrontendParking from '@/views/frontend/Parking'
import FrontendParkingDetail from '@/views/frontend/ParkingDetail'
import FrontendProfile from '@/views/frontend/Profile'
import FrontendSettings from '@/views/frontend/Settings'
import FrontendStats from '@/views/frontend/Stats'
const routes = [{
    path: '/index',
    name: '系统首页根路由',
    component: Index,
    children: [{
      // 这里不设置值，是把main作为默认页面
      path: '/',
      name: '系统首页',
      component: Home,
      meta: {icon:'', title:'center'}
    }, {
      path: '/updatePassword',
      name: '修改密码',
      component: UpdatePassword,
      meta: {icon:'', title:'updatePassword'}
    }, {
      path: '/center',
      name: '个人信息',
      component: center,
      meta: {icon:'', title:'center'}
    }
      ,{
	path: '/yonghu',
        name: '用户',
        component: yonghu
      }
      ,{
	path: '/cheweiyuyue',
        name: '车位预约',
        component: cheweiyuyue
      }
      ,{
	path: '/tingchegonggao',
        name: '停车公告',
        component: tingchegonggao
      }
      ,{
	path: '/tingchechang',
        name: '停车场',
        component: tingchechang
      }
      ,{
	path: '/users',
        name: '管理员',
        component: users
      }
      ,{
	path: '/pingjia',
        name: '评价管理',
        component: pingjia
      }
      ,{
        path: '/console',
        name: '智慧中控台',
        component: Console,
        meta: {icon:'', title:'console'}
      }
    ]
  },
  {
    path: '/login',
    name: 'login',
    component: Login,
    meta: {icon:'', title:'login'}
  },
  {
    path: '/register',
    name: 'register',
    component: register,
    meta: {icon:'', title:'register'}
  },
  {
    path: '/',
    name: '系统首页',
    redirect: '/frontend/home'
  }, /*默认跳转路由*/
  // 前端路由
  {
    path: '/frontend/home',
    name: '前端首页',
    component: FrontendHome
  },
  {
    path: '/frontend/profile',
    name: '前端个人中心',
    component: FrontendProfile
  },
  {
    path: '/frontend/parking',
    name: '前端停车场列表',
    component: FrontendParking
  },
  {
    path: '/frontend/book',
    name: '前端车位预约',
    component: FrontendBook
  },
  {
    path: '/frontend/parking-detail',
    name: '前端停车场详情',
    component: FrontendParkingDetail
  },
  {
    path: '/frontend/booking',
    name: '前端预约管理',
    component: FrontendBooking
  },
  {
    path: '/frontend/notification',
    name: '前端消息通知',
    component: FrontendNotification
  },
  {
    path: '/frontend/booking-detail',
    name: '前端预约详情',
    component: () => import('@/views/frontend/BookingDetail')
  },
  {
    path: '/frontend/settings',
    name: '前端设置',
    component: FrontendSettings
  },
  {
    path: '/frontend/about',
    name: '前端关于我们',
    component: FrontendAbout
  },
  {
    path: '/frontend/stats',
    name: '前端数据统计',
    component: FrontendStats
  },
  {
    path: '/:catchAll(.*)',
    component: NotFound
  }
]
//3.实例化VueRouter  注意：名字
const router = createRouter({
  history: createWebHashHistory(),
  routes // （缩写）相当于 routes: routes
})

export default router;
