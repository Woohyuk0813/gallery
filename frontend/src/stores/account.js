import { defineStore } from 'pinia';

export const useAccountStore = defineStore("account", {
  state: () => ({
    checked: false,        // 인증 상태 확인 여부
    loggedIn: false,       // 로그인 여부
    user: null,            // 사용자 정보 (accessToken 제외)
    accessToken: "",       // 액세스 토큰
  }),
  actions: {
    setChecked(val) {
      this.checked = val;
    },
    setLoggedIn(val, userData = null) {
      this.loggedIn = val;

      if (val) {
        if (userData) {
          const { accessToken, ...userRestData } = userData;
          this.user = userRestData;
          localStorage.setItem("user", JSON.stringify(userRestData));
        }
      } else {
        this.user = null;
        localStorage.removeItem("user");
      }
    },
    setAccessToken(val) {
      this.accessToken = val;
      if (val) {
        localStorage.setItem("accessToken", val);
      } else {
        localStorage.removeItem("accessToken");
      }
    },
    clearAccount() {
      this.checked = false;
      this.loggedIn = false;
      this.user = null;
      this.accessToken = "";
      localStorage.removeItem("accessToken");
      localStorage.removeItem("user");
    }
  },
  persist: true,
});
