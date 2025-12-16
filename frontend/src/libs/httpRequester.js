import axios from "axios";
import { useAccountStore } from "@/stores/account";

// Axios 인스턴스 생성
const instance = axios.create({
  withCredentials: true, // Refresh Token 쿠키 자동 포함
});

// 응답 인터셉터
instance.interceptors.response.use(
  (res) => res,
  async (err) => {
    if (!err.response) {
      return Promise.reject(err);
    }

    const accountStore = useAccountStore();

    switch (err.response.status) {
      case 400:
        // 각 기능에서 처리
        break;

      case 401: {
        // 로그인 요청에서의 401은 패스(비밀번호 오류 등)
        if (err.config.url.includes('/v1/api/account/login')) {
          return Promise.reject(err);
        }

        const config = err.config;

        // 이미 재시도한 요청이면 세션 만료 처리
        if (config.retried) {
          window.alert("로그인 세션이 만료되었습니다.");
          accountStore.clearAccount();
          window.location.replace("/login");
          return Promise.reject(err);
        }

        try {
          // 리프레시 토큰으로 액세스 토큰 재발급
          const res = await axios.get("/v1/api/account/token", { withCredentials: true });
          const { accessToken } = res.data || {};
          if (!accessToken) throw new Error("Token refresh failed");

          accountStore.setAccessToken(accessToken);
          localStorage.setItem('accessToken', accessToken);

          config.headers['Authorization'] = `Bearer ${accessToken}`;
          config.retried = true;
          return instance(config);
        } catch (refreshError) {
          accountStore.clearAccount();
          window.location.replace("/login");
          return Promise.reject(refreshError);
        }
      }

      case 500:
        window.alert("오류가 있습니다. 관리자에게 문의해주세요.");
        break;
    }

    return Promise.reject(err);
  }
);

// 인증 헤더 생성
const generateConfig = () => {
  const accountStore = useAccountStore();
  const token = accountStore.accessToken || localStorage.getItem('accessToken');

  if (token) {
    return { headers: { Authorization: `Bearer ${token}` } };
  }

  return {};
};

export default {
  get(url, params) {
    const config = generateConfig();
    config.params = params;
    return instance.get(url, config);
  },
  post(url, params) {
    return instance.post(url, params, generateConfig());
  },
  put(url, params) {
    return instance.put(url, params, generateConfig());
  },
  delete(url) {
    return instance.delete(url, generateConfig());
  },
};
