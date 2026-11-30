<template>
  <template v-if="store.state.mode && route.name !== 'login'">
    <header class="app-header"><div class="header-inner"><RouterLink class="brand" to="/"><span class="brand-icon"><AppIcon name="home" :size="23"/></span>Дім<span>Сервіс</span></RouterLink><nav aria-label="Основна навігація"><RouterLink v-for="link in links" :key="link.to" :to="link.to" :exact-active-class="'is-active'"><AppIcon :name="link.icon" :size="17"/>{{link.text}}</RouterLink></nav><div class="account"><span class="mode-dot"></span><span>{{store.state.mode==='demo'?'Демо-режим':store.state.username}}</span><button class="icon-btn" aria-label="Вийти" @click="logout"><AppIcon name="exit" :size="18"/></button></div></div></header>
    <main class="workspace"><div v-if="store.state.notice" class="notice" role="status"><AppIcon name="check" :size="18"/>{{store.state.notice}}<button aria-label="Закрити повідомлення" @click="store.commit('notice','')">×</button></div><div v-if="loadError" class="alert alert-danger" role="alert">{{loadError}} <button class="btn btn-sm btn-outline-danger" @click="load">Повторити</button></div><div v-if="store.state.loading" class="loading-bar" role="status" aria-label="Завантаження"></div><RouterView/></main>
    <footer class="app-footer"><span>ДімСервіс · житлово-комунальні послуги</span><span>{{store.state.mode==='demo'?'Демонстраційні дані зберігаються у цьому браузері':'Дані підключено до PostgreSQL через API'}}</span></footer>
  </template><RouterView v-else/>
</template>
<script setup>
import {ref,onMounted} from 'vue';import {useStore} from 'vuex';import {useRoute,useRouter} from 'vue-router';import AppIcon from './components/AppIcon.vue';import {errorText} from './services/api'
const store=useStore(),route=useRoute(),router=useRouter(),loadError=ref('')
const links=[{to:'/',text:'Огляд',icon:'grid'},{to:'/requests',text:'Заявки',icon:'list'},{to:'/plan',text:'План робіт',icon:'calendar'},{to:'/clients',text:'Мешканці',icon:'users'},{to:'/categories',text:'Види робіт',icon:'tool'}]
async function load(){try{loadError.value='';await store.dispatch('load')}catch(e){loadError.value=errorText(e)}}
onMounted(()=>{if(store.state.mode)load()})
function logout(){store.dispatch('logout');router.push('/login')}
</script>
