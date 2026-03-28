<template>
  <el-dialog
    v-model="visible"
    :title="isLogin ? '登录' : '注册'"
    width="400px"
    :close-on-click-modal="false"
    @close="handleClose"
  >
    <el-form
      ref="formRef"
      :model="form"
      :rules="rules"
      label-width="0"
      @submit.prevent="handleSubmit"
    >
      <el-form-item prop="username">
        <el-input
          v-model="form.username"
          placeholder="用户名"
          prefix-icon="User"
          size="large"
        />
      </el-form-item>
      
      <el-form-item prop="password">
        <el-input
          v-model="form.password"
          type="password"
          placeholder="密码"
          prefix-icon="Lock"
          size="large"
          show-password
        />
      </el-form-item>
      
      <el-form-item v-if="!isLogin" prop="email">
        <el-input
          v-model="form.email"
          placeholder="邮箱（选填）"
          prefix-icon="Message"
          size="large"
        />
      </el-form-item>
      
      <el-form-item v-if="!isLogin" prop="nickname">
        <el-input
          v-model="form.nickname"
          placeholder="昵称（选填）"
          prefix-icon="UserFilled"
          size="large"
        />
      </el-form-item>
      
      <el-form-item>
        <el-button
          type="primary"
          size="large"
          :loading="loading"
          style="width: 100%"
          @click="handleSubmit"
        >
          {{ isLogin ? '登录' : '注册' }}
        </el-button>
      </el-form-item>
    </el-form>
    
    <div class="switch-mode">
      <span v-if="isLogin">
        还没有账号？
        <el-link type="primary" @click="isLogin = false">立即注册</el-link>
      </span>
      <span v-else>
        已有账号？
        <el-link type="primary" @click="isLogin = true">立即登录</el-link>
      </span>
    </div>
    
    <div class="test-account">
      <el-divider>测试账号</el-divider>
      <p>用户名: test / 密码: 123456</p>
    </div>
  </el-dialog>
</template>

<script setup>
import { ref, computed, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/stores/user'
import { storeToRefs } from 'pinia'

const userStore = useUserStore()
const { showLoginDialog } = storeToRefs(userStore)

const visible = computed({
  get: () => showLoginDialog.value,
  set: (val) => {
    if (!val) userStore.closeLoginDialog()
  }
})

const formRef = ref(null)
const isLogin = ref(true)
const loading = ref(false)

const form = ref({
  username: '',
  password: '',
  email: '',
  nickname: ''
})

const rules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '用户名长度3-20个字符', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 32, message: '密码长度6-32个字符', trigger: 'blur' }
  ],
  email: [
    { type: 'email', message: '请输入正确的邮箱格式', trigger: 'blur' }
  ]
}

watch(isLogin, () => {
  form.value = {
    username: '',
    password: '',
    email: '',
    nickname: ''
  }
  formRef.value?.clearValidate()
})

// 弹窗打开时重置为登录状态
watch(visible, (val) => {
  if (val) {
    isLogin.value = true
  }
})

const handleSubmit = async () => {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return
  
  loading.value = true
  try {
    if (isLogin.value) {
      await userStore.login({
        username: form.value.username,
        password: form.value.password
      })
      ElMessage.success('登录成功')
    } else {
      await userStore.register(form.value)
      ElMessage.success('注册成功')
    }
  } catch (err) {
    ElMessage.error(err.message || '操作失败')
  } finally {
    loading.value = false
  }
}

const handleClose = () => {
  form.value = {
    username: '',
    password: '',
    email: '',
    nickname: ''
  }
  formRef.value?.clearValidate()
}
</script>

<style lang="scss" scoped>
.switch-mode {
  text-align: center;
  margin-top: 16px;
  color: #666;
  font-size: 14px;
}

.test-account {
  margin-top: 16px;
  text-align: center;
  
  p {
    color: #999;
    font-size: 13px;
    margin: 0;
  }
  
  :deep(.el-divider__text) {
    color: #999;
    font-size: 12px;
  }
}
</style>
