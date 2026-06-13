<script setup>
defineProps({
  activeApp: {
    type: Object,
    required: true
  },
  sessions: {
    type: Array,
    default: () => []
  },
  activeChatId: {
    type: String,
    default: ''
  },
  isStreaming: {
    type: Boolean,
    default: false
  }
});

defineEmits(['back', 'create-session', 'select-session', 'delete-session']);

function formatTime(value) {
  return new Intl.DateTimeFormat('zh-CN', {
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit'
  }).format(new Date(value));
}
</script>

<template>
  <aside class="session-panel">
    <div class="panel-top">
      <button type="button" class="ghost-button" @click="$emit('back')">返回主页</button>
      <button
        type="button"
        class="new-chat-button"
        :disabled="isStreaming"
        @click="$emit('create-session')"
      >
        新会话
      </button>
    </div>

    <div class="brand-block">
      <p>{{ activeApp.subtitle }}</p>
      <h1>{{ activeApp.title }}</h1>
    </div>

    <div class="session-list" aria-label="会话记录">
      <button
        v-for="session in sessions"
        :key="session.chatId"
        type="button"
        :class="['session-item', { active: session.chatId === activeChatId }]"
        :disabled="isStreaming && session.chatId !== activeChatId"
        @click="$emit('select-session', session.chatId)"
      >
        <span class="session-title">{{ session.title }}</span>
        <small>{{ session.chatId }}</small>
        <em>{{ formatTime(session.createdAt) }}</em>
        <span
          class="delete-session"
          role="button"
          tabindex="0"
          aria-label="删除会话"
          @click.stop="$emit('delete-session', session.chatId)"
          @keydown.enter.stop="$emit('delete-session', session.chatId)"
        >
          x
        </span>
      </button>
    </div>
  </aside>
</template>
