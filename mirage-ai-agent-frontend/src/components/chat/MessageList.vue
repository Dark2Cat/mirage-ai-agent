<script setup>
import { ref } from 'vue';

defineProps({
  activeApp: {
    type: Object,
    required: true
  },
  activeSession: {
    type: Object,
    default: null
  },
  historyError: {
    type: String,
    default: ''
  },
  isStreaming: {
    type: Boolean,
    default: false
  }
});

defineEmits(['load-older-history']);

const messagesEl = ref(null);

defineExpose({
  scrollToBottom() {
    if (!messagesEl.value) return;
    messagesEl.value.scrollTop = messagesEl.value.scrollHeight;
  },
  scrollToTop() {
    messagesEl.value?.scrollTo({ top: 0 });
  }
});
</script>

<template>
  <div ref="messagesEl" class="messages">
    <div v-if="activeSession?.historyLoaded || activeSession?.historyLoading" class="history-tools">
      <button
        v-if="activeSession?.historyHasMore"
        type="button"
        class="load-history-button"
        :disabled="activeSession?.historyLoading || isStreaming"
        @click="$emit('load-older-history')"
      >
        {{ activeSession?.historyLoading ? '加载中' : '加载更早消息' }}
      </button>
      <span v-else-if="activeSession?.messages.length">已显示全部历史</span>
    </div>

    <p v-if="historyError" class="history-error">{{ historyError }}</p>

    <div v-if="!activeSession?.messages.length" class="empty-state">
      <p>{{ activeApp.key === 'love' ? '小九已经在这里了。' : '智能体等待你的任务。' }}</p>
      <span>输入第一句话后，系统会使用当前 ChatId 保存这段会话。</span>
    </div>

    <article
      v-for="message in activeSession?.messages"
      :key="message.id"
      :class="['message-row', message.role]"
    >
      <div class="avatar">{{ message.role === 'user' ? '我' : 'AI' }}</div>
      <div :class="['bubble', { streaming: message.streaming }]">
        <p>
          <span v-if="message.content">{{ message.content }}</span>
          <span v-else-if="message.streaming" class="thinking-text">正在思考</span>
          <span v-if="message.streaming" class="type-cursor" aria-hidden="true"></span>
        </p>
      </div>
    </article>
  </div>
</template>
