<template>
  <div class="form-page">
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
      <div class="form-container">
        <div class="form-title">
          <h2>{{ isEdit ? '编辑无人机' : '新增无人机' }}</h2>
          <p class="text-muted" v-if="!isEdit">使用AI功能可自动生成无人机属性</p>
        </div>

        <div v-if="!isEdit" class="ai-section">
          <h4>AI智能生成</h4>
          <p class="text-muted">输入无人机名称和制造商，AI将自动生成其他属性</p>
          <div class="row">
            <div class="col-md-4">
              <input type="text" class="form-control" v-model="aiDroneName" placeholder="无人机名称">
            </div>
            <div class="col-md-4">
              <select class="form-control" v-model="aiManufacturer">
                <option value="">选择制造商（可选）</option>
                <option>DJI大疆创新</option>
                <option>Autel道通智能</option>
                <option>Skydio</option>
                <option>Parrot</option>
                <option>Yuneec昊翔</option>
                <option>Hubsan哈博森</option>
                <option>FIMI飞米</option>
              </select>
            </div>
            <div class="col-md-4">
              <button class="btn btn-ai btn-block" @click="generateAttrs" :disabled="genLoading">
                {{ genLoading ? '生成中...' : '生成属性' }}
              </button>
            </div>
          </div>
        </div>

        <form @submit.prevent="saveDrone">
          <div class="row">
            <div class="col-md-6">
              <div class="form-group">
                <label class="required">无人机名称</label>
                <input type="text" class="form-control" v-model="form.droneName" required placeholder="请输入无人机名称">
              </div>
            </div>
            <div class="col-md-6">
              <div class="form-group">
                <label>型号</label>
                <input type="text" class="form-control" v-model="form.model" placeholder="请输入型号">
              </div>
            </div>
          </div>

          <div class="row">
            <div class="col-md-6">
              <div class="form-group">
                <label>制造商</label>
                <input type="text" class="form-control" v-model="form.manufacturer" placeholder="请输入制造商">
              </div>
            </div>
            <div class="col-md-6">
              <div class="form-group">
                <label>序列号</label>
                <input type="text" class="form-control" v-model="form.serialNumber" placeholder="请输入序列号">
                <small class="text-muted">如不填写，系统将自动生成</small>
              </div>
            </div>
          </div>

          <div class="row">
            <div class="col-md-4">
              <div class="form-group">
                <label>重量 (kg)</label>
                <input type="number" step="0.01" class="form-control" v-model="form.weight" placeholder="0.00">
              </div>
            </div>
            <div class="col-md-4">
              <div class="form-group">
                <label>最大飞行时间 (分钟)</label>
                <input type="number" class="form-control" v-model="form.maxFlightTime" placeholder="0">
              </div>
            </div>
            <div class="col-md-4">
              <div class="form-group">
                <label>最大速度 (km/h)</label>
                <input type="number" step="0.01" class="form-control" v-model="form.maxSpeed" placeholder="0.00">
              </div>
            </div>
          </div>

          <div class="row">
            <div class="col-md-4">
              <div class="form-group">
                <label>最大飞行距离 (km)</label>
                <input type="number" step="0.01" class="form-control" v-model="form.maxFlightDistance" placeholder="0.00">
              </div>
            </div>
            <div class="col-md-4">
              <div class="form-group">
                <label>控制范围 (km)</label>
                <input type="number" step="0.01" class="form-control" v-model="form.controlRange" placeholder="0.00">
              </div>
            </div>
            <div class="col-md-4">
              <div class="form-group">
                <label>电池容量 (mAh)</label>
                <input type="number" class="form-control" v-model="form.batteryCapacity" placeholder="0">
              </div>
            </div>
          </div>

          <div class="row">
            <div class="col-md-6">
              <div class="form-group">
                <label>相机分辨率</label>
                <input type="text" class="form-control" v-model="form.cameraResolution" placeholder="如：4K/60fps">
              </div>
            </div>
            <div class="col-md-6">
              <div class="form-group">
                <label>状态</label>
                <select class="form-control" v-model="form.status">
                  <option value="AVAILABLE">可用</option>
                  <option value="IN_USE">使用中</option>
                  <option value="MAINTENANCE">维护中</option>
                  <option value="RETIRED">已退役</option>
                </select>
              </div>
            </div>
          </div>

          <div class="row">
            <div class="col-md-6">
              <div class="form-group">
                <label>购买日期</label>
                <input type="date" class="form-control" v-model="form.purchaseDate">
              </div>
            </div>
          </div>

          <div class="form-group">
            <label>描述</label>
            <textarea class="form-control" v-model="form.description" rows="3" placeholder="请输入无人机描述信息"></textarea>
          </div>

          <div class="text-center">
            <button type="submit" class="btn btn-primary btn-lg" :disabled="saving" style="min-width:150px;">
              {{ saving ? '保存中...' : '保存' }}
            </button>
            <a href="#/drone/list" class="btn btn-outline-secondary btn-lg ml-3" style="min-width:150px;">返回</a>
          </div>
        </form>
      </div>
    </div>
  </div>
