<script setup>
import { ref } from 'vue';

defineProps({
  placeholder: {
    type: String,
    default: ''
  },
  isStreaming: {
    type: Boolean,
    default: false
  }
});

const emit = defineEmits(['send']);
const inputMessage = ref('');

function sendMessage() {
  const text = inputMessage.value.trim();
  if (!text) return;
  emit('send', text);
  inputMessage.value = '';
}

function handleKeydown(event) {
  if (event.key === 'Enter' && !event.shiftKey) {
    event.preventDefault();
    sendMessage();
  }
}
</script>

<template>
  <form class="composer" @submit.prevent="sendMessage">
    <textarea
      v-model="inputMessage"
      :placeholder="placeholder"
      rows="2"
      :disabled="isStreaming"
      @keydown="handleKeydown"
    />
    <button type="submit" :disabled="!inputMessage.trim() || isStreaming">
      {{ isStreaming ? '接收中' : '发送' }}
    </button>
  </form>
</template>
