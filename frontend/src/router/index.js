import { createRouter, createWebHistory } from 'vue-router'
import store from '../store'
const router = createRouter({ history:createWebHistory(process.env.BASE_URL), routes:[
  {path:'/login',name:'login',component:()=>import('../views/LoginView.vue'),meta:{title:'Вхід'}},
  {path:'/',name:'overview',component:()=>import('../views/OverviewView.vue'),meta:{title:'Огляд'}},
  {path:'/requests',name:'requests',component:()=>import('../views/RequestsView.vue'),meta:{title:'Заявки'}},
  {path:'/plan',name:'plan',component:()=>import('../views/PlanView.vue'),meta:{title:'План робіт'}},
  {path:'/clients',name:'clients',component:()=>import('../views/DirectoryView.vue'),props:{kind:'clients'},meta:{title:'Мешканці'}},
  {path:'/categories',name:'categories',component:()=>import('../views/DirectoryView.vue'),props:{kind:'categories'},meta:{title:'Види робіт'}},
  {path:'/:pathMatch(.*)*',name:'not-found',component:()=>import('../views/NotFoundView.vue'),meta:{title:'Сторінку не знайдено'}}
],scrollBehavior:()=>({top:0}) })
router.beforeEach(to=>{if(to.name!=='login'&&!store.state.mode)return {name:'login',query:{next:to.fullPath}}})
router.afterEach(to=>{document.title=`${to.meta.title} · ДімСервіс`})
export default router