</template>

<script>
import { getDroneById, saveDrone, generateDroneAttributes, logout } from '../api'

export default {
  name: 'DroneForm',
  data() {
    return {
      isEdit: false,
      form: { status: 'AVAILABLE' },
      saving: false,
      genLoading: false,
      aiDroneName: '',
      aiManufacturer: ''
    }
  },
  async mounted() {
    const id = this.$route.params.id
    if (id) {
      this.isEdit = true
      try {
        const res = await getDroneById(id)
        if (res.data.success) {
          this.form = res.data.data
          if (!this.form.status) this.form.status = 'AVAILABLE'
        }
      } catch {
        alert('加载失败')
      }
    }
    import('jquery').then($ => {
      window.$ = window.jQuery = $.default || $
      import('bootstrap')
    })
  },
  methods: {
    async generateAttrs() {
      if (!this.aiDroneName.trim()) {
        alert('请输入无人机名称')
        return
      }
      this.genLoading = true
      try {
        const res = await generateDroneAttributes(this.aiDroneName.trim(), this.aiManufacturer || null)
        if (res.data.success) {
          const d = res.data.data
          this.form.droneName = d.droneName || this.form.droneName
          this.form.model = d.model || this.form.model
          this.form.manufacturer = d.manufacturer || this.form.manufacturer
          this.form.serialNumber = d.serialNumber || this.form.serialNumber
          this.form.weight = d.weight || this.form.weight
          this.form.maxFlightTime = d.maxFlightTime || this.form.maxFlightTime
          this.form.maxSpeed = d.maxSpeed || this.form.maxSpeed
          this.form.maxFlightDistance = d.maxFlightDistance || this.form.maxFlightDistance
          this.form.controlRange = d.controlRange || this.form.controlRange
          this.form.batteryCapacity = d.batteryCapacity || this.form.batteryCapacity
          this.form.cameraResolution = d.cameraResolution || this.form.cameraResolution
          this.form.status = d.status || this.form.status
          this.form.description = d.description || this.form.description
          if (d.purchaseDate) this.form.purchaseDate = d.purchaseDate
          alert('属性生成成功！')
        } else {
          alert(res.data.message)
        }
      } catch {
        alert('生成失败，请稍后重试')
      } finally {
        this.genLoading = false
      }
    },
    async saveDrone() {
      if (!this.form.droneName || !this.form.droneName.trim()) {
        alert('请输入无人机名称')
        return
      }
      this.saving = true
      try {
        const res = await saveDrone(this.form)
        if (res.data.success) {
          alert('保存成功！')
          this.$router.push('/drone/list')
        } else {
          alert(res.data.message)
        }
      } catch {
        alert('保存失败，请稍后重试')
      } finally {
        this.saving = false
      }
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
.form-page { background-color: #f5f5f5; min-height: 100vh; }
.navbar { background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); }
.nav-link { color: white !important; }
.main-content { padding: 20px; }
.form-container {
  background: white; padding: 30px; border-radius: 8px;
  box-shadow: 0 2px 10px rgba(0,0,0,0.1); max-width: 900px; margin: 0 auto;
}
.form-title { text-align: center; margin-bottom: 30px; color: #333; }
.form-group label { font-weight: 600; color: #555; }
.required::after { content: " *"; color: red; }
.btn-primary { background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); border: none; }
.btn-primary:hover { opacity: 0.9; }
.btn-ai { background: linear-gradient(135deg, #11998e 0%, #38ef7d 100%); border: none; color: white; }
.btn-ai:hover { opacity: 0.9; color: white; }
.ai-section {
  background: linear-gradient(135deg, #f8f9fa 0%, #e9ecef 100%);
  padding: 20px; border-radius: 8px; margin-bottom: 30px; border-left: 4px solid #11998e;
}
</style>