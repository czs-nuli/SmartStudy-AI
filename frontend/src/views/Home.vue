<template>
  <main class="home-page">
    <div class="ambient ambient-a"></div>
    <div class="ambient ambient-b"></div>
    <div class="ambient ambient-c"></div>
    <div class="grain"></div>

    <nav class="nav-shell">
      <router-link class="brand" to="/">
        <span class="brand-mark">S</span>
        <div class="brand-copy">
          <strong>SmartStudy AI</strong>
          <span>智能学习助手</span>
        </div>
      </router-link>

      <div class="nav-actions">
        <a href="/api/swagger-ui/index.html" target="_blank">接口文档</a>
        <a href="/api/system/health" target="_blank">系统状态</a>
        <button class="theme-toggle" @click="toggleTheme"><i>{{ themeIcon }}</i>{{ themeText }}</button>
      </div>
    </nav>

    <section class="hero-shell">
      <section class="editorial-copy reveal rise-a">
        <p class="eyebrow">AI 学习助手 · 智能知识陪伴</p>
        <h1>
          让每一份资料
          <span>成为你的 AI 学习伙伴</span>
        </h1>
        <p class="lead">
          把文档、笔记和问题集中到一个清爽的学习空间，让检索、提问与沉淀更自然。
        </p>

        <div class="hero-actions">
          <router-link to="/login" class="ghost-btn primary-ghost">开始学习</router-link>
          <router-link to="/chat" class="ghost-btn">进入问答</router-link>
        </div>

        <div class="hero-signature">聚合资料、对话答疑、沉淀笔记，帮助你建立更顺手的 AI 学习流程。</div>

        <div class="editorial-notes">
          <div>
            <span>知识整理</span>
            <strong>上传资料后自动拆分与检索</strong>
          </div>
          <div>
            <span>学习问答</span>
            <strong>结合上下文生成更聚焦的回答</strong>
          </div>
        </div>
      </section>

      <section class="dashboard-stage">
        <article class="ceramic-panel">
          <header class="panel-top">
            <div>
              <span class="meta-label">今日概览</span>
              <h2>知识库状态良好</h2>
            </div>
            <strong>96</strong>
          </header>

          <section class="signal-board">
            <div class="signal-row">
              <span>检索状态</span>
              <b>RAG · 稳定</b>
            </div>
            <div class="signal-row">
              <span>回答方式</span>
              <b>流式 · 实时</b>
            </div>
            <div class="signal-row">
              <span>学习空间</span>
              <b>笔记 · 计划 · 资料</b>
            </div>
          </section>

          <section class="insight-stack">
            <article>
              <small>01</small>
              <h3>私有知识库</h3>
              <p>支持文本、Markdown、PDF 上传，并自动整理为可检索内容。</p>
            </article>
            <article>
              <small>02</small>
              <h3>智能问答</h3>
              <p>结合资料上下文进行回答，让问题反馈更贴近你的学习内容。</p>
            </article>
            <article>
              <small>03</small>
              <h3>学习沉淀</h3>
              <p>重要回答可收藏为笔记，方便后续搜索、回顾与整理。</p>
            </article>
            <article>
              <small>04</small>
              <h3>学习节奏</h3>
              <p>把资料阅读、提问和记录串起来，形成更连贯的个人学习流程。</p>
            </article>
          </section>
        </article>
      </section>
    </section>
  </main>
</template>

<script setup>
</script>

