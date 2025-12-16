<script setup>
import { reactive } from "vue";
import { join } from "@/services/accountService";
import { useRouter } from "vue-router";

const EMAIL_REGEX = /^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\.[a-zA-Z]{2,}$/;

const state = reactive({
  form: {
    name: "",
    loginId: "",
    loginPw: "",
    loginPwConfirm: "",
  },
  errors: {
    name: "",
    loginId: "",
    loginPw: "",
    loginPwConfirm: "",
  }
});

const router = useRouter();

const validateEmail = () => {
  if (!state.form.loginId?.trim()) {
    state.errors.loginId = "이메일을 입력해주세요.";
    return false;
  } else if (!EMAIL_REGEX.test(state.form.loginId)) {
    state.errors.loginId = "유효하지 않은 이메일 형식입니다.";
    return false;
  }
  state.errors.loginId = "";
  return true;
};

const validatePassword = () => {
  let isValid = true;

  if (!state.form.loginPw?.trim()) {
    state.errors.loginPw = "패스워드를 입력해주세요.";
    isValid = false;
  } else {
    state.errors.loginPw = "";
  }

  if (!state.form.loginPwConfirm?.trim()) {
    state.errors.loginPwConfirm = "패스워드 확인을 입력해주세요.";
    isValid = false;
  } else if (state.form.loginPw !== state.form.loginPwConfirm) {
    state.errors.loginPwConfirm = "패스워드가 일치하지 않습니다.";
    isValid = false;
  } else {
    state.errors.loginPwConfirm = "";
  }

  return isValid && !state.errors.loginPw && !state.errors.loginPwConfirm;
};

const submit = async () => {
  if (!state.form.name?.trim()) {
    window.alert("이름을 입력해주세요.");
    document.getElementById("name")?.focus();
    return;
  }

  if (!validateEmail()) {
    window.alert(state.errors.loginId);
    document.getElementById("loginId")?.focus();
    return;
  }

  if (!validatePassword()) {
    const firstError = state.errors.loginPw || state.errors.loginPwConfirm;
    window.alert(firstError);
    document.getElementById(state.errors.loginPw ? "loginPw" : "loginPwConfirm")?.focus();
    return;
  }

  const submitForm = {
    name: state.form.name,
    loginId: state.form.loginId,
    loginPw: state.form.loginPw,
  };

  try {
    await join(submitForm);
    window.alert("회원가입을 완료했습니다.");
    await router.push("/");
  } catch (err) {
    const status = err.response?.status;
    if (status === 409) {
      window.alert("이미 사용 중인 이메일입니다. 다른 값을 입력해주세요.");
      document.getElementById("loginId")?.focus();
    } else if (status === 400) {
      window.alert("입력값을 다시 확인해주세요.");
    } else {
      window.alert("회원가입 중 오류가 발생했습니다.");
    }
  }
};
</script>

<template>
  <div class="join">
    <div class="container">
      <form class="py-5 d-flex flex-column gap-3" @submit.prevent="submit">
        <h1 class="h5 mb-3">회원가입</h1>
        <div class="form-floating">
          <input type="text" class="form-control" id="name" placeholder="이름" v-model="state.form.name">
          <label for="name">이름</label>
        </div>
        <div class="form-floating">
          <input type="email" class="form-control" id="loginId" placeholder="이메일" v-model="state.form.loginId" @blur="validateEmail">
          <label for="loginId">이메일(로그인 아이디)</label>
          <div v-if="state.errors.loginId" class="text-danger small mt-1">{{ state.errors.loginId }}</div>
        </div>
        <div class="form-floating">
          <input type="password" class="form-control" id="loginPw" placeholder="패스워드" v-model="state.form.loginPw" @blur="validatePassword">
          <label for="loginPw">패스워드</label>
          <div v-if="state.errors.loginPw" class="text-danger small mt-1">{{ state.errors.loginPw }}</div>
        </div>
        <div class="form-floating">
          <input type="password" class="form-control" id="loginPwConfirm" placeholder="패스워드 확인" v-model="state.form.loginPwConfirm" @blur="validatePassword">
          <label for="loginPwConfirm">패스워드 확인</label>
          <div v-if="state.errors.loginPwConfirm" class="text-danger small mt-1">{{ state.errors.loginPwConfirm }}</div>
        </div>

        <button type="submit" class="w-100 h6 btn py-3 btn-primary">회원가입</button>
      </form>
    </div>
  </div>
</template>

<style lang="scss" scoped>
.join > .container {
  max-width: 576px;
}
.join form {
  font-family: 'Noto Serif KR', serif;
}
</style>
