<template>
  <div class="detail-page">
    <nav class="navbar navbar-dark">
      <div class="container-fluid">
        <a class="navbar-brand" href="#/home">&#x1F681; 无人机管理系统</a>
        <ul class="navbar-nav ml-auto flex-row">
          <li class="nav-item mr-3"><a class="nav-link" href="#/home">首页</a></li>
          <li class="nav-item mr-3 active"><a class="nav-link" href="#/drone/list">无人机管理</a></li>
          <li class="nav-item"><a class="nav-link" href="#" @click.prevent="doLogout">退出登录</a></li>
        </ul>
      </div>
    </nav>

    <div class="container-fluid main-content">
      <div v-if="loading" class="text-center py-5">
        <div class="spinner-border text-primary"></div>
      </div>

      <div v-else class="detail-container">
        <div class="detail-header">
          <div class="drone-icon">&#x1F681;</div>
          <h2>{{ drone.droneName }}</h2>
          <span :class="['badge badge-pill', statusClass(drone.status)]">{{ statusLabel(drone.status) }}</span>
        </div>

        <div class="row">
          <div class="col-md-6">
            <div class="info-section">
              <h4>基本信息</h4>
              <div class="info-item"><span class="info-label">ID：</span><span>{{ drone.id }}</span></div>
              <div class="info-item"><span class="info-label">无人机名称：</span><span>{{ drone.droneName }}</span></div>
              <div class="info-item"><span class="info-label">型号：</span><span>{{ drone.model || '-' }}</span></div>
              <div class="info-item"><span class="info-label">制造商：</span><span>{{ drone.manufacturer || '-' }}</span></div>
              <div class="info-item"><span class="info-label">序列号：</span><span>{{ drone.serialNumber || '-' }}</span></div>
            </div>
          </div>
          <div class="col-md-6">
            <div class="info-section">
              <h4>技术参数</h4>
              <div class="info-item"><span class="info-label">重量：</span><span>{{ drone.weight != null ? drone.weight + ' kg' : '-' }}</span></div>
              <div class="info-item"><span class="info-label">最大飞行时间：</span><span>{{ drone.maxFlightTime != null ? drone.maxFlightTime + ' 分钟' : '-' }}</span></div>
              <div class="info-item"><span class="info-label">最大飞行距离：</span><span>{{ drone.maxFlightDistance != null ? drone.maxFlightDistance + ' km' : '-' }}</span></div>
              <div class="info-item"><span class="info-label">最大速度：</span><span>{{ drone.maxSpeed != null ? drone.maxSpeed + ' km/h' : '-' }}</span></div>
              <div class="info-item"><span class="info-label">控制范围：</span><span>{{ drone.controlRange != null ? drone.controlRange + ' km' : '-' }}</span></div>
            </div>
          </div>
        </div>

        <div class="row">
          <div class="col-md-6">
            <div class="info-section">
              <h4>设备配置</h4>
              <div class="info-item"><span class="info-label">相机分辨率：</span><span>{{ drone.cameraResolution || '-' }}</span></div>
              <div class="info-item"><span class="info-label">电池容量：</span><span>{{ drone.batteryCapacity != null ? drone.batteryCapacity + ' mAh' : '-' }}</span></div>
            </div>
          </div>
          <div class="col-md-6">
            <div class="info-section">
              <h4>管理信息</h4>
              <div class="info-item"><span class="info-label">购买日期：</span><span>{{ drone.purchaseDate || '-' }}</span></div>
              <div class="info-item"><span class="info-label">创建时间：</span><span>{{ drone.createdAt || '-' }}</span></div>
              <div class="info-item"><span class="info-label">更新时间：</span><span>{{ drone.updatedAt || '-' }}</span></div>
            </div>
          </div>
        </div>

        <div v-if="drone.description" class="info-section">
          <h4>描述信息</h4>
          <div class="description-box">
            <p>{{ drone.description }}</p>
          </div>
        </div>

        <div class="text-center mt-4">
          <a :href="'#/drone/edit/' + drone.id" class="btn btn-primary btn-lg" style="min-width:120px;">编辑</a>
          <a href="#/drone/list" class="btn btn-outline-secondary btn-lg ml-3" style="min-width:120px;">返回列表</a>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { getDroneById, logout } from '../api'

export default {
  name: 'DroneDetail',
  data() {
    return {
      drone: {},
      loading: false
    }
  },
  async mounted() {
    this.loading = true
    try {
      const res = await getDroneById(this.$route.params.id)
      if (res.data.success) {
        this.drone = res.data.data
      }
    } catch {} finally {
      this.loading = false
    }
  },
  methods: {
    statusClass(status) {
      const m = { AVAILABLE: 'badge-success', IN_USE: 'badge-primary', MAINTENANCE: 'badge-warning', RETIRED: 'badge-secondary' }
      return m[status] || 'badge-secondary'
    },
    statusLabel(status) {
      const m = { AVAILABLE: '● 可用', IN_USE: '● 使用中', MAINTENANCE: '● 维护中', RETIRED: '● 已退役' }
      return m[status] || status
    },
    async doLogout() {
      try { await logout() } catch {} finally {
        sessionStorage.removeItem('currentUser')
        this.$router.push('/login')
      }
    }
  }
}
</script>

<style scoped>
.detail-page { background-color: #f5f5f5; min-height: 100vh; }
.navbar { background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); }
.nav-link { color: white !important; }
.main-content { padding: 20px; }
.detail-container {
  background: white; padding: 30px; border-radius: 8px;
  box-shadow: 0 2px 10px rgba(0,0,0,0.1); max-width: 900px; margin: 0 auto;
}
.detail-header { text-align: center; margin-bottom: 30px; padding-bottom: 20px; border-bottom: 2px solid #f0f0f0; }
.drone-icon { font-size: 80px; margin-bottom: 15px; }
.info-section { margin-bottom: 30px; }
.info-section h4 { color: #667eea; border-left: 4px solid #667eea; padding-left: 10px; margin-bottom: 20px; }
.info-item { padding: 12px 0; border-bottom: 1px solid #f0f0f0; }
.info-item:last-child { border-bottom: none; }
.info-label { font-weight: 600; color: #555; display: inline-block; width: 150px; }
.description-box { background: #f8f9fa; padding: 15px; border-radius: 5px; margin-top: 10px; }
.btn-primary { background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); border: none; }
.btn-primary:hover { opacity: 0.9; }
</style>