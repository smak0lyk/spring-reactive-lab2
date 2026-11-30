import { createStore } from 'vuex'
import { api, clearAuth, signIn } from '../services/api'
import { createDemoRepository } from '../services/demo.mjs'
export default createStore({
  state: { mode: sessionStorage.getItem('dimservice-demo') === 'yes' ? 'demo' : null, username: '', clients: [], categories: [], requests: [], loading: false, notice: '' },
  mutations: {
    session(state,{mode,username}) { state.mode=mode;state.username=username },
    data(state,data) { Object.assign(state,data) },
    loading(state,value) { state.loading=value },
    notice(state,value) { state.notice=value },
    clear(state) { state.mode=null;state.username='';state.clients=[];state.categories=[];state.requests=[];state.notice='' }
  },
  actions: {
    async login({commit,dispatch},credentials) { const user=await signIn(credentials.username,credentials.password);sessionStorage.removeItem('dimservice-demo');commit('session',{mode:'api',username:user.username});try { await dispatch('load') } catch(e) {clearAuth();commit('clear');throw e} },
    async demo({commit,dispatch}) { clearAuth();sessionStorage.setItem('dimservice-demo','yes');commit('session',{mode:'demo',username:'Диспетчер'});await dispatch('load') },
    logout({commit}) { clearAuth();sessionStorage.removeItem('dimservice-demo');commit('clear') },
    async load({state,commit}) { commit('loading',true);try { const repo=state.mode==='demo'?createDemoRepository():api;const keys=['clients','categories','requests'];const values=await Promise.all(keys.map(k=>repo.list(k)));commit('data',Object.fromEntries(keys.map((k,i)=>[k,values[i]]))) } finally {commit('loading',false)} },
    async save({state,dispatch,commit},{kind,item}) { const repo=state.mode==='demo'?createDemoRepository():api;await repo.save(kind,item);await dispatch('load');commit('notice',item.id?'Зміни збережено.':'Запис додано.'); },
    async remove({state,dispatch,commit},{kind,id}) { const repo=state.mode==='demo'?createDemoRepository():api;await repo.remove(kind,id);await dispatch('load');commit('notice','Запис видалено.') }
  }
})
