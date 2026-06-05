<template>
  <main class="workspace-shell">
    <aside class="sidebar">
      <div class="brand-block">
        <div class="brand-mark">AI</div>
        <div>
          <p>SmartStudy</p>
          <h1>学习助手系统</h1>
        </div>
      </div>

      <nav class="nav-stack">
        <button
          v-for="item in navItems"
          :key="item.key"
          class="nav-item"
          :class="{ active: activeTab === item.key }"
          @click="activeTab = item.key"
        >
          <span>{{ item.icon }}</span>
          <b>{{ item.label }}</b>
        </button>
      </nav>

      <div class="sidebar-footer">
        <div class="user-chip">
          <div class="avatar">{{ userInitial }}</div>
          <div>
            <strong>{{ user?.username || '未登录' }}</strong>
            <small>{{ user?.email || 'SmartStudy 用户' }}</small>
          </div>
        </div>
        <div class="system-note">
          <span>系统状态</span>
          <b>知识库 · 问答 · 计划</b>
        </div>
        <button class="logout" @click="logout">退出登录</button>
      </div>
    </aside>

    <section class="workspace">
      <header class="workspace-head reveal rise-a">
        <div class="workspace-copy">
          <p>SMART LEARNING WORKSPACE</p>
          <h1>我的智能学习空间</h1>
          <span>资料管理、知识问答、笔记沉淀和学习计划，都以更安静、更清晰的方式在这里完成。</span>
          <small class="workspace-signature">A calmer operating surface for retrieval, notes and streamed cognition.</small>
        </div>

        <div class="workspace-status">
          <div class="ai-badge" :class="{ enabled: aiStatus.enabled }">
            <i></i>
            <strong>{{ aiStatus.enabled ? '真实 AI 已连接' : 'Mock AI 稳定模式' }}</strong>
            <span>{{ aiStatus.provider }} · {{ aiStatus.model }}</span>
            <small>Embedding：{{ aiStatus.embeddingEnabled ? '真实向量' : '本地向量' }} · {{ aiStatus.embeddingProvider || 'mock' }} / {{ aiStatus.embeddingModel || 'mock' }}</small>
          </div>
          <div class="health-card">
            <b>{{ stats.knowledgeScore }}</b>
            <span>知识库指数</span>
          </div>
        </div>
      </header>

      <section v-show="activeTab === 'overview'" class="section-stack">
        <section class="overview-grid">
          <article class="overview-card glow-card"><span>Documents</span><b>{{ stats.documentCount }}</b><p>已解析学习资料</p></article>
          <article class="overview-card accent glow-card"><span>Chunks</span><b>{{ stats.chunkCount }}</b><p>可检索知识片段</p></article>
          <article class="overview-card glow-card"><span>Notes</span><b>{{ stats.noteCount }}</b><p>沉淀学习笔记</p></article>
          <article class="overview-card accent glow-card"><span>Plans</span><b>{{ stats.activePlanCount }}</b><p>进行中学习计划</p></article>
        </section>

        <section class="overview-layout">
          <article class="glass-card roadmap-card">
            <div class="panel-head">
              <div><span>Learning Pipeline</span><h2>产品使用路径</h2></div>
            </div>
            <div class="roadmap-list">
              <div class="roadmap-item"><b>01</b><div><strong>上传资料</strong><p>支持 TXT、MD、PDF，自动解析并切块。</p></div></div>
              <div class="roadmap-item"><b>02</b><div><strong>知识检索</strong><p>向量检索优先，必要时自动降级到本地混合检索。</p></div></div>
              <div class="roadmap-item"><b>03</b><div><strong>流式回答</strong><p>实时展示回答，并关联参考依据片段。</p></div></div>
              <div class="roadmap-item"><b>04</b><div><strong>沉淀笔记</strong><p>把回答整理为可复习、可搜索的笔记。</p></div></div>
            </div>
          </article>

          <article class="glass-card status-card">
            <div class="panel-head">
              <div><span>AI Admin</span><h2>AI 配置与向量维护</h2></div>
              <button @click="loadAiStatus">刷新状态</button>
            </div>
            <div class="status-grid">
              <div class="status-pill" :class="{ enabled: aiStatus.enabled }">
                <span>Chat 模型</span>
                <b>{{ aiStatus.enabled ? '已启用' : '未启用' }}</b>
                <small>{{ aiStatus.provider }} / {{ aiStatus.model }}</small>
              </div>
              <div class="status-pill" :class="{ enabled: aiStatus.embeddingEnabled }">
                <span>Embedding</span>
                <b>{{ aiStatus.embeddingEnabled ? '已启用' : '未启用' }}</b>
                <small>{{ aiStatus.embeddingProvider }} / {{ aiStatus.embeddingModel }}</small>
              </div>
            </div>
            <div class="admin-tips">
              <p>如果你刚切换到真实 Embedding，需要对历史文本块重新生成向量，否则检索仍可能使用旧向量。</p>
            </div>
            <div class="action-row compact">
              <el-button class="green-btn inline" :loading="refreshingEmbeddings" @click="handleRefreshEmbeddings">重建全部 Embedding</el-button>
            </div>
            <div class="admin-result" v-if="refreshResultText">{{ refreshResultText }}</div>
          </article>
        </section>
      </section>

      <section v-show="activeTab === 'library'" class="section-stack">
        <section class="upload-grid">
          <article class="glass-card">
            <div class="card-title"><span>01</span><h2>上传文件</h2></div>
            <el-upload class="file-uploader" drag :auto-upload="false" :limit="1" :on-change="handleFileChange" :on-remove="handleFileRemove" accept=".txt,.md,.pdf">
              <div class="upload-icon">↑</div>
              <div class="upload-text">拖拽 TXT / MD / PDF 到这里</div>
              <template #tip><div class="upload-tip">PDF 自动解析文本，最大 20MB</div></template>
            </el-upload>
            <el-button class="green-btn" :loading="fileUploading" @click="handleFileUpload">上传文件并解析</el-button>
          </article>

          <article class="glass-card">
            <div class="card-title"><span>02</span><h2>粘贴文本</h2></div>
            <el-form label-position="top">
              <el-form-item label="文档标题"><el-input v-model="uploadForm.title" size="large" placeholder="例如：Spring Boot 学习笔记" /></el-form-item>
              <el-form-item label="文档内容"><el-input v-model="uploadForm.content" type="textarea" :rows="8" placeholder="粘贴课程资料、面试题或复习笔记" /></el-form-item>
              <el-button class="dark-btn" :loading="uploading" @click="handleUpload">构建知识块</el-button>
            </el-form>
          </article>
        </section>

        <article class="glass-card">
          <div class="panel-head"><div><span>资料库</span><h2>我的资料库</h2></div>
            <div class="toolbar"><el-input v-model="documentKeyword" placeholder="搜索资料" clearable @keyup.enter="searchDocumentList" /><button @click="searchDocumentList">搜索</button><button @click="loadDocuments">全部</button></div>
          </div>
          <el-empty v-if="!documents.length" description="暂无资料，上传文件或文本开始构建" />
          <div v-else class="doc-list">
            <div v-for="doc in documents" :key="doc.id" class="doc-item">
              <div><strong>{{ doc.fileName }}</strong><p>{{ doc.fileType }} · {{ doc.chunkCount || 0 }} 个文本块 · {{ formatSize(doc.fileSize) }}</p></div>
              <div class="doc-actions"><el-button text type="primary" @click="openDetail(doc.id)">查看</el-button><el-button text type="danger" @click="handleDelete(doc.id)">删除</el-button></div>
            </div>
          </div>
        </article>
      </section>

      <section v-show="activeTab === 'ask'" class="section-stack ask-grid reveal rise-b">
        <article class="glass-card ask-focus">
          <div class="card-title"><span>AI</span><h2>知识库问答</h2></div>
          <div class="ai-check-banner" :class="{ ok: aiStatus.enabled && aiStatus.embeddingEnabled, warn: !aiStatus.enabled || !aiStatus.embeddingEnabled }">
            <strong>{{ aiStatus.enabled && aiStatus.embeddingEnabled ? '当前已启用真实问答与真实向量检索' : '当前配置未完整启用，回答精度可能受影响' }}</strong>
            <span>Chat：{{ aiStatus.enabled ? '已启用' : '未启用' }} ｜ Embedding：{{ aiStatus.embeddingEnabled ? '已启用' : '未启用' }}</span>
          </div>
          <el-input v-model="question" type="textarea" :rows="7" placeholder="问一个和资料相关的问题，例如：JWT 为什么适合无状态登录？" />
          <div class="quick-questions"><button v-for="item in quickQuestions" :key="item" @click="question = item">{{ item }}</button></div>
          <div class="action-row"><el-button class="green-btn inline" :loading="asking" @click="handleAsk">{{ asking ? '正在实时生成' : '开始检索答案' }}</el-button><el-button :disabled="!answer || asking" @click="saveAnswerAsNote">收藏为笔记</el-button></div>
        </article>

        <article class="glass-card answer-panel">
          <div class="panel-head"><div><span>回答结果</span><h2>回答结果</h2></div><em v-if="answer">{{ asking ? '生成中' : '已生成' }}</em></div>
          <div v-if="answer" class="answer-content">
            <div class="answer-box prose-answer" v-html="markdownAnswer"></div>
            <div v-if="asking" class="typing-inline">正在生成<span class="typing-cursor">|</span></div>
            <div v-if="references.length" class="reference-head">
              <div><h3>参考片段</h3><span>共 {{ references.length }} 条相关依据，默认收起</span></div>
              <button @click="referencesCollapsed = !referencesCollapsed">{{ referencesCollapsed ? '展开参考' : '收起参考' }}</button>
            </div>
            <transition name="fade"><div v-show="!referencesCollapsed" class="reference-list"><div v-for="(item, index) in references" :key="index" class="reference"><b>#{{ index + 1 }}</b><span>{{ item }}</span></div></div></transition>
          </div>
          <el-empty v-else description="提问后将在这里显示答案" />
        </article>
      </section>

      <section v-show="activeTab === 'notes'" class="section-stack two-column">
        <article class="glass-card">
          <div class="card-title"><span>NOTE</span><h2>{{ editingNoteId ? '编辑笔记' : '新建笔记' }}</h2></div>
          <el-form label-position="top">
            <el-form-item label="标题"><el-input v-model="noteForm.title" size="large" /></el-form-item>
            <el-form-item label="标签"><el-input v-model="noteForm.tags" placeholder="例如：后端,JWT,复习" /></el-form-item>
            <el-form-item label="内容"><el-input v-model="noteForm.content" type="textarea" :rows="10" /></el-form-item>
            <div class="action-row"><el-button class="dark-btn inline" @click="saveNote">{{ editingNoteId ? '保存修改' : '创建笔记' }}</el-button><el-button @click="resetNoteForm">清空</el-button></div>
          </el-form>
        </article>

        <article class="glass-card">
          <div class="panel-head"><div><span>笔记库</span><h2>笔记库</h2></div><div class="toolbar"><el-input v-model="noteKeyword" placeholder="搜索笔记" clearable @keyup.enter="searchNoteList" /><button @click="searchNoteList">搜索</button><button @click="exportNoteMarkdown">导出</button></div></div>
          <el-empty v-if="!notes.length" description="还没有笔记，可以从回答收藏或手动创建" />
          <div v-else class="note-list"><div v-for="note in notes" :key="note.id" class="note-card"><strong>{{ note.title }}</strong><p>{{ note.content }}</p><span>{{ note.tags || '未分类' }}</span><div><el-button text type="primary" @click="editNote(note)">编辑</el-button><el-button text type="danger" @click="removeNote(note.id)">删除</el-button></div></div></div>
        </article>
      </section>

      <section v-show="activeTab === 'plans'" class="section-stack two-column">
        <article class="glass-card">
          <div class="card-title"><span>PLAN</span><h2>生成学习计划</h2></div>
          <el-form label-position="top">
            <el-form-item label="学习目标"><el-input v-model="planForm.goal" size="large" placeholder="例如：两周掌握 Spring Boot 项目开发" /></el-form-item>
            <el-form-item label="当前水平"><el-input v-model="planForm.level" placeholder="例如：Java 基础一般，Spring 刚入门" /></el-form-item>
            <el-button class="green-btn" :loading="planLoading" @click="createPlan">生成计划</el-button>
          </el-form>
        </article>

        <article class="glass-card">
          <div class="panel-head"><div><span>Roadmap</span><h2>学习路线</h2></div><button @click="loadPlans">刷新</button></div>
          <el-empty v-if="!plans.length" description="还没有学习计划" />
          <div v-else class="plan-list"><div v-for="plan in plans" :key="plan.id" class="plan-card"><div class="plan-top"><strong>{{ plan.goal }}</strong><em>{{ plan.status }}</em></div><pre>{{ plan.content }}</pre><div><el-button text type="success" @click="completePlan(plan.id)">完成</el-button><el-button text type="danger" @click="removePlan(plan.id)">删除</el-button></div></div></div>
        </article>
      </section>
    </section>

    <el-drawer v-model="detailVisible" size="46%" title="文档详情">
      <div v-if="activeDocument" class="detail-drawer">
        <h2>{{ activeDocument.fileName }}</h2>
        <p class="detail-meta">{{ activeDocument.fileType }} · {{ activeChunks.length }} 个文本块 · {{ formatSize(activeDocument.fileSize) }}</p>
        <el-tabs>
          <el-tab-pane label="原文"><pre class="content-preview">{{ activeDocument.content }}</pre></el-tab-pane>
          <el-tab-pane label="文本块"><div v-for="chunk in activeChunks" :key="chunk.id" class="chunk-item"><b>Chunk {{ chunk.chunkIndex + 1 }}</b><p>{{ chunk.content }}</p></div></el-tab-pane>
        </el-tabs>
      </div>
    </el-drawer>
  </main>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { deleteDocument, getDocument, listChunks, listDocuments, searchDocuments, uploadFile, uploadText } from '../api/document'