<style scoped>
.home-page {
  position: relative;
  min-height: 100vh;
  overflow: hidden;
  color: var(--text-main);
  background:
    radial-gradient(circle at 12% 18%, rgba(255, 243, 222, 0.92), transparent 26%),
    radial-gradient(circle at 78% 12%, rgba(206, 235, 255, 0.72), transparent 24%),
    radial-gradient(circle at 82% 78%, rgba(214, 247, 233, 0.55), transparent 24%),
    linear-gradient(135deg, #fefbf6 0%, #f9fdff 46%, #f5fbf8 100%);
}

.home-page::before {
  content: '';
  position: absolute;
  inset: 0;
  pointer-events: none;
  background: linear-gradient(180deg, rgba(255,255,255,.34), rgba(255,255,255,.1));
}

.grain {
  position: absolute;
  inset: 0;
  pointer-events: none;
  opacity: 0.11;
  mix-blend-mode: multiply;
  background-image:
    radial-gradient(circle at 1px 1px, rgba(30, 48, 70, 0.13) 1px, transparent 0);
  background-size: 12px 12px;
}

.ambient {
  position: absolute;
  border-radius: 999px;
  filter: blur(36px);
  opacity: 0.56;
  pointer-events: none;
}

.ambient-a {
  top: -110px;
  left: -140px;
  width: 440px;
  height: 440px;
  background: radial-gradient(circle, rgba(255, 239, 214, 0.95), transparent 68%);
}

.ambient-b {
  top: 110px;
  right: -120px;
  width: 520px;
  height: 520px;
  background: radial-gradient(circle, rgba(194, 228, 255, 0.78), transparent 70%);
}

.ambient-c {
  bottom: -180px;
  left: 38%;
  width: 540px;
  height: 540px;
  background: radial-gradient(circle, rgba(214, 243, 229, 0.72), transparent 72%);
}

.nav-shell {
  position: relative;
  z-index: 2;
  max-width: 1380px;
  margin: 0 auto;
  padding: 28px 34px 0;
  display: flex;
  align-items: center;
  justify-content: space-between;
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
  letter-spacing: 0.06em;
}

.brand-copy {
  display: grid;
  gap: 3px;
}

.brand-copy strong {
  font-size: 16px;
  letter-spacing: 0.05em;
}

.brand-copy span,
.nav-actions a {
  color: rgba(70, 86, 104, 0.82);
  font-size: 13px;
  letter-spacing: 0.08em;
  text-transform: uppercase;
}

.nav-actions {
  display: inline-flex;
  align-items: center;
  gap: 14px;
}

.nav-actions a {
  text-decoration: none;
}

.hero-shell {
  position: relative;
  z-index: 2;
  max-width: 1380px;
  min-height: calc(100vh - 74px);
  margin: 0 auto;
  padding: 26px 40px 54px;
  display: grid;
  grid-template-columns: minmax(0, 1.03fr) minmax(430px, 0.97fr);
  align-items: center;
  gap: 82px;
}

.editorial-copy {
  padding: 5vh 0 6vh;
}

.eyebrow {
  margin: 0 0 22px;
  color: rgba(73, 95, 118, 0.76);
  font-size: 11px;
  font-weight: 700;
  letter-spacing: 0.24em;
}

h1 {
  margin: 0;
  max-width: 760px;
  font-family: "STSong", "SimSun", "Songti SC", "Noto Serif SC", serif;
  font-size: clamp(54px, 6vw, 96px);
  line-height: 1.03;
  letter-spacing: -0.06em;
  font-weight: 500;
  color: #172130;
}

h1 span {
  display: block;
  margin-top: 8px;
}

.lead {
  max-width: 560px;
  margin: 24px 0 0;
  color: rgba(53, 69, 88, 0.76);
  font-size: 17px;
  line-height: 1.88;
}

.hero-actions {
  display: flex;
  flex-wrap: wrap;
  gap: 14px;
  margin-top: 32px;
}

.ghost-btn {
  min-width: 176px;
  padding: 14px 20px;
  border: 1px solid rgba(23, 33, 48, 0.12);
  border-radius: 999px;
  text-decoration: none;
  color: #182232;
  background: rgba(255, 255, 255, 0.42);
  box-shadow: 0 12px 34px rgba(34, 50, 67, 0.04);
  backdrop-filter: blur(18px);
  font-weight: 600;
  letter-spacing: 0.03em;
  transition: transform .25s ease, box-shadow .25s ease, background .25s ease;
}

.ghost-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 16px 36px rgba(34, 50, 67, 0.08);
  background: rgba(255, 255, 255, 0.58);
}

.primary-ghost {
  background: rgba(255,255,255,0.54);
}

.hero-signature {
  max-width: 500px;
  margin-top: 20px;
  color: rgba(88, 104, 120, 0.62);
  font-size: 13px;
  letter-spacing: 0.04em;
  line-height: 1.8;
}

.editorial-notes {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 18px;
  max-width: 600px;
  margin-top: 38px;
}

.editorial-notes div {
  padding: 16px 18px 0 0;
  border-top: 1px solid rgba(23, 33, 48, 0.08);
}

.editorial-notes span {
  display: block;
  margin-bottom: 8px;
  color: rgba(90, 104, 120, 0.72);
  font-size: 11px;
  letter-spacing: 0.18em;
  text-transform: uppercase;
}

.editorial-notes strong {
  color: #1a2535;
  font-size: 16px;
  font-weight: 600;
  line-height: 1.65;
}

.floating-caption {
  margin-top: 26px;
  color: rgba(105, 118, 134, 0.44);
  font-size: 12px;
  letter-spacing: 0.26em;
  line-height: 1.9;
  text-transform: uppercase;
}

.dashboard-stage {
  display: flex;
  justify-content: flex-end;
}

.ceramic-panel {
  width: min(540px, 100%);
  padding: 30px 30px 24px;
  border-radius: 38px;
  background:
    linear-gradient(180deg, rgba(255,255,255,0.88), rgba(255,255,255,0.74)),
    radial-gradient(circle at 18% 14%, rgba(255,255,255,0.92), transparent 34%);
  border: 1px solid rgba(255,255,255,0.68);
  box-shadow:
    0 30px 70px rgba(128, 148, 170, 0.14),
    inset 0 1px 0 rgba(255,255,255,0.88),
    inset 0 -18px 40px rgba(235, 243, 247, 0.4);
  backdrop-filter: blur(22px) saturate(120%);
}

.panel-top {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 18px;
}

.meta-label {
  display: block;
  color: rgba(79, 99, 119, 0.72);
  font-size: 12px;
  letter-spacing: 0.14em;
  text-transform: uppercase;
}

.panel-top h2 {
  margin: 10px 0 0;
  font-size: 28px;
  font-weight: 600;
  letter-spacing: -0.03em;
  color: #1c2939;
}

