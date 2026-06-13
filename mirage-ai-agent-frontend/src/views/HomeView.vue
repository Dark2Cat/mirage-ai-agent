<script setup>
import { useRouter } from 'vue-router';
import { appList } from '../config/apps';

const router = useRouter();

function openApp(appKey) {
  router.push({ name: 'chat', params: { appKey } });
}
</script>

<template>
  <main class="home-shell">
    <section class="home-hero">
      <p class="eyebrow">Mirage AI Agent</p>
      <h1>选择一个 AI 应用开始对话</h1>
      <p class="home-copy">一个入口，两种体验：温柔陪伴与面向任务的超级智能体。</p>
    </section>

    <section class="app-switcher" aria-label="AI 应用列表">
      <article v-for="app in appList" :key="app.key" :class="['app-card', app.theme]">
        <div>
          <p>{{ app.subtitle }}</p>
          <h2>{{ app.title }}</h2>
          <span>{{ app.intro }}</span>
        </div>
        <button type="button" @click="openApp(app.key)">{{ app.routeLabel }}</button>
      </article>
    </section>
  </main>
</template>
