import httpRequester from "@/libs/httpRequester";

// 회원가입
export const join = (args) => httpRequester.post("/v1/api/account/join", args);

// 로그인
export const login = (args) => httpRequester.post("/v1/api/account/login", args);

// 로그인 여부 확인
export const check = () => httpRequester.get("/v1/api/account/check");

// 로그아웃
export const logout = () => httpRequester.post("/v1/api/account/logout");
