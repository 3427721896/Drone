<template>
  <div class="list-page">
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
      <div class="search-box">
        <form class="form-inline" @submit.prevent="search">
          <input type="text" class="form-control mr-2 mb-2" v-model="filters.droneName" placeholder="无人机名称">
          <input type="text" class="form-control mr-2 mb-2" v-model="filters.model" placeholder="型号">
          <input type="text" class="form-control mr-2 mb-2" v-model="filters.manufacturer" placeholder="制造商">
          <select class="form-control mr-2 mb-2" v-model="filters.status">
            <option value="">所有状态</option>
            <option value="AVAILABLE">可用</option>
            <option value="IN_USE">使用中</option>
            <option value="MAINTENANCE">维护中</option>
            <option value="RETIRED">已退役</option>
          </select>
          <button type="submit" class="btn btn-primary mr-2 mb-2">查询</button>
          <button type="button" class="btn btn-outline-secondary mb-2" @click="reset">重置</button>
        </form>
      </div>

      <div class="data-box">
        <div class="d-flex justify-content-between align-items-center mb-3">
          <h4>无人机列表 <small class="text-muted">共 {{ pageResult.total }} 条记录</small></h4>
          <div>
            <a href="#/drone/add" class="btn btn-success mr-2">+ 新增无人机</a>
            <button class="btn btn-danger" @click="batchDelete">批量删除</button>
          </div>
        </div>

        <div v-if="loading" class="text-center py-5">
          <div class="spinner-border text-primary"></div>
        </div>

        <div v-else>
          <div v-if="pageResult.list && pageResult.list.length > 0">
            <div class="table-responsive">
              <table class="table table-striped table-hover">
                <thead>
                  <tr>
                    <th><input type="checkbox" v-model="selectAll" @change="toggleSelectAll"></th>
                    <th>ID</th>
                    <th>无人机名称</th>
                    <th>型号</th>
                    <th>制造商</th>
                    <th>序列号</th>
                    <th>最大飞行时间</th>
                    <th>状态</th>
                    <th>创建时间</th>
                    <th>操作</th>
                  </tr>
                </thead>
                <tbody>
                  <tr v-for="drone in pageResult.list" :key="drone.id">
                    <td><input type="checkbox" :value="drone.id" v-model="selectedIds"></td>
                    <td>{{ drone.id }}</td>
                    <td>{{ drone.droneName }}</td>
                    <td>{{ drone.model || '-' }}</td>
                    <td>{{ drone.manufacturer || '-' }}</td>
                    <td>{{ drone.serialNumber || '-' }}</td>
                    <td>{{ drone.maxFlightTime ? drone.maxFlightTime + ' 分钟' : '-' }}</td>
                    <td>
                      <span :class="['badge', statusClass(drone.status)]">{{ statusLabel(drone.status) }}</span>
                    </td>
                    <td>{{ drone.createdAt || '-' }}</td>
                    <td>
                      <a :href="'#/drone/detail/' + drone.id" class="btn btn-info btn-sm mr-1" title="查看">查看</a>
                      <a :href="'#/drone/edit/' + drone.id" class="btn btn-warning btn-sm mr-1" title="编辑">编辑</a>
                      <button class="btn btn-danger btn-sm" @click="deleteDrone(drone.id)" title="删除">删除</button>
                    </td>
                  </tr>
                </tbody>
              </table>
            </div>

            <nav v-if="pageResult.pages > 1" class="mt-3">
              <ul class="pagination justify-content-center">
                <li :class="['page-item', { disabled: pageResult.pageNum === 1 }]">
                  <a class="page-link" href="#" @click.prevent="goPage(pageResult.pageNum - 1)">&laquo;</a>
                </li>
                <li v-for="i in pageResult.pages" :key="i" :class="['page-item', { active: i === pageResult.pageNum }]">
                  <a class="page-link" href="#" @click.prevent="goPage(i)">{{ i }}</a>
                </li>
                <li :class="['page-item', { disabled: pageResult.pageNum === pageResult.pages }]">
                  <a class="page-link" href="#" @click.prevent="goPage(pageResult.pageNum + 1)">&raquo;</a>
                </li>
              </ul>
            </nav>
          </div>
          <div v-else class="text-center py-5 text-muted">
            <h3>暂无数据</h3>
            <a href="#/drone/add" class="btn btn-primary mt-2">添加无人机</a>
          </div>
        </div>
      </div>
    </div>

    <div class="modal fade" id="deleteModal" tabindex="-1">
      <div class="modal-dialog">
        <div class="modal-content">
          <div class="modal-header">
            <h5 class="modal-title">确认删除</h5>
            <button type="button" class="close" data-dismiss="modal">&times;</button>
          </div>
          <div class="modal-body">
            <p>{{ deleteMessage }}</p>
          </div>
          <div class="modal-footer">
            <button class="btn btn-secondary" data-dismiss="modal">取消</button>
            <button class="btn btn-danger" @click="confirmDelete">删除</button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { getDroneList, deleteDrone, deleteDroneBatch, logout } from '../api'

