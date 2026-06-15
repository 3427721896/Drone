<template>
  <div class="login-page">
    <div class="login-container">
      <div class="login-title">
        <div class="icon">&#x1F681;</div>
        <h2>无人机信息管理系统</h2>
        <p class="text-muted">Drone Management System</p>
      </div>

      <div v-if="errorMsg" class="alert alert-danger alert-dismissible fade show" role="alert">
        {{ errorMsg }}
        <button type="button" class="close" @click="errorMsg = ''">&times;</button>
      </div>

      <form @submit.prevent="doLogin">
        <div class="form-group">
          <div class="input-group">
            <div class="input-group-prepend">
              <span class="input-group-text">&#x1F464;</span>
            </div>
            <input type="text" class="form-control" v-model="username" placeholder="请输入用户名" required autofocus>
          </div>
        </div>

        <div class="form-group">
          <div class="input-group">
            <div class="input-group-prepend">
              <span class="input-group-text">&#x1F512;</span>
            </div>
            <input type="password" class="form-control" v-model="password" placeholder="请输入密码" required>
          </div>
        </div>

        <div class="form-group form-check">
          <input type="checkbox" class="form-check-input" id="rememberMe" v-model="rememberMe">
          <label class="form-check-label" for="rememberMe">记住我</label>
        </div>

        <button type="submit" class="btn btn-login" :disabled="loading">
          {{ loading ? '登录中...' : '登录' }}
        </button>
      </form>

      <div class="text-center mt-3">
        <small class="text-muted">默认账号: admin / 密码: admin123</small>
      </div>
    </div>
  </div>
</template>

<script>
import { login } from '../api'

export default {
  name: 'Login',
  data() {
    return {
      username: '',
      password: '',
      rememberMe: false,
      errorMsg: '',
      loading: false
    }
  },
  mounted() {
    sessionStorage.removeItem('currentUser')
  },
  methods: {
    async doLogin() {
      if (!this.username.trim()) {
        this.errorMsg = '请输入用户名'
        return
      }
      if (!this.password) {
        this.errorMsg = '请输入密码'
        return
      }
      this.loading = true
      try {
        const res = await login(this.username.trim(), this.password, this.rememberMe)
        if (res.data.success) {
          sessionStorage.setItem('currentUser', JSON.stringify(res.data.data))
          this.$router.push('/home')
        } else {
          this.errorMsg = res.data.message || '登录失败'
        }
      } catch {
        this.errorMsg = '登录失败，请稍后重试'
      } finally {
        this.loading = false
      }
    }
  }
}
</script>

<style scoped>
.login-page {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
}
.login-container {
  background: white;
  padding: 40px;
  border-radius: 10px;
  box-shadow: 0 10px 40px rgba(0,0,0,0.2);
  width: 100%;
  max-width: 400px;
}
.login-title {
  text-align: center;
  margin-bottom: 30px;
  color: #333;
}
.login-title h2 {
  margin: 0;
  font-weight: 300;
}
.login-title .icon {
  font-size: 60px;
  color: #667eea;
  margin-bottom: 15px;
}
.form-control {
  height: 45px;
  border-radius: 5px;
}
.form-control:focus {
  border-color: #667eea;
  box-shadow: 0 0 0 0.2rem rgba(102, 126, 234, 0.25);
}
.btn-login {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border: none;
  height: 45px;
  border-radius: 5px;
  font-size: 16px;
  font-weight: 500;
  width: 100%;
  color: white;
}
.btn-login:hover {
  opacity: 0.9;
  color: white;
}
</style>