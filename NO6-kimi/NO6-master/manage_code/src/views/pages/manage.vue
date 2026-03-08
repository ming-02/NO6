<template>
  <div class="notification-manage-page">
    <div class="breadcrumb-wrapper">
      <el-breadcrumb separator="/">
        <el-breadcrumb-item :to="{ path: '/' }">首页</el-breadcrumb-item>
        <el-breadcrumb-item>就诊通知管理</el-breadcrumb-item>
      </el-breadcrumb>
    </div>
    
    <!-- 统计卡片 -->
    <el-row :gutter="20" class="statistics-row">
      <el-col :span="4">
        <el-card class="stat-card">
          <div class="stat-value">{{ statistics.totalCount || 0 }}</div>
          <div class="stat-label">总通知数</div>
        </el-card>
      </el-col>
      <el-col :span="4">
        <el-card class="stat-card pending">
          <div class="stat-value">{{ statistics.pendingCount || 0 }}</div>
          <div class="stat-label">待发送</div>
        </el-card>
      </el-col>
      <el-col :span="4">
        <el-card class="stat-card success">
          <div class="stat-value">{{ statistics.successCount || 0 }}</div>
          <div class="stat-label">发送成功</div>
        </el-card>
      </el-col>
      <el-col :span="4">
        <el-card class="stat-card failed">
          <div class="stat-value">{{ statistics.failedCount || 0 }}</div>
          <div class="stat-label">发送失败</div>
        </el-card>
      </el-col>
      <el-col :span="4">
        <el-card class="stat-card rate">
          <div class="stat-value">{{ statistics.successRate || '0%' }}</div>
          <div class="stat-label">成功率</div>
        </el-card>
      </el-col>
    </el-row>
    
    <!-- 操作按钮 -->
    <el-row class="operation-row">
      <el-col :span="24">
        <el-button type="primary" @click="refreshStatistics">刷新统计</el-button>
        <el-button type="warning" @click="loadFailedList">查看失败通知</el-button>
        <el-button type="info" @click="loadPendingList">查看待发送</el-button>
        <el-button type="success" @click="batchRetry" :disabled="selectedIds.length === 0">批量重试</el-button>
      </el-col>
    </el-row>
    
    <!-- 通知列表 -->
    <el-table
      v-loading="loading"
      :data="notificationList"
      border
      @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="55"></el-table-column>
      <el-table-column prop="tongzhibianhao" label="通知编号" width="150"></el-table-column>
      <el-table-column prop="zhanghao" label="用户账号" width="120"></el-table-column>
      <el-table-column prop="shouji" label="手机号" width="130"></el-table-column>
      <el-table-column prop="yishengzhanghao" label="医生账号" width="120"></el-table-column>
      <el-table-column prop="tongzhileixing" label="通知类型" width="130">
        <template #default="scope">
          <el-tag :type="getTypeTagType(scope.row.tongzhileixing)">
            {{ getTypeText(scope.row.tongzhileixing) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="tongzhishijian" label="计划发送时间" width="160"></el-table-column>
      <el-table-column prop="tongzhizhuangtai" label="状态" width="100">
        <template #default="scope">
          <el-tag :type="getStatusTagType(scope.row.tongzhizhuangtai)">
            {{ getStatusText(scope.row.tongzhizhuangtai) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="fasongcishu" label="发送次数" width="90"></el-table-column>
      <el-table-column prop="shibaiyuanyin" label="失败原因" show-overflow-tooltip></el-table-column>
      <el-table-column label="操作" width="150" fixed="right">
        <template #default="scope">
          <el-button 
            v-if="scope.row.tongzhizhuangtai === 2" 
            type="text" 
            size="small"
            @click="retryNotification(scope.row.id)">
            重试
          </el-button>
          <el-button type="text" size="small" @click="viewDetail(scope.row)">详情</el-button>
        </template>
      </el-table-column>
    </el-table>
    
    <!-- 分页 -->
    <el-pagination
      background
      layout="prev, pager, next"
      :total="total"
      :page-size="pageSize"
      :current-page="currentPage"
      @current-change="handlePageChange">
    </el-pagination>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'

const context = getCurrentInstance()?.appContext.config.globalProperties

// 统计数据
const statistics = ref({})
const loading = ref(false)
const notificationList = ref([])
const selectedIds = ref([])
const currentPage = ref(1)
const pageSize = ref(20)
const total = ref(0)

// 获取统计信息
const refreshStatistics = async () => {
  try {
    const res = await context?.$http({
      url: '/jiuzhentongzhi/statistics',
      method: 'get'
    })
    if (res.data.code === 0) {
      statistics.value = res.data.data
    }
  } catch (error) {
    ElMessage.error('获取统计信息失败')
  }
}

// 加载失败通知列表
const loadFailedList = async () => {
  loading.value = true
  try {
    const res = await context?.$http({
      url: '/jiuzhentongzhi/failed',
      method: 'get'
    })
    if (res.data.code === 0) {
      notificationList.value = res.data.data
      total.value = res.data.data.length
    }
  } catch (error) {
    ElMessage.error('加载失败通知列表失败')
  } finally {
    loading.value = false
  }
}

// 加载待发送列表
const loadPendingList = async () => {
  loading.value = true
  try {
    const res = await context?.$http({
      url: '/jiuzhentongzhi/pending',
      method: 'get'
    })
    if (res.data.code === 0) {
      notificationList.value = res.data.data
      total.value = res.data.data.length
    }
  } catch (error) {
    ElMessage.error('加载待发送列表失败')
  } finally {
    loading.value = false
  }
}

// 重试单个通知
const retryNotification = async (id) => {
  try {
    const res = await context?.$http({
      url: `/jiuzhentongzhi/retry/${id}`,
      method: 'get'
    })
    if (res.data.code === 0) {
      ElMessage.success('重试发送成功')
      refreshStatistics()
      loadFailedList()
    } else {
      ElMessage.error(res.data.msg || '重试发送失败')
    }
  } catch (error) {
    ElMessage.error('重试发送失败')
  }
}

// 批量重试
const batchRetry = async () => {
  if (selectedIds.value.length === 0) {
    ElMessage.warning('请选择要重试的通知')
    return
  }
  
  try {
    await ElMessageBox.confirm('确定要批量重选选中的通知吗？', '提示', {
      type: 'warning'
    })
    
    const res = await context?.$http({
      url: '/jiuzhentongzhi/retryBatch',
      method: 'post',
      data: selectedIds.value
    })
    
    if (res.data.code === 0) {
      ElMessage.success(`批量重试完成，成功${res.data.data.successCount}条，失败${res.data.data.failCount}条`)
      refreshStatistics()
      loadFailedList()
    }
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('批量重试失败')
    }
  }
}

// 选择变化
const handleSelectionChange = (selection) => {
  selectedIds.value = selection.map(item => item.id)
}

// 获取状态标签类型
const getStatusTagType = (status) => {
  const map = { 0: 'info', 1: 'success', 2: 'danger' }
  return map[status] || 'info'
}

// 获取状态文本
const getStatusText = (status) => {
  const map = { 0: '待发送', 1: '成功', 2: '失败' }
  return map[status] || '未知'
}

// 获取类型标签类型
const getTypeTagType = (type) => {
  const map = { 1: 'primary', 2: 'warning', 3: 'danger', 4: 'success' }
  return map[type] || 'info'
}

// 获取类型文本
const getTypeText = (type) => {
  const map = { 
    1: '预约成功', 
    2: '24小时提醒', 
    3: '1小时提醒', 
    4: '就诊开始' 
  }
  return map[type] || '未知'
}

// 查看详情
const viewDetail = (row) => {
  ElMessage.info(`通知编号: ${row.tongzhibianhao}`)
}

// 分页
const handlePageChange = (page) => {
  currentPage.value = page
}

onMounted(() => {
  refreshStatistics()
  loadFailedList()
})
</script>

<style scoped>
.statistics-row {
  margin-bottom: 20px;
}
.stat-card {
  text-align: center;
}
.stat-value {
  font-size: 28px;
  font-weight: bold;
  color: #409EFF;
}
.stat-card.pending .stat-value {
  color: #E6A23C;
}
.stat-card.success .stat-value {
  color: #67C23A;
}
.stat-card.failed .stat-value {
  color: #F56C6C;
}
.stat-card.rate .stat-value {
  color: #909399;
}
.stat-label {
  margin-top: 8px;
  color: #666;
  font-size: 14px;
}
.operation-row {
  margin-bottom: 20px;
}
</style>