<template>
  <view class="user-management-container">
    <view class="header">
      <text class="title">用户管理</text>
      <button class="add-btn" @click="showAddModal = true">新增用户</button>
    </view>

    <view class="user-list">
      <view
        v-for="user in users"
        :key="user.id"
        class="user-card"
      >
        <view class="user-info">
          <view class="user-name">{{ user.name }}</view>
          <view class="user-detail">
            <text class="label">工号：</text>
            <text class="value">{{ user.employeeNo }}</text>
          </view>
          <view class="user-detail">
            <text class="label">岗位：</text>
            <text class="value">{{ user.position || '-' }}</text>
          </view>
          <view class="user-detail">
            <text class="label">部门：</text>
            <text class="value">{{ user.department }}</text>
          </view>
          <view class="user-detail">
            <text class="label">角色：</text>
            <text class="value role-badge" :class="user.role.toLowerCase()">{{ getRoleLabel(user.role) }}</text>
          </view>
        </view>
        <view class="user-actions">
          <button class="action-btn edit-btn" @click="openEditModal(user)">编辑</button>
          <button class="action-btn reset-btn" @click="openResetModal(user)">重置密码</button>
          <button class="action-btn delete-btn" @click="confirmDelete(user)">删除</button>
        </view>
      </view>
    </view>

    <view v-if="showAddModal || showEditModal" class="modal-overlay">
      <view class="modal-content">
        <view class="modal-header">
          <text class="modal-title">{{ showAddModal ? '新增用户' : '编辑用户' }}</text>
          <text class="close-btn" @click="closeModal">×</text>
        </view>
        <view class="modal-body">
          <view v-if="showAddModal" class="form-item">
            <text class="label">工号</text>
            <input
              class="input"
              v-model="formData.employeeNo"
              placeholder="请输入工号"
            />
          </view>
          <view class="form-item">
            <text class="label">姓名</text>
            <input
              class="input"
              v-model="formData.name"
              placeholder="请输入姓名"
            />
          </view>
          <view class="form-item">
            <text class="label">岗位</text>
            <input
              class="input"
              v-model="formData.position"
              placeholder="请输入岗位"
            />
          </view>
          <view class="form-item">
            <text class="label">部门</text>
            <input
              class="input"
              v-model="formData.department"
              placeholder="请输入部门"
            />
          </view>
          <view class="form-item">
            <text class="label">角色</text>
            <view class="picker" @click="showRoleModal = true">
              {{ getRoleLabel(formData.role) || '请选择角色' }}
            </view>
          </view>
          <view v-if="showAddModal" class="form-item">
            <text class="label">初始密码（6-32 位）</text>
            <input
              class="input"
              v-model="formData.password"
              type="password"
              placeholder="请输入初始密码"
            />
          </view>
        </view>
        <view class="modal-footer">
          <button class="modal-btn cancel-btn" @click="closeModal">取消</button>
          <button class="modal-btn confirm-btn" @click="handleSave">确定</button>
        </view>
      </view>
    </view>

    <view v-if="showRoleModal" class="role-modal-overlay" @click="showRoleModal = false">
      <view class="role-modal-content" @click.stop>
        <view class="role-modal-header">
          <text class="role-modal-title">选择角色</text>
        </view>
        <view class="role-list">
          <view
            v-for="role in roles"
            :key="role.value"
            class="role-item"
            :class="{ active: formData.role === role.value }"
            @click="selectRole(role.value)"
          >
            <text class="role-label">{{ role.label }}</text>
            <view v-if="formData.role === role.value" class="role-check">✓</view>
          </view>
        </view>
      </view>
    </view>

    <view v-if="showResetModal" class="modal-overlay" @click="closeResetModal">
      <view class="modal-content" @click.stop>
        <view class="modal-header">
          <text class="modal-title">重置密码</text>
          <text class="close-btn" @click="closeResetModal">×</text>
        </view>
        <view class="modal-body">
          <view class="reset-info">
            <text>为「{{ currentUser?.name }}」设置新密码</text>
          </view>
          <view class="form-item">
            <text class="label">新密码（6-32 位）</text>
            <input
              class="input"
              v-model="newPassword"
              type="password"
              placeholder="请输入新密码"
            />
          </view>
        </view>
        <view class="modal-footer">
          <button class="modal-btn cancel-btn" @click="closeResetModal">取消</button>
          <button class="modal-btn confirm-btn" @click="handleResetPassword">确定</button>
        </view>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { request } from '@/utils/request.js'

const users = ref([])
const showAddModal = ref(false)
const showEditModal = ref(false)
const showResetModal = ref(false)
const showRoleModal = ref(false)
const currentUser = ref(null)
const newPassword = ref('')