import { askStream } from '../api/query'
import { createNote, deleteNote, exportNotes, listNotes, searchNotes, updateNote } from '../api/note'
import { completeStudyPlan, createStudyPlan, deleteStudyPlan, listStudyPlans } from '../api/studyPlan'
import { getDashboardStats } from '../api/dashboard'
import { getAiStatus, refreshEmbeddings } from '../api/ai'
import { clearStoredUser, getStoredUser } from '../utils/auth'

const router = useRouter()
const rawUser = ref(JSON.stringify(getStoredUser()))
const user = computed(() => rawUser.value ? JSON.parse(rawUser.value) : null)
const userInitial = computed(() => user.value?.username?.slice(0, 1).toUpperCase() || '?')
const activeTab = ref('overview')
const navItems = [
  { key: 'overview', label: '总览', icon: '◆' },
  { key: 'library', label: '资料库', icon: '▣' },
  { key: 'ask', label: '知识问答', icon: '◈' },
  { key: 'notes', label: '学习笔记', icon: '✎' },
  { key: 'plans', label: '学习计划', icon: '◎' }
]
const uploadForm = reactive({ title: '', content: '' })
const noteForm = reactive({ title: '', content: '', tags: '' })
const planForm = reactive({ goal: '', level: '' })
const stats = reactive({ documentCount: 0, chunkCount: 0, noteCount: 0, planCount: 0, activePlanCount: 0, knowledgeScore: 35 })
const aiStatus = reactive({ provider: 'mock', model: 'mock', enabled: false, embeddingProvider: 'mock', embeddingModel: 'mock', embeddingEnabled: false })
const question = ref('')
const answer = ref('')
const references = ref([])
const referencesCollapsed = ref(true)
const documents = ref([])
const notes = ref([])
const plans = ref([])
const documentKeyword = ref('')
const noteKeyword = ref('')
const selectedFile = ref(null)
const activeDocument = ref(null)
const activeChunks = ref([])
const detailVisible = ref(false)
const editingNoteId = ref(null)
const uploading = ref(false)
const fileUploading = ref(false)
const asking = ref(false)
const planLoading = ref(false)
const refreshingEmbeddings = ref(false)
const refreshResultText = ref('')
const quickQuestions = ['Spring Boot 是什么？', 'JWT 有什么作用？', 'MyBatis 如何访问数据库？']
const markdownAnswer = computed(() => renderAnswer(answer.value))

onMounted(async () => {
  if (user.value) await refreshAll()
})

function ensureLogin() {
  if (!user.value) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return false
  }
  return true
}

function logout() {
  clearStoredUser()
  rawUser.value = null
  router.push('/login')
}

function formatSize(size) {
  if (!size) return '0 B'
  if (size < 1024) return `${size} B`
  return `${(size / 1024).toFixed(1)} KB`
}

function escapeHtml(text) {
  return text
    .replaceAll('&', '&amp;')
    .replaceAll('<', '&lt;')
    .replaceAll('>', '&gt;')
    .replaceAll('"', '&quot;')
    .replaceAll("'", '&#39;')
}

function renderInlineMarkdown(text) {
  return escapeHtml(text)
    .replace(/\*\*(.+?)\*\*/g, '<strong>$1</strong>')
    .replace(/`([^`]+)`/g, '<code>$1</code>')
}

function renderAnswer(text) {
  if (!text) return ''
  const normalized = text.replace(/\r\n/g, '\n').trim()
  const blocks = normalized.split(/\n\n+/).map(item => item.trim()).filter(Boolean)
  return blocks.map((block) => {
    if (/^\d+\.\s/.test(block)) {
      return `<div class="answer-list-item">${renderInlineMarkdown(block)}</div>`
    }
    if (/^-\s/.test(block)) {
      return `<div class="answer-bullet-item">${renderInlineMarkdown(block.replace(/^-\s*/, '• '))}</div>`
    }
    if (/^\*\*.+\*\*$/.test(block)) {
      return `<div class="answer-highlight">${renderInlineMarkdown(block)}</div>`
    }
    return `<p>${renderInlineMarkdown(block).replace(/\n/g, '<br />')}</p>`
  }).join('')
}

async function refreshAll() {
  await Promise.all([loadStats(), loadAiStatus(), loadDocuments(), loadNotes(), loadPlans()])
}

async function loadStats() {
  if (!ensureLogin()) return
  const res = await getDashboardStats()
  if (res.data.code === 200) Object.assign(stats, res.data.data)
}

async function loadAiStatus() {
  const res = await getAiStatus()
  if (res.data.code === 200) Object.assign(aiStatus, res.data.data)
}

async function loadDocuments() {
  if (!ensureLogin()) return
  const res = await listDocuments()
  if (res.data.code === 200) documents.value = res.data.data || []
  await loadStats()
}

async function searchDocumentList() {
  const res = await searchDocuments(documentKeyword.value)
  if (res.data.code === 200) documents.value = res.data.data || []
}

async function loadNotes() {
  if (!ensureLogin()) return
  const res = await listNotes()
  if (res.data.code === 200) notes.value = res.data.data || []
  await loadStats()
}

async function searchNoteList() {
  const res = await searchNotes(noteKeyword.value)
  if (res.data.code === 200) notes.value = res.data.data || []
}

async function loadPlans() {
  if (!ensureLogin()) return
  const res = await listStudyPlans()
  if (res.data.code === 200) plans.value = res.data.data || []
  await loadStats()
}

async function handleUpload() {
  if (!ensureLogin()) return
  if (!uploadForm.title.trim() || uploadForm.content.trim().length < 10) {
    ElMessage.warning('请填写标题，并输入至少 10 个字符的文档内容')
    return
  }
  uploading.value = true
  try {
    const res = await uploadText({ title: uploadForm.title.trim(), content: uploadForm.content.trim() })
    if (res.data.code === 200) {
      ElMessage.success(`上传成功，生成 ${res.data.data.chunkCount} 个文本块`)
      uploadForm.title = ''
      uploadForm.content = ''
      refreshResultText.value = ''
      await loadDocuments()
      await loadAiStatus()
    } else {
      ElMessage.error(res.data.message)
    }
  } finally {
    uploading.value = false
  }
}

function handleFileChange(file) {
  selectedFile.value = file.raw
}

function handleFileRemove() {
  selectedFile.value = null
}

async function handleFileUpload() {
  if (!ensureLogin()) return
  if (!selectedFile.value) {
    ElMessage.warning('请先选择文件')
    return
  }
  const allowed = ['txt', 'md', 'pdf']
  const extension = selectedFile.value.name.split('.').pop()?.toLowerCase()
  if (!allowed.includes(extension)) {
    ElMessage.warning('仅支持 TXT、MD、PDF 文件')
    return
  }
  fileUploading.value = true
  try {
    const res = await uploadFile(selectedFile.value)
    if (res.data.code === 200) {
      ElMessage.success(`文件解析成功，生成 ${res.data.data.chunkCount} 个文本块`)
      selectedFile.value = null
      refreshResultText.value = ''
      await loadDocuments()
      await loadAiStatus()
    } else {
      ElMessage.error(res.data.message)
    }
  } finally {
    fileUploading.value = false
  }
}

async function handleRefreshEmbeddings() {
  if (!ensureLogin()) return
  refreshResultText.value = ''
  refreshingEmbeddings.value = true
  try {
    const res = await refreshEmbeddings()
    if (res.data.code === 200) {
      const payload = res.data.data || {}
      refreshResultText.value = `${payload.message || 'Embedding 已重建完成'}，共更新 ${payload.updatedChunkCount || 0} 个文本块。`
      ElMessage.success(refreshResultText.value)
      await Promise.all([loadAiStatus(), loadDocuments(), loadStats()])
    } else {
      ElMessage.error(res.data.message)
    }
  } catch (error) {
    ElMessage.error(error.response?.data?.message || error.message || 'Embedding 重建失败')
  } finally {
    refreshingEmbeddings.value = false
  }
}

async function handleAsk() {
  if (!ensureLogin()) return
  const text = question.value.trim()
  if (text.length < 4) {
    ElMessage.warning('请至少输入 4 个字符的问题')
    return
  }
  asking.value = true
  answer.value = ''
  references.value = []
  referencesCollapsed.value = true
  let streamError = ''
  try {
    await askStream(
      { question: text },
      {
        onReferences: (items) => {
          references.value = items || []
        },
        onMessage: (chunk) => {
          answer.value += chunk
        },
        onError: (message) => {
          streamError = message
        }
      }
    )
    if (streamError) {
      ElMessage.error(streamError)
      if (!answer.value.trim()) answer.value = streamError
    } else if (!answer.value.trim()) {
      answer.value = '大模型暂未返回有效内容'
    }
  } catch (error) {
    ElMessage.error(error.message || '流式问答请求失败')
  } finally {
    asking.value = false
  }
}

async function handleDelete(id) {
  await ElMessageBox.confirm('删除后对应文本块也会被移除，确认继续？', '删除资料', { type: 'warning' })
  const res = await deleteDocument(id)
  if (res.data.code === 200) {
    ElMessage.success('删除成功')
    await loadDocuments()
    await loadStats()
  } else {
    ElMessage.error(res.data.message)
  }
}

async function openDetail(id) {
  const [docRes, chunkRes] = await Promise.all([getDocument(id), listChunks(id)])
  if (docRes.data.code === 200 && chunkRes.data.code === 200) {
    activeDocument.value = docRes.data.data
    activeChunks.value = chunkRes.data.data || []
    detailVisible.value = true
  }
}

async function saveAnswerAsNote() {
  if (!answer.value) return
  const res = await createNote({
    title: question.value || 'AI 问答笔记',
    content: answer.value,
    tags: 'AI问答',
    sourceType: 'AI_ANSWER'
  })
  if (res.data.code === 200) {
    ElMessage.success('已收藏为笔记')
    activeTab.value = 'notes'
    await loadNotes()
  } else {
    ElMessage.error(res.data.message)
  }
}

function resetNoteForm() {
  editingNoteId.value = null
  noteForm.title = ''
  noteForm.content = ''
  noteForm.tags = ''
}

async function saveNote() {
  if (!noteForm.title.trim() || !noteForm.content.trim()) {
    ElMessage.warning('请填写标题和内容')
    return
  }
  const payload = {
    title: noteForm.title.trim(),
    content: noteForm.content.trim(),
    tags: noteForm.tags.trim(),
    sourceType: 'MANUAL'
  }
  const res = editingNoteId.value
    ? await updateNote(editingNoteId.value, payload)
    : await createNote(payload)
  if (res.data.code === 200) {
    ElMessage.success(editingNoteId.value ? '笔记已更新' : '笔记已创建')
    resetNoteForm()
    await loadNotes()
  } else {
    ElMessage.error(res.data.message)
  }
}

function editNote(note) {
  editingNoteId.value = note.id
  noteForm.title = note.title
  noteForm.content = note.content
  noteForm.tags = note.tags || ''
}

async function removeNote(id) {
  await ElMessageBox.confirm('确认删除这条笔记吗？', '删除笔记', { type: 'warning' })
  const res = await deleteNote(id)
  if (res.data.code === 200) {
    ElMessage.success('笔记已删除')
    if (editingNoteId.value === id) resetNoteForm()
    await loadNotes()
  } else {
    ElMessage.error(res.data.message)
  }
}

async function exportNoteMarkdown() {
  const res = await exportNotes({ responseType: 'blob' })
  const blob = new Blob([res.data], { type: 'text/markdown;charset=utf-8' })
  const url = URL.createObjectURL(blob)
  const a = document.createElement('a')
  a.href = url
  a.download = 'smartstudy-notes.md'
  a.click()
  URL.revokeObjectURL(url)
}

async function createPlan() {
  if (!ensureLogin()) return
  if (!planForm.goal.trim() || !planForm.level.trim()) {
    ElMessage.warning('请填写学习目标和当前水平')
    return
  }
  planLoading.value = true
  try {
    const res = await createStudyPlan({ goal: planForm.goal.trim(), level: planForm.level.trim() })
    if (res.data.code === 200) {
      ElMessage.success('学习计划已生成')
      planForm.goal = ''
      planForm.level = ''
      await loadPlans()
    } else {
      ElMessage.error(res.data.message)
    }
  } finally {
    planLoading.value = false
  }
}

async function completePlan(id) {
  const res = await completeStudyPlan(id)
  if (res.data.code === 200) {
    ElMessage.success('计划状态已更新')
    await loadPlans()
  } else {
    ElMessage.error(res.data.message)
  }
}

async function removePlan(id) {
  await ElMessageBox.confirm('确认删除这条学习计划吗？', '删除计划', { type: 'warning' })
  const res = await deleteStudyPlan(id)
  if (res.data.code === 200) {
    ElMessage.success('计划已删除')
    await loadPlans()
  } else {
    ElMessage.error(res.data.message)
  }
}
</script>

<style scoped>
.workspace-shell {
  min-height: 100vh;
  display: grid;
  grid-template-columns: 280px 1fr;
  background: linear-gradient(180deg, #f5f7fb 0%, #eef3f8 100%);
  color: #1f2937;
}

.sidebar {
  padding: 28px 22px;
  border-right: 1px solid rgba(148, 163, 184, 0.18);
  background: rgba(255, 255, 255, 0.78);
  backdrop-filter: blur(18px);
  display: flex;
  flex-direction: column;
  gap: 28px;
}

.brand-block {
  display: flex;
  align-items: center;
  gap: 14px;
}

.brand-mark {
  width: 52px;
  height: 52px;
  border-radius: 18px;
  display: grid;
  place-items: center;
  background: linear-gradient(135deg, #0f766e, #2563eb);
  color: #fff;
  font-weight: 800;
  letter-spacing: 0.08em;
}

.brand-block p,
.workspace-copy p,
.panel-head span,
.card-title span,
.system-note span,
.workspace-signature,
.ai-badge small,
.detail-meta,
.overview-card p,
.roadmap-item p,
.status-pill small,
.admin-tips p,
.reference-head span,
.note-card span {
  color: #6b7280;
}

.brand-block h1,
.workspace-copy h1,
.panel-head h2,
.card-title h2 {
  margin: 0;
}

.nav-stack {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.nav-item {
  border: none;
  background: transparent;
  border-radius: 16px;
  padding: 14px 16px;
  display: flex;
  align-items: center;
  gap: 12px;
  color: #334155;
  cursor: pointer;
  transition: all 0.2s ease;
}

.nav-item.active,
.nav-item:hover {
  background: rgba(37, 99, 235, 0.08);
  color: #0f172a;
}

.sidebar-footer {
  margin-top: auto;
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.user-chip {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 14px;
  border-radius: 18px;
  background: rgba(15, 23, 42, 0.05);
}

.avatar {
  width: 42px;
  height: 42px;
  border-radius: 50%;
  display: grid;
  place-items: center;
  background: #0f766e;
  color: #fff;
  font-weight: 700;
}

.system-note,
.logout,
.workspace-signature,
.upload-tip,
.detail-meta,
.admin-result,
.ai-check-banner span {
  font-size: 13px;
}

.logout,
.toolbar button,
.reference-head button,
.panel-head > button {
  border: none;
  border-radius: 12px;
  padding: 10px 14px;
  cursor: pointer;
}

.logout {
  background: #0f172a;
  color: #fff;
}

.workspace {
  padding: 28px;
  display: flex;
  flex-direction: column;
  gap: 22px;
}

.workspace-head,
.glass-card,
.overview-card,
.status-pill,
.ai-check-banner {
  background: rgba(255, 255, 255, 0.82);
  backdrop-filter: blur(18px);
  border: 1px solid rgba(148, 163, 184, 0.14);
  box-shadow: 0 18px 40px rgba(15, 23, 42, 0.06);
}

.workspace-head {
  border-radius: 28px;
  padding: 26px 28px;
  display: flex;
  justify-content: space-between;
  gap: 24px;
}

.workspace-copy {
  max-width: 760px;
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.workspace-status {
  display: flex;
  align-items: stretch;
  gap: 14px;
}

.ai-badge,
.health-card {
  border-radius: 22px;
  padding: 18px;
}

.ai-badge {
  min-width: 280px;
  display: grid;
  gap: 6px;
  position: relative;
}

.ai-badge i {
  width: 10px;
  height: 10px;
  border-radius: 50%;
  background: #f59e0b;
}

.ai-badge.enabled i,
.status-pill.enabled,
.ai-check-banner.ok {
  background: rgba(15, 118, 110, 0.08);
}

.ai-badge.enabled i {
  background: #10b981;
}

.health-card {
  min-width: 120px;
  display: grid;
  place-items: center;
  text-align: center;
  background: linear-gradient(135deg, #0f766e, #2563eb);
  color: #fff;
}

.health-card b {
  font-size: 30px;
}

.section-stack {
  display: flex;
  flex-direction: column;
  gap: 22px;
}

.overview-grid,
.upload-grid,
.ask-grid,
.two-column,
.overview-layout {
  display: grid;
  gap: 18px;
}

.overview-grid {
  grid-template-columns: repeat(4, minmax(0, 1fr));
}

.overview-card,
.glass-card {
  border-radius: 24px;
}

.overview-card {
  padding: 20px;
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.overview-card b {
  font-size: 34px;
}

.accent {
  background: linear-gradient(135deg, rgba(15, 118, 110, 0.12), rgba(37, 99, 235, 0.08));
}

.overview-layout,
.upload-grid,
.two-column {
  grid-template-columns: repeat(2, minmax(0, 1fr));
}

.ask-grid {
  grid-template-columns: minmax(340px, 0.9fr) minmax(420px, 1.1fr);
}

.glass-card {
  padding: 22px;
}

.panel-head,
.card-title,
.reference-head,
.plan-top,
.doc-item,
.note-card div,
.doc-actions,
.action-row,
.toolbar {
  display: flex;
  align-items: center;
}

.panel-head,
.card-title,
.reference-head,
.plan-top,
.doc-item,
.note-card div {
  justify-content: space-between;
}

.card-title,
.panel-head {
  margin-bottom: 18px;
}

.card-title span,
.panel-head span {
  display: block;
  font-size: 12px;
  letter-spacing: 0.12em;
  text-transform: uppercase;
}

.roadmap-list,
.doc-list,
.note-list,
.plan-list,
.reference-list,
.status-grid {
  display: grid;
  gap: 14px;
}

.roadmap-item,
.doc-item,
.note-card,
.plan-card,
.reference,
.status-pill,
.ai-check-banner,
.admin-result {
  border-radius: 18px;
  padding: 16px 18px;
  background: rgba(248, 250, 252, 0.88);
  border: 1px solid rgba(148, 163, 184, 0.16);
}

.roadmap-item {
  display: flex;
  gap: 14px;
}

.roadmap-item b {
  width: 36px;
  height: 36px;
  border-radius: 12px;
  display: grid;
  place-items: center;
  background: rgba(37, 99, 235, 0.08);
  color: #2563eb;
}

.status-grid {
  grid-template-columns: repeat(2, minmax(0, 1fr));
}

.status-pill {
  display: grid;
  gap: 6px;
}

.admin-tips {
  margin: 14px 0 12px;
}

.action-row {
  gap: 12px;
  flex-wrap: wrap;
}

.action-row.compact {
  justify-content: flex-start;
}

.green-btn,
.dark-btn,
.toolbar button,
.reference-head button,
.panel-head > button {
  background: #0f766e;
  color: #fff;
}

.dark-btn,
.panel-head > button {
  background: #0f172a;
}

.toolbar {
  gap: 10px;
}

.ai-check-banner {
  display: grid;
  gap: 4px;
  margin-bottom: 14px;
}

.ai-check-banner.warn {
  background: rgba(245, 158, 11, 0.08);
}

.answer-box :deep(p),
.answer-box :deep(div) {
  line-height: 1.78;
}

.answer-highlight {
  font-weight: 700;
  color: #0f172a;
}

.answer-list-item,
.answer-bullet-item {
  padding: 10px 12px;
  border-radius: 14px;
  background: rgba(15, 118, 110, 0.05);
}

.typing-inline {
  margin-top: 12px;
  color: #0f766e;
}

.typing-cursor {
  animation: blink 1s infinite;
}

.reference-head {
  margin-top: 18px;
}

.reference-list {
  margin-top: 14px;
}

.file-uploader :deep(.el-upload-dragger) {
  border-radius: 20px;
  padding: 28px 12px;
}

.upload-icon {
  width: 54px;
  height: 54px;
  border-radius: 18px;
  margin: 0 auto 10px;
  display: grid;
  place-items: center;
  background: rgba(15, 118, 110, 0.08);
  color: #0f766e;
  font-size: 24px;
}

.detail-drawer,
.chunk-item {
  display: grid;
  gap: 12px;
}

.content-preview,
.plan-card pre {
  white-space: pre-wrap;
  word-break: break-word;
  font-family: inherit;
}

.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.2s ease;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}

@keyframes blink {
  50% { opacity: 0; }
}

@media (max-width: 1280px) {
  .workspace-shell {
    grid-template-columns: 1fr;
  }

  .sidebar {
    border-right: none;
    border-bottom: 1px solid rgba(148, 163, 184, 0.18);
  }

  .overview-grid,
  .overview-layout,
  .upload-grid,
  .ask-grid,
  .two-column,
  .status-grid {
    grid-template-columns: 1fr;
  }

  .workspace-head {
    flex-direction: column;
  }
}
</style>