export default {
  name: 'DroneList',
  data() {
    return {
      filters: { droneName: '', model: '', manufacturer: '', status: '' },
      pageResult: { pageNum: 1, pageSize: 10, total: 0, pages: 0, list: [] },
      loading: false,
      selectAll: false,
      selectedIds: [],
      deleteId: null,
      deleteMessage: ''
    }
  },
  mounted() {
    this.fetchData()
  },
  methods: {
    async fetchData() {
      this.loading = true
      try {
        const params = { pageNum: this.pageResult.pageNum, pageSize: this.pageResult.pageSize }
        if (this.filters.droneName) params.droneName = this.filters.droneName
        if (this.filters.model) params.model = this.filters.model
        if (this.filters.manufacturer) params.manufacturer = this.filters.manufacturer
        if (this.filters.status) params.status = this.filters.status
        const res = await getDroneList(params)
        if (res.data.success) {
          this.pageResult = res.data.data
        }
      } catch {} finally {
        this.loading = false
      }
    },
    search() {
      this.pageResult.pageNum = 1
      this.fetchData()
    },
    reset() {
      this.filters = { droneName: '', model: '', manufacturer: '', status: '' }
      this.pageResult.pageNum = 1
      this.fetchData()
    },
    goPage(page) {
      if (page < 1 || page > this.pageResult.pages) return
      this.pageResult.pageNum = page
      this.fetchData()
    },
    toggleSelectAll() {
      if (this.selectAll) {
        this.selectedIds = this.pageResult.list.map(d => d.id)
      } else {
        this.selectedIds = []
      }
    },
    deleteDrone(id) {
      this.deleteId = id
      this.deleteMessage = '确定要删除这个无人机信息吗？此操作不可恢复。'
      window.$('#deleteModal').modal('show')
    },
    batchDelete() {
      if (this.selectedIds.length === 0) {
        alert('请选择要删除的无人机')
        return
      }
      this.deleteId = null
      this.deleteMessage = '确定要删除选中的 ' + this.selectedIds.length + ' 个无人机吗？'
      window.$('#deleteModal').modal('show')
    },
    async confirmDelete() {
      try {
        let res
        if (this.deleteId) {
          res = await deleteDrone(this.deleteId)
        } else {
          res = await deleteDroneBatch(this.selectedIds)
        }
        if (res.data.success) {
          window.$('#deleteModal').modal('hide')
          this.selectedIds = []
          this.selectAll = false
          this.fetchData()
        } else {
          alert(res.data.message)
        }
      } catch {
        alert('删除失败')
      }
    },
    statusClass(status) {
      const m = { AVAILABLE: 'badge-success', IN_USE: 'badge-primary', MAINTENANCE: 'badge-warning', RETIRED: 'badge-secondary' }
      return m[status] || 'badge-secondary'
    },
    statusLabel(status) {
      const m = { AVAILABLE: '可用', IN_USE: '使用中', MAINTENANCE: '维护中', RETIRED: '已退役' }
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
.list-page { background-color: #f5f5f5; min-height: 100vh; }
.navbar { background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); }
.nav-link { color: white !important; }
.main-content { padding: 20px; }
.search-box { background: white; padding: 20px; border-radius: 8px; margin-bottom: 20px; box-shadow: 0 2px 5px rgba(0,0,0,0.1); }
.data-box { background: white; padding: 20px; border-radius: 8px; box-shadow: 0 2px 5px rgba(0,0,0,0.1); }
.btn-primary { background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); border: none; }
.btn-primary:hover { opacity: 0.9; }
.table th { background-color: #f8f9fa; font-weight: 600; }
.page-item.active .page-link { background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); border-color: #667eea; }
</style>