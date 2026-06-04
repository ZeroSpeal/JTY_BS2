import { createApp } from 'vue'
import { createPinia } from 'pinia'
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'
import zhCn from 'element-plus/dist/locale/zh-cn.mjs'

// Only register actually-used icons (tree-shake the rest)
import {
  Plus, MoreFilled, Promotion, Setting, ArrowDown,
  Fold, DataAnalysis, User, ChatDotRound, Document,
  Star, UserFilled, Upload, Search, Lock, Message, Menu, Close
} from '@element-plus/icons-vue'

import App from './App.vue'
import router from './router'
import './assets/styles/main.css'
import 'highlight.js/styles/github.css'

const app = createApp(App)

// Register Element Plus with Chinese locale
app.use(ElementPlus, { locale: zhCn })

// Register only the icons used in the app
const icons = {
  Plus, MoreFilled, Promotion, Setting, ArrowDown,
  Fold, DataAnalysis, User, ChatDotRound, Document,
  Star, UserFilled, Upload, Search, Lock, Message, Menu, Close
}
for (const [key, component] of Object.entries(icons)) {
  app.component(key, component)
}

app.use(createPinia())
app.use(router)
app.mount('#app')
