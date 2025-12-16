import { createRouter, createWebHistory } from 'vue-router';
import { useAccountStore } from "@/stores/account";
import { check } from "@/services/accountService";

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    {
      path: '/',
      name: 'home',
      component: () => import('../views/Home.vue')
    },
    {
      path: '/join',
      name: 'join',
      component: () => import('../views/Join.vue'),
      meta: { hideHeader: true, hideFooter: true }
    },
    {
      path: '/login',
      name: 'login',
      component: () => import('../views/Login.vue'),
      meta: { hideHeader: true, hideFooter: true }
    },
    {
      path: '/cart',
      name: 'cart',
      component: () => import('../views/Cart.vue'),
      meta: { requiresAuth: true }
    },
    {
      path: '/order',
      name: 'orderForm',
      component: () => import('../views/OrderForm.vue'),
      meta: { requiresAuth: true }
    },
    {
      path: '/orders',
      name: 'orders',
      component: () => import('../views/Orders.vue'),
      meta: { requiresAuth: true }
    },
    {
      path: '/orders/:id',
      name: 'orderDetail',
      component: () => import('../views/OrderDetail.vue'),
      meta: { requiresAuth: true }
    },
  ]
});

router.beforeEach(async (to, from, next) => {
  const accountStore = useAccountStore();

  // 인증 필요 없는 페이지는 통과
  if (!to.meta.requiresAuth) {
    if ((to.name === 'login' || to.name === 'join') && accountStore.loggedIn) {
      return next({ name: 'home' });
    }
    return next();
  }

  // 로컬 저장소 혹은 스토어에서 토큰 조회
  const token = localStorage.getItem('accessToken') || accountStore.accessToken;
  if (!token) {
    return next({ name: 'login', query: { redirect: to.fullPath } });
  }

  // 스토어에 이미 로그인 정보 있으면 통과
  if (accountStore.loggedIn) {
    return next();
  }

  // 서버 체크
  try {
    const res = await check();
    const loggedIn = res?.status === 200 && (res.data === true || res.data?.loggedIn === true);
    if (loggedIn) {
      const storedUser = localStorage.getItem('user');
      if (storedUser) {
        const parsed = JSON.parse(storedUser);
        accountStore.setLoggedIn(true, parsed);
      } else {
        accountStore.setLoggedIn(true, null);
      }
      accountStore.setAccessToken(token);
      accountStore.setChecked(true);
      return next();
    } else {
      window.alert("로그인 세션이 만료되었습니다.");
      accountStore.clearAccount();
      localStorage.removeItem('accessToken');
      localStorage.removeItem('user');
      return next({ name: 'login', query: { redirect: to.fullPath } });
    }
  } catch (err) {
    console.warn("라우터 가드 인증 실패:", err);
    accountStore.clearAccount();
    localStorage.removeItem('accessToken');
    localStorage.removeItem('user');
    window.alert("로그인 세션이 만료되었습니다.");
    return next({ name: 'login', query: { redirect: to.fullPath } });
  }
});

export default router;