.panel-top strong {
  font-size: 78px;
  line-height: 0.9;
  font-weight: 500;
  color: #21405a;
  letter-spacing: -0.08em;
}

.signal-board {
  margin-top: 24px;
  padding: 14px 0 12px;
  border-top: 1px solid rgba(24, 37, 54, 0.06);
  border-bottom: 1px solid rgba(24, 37, 54, 0.06);
}

.signal-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 18px;
  padding: 10px 0;
}

.signal-row span,
.signal-row b {
  font-size: 14px;
  letter-spacing: 0.05em;
}

.signal-row span {
  color: rgba(90, 106, 123, 0.74);
  text-transform: uppercase;
}

.signal-row b {
  color: #223547;
  font-weight: 600;
}

.insight-stack {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 22px 20px;
  margin-top: 26px;
}

.insight-stack article {
  padding: 14px 16px 0 0;
}

.insight-stack small {
  display: block;
  margin-bottom: 8px;
  color: rgba(94, 110, 126, 0.65);
  font-size: 12px;
  letter-spacing: 0.12em;
}

.insight-stack h3 {
  margin: 0;
  color: #1a2939;
  font-size: 17px;
  font-weight: 600;
  letter-spacing: -0.02em;
}

.insight-stack p {
  margin: 8px 0 0;
  color: rgba(59, 75, 92, 0.82);
  font-size: 13px;
  line-height: 1.72;
}

:global(:root[data-theme="dark"]) .home-page {
  background:
    radial-gradient(circle at 12% 18%, rgba(99, 108, 124, 0.24), transparent 26%),
    radial-gradient(circle at 78% 12%, rgba(80, 134, 186, 0.2), transparent 24%),
    radial-gradient(circle at 82% 78%, rgba(78, 132, 117, 0.16), transparent 24%),
    linear-gradient(135deg, #141c27 0%, #18202d 48%, #12212a 100%);
}

:global(:root[data-theme="dark"]) .grain {
  opacity: 0.08;
  mix-blend-mode: screen;
}

:global(:root[data-theme="dark"]) .brand,
:global(:root[data-theme="dark"]) h1,
:global(:root[data-theme="dark"]) .ghost-btn,
:global(:root[data-theme="dark"]) .panel-top h2,
:global(:root[data-theme="dark"]) .panel-top strong,
:global(:root[data-theme="dark"]) .signal-row b,
:global(:root[data-theme="dark"]) .insight-stack h3,
:global(:root[data-theme="dark"]) .editorial-notes strong {
  color: #f4efe4;
}

:global(:root[data-theme="dark"]) .lead,
:global(:root[data-theme="dark"]) .brand-copy span,
:global(:root[data-theme="dark"]) .nav-actions a,
:global(:root[data-theme="dark"]) .eyebrow,
:global(:root[data-theme="dark"]) .signal-row span,
:global(:root[data-theme="dark"]) .insight-stack p,
:global(:root[data-theme="dark"]) .editorial-notes span,
:global(:root[data-theme="dark"]) .insight-stack small {
  color: rgba(244, 239, 228, 0.68);
}

:global(:root[data-theme="dark"]) .ghost-btn {
  border-color: rgba(244,239,228,0.12);
  background: rgba(255,255,255,0.05);
  box-shadow: 0 18px 38px rgba(0,0,0,0.18);
}

:global(:root[data-theme="dark"]) .ceramic-panel {
  background:
    linear-gradient(180deg, rgba(26, 35, 46, 0.82), rgba(21, 29, 38, 0.72)),
    radial-gradient(circle at 18% 14%, rgba(255,255,255,0.08), transparent 34%);
  border-color: rgba(255,255,255,0.08);
  box-shadow:
    0 34px 74px rgba(0,0,0,0.24),
    inset 0 1px 0 rgba(255,255,255,0.08),
    inset 0 -18px 40px rgba(255,255,255,0.03);
}

:global(:root[data-theme="dark"]) .signal-board,
:global(:root[data-theme="dark"]) .editorial-notes div {
  border-color: rgba(255,255,255,0.08);
}

@keyframes riseIn {
  from {
    opacity: 0;
    transform: translateY(26px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.reveal {
  animation: riseIn .9s cubic-bezier(.22,1,.36,1) both;
}

.rise-a {
  animation-delay: .06s;
}

.rise-b {
  animation-delay: .18s;
}

@media (max-width: 760px) {
  .nav-shell,
  .hero-shell {
    padding-left: 20px;
    padding-right: 20px;
  }

  .nav-shell {
    flex-direction: column;
    align-items: flex-start;
    gap: 18px;
  }

  .nav-actions {
    flex-wrap: wrap;
  }

  .editorial-notes,
  .insight-stack {
    grid-template-columns: 1fr;
  }

  .ceramic-panel {
    padding: 24px 22px;
    border-radius: 30px;
  }

  .panel-top {
    flex-direction: column;
  }

  .panel-top strong {
    font-size: 66px;
  }

  h1 {
    font-size: clamp(42px, 15vw, 66px);
  }
}
</style>