const roles = [
  { label: '普通员工', value: 'EMPLOYEE' },
  { label: '审核人员', value: 'LEADER' },
  { label: 'HR', value: 'HR' },
  { label: '管理员', value: 'ADMIN' },
]

const formData = ref({
  employeeNo: '',
  name: '',
  position: '',
  department: '',
  role: '',
  password: ***REMOVED***
})

const getRoleLabel = (role) => {
  const r = roles.find(item => item.value === role)
  return r ? r.label : role
}

const selectRole = (roleValue) => {
  formData.value.role = roleValue
  showRoleModal.value = false
}

const loadUsers = async () => {
  try {
    const res = await request({
      url: '/admin/users',
      method: 'GET',
    })
    users.value = res
  } catch (e) {
    uni.showToast({
      title: '加载用户列表失败',
      icon: 'none',
    })
  }
}

const openEditModal = (user) => {
  currentUser.value = user
  formData.value = {
    employeeNo: user.employeeNo,
    name: user.name,
    position: user.position,
    department: user.department,
    role: user.role,
    password: ***REMOVED***
  }
  showEditModal.value = true
}

const closeModal = () => {
  showAddModal.value = false
  showEditModal.value = false
  showRoleModal.value = false
  currentUser.value = null
  formData.value = {
    employeeNo: '',
    name: '',
    position: '',
    department: '',
    role: '',
    password: ***REMOVED***
  }
}

const handleSave = async () => {
  if (!formData.value.name) {
    uni.showToast({
      title: '请输入姓名',
      icon: 'none',
    })
    return
  }
  if (!formData.value.department) {
    uni.showToast({
      title: '请输入部门',
      icon: 'none',
    })
    return
  }
  if (!formData.value.role) {
    uni.showToast({
      title: '请选择角色',
      icon: 'none',
    })
    return
  }

  if (showAddModal.value && !formData.value.employeeNo) {
    uni.showToast({
      title: '请输入工号',
      icon: 'none',
    })
    return
  }

  // 后端不再使用默认密码，新增用户必须显式设置
  if (showAddModal.value && (!formData.value.password || formData.value.password.length < 6)) {
    uni.showToast({
      title: '请输入至少 6 位初始密码',
      icon: 'none',
    })
    return
  }

  try {
    if (showAddModal.value) {
      await request({
        url: '/admin/users',
        method: 'POST',
        data: formData.value,
      })
      uni.showToast({
        title: '新增成功',
        icon: 'success',
      })
    } else {
      await request({
        url: `/admin/users/${currentUser.value.id}`,
        method: 'PUT',
        data: formData.value,
      })
      uni.showToast({
        title: '编辑成功',
        icon: 'success',
      })
    }
    closeModal()
    loadUsers()
  } catch (e) {
    uni.showToast({
      title: e.message || '操作失败',
      icon: 'none',
    })
  }
}

const openResetModal = (user) => {
  currentUser.value = user
  newPassword.value = ''
  showResetModal.value = true
}

const closeResetModal = () => {
  showResetModal.value = false
  currentUser.value = null
  newPassword.value = ''
}

const handleResetPassword = async () => {
  if (!newPassword.value || newPassword.value.length < 6) {
    uni.showToast({
      title: '请输入至少 6 位新密码',
      icon: 'none',
    })
    return
  }
  try {
    await request({
      url: `/admin/users/${currentUser.value.id}/reset-password`,
      method: 'PUT',
      data: { password: ***REMOVED*** },
    })
    uni.showToast({
      title: '密码重置成功',
      icon: 'success',
    })
    closeResetModal()
  } catch (e) {
    uni.showToast({
      title: e.message || '密码重置失败',
      icon: 'none',
    })
  }
}

const confirmDelete = (user) => {
  uni.showModal({
    title: '确认删除',
    content: `确定要删除用户「${user.name}」吗？`,
    success: async (res) => {
      if (res.confirm) {
        try {
          await request({
            url: `/admin/users/${user.id}`,
            method: 'DELETE',
          })
          uni.showToast({
            title: '删除成功',
            icon: 'success',
          })
          loadUsers()
        } catch (e) {
          uni.showToast({
            title: '删除失败',
            icon: 'none',
          })
        }
      }
    },
  })
}

onMounted(() => {
  loadUsers()
})
</script>

<style scoped>
.user-management-container {
  min-height: 100vh;
  background: #f5f7fa;
  padding: 20rpx;
}

.header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20rpx;
  margin-bottom: 20rpx;
}

.title {
  font-size: 36rpx;
  font-weight: bold;
  color: #333;
}

