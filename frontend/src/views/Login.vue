<template>
  <main class="login-page">
    <div class="ambient ambient-a"></div>
    <div class="ambient ambient-b"></div>
    <div class="ambient ambient-c"></div>
    <div class="grain"></div>
    <div class="page-glow"></div>

    <div class="layout-shell">
      <section class="editorial-side reveal rise-a">
        <div class="top-row">
          <router-link class="brand" to="/">
            <span class="brand-mark">S</span>
            <div class="brand-copy">
              <strong>SmartStudy AI</strong>
              <small>AI Learning Atelier</small>
            </div>
          </router-link>
          <button class="theme-toggle" @click="toggleTheme"><i>{{ themeIcon }}</i>{{ themeText }}</button>
        </div>

        <div class="copy-wrap">
          <p class="eyebrow">学习入口</p>
          <h1>进入更安静、更清晰的学习空间</h1>
          <p class="lead">登录后即可上传资料、提问答疑、收藏笔记，并逐步建立属于自己的学习节奏。</p>

          <div class="editorial-points">
            <div>
              <span>知识整理</span>
              <strong>上传资料后自动归档与检索</strong>
            </div>
            <div>
              <span>智能问答</span>
              <strong>围绕你的学习内容生成聚焦回答</strong>
            </div>
          </div>

          <div class="copy-signature">围绕资料、问题与笔记构建一个更专注、更顺手的 AI 学习入口。</div>
          <div class="floating-caption">让每次学习更快进入状态</div>
        </div>

        <article class="ceramic-note">
          <div class="note-top">
            <span>学习系统</span>
            <b>已就绪</b>
          </div>
          <div class="signal-list">
            <div><small>检索能力</small><strong>FAISS · 稳定</strong></div>
            <div><small>学习空间</small><strong>笔记 · 计划 · 知识库</strong></div>
            <div><small>使用体验</small><strong>安静 · 清晰 · 专注</strong></div>
          </div>
          <p>知识不只是被保存下来，而是能在你需要的时候被快速唤醒，并自然转化为当下可用的理解。</p>
        </article>
      </section>

      <section class="panel-shell reveal rise-b">
        <section class="panel">
          <div class="panel-head">
            <span>ACCOUNT ACCESS</span>
            <h2>{{ mode === 'login' ? '欢迎回来' : '创建账号' }}</h2>
            <p>{{ mode === 'login' ? '继续进入你的学习工作台' : '注册后即可开始搭建私有知识库' }}</p>
          </div>

          <el-form label-position="top" class="form">
            <el-form-item label="用户名">
              <el-input v-model="form.username" size="large" placeholder="至少 3 位" />
            </el-form-item>
            <el-form-item label="密码">
              <el-input v-model="form.password" size="large" type="password" show-password placeholder="至少 6 位" />
            </el-form-item>
            <el-form-item v-if="mode === 'register'" label="昵称">
              <el-input v-model="form.nickname" size="large" placeholder="可以使用你的学习代号" />
            </el-form-item>
          </el-form>

          <el-button class="submit" type="primary" size="large" :loading="loading" @click="handleSubmit">
            {{ mode === 'login' ? '登录系统' : '注册账号' }}
          </el-button>

          <button class="switch" @click="mode = mode === 'login' ? 'register' : 'login'">
            {{ mode === 'login' ? '没有账号？立即注册' : '已有账号？返回登录' }}
          </button>
        </section>
      </section>
    </div>
  </main>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { login, register } from '../api/user'
import { setStoredUser } from '../utils/auth'

const router = useRouter()
const loading = ref(false)
const mode = ref('login')
const form = reactive({ username: '', password: '', nickname: '' })

async function handleSubmit() {
  const username = form.username.trim()
  const password = form.password.trim()
  if (username.length < 3) {
    ElMessage.warning('用户名至少需要 3 位')
    return
  }
  if (password.length < 6) {
    ElMessage.warning('密码至少需要 6 位')
    return
  }
  loading.value = true
  try {
    if (mode.value === 'register') {
      const res = await register({ username, password, nickname: form.nickname.trim() })
      if (res.data.code === 200) {
        ElMessage.success('注册成功，请登录')
        mode.value = 'login'
      } else {
        ElMessage.error(res.data.message)
      }
      return
    }

    const res = await login({ username, password })
    if (res.data.code === 200) {
      setStoredUser(res.data.data)
      ElMessage.success('登录成功')
      router.push(router.currentRoute.value.query.redirect || '/chat')
    } else {
      ElMessage.error(res.data.message)
    }
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-page {
  position: relative;
  min-height: 100vh;
  overflow: hidden;
  color: var(--text-main);
  background:
    radial-gradient(circle at 10% 16%, rgba(255, 241, 220, 0.92), transparent 26%),
    radial-gradient(circle at 84% 12%, rgba(210, 236, 255, 0.74), transparent 24%),
    radial-gradient(circle at 78% 84%, rgba(216, 245, 229, 0.6), transparent 24%),
    linear-gradient(135deg, #fffbf5 0%, #f8fdff 48%, #f5fbf8 100%);
}

.login-page::before {
  content: '';
  position: absolute;
  inset: 0;
  pointer-events: none;
  background: linear-gradient(180deg, rgba(255,255,255,0.28), rgba(255,255,255,0.08));
}

.layout-shell {
  position: relative;
  z-index: 1;
  min-height: 100vh;
  max-width: 1180px;
  margin: 0 auto;
  padding: 0 36px;
  display: grid;
  grid-template-columns: minmax(0, 1.04fr) minmax(430px, 0.8fr);
  gap: 18px;
  align-items: center;
}

.page-glow {
  position: absolute;
  top: 23%;
  left: 58%;
  width: 380px;
  height: 380px;
  border-radius: 999px;
  pointer-events: none;
  filter: blur(120px);
  background: radial-gradient(circle, rgba(134, 176, 163, 0.18), rgba(166, 199, 224, 0.12) 50%, transparent 76%);
}

.grain {
  position: absolute;
  inset: 0;
  opacity: 0.08;
  mix-blend-mode: multiply;
  pointer-events: none;
  background-image: radial-gradient(circle at 1px 1px, rgba(30, 48, 70, 0.12) 1px, transparent 0);
  background-size: 12px 12px;
}

.ambient {
  position: absolute;
  border-radius: 999px;
  filter: blur(36px);
  opacity: 0.58;
}

.ambient-a {
  top: -160px;
  left: -140px;
  width: 420px;
  height: 420px;
  background: radial-gradient(circle, rgba(255, 236, 208, 0.95), transparent 68%);
}

.ambient-b {
  top: 80px;
  right: -120px;
  width: 480px;
  height: 480px;
  background: radial-gradient(circle, rgba(194, 228, 255, 0.8), transparent 70%);
}

.ambient-c {
  bottom: -160px;
  left: 34%;
  width: 520px;
  height: 520px;
  background: radial-gradient(circle, rgba(218, 244, 232, 0.72), transparent 72%);
}

.editorial-side,
.panel-shell {
  position: relative;
  z-index: 1;
}

.editorial-side {
  display: flex;
  flex-direction: column;
  justify-content: space-between;
  min-height: 100vh;
  padding: 58px 0 54px;
}

.top-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
}

.brand {
  display: inline-flex;
  align-items: center;
  gap: 14px;
  text-decoration: none;
  color: var(--text-main);
}

.brand-mark {
  width: 44px;
  height: 44px;
  display: grid;
  place-items: center;
  border-radius: 18px;
  color: rgba(255, 250, 241, 0.96);
  background: linear-gradient(145deg, rgba(22, 34, 49, 0.92), rgba(37, 54, 72, 0.88));
  box-shadow: 0 18px 40px rgba(36, 55, 77, 0.14);
  font-weight: 700;
}

.brand-copy {
  display: grid;
  gap: 2px;
}

.brand-copy strong {
  font-size: 16px;
  letter-spacing: 0.05em;
}

.brand-copy small {
  color: rgba(69, 86, 104, 0.76);
  font-size: 12px;
  letter-spacing: 0.08em;
}

.copy-wrap {
  max-width: 680px;
  padding: 6vh 0 4vh;
}

.eyebrow {
  margin: 0 0 22px;
  color: rgba(78, 98, 118, 0.76);
  font-size: 11px;
  letter-spacing: 0.24em;
  font-weight: 700;
}

h1 {
  margin: 0;
  max-width: 680px;
  font-family: "STSong", "SimSun", "Songti SC", "Noto Serif SC", serif;
  font-size: clamp(54px, 5.4vw, 80px);
  line-height: 1.05;
  font-weight: 500;
  letter-spacing: -0.06em;
  color: #182230;
}

.lead {
  max-width: 540px;
  margin: 26px 0 0;
  color: rgba(55, 71, 88, 0.76);
  font-size: 17px;
  line-height: 1.9;
}

.editorial-points {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 18px;
  max-width: 560px;
  margin-top: 38px;
}

.editorial-points div {
  padding: 14px 18px 0 0;
  border-top: 1px solid rgba(23, 33, 48, 0.08);
}

.editorial-points span {
  display: block;
  margin-bottom: 8px;
  color: rgba(88, 103, 119, 0.7);
  font-size: 11px;
  letter-spacing: 0.14em;
}

.editorial-points strong {
  color: #1c2737;
  font-size: 15px;
  line-height: 1.72;
  font-weight: 600;
}

.copy-signature {
  max-width: 470px;
  margin-top: 20px;
  color: rgba(88, 104, 120, 0.58);
  font-size: 13px;
  letter-spacing: 0.03em;
  line-height: 1.8;
}

.floating-caption {
  margin-top: 14px;
  color: rgba(105, 118, 134, 0.4);
  font-size: 12px;
  letter-spacing: 0.16em;
  line-height: 1.8;
}

.ceramic-note {
  max-width: 500px;
  margin-top: 84px;
  padding: 0;
  border-radius: 0;
  background: rgba(255,255,255,0.06);
  border: 0;
  box-shadow: none;
  backdrop-filter: blur(12px);
}

.note-top {
  display: flex;
  justify-content: space-between;
  gap: 18px;
  padding: 0 0 18px;
  border-bottom: 1px solid rgba(24, 37, 54, 0.08);
}

.note-top span {
  color: rgba(90, 107, 124, 0.72);
  font-size: 12px;
  letter-spacing: 0.14em;
}

.note-top b {
  color: #23445f;
  font-size: 14px;
  letter-spacing: 0.06em;
}

.signal-list {
  display: grid;
  gap: 0;
  margin: 16px 0 18px;
}

.signal-list div {
  display: flex;
  justify-content: space-between;
  gap: 14px;
  padding: 13px 0;
  border-bottom: 1px solid rgba(24, 37, 54, 0.08);
}

.signal-list small {
  color: rgba(89, 106, 123, 0.72);
  font-size: 11px;
  letter-spacing: 0.12em;
}

.signal-list strong {
  color: #1e3042;
  font-size: 14px;
  letter-spacing: 0.04em;
  font-weight: 600;
}

.ceramic-note p {
  margin: 0;
  color: rgba(59, 74, 92, 0.78);
  line-height: 1.84;
}

.panel-shell {
  position: relative;
  display: grid;
  align-items: center;
  justify-items: end;
  min-height: 100vh;
  padding: 74px 0 54px;
}

.panel-shell::before {
  content: '';
  position: absolute;
  inset: 18% 2% 16% 18%;
  border-radius: 999px;
  background: radial-gradient(circle, rgba(116, 164, 153, 0.16), rgba(162, 196, 221, 0.1) 50%, transparent 76%);
  filter: blur(120px);
  pointer-events: none;
}

.panel {
  position: relative;
  z-index: 1;
  width: min(468px, 100%);
  padding: 50px 50px 46px;
  border-radius: 42px;
  background:
    linear-gradient(180deg, rgba(255,255,255,0.92), rgba(255,255,255,0.82)),
    radial-gradient(circle at 16% 12%, rgba(255,255,255,0.95), transparent 30%);
  border: 1px solid rgba(255,255,255,0.72);
  box-shadow:
    0 30px 72px rgba(123, 143, 164, 0.14),
    inset 0 1px 0 rgba(255,255,255,0.92);
  backdrop-filter: blur(24px);
}

.panel-head span {
  color: rgba(44, 86, 112, 0.74);
  font-size: 12px;
  letter-spacing: 0.14em;
  font-weight: 700;
}

.panel-head h2 {
  margin: 12px 0 10px;
  font-size: 40px;
  line-height: 1.04;
  font-weight: 600;
  letter-spacing: -0.05em;
}

.panel-head p {
  margin: 0 0 32px;
  color: rgba(70, 85, 102, 0.76);
  line-height: 1.78;
}

.form :deep(.el-form-item) {
  margin-bottom: 24px;
}

.form :deep(.el-form-item__label) {
  color: #1a2535;
  font-weight: 700;
  margin-bottom: 10px;
}

.form :deep(.el-input__wrapper) {
  min-height: 56px;
  border-radius: 18px;
  background: rgba(255,255,255,0.78);
  box-shadow: 0 0 0 1px rgba(24, 37, 54, 0.05) inset;
  transition: box-shadow .28s ease, background-color .28s ease, transform .28s ease;
}

.form :deep(.el-input__wrapper:hover) {
  background: rgba(255,255,255,0.88);
}

.form :deep(.el-input__wrapper.is-focus) {
  background: rgba(255,255,255,0.94);
  box-shadow: 0 0 0 1px rgba(45, 108, 94, 0.52) inset, 0 10px 24px rgba(45, 108, 94, 0.08);
}

.submit {
  width: 100%;
  height: 56px;
  margin-top: 10px;
  border: 0;
  border-radius: 18px;
  color: #fffaf2;
  background: linear-gradient(145deg, #23445f, #2d6c5e);
  box-shadow: 0 14px 28px rgba(45, 108, 94, 0.12);
  font-weight: 700;
  letter-spacing: 0.04em;
  transition: transform .25s ease, box-shadow .25s ease, filter .25s ease;
}

.submit:hover {
  transform: translateY(-1px);
  box-shadow: 0 18px 34px rgba(45, 108, 94, 0.16);
  filter: saturate(1.04);
}

.switch {
  width: 100%;
  margin-top: 24px;
  border: 0;
  background: transparent;
  color: #2a516f;
  font-weight: 700;
  cursor: pointer;
}

:global(:root[data-theme="dark"]) .login-page {
  background:
    radial-gradient(circle at 10% 16%, rgba(98, 109, 123, 0.22), transparent 26%),
    radial-gradient(circle at 84% 12%, rgba(81, 132, 182, 0.2), transparent 24%),
    radial-gradient(circle at 78% 84%, rgba(80, 131, 118, 0.15), transparent 24%),
    linear-gradient(135deg, #141c27 0%, #18202d 48%, #12212a 100%);
}

:global(:root[data-theme="dark"]) .grain {
  opacity: 0.08;
  mix-blend-mode: screen;
}

:global(:root[data-theme="dark"]) h1,
:global(:root[data-theme="dark"]) .brand,
:global(:root[data-theme="dark"]) .editorial-points strong,
:global(:root[data-theme="dark"]) .note-top b,
:global(:root[data-theme="dark"]) .signal-list strong,
:global(:root[data-theme="dark"]) .ceramic-note p,
:global(:root[data-theme="dark"]) .panel-head h2,
:global(:root[data-theme="dark"]) .switch {
  color: #f4efe4;
}

:global(:root[data-theme="dark"]) .brand-copy small,
:global(:root[data-theme="dark"]) .eyebrow,
:global(:root[data-theme="dark"]) .lead,
:global(:root[data-theme="dark"]) .editorial-points span,
:global(:root[data-theme="dark"]) .note-top span,
:global(:root[data-theme="dark"]) .signal-list small,
:global(:root[data-theme="dark"]) .panel-head p {
  color: rgba(244,239,228,0.68);
}

:global(:root[data-theme="dark"]) .editorial-points div,
:global(:root[data-theme="dark"]) .signal-list div,
:global(:root[data-theme="dark"]) .note-top {
  border-color: rgba(255,255,255,0.08);
}

:global(:root[data-theme="dark"]) .ceramic-note,
:global(:root[data-theme="dark"]) .panel {
  background:
    linear-gradient(180deg, rgba(26, 35, 46, 0.82), rgba(21, 29, 38, 0.72)),
    radial-gradient(circle at 18% 14%, rgba(255,255,255,0.08), transparent 34%);
  border-color: rgba(255,255,255,0.08);
  box-shadow:
    0 34px 74px rgba(0,0,0,0.24),
    inset 0 1px 0 rgba(255,255,255,0.08);
}

:global(:root[data-theme="dark"]) .form :deep(.el-form-item__label) {
  color: #f4efe4;
}

:global(:root[data-theme="dark"]) .form :deep(.el-input__wrapper) {
  background: rgba(255,255,255,0.04);
  box-shadow: 0 0 0 1px rgba(255,255,255,0.08) inset;
}

@media (max-width: 1100px) {
  .layout-shell {
    min-height: auto;
    grid-template-columns: 1fr;
    gap: 0;
    padding: 0 22px 28px;
  }

  .page-glow {
    left: 50%;
    top: 34%;
    width: 300px;
    height: 300px;
  }

  .editorial-side {
    min-height: auto;
    padding: 42px 0 12px;
    gap: 32px;
  }

  .panel-shell {
    min-height: auto;
    padding: 10px 0 26px;
    justify-items: center;
  }
}

@media (max-width: 760px) {
  .top-row {
    flex-direction: column;
    align-items: flex-start;
  }

  .editorial-points {
    grid-template-columns: 1fr;
  }

  .panel {
    width: 100%;
    padding: 30px 24px;
    border-radius: 28px;
  }

  h1 {
    font-size: clamp(40px, 14vw, 62px);
  }
}
</style>
