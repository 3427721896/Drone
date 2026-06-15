// 入口文件，负责整个应用的初始化和挂载。
import { createApp } from 'vue'
import App from './App.vue'
import router from './router'

const app = createApp(App) // 创建应用实例。
app.use(router) // 安装路由插件。
app.mount('#app') // 将应用挂载到 DOM 中的 #app 元素。