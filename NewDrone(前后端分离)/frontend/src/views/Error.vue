<template>
  <div class="error-page">
    <div class="error-container">
      <div class="error-icon">&#x26A0;&#xFE0F;</div>
      <div class="error-code">{{ code }}</div>
      <div class="error-message">{{ msg }}</div>
      <a href="#/home" class="btn btn-home">返回首页</a>
    </div>
  </div>
</template>

<script>
export default {
  name: 'Error',
  data() {
    return { code: '500', msg: '系统发生错误' }
  }
}
</script>

<style scoped>
.error-page {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  min-height: 100vh; display: flex; align-items: center; justify-content: center;
}
.error-container {
  background: white; padding: 50px; border-radius: 10px;
  box-shadow: 0 10px 40px rgba(0,0,0,0.2); text-align: center; max-width: 500px;
}
.error-icon { font-size: 80px; color: #dc3545; margin-bottom: 20px; }
.error-code { font-size: 72px; font-weight: bold; color: #667eea; margin-bottom: 10px; }
.error-message { font-size: 18px; color: #666; margin-bottom: 30px; }
.btn-home {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); border: none;
  color: white; padding: 12px 30px; font-size: 16px; display: inline-block;
}
.btn-home:hover { opacity: 0.9; color: white; text-decoration: none; }
</style>