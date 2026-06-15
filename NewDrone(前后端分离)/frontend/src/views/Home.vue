<template>
  <div class="home-page">
    <nav class="navbar navbar-dark">
      <div class="container-fluid">
        <a class="navbar-brand" href="#/home">&#x1F681; 无人机管理系统</a>
        <ul class="navbar-nav ml-auto flex-row">
          <li class="nav-item mr-3"><a class="nav-link" href="#/home">首页</a></li>
          <li class="nav-item mr-3"><a class="nav-link" href="#/drone/list">无人机管理</a></li>
          <li class="nav-item dropdown">
            <a class="nav-link dropdown-toggle" href="#" data-toggle="dropdown">
              &#x1F464; {{ user.realName || user.username }}
            </a>
            <div class="dropdown-menu dropdown-menu-right">
              <a class="dropdown-item" href="#" @click.prevent="doLogout">退出登录</a>
            </div>
          </li>
        </ul>
      </div>
    </nav>

    <div class="container-fluid main-content">
      <div class="welcome-section">
        <h1>欢迎使用无人机信息管理系统</h1>
        <p class="lead">Drone Management System - 高效管理您的无人机设备</p>
        <p>
          <a href="#/drone/list" class="btn btn-light btn-lg">进入无人机管理</a>
        </p>
      </div>

      <div class="row stats-row">
        <div class="col-md-3" v-for="s in stats" :key="s.label">
          <div class="stat-card">
            <div class="stat-icon">{{ s.icon }}</div>
            <div class="stat-number">{{ s.value }}</div>
            <div class="stat-label">{{ s.label }}</div>
          </div>
        </div>
      </div>

      <div class="row" style="margin-top: 30px;">
        <div class="col-md-6">
          <div class="dashboard-card">
            <h3>系统功能</h3>
            <ul class="feature-list">
              <li>无人机信息录入与管理</li>
              <li>AI智能生成无人机属性</li>
              <li>多条件查询与筛选</li>
              <li>设备状态实时跟踪</li>
              <li>批量操作</li>
              <li>完善的权限管理</li>
            </ul>
          </div>
        </div>
        <div class="col-md-6">
          <div class="dashboard-card">
            <h3>快速操作</h3>
            <div class="list-group">
              <a href="#/drone/add" class="list-group-item list-group-item-action">
                <h5>+ 新增无人机</h5>
                <small>录入新的无人机设备信息</small>
              </a>
              <a href="#/drone/list" class="list-group-item list-group-item-action">
                <h5>查询无人机</h5>
                <small>查看和管理所有无人机</small>
              </a>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { logout, getStatistics } from '../api'

export default {
  name: 'Home',
  data() {
    return {
      user: {},
      stats: [
        { label: '无人机总数', value: '-', icon: '🚁' },
        { label: '可用设备', value: '-', icon: '✅' },
        { label: '维护中', value: '-', icon: '🔧' },
        { label: '使用中', value: '-', icon: '🎯' }
      ]
    }
  },
  mounted() {
    const u = sessionStorage.getItem('currentUser')
    if (u) {
      this.user = JSON.parse(u)
    }
    this.loadStats()
  },
  methods: {
    async loadStats() {
      try {
        const res = await getStatistics()
        if (res.data.success) {
          const d = res.data.data
          this.stats[0].value = d.total || 0
          this.stats[1].value = d.available || 0
          this.stats[2].value = d.maintenance || 0
          this.stats[3].value = d.inUse || 0
        }
      } catch {}
    },
    async doLogout() {
      try {
        await logout()
      } catch {} finally {
        sessionStorage.removeItem('currentUser')
        this.$router.push('/login')
      }
    }
  }
}
</script>

<style scoped>
.home-page { background-color: #f5f5f5; min-height: 100vh; }
.navbar { background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); }
.nav-link { color: white !important; }
.main-content { padding: 30px; }
.welcome-section {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white; padding: 40px; border-radius: 10px; margin-bottom: 30px;
}
.stat-card {
  background: white; border-radius: 10px; padding: 20px; text-align: center;
  box-shadow: 0 2px 10px rgba(0,0,0,0.1); transition: transform 0.3s;
}
.stat-card:hover { transform: translateY(-5px); }
.stat-icon { font-size: 40px; margin-bottom: 10px; }
.stat-number { font-size: 32px; font-weight: bold; color: #667eea; }
.stat-label { color: #666; font-size: 14px; }
.dashboard-card {
  background: white; border-radius: 10px; padding: 25px;
  margin-bottom: 30px; box-shadow: 0 2px 10px rgba(0,0,0,0.1);
}
.feature-list { list-style: none; padding: 0; }
.feature-list li { padding: 10px 0; border-bottom: 1px solid #eee; color: #555; }
.feature-list li:last-child { border-bottom: none; }
.feature-list li::before { content: '✓ '; color: #667eea; margin-right: 10px; }
</style>