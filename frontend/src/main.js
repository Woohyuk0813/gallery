import { createApp } from 'vue';
import { createPinia } from 'pinia';
import piniaPluginPersistedstate from 'pinia-plugin-persistedstate';

import App from './App.vue';
import router from './router';

const app = createApp(App);

const pinia = createPinia();
pinia.use(piniaPluginPersistedstate); // 새로고침/재방문 시 상태 유지

app.use(pinia);
app.use(router);

// 마운트 시점 변경(라우터의 초기 탐색 후)
router.isReady().then(() => {
  app.mount('#app');
});