.add-btn {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: #fff;
  border: none;
  border-radius: 12rpx;
  padding: 16rpx 32rpx;
  font-size: 28rpx;
}

.add-btn::after {
  border: none;
}

.user-list {
  display: flex;
  flex-direction: column;
  gap: 20rpx;
}

.user-card {
  background: #fff;
  border-radius: 16rpx;
  padding: 30rpx;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.user-info {
  flex: 1;
}

.user-name {
  font-size: 32rpx;
  font-weight: bold;
  color: #333;
  margin-bottom: 16rpx;
}

.user-detail {
  font-size: 26rpx;
  color: #666;
  margin-bottom: 8rpx;
  display: flex;
  gap: 8rpx;
}

.label {
  color: #999;
}

.value {
  color: #333;
}

.role-badge {
  padding: 4rpx 12rpx;
  border-radius: 8rpx;
  font-size: 22rpx;
}

.role-badge.employee {
  background: #e6f7ff;
  color: #1890ff;
}

.role-badge.leader {
  background: #fff7e6;
  color: #fa8c16;
}

.role-badge.hr {
  background: #f6ffed;
  color: #52c41a;
}

.role-badge.admin {
  background: #fff1f0;
  color: #f5222d;
}

.user-actions {
  display: flex;
  gap: 16rpx;
}

.action-btn {
  padding: 12rpx 24rpx;
  border-radius: 8rpx;
  font-size: 24rpx;
  border: none;
}

.action-btn::after {
  border: none;
}

.edit-btn {
  background: #e6f7ff;
  color: #1890ff;
}

.reset-btn {
  background: #fff7e6;
  color: #fa8c16;
}

.delete-btn {
  background: #fff1f0;
  color: #f5222d;
}

.modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 100;
}

.modal-content {
  background: #fff;
  border-radius: 20rpx;
  width: 600rpx;
  max-height: 80vh;
  overflow: hidden;
}

.modal-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 30rpx;
  border-bottom: 1rpx solid #f0f0f0;
}

.modal-title {
  font-size: 32rpx;
  font-weight: bold;
  color: #333;
}

.close-btn {
  font-size: 48rpx;
  color: #999;
  line-height: 1;
}

.modal-body {
  padding: 30rpx;
}

.form-item {
  margin-bottom: 30rpx;
}

.form-item .label {
  display: block;
  font-size: 28rpx;
  color: #333;
  margin-bottom: 16rpx;
  font-weight: 500;
}

.input {
  width: 100%;
  height: 88rpx;
  padding: 0 24rpx;
  border: 2rpx solid #e0e0e0;
  border-radius: 12rpx;
  font-size: 28rpx;
  box-sizing: border-box;
}

.input:focus {
  border-color: #667eea;
}

.picker {
  width: 100%;
  height: 88rpx;
  padding: 0 24rpx;
  border: 2rpx solid #e0e0e0;
  border-radius: 12rpx;
  font-size: 28rpx;
  box-sizing: border-box;
  display: flex;
  align-items: center;
  color: #333;
}

.reset-info {
  text-align: center;
  padding: 20rpx 0;
  display: flex;
  flex-direction: column;
  gap: 16rpx;
}

.reset-info text:first-child {
  font-size: 28rpx;
  color: #333;
}

.hint {
  font-size: 24rpx;
  color: #999;
}

.modal-footer {
  display: flex;
  gap: 20rpx;
  padding: 30rpx;
  border-top: 1rpx solid #f0f0f0;
}

.modal-btn {
  flex: 1;
  height: 88rpx;
  border-radius: 12rpx;
  font-size: 28rpx;
  border: none;
}

.modal-btn::after {
  border: none;
}

.cancel-btn {
  background: #f5f5f5;
  color: #666;
}

.confirm-btn {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: #fff;
}

.role-modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.6);
  display: flex;
  align-items: flex-end;
  justify-content: center;
  z-index: 200;
}

.role-modal-content {
  background: #fff;
  border-radius: 24rpx 24rpx 0 0;
  width: 100%;
  max-height: 60vh;
  overflow: hidden;
}

.role-modal-header {
  padding: 30rpx;
  border-bottom: 1rpx solid #f0f0f0;
  text-align: center;
}

.role-modal-title {
  font-size: 32rpx;
  font-weight: bold;
  color: #333;
}

.role-list {
  padding: 20rpx 0;
}

.role-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 30rpx 40rpx;
  font-size: 28rpx;
  color: #333;
}

.role-item.active {
  background: #f5f7fa;
}

.role-item.active .role-label {
  color: #667eea;
}

.role-check {
  width: 44rpx;
  height: 44rpx;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: #fff;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24rpx;
}
</style>
