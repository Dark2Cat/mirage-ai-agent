<script setup>
import { computed, nextTick, onBeforeUnmount, watch, ref } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import { connectSSE, getChatHistory } from '../api/chat';
import ChatComposer from '../components/chat/ChatComposer.vue';
import MessageList from '../components/chat/MessageList.vue';
import SessionSidebar from '../components/chat/SessionSidebar.vue';
import { apps } from '../config/apps';

const route = useRoute();
const router = useRouter();

const activeChatId = ref('');
const sessions = ref([]);
const isStreaming = ref(false);
const streamError = ref('');
const historyError = ref('');
const messageListRef = ref(null);
const TYPEWRITER_INTERVAL = 24;
const TYPEWRITER_CHARS_PER_TICK = 1;
let streamConnection = null;
let activeAssistantMessage = null;
let assistantChunkBuffer = '';
let assistantStreamDone = false;
let typewriterTimer = null;

const activeApp = computed(() => apps[route.params.appKey]);
const activeSession = computed(() => sessions.value.find((item) => item.chatId === activeChatId.value));
const placeholder = computed(() => {
  if (activeApp.value?.key === 'love') return '和小九说点什么...';
  if (activeApp.value?.key === 'manus') return '描述你的目标，智能体会开始执行...';
  return '';
});

watch(
  activeApp,
  (app) => {
    closeStream();
    streamError.value = '';
    historyError.value = '';

    if (!app) {
      router.replace({ name: 'home' });
      return;
    }

    document.title = `${app.title} - Mirage AI Agent`;
    loadSessions(app);
    if (!sessions.value.length) {
      createSession();
    } else {
      selectSession(sessions.value[0].chatId);
    }
  },
  { immediate: true }
);

watch(
  sessions,
  () => {
    if (activeApp.value) {
      localStorage.setItem(activeApp.value.storageKey, JSON.stringify(sessions.value));
    }
  },
  { deep: true }
);

onBeforeUnmount(() => {
  closeStream();
});

function backHome() {
  closeStream();
  router.push({ name: 'home' });
}

function loadSessions(app) {
  const saved = localStorage.getItem(app.storageKey);
  try {
    sessions.value = saved ? JSON.parse(saved) : [];
  } catch {
    sessions.value = [];
  }
  sessions.value.forEach((session) => {
    session.messages = [];
    session.historyMessages = [];
    session.historyVisibleCount = 10;
    session.historyLoaded = false;
    session.historyLoading = false;
    session.historyHasMore = false;
  });
}

function createChatId() {
  const timePart = Date.now().toString(36);
  const randomPart = Math.random().toString(36).slice(2, 8);
  return `chat_${timePart}_${randomPart}`;
}

function createSession() {
  closeStream();
  const chatId = createChatId();
  const session = {
    chatId,
    title: '新的会话',
    createdAt: new Date().toISOString(),
    messages: []
  };
  hydrateSession(session);
  sessions.value.unshift(session);
  activeChatId.value = chatId;
  streamError.value = '';
  historyError.value = '';
  nextTick(scrollToBottom);
}

function hydrateSession(session) {
  session.messages = Array.isArray(session.messages) ? session.messages : [];
  session.historyMessages = Array.isArray(session.historyMessages) ? session.historyMessages : [];
  session.historyVisibleCount = session.historyVisibleCount || 10;
  session.historyLoaded = Boolean(session.historyLoaded);
  session.historyLoading = false;
  session.historyHasMore = Boolean(session.historyHasMore);
}

async function selectSession(chatId) {
  if (isStreaming.value) return;
  const session = sessions.value.find((item) => item.chatId === chatId);
  if (session) hydrateSession(session);
  activeChatId.value = chatId;
  streamError.value = '';
  historyError.value = '';
  if (session && !session.historyLoaded) {
    await loadHistory(session, { resetVisible: true, scroll: 'bottom' });
  }
  nextTick(scrollToBottom);
}

function deleteSession(chatId) {
  if (isStreaming.value) return;
  sessions.value = sessions.value.filter((item) => item.chatId !== chatId);
  if (!sessions.value.length) {
    createSession();
  } else if (activeChatId.value === chatId) {
    selectSession(sessions.value[0].chatId);
  }
}

function updateSessionTitle(session, message) {
  if (session.title !== '新的会话') return;
  session.title = message.trim().slice(0, 18) || '新的会话';
}

function normalizeHistoryRole(message) {
  const rawRole = String(message.messageType || message.type || message.role || '').toLowerCase();
  if (rawRole.includes('user') || rawRole.includes('human')) return 'user';
  return 'assistant';
}

function normalizeHistoryContent(message) {
  if (typeof message === 'string') return message;
  if (message.content !== undefined) return String(message.content);
  if (message.text !== undefined) return String(message.text);
  if (message.message !== undefined) return String(message.message);
  if (message.data !== undefined) return String(message.data);
  return '';
}

function normalizeHistoryMessages(history, chatId) {
  return history.map((item, index) => ({
    id: item.id || `history_${chatId}_${index}`,
    role: normalizeHistoryRole(item),
    content: normalizeHistoryContent(item),
    streaming: false,
    createdAt: item.createdAt || item.createTime || item.timestamp || new Date().toISOString()
  }));
}

function applyVisibleHistory(session) {
  const visibleMessages = session.historyMessages.slice(-session.historyVisibleCount);
  session.messages = visibleMessages;
  session.historyHasMore = session.historyMessages.length > session.historyVisibleCount;
}

async function loadHistory(session, options = {}) {
  if (!session || session.historyLoading) return;
  hydrateSession(session);
  session.historyLoading = true;
  historyError.value = '';

  if (options.resetVisible) {
    session.historyVisibleCount = 10;
  }

  try {
    const { data } = await getChatHistory(session.chatId);
    const history = Array.isArray(data) ? data : [];
    session.historyMessages = normalizeHistoryMessages(history, session.chatId);
    session.historyLoaded = true;
    applyVisibleHistory(session);
    await nextTick();
    if (options.scroll === 'top') {
      messageListRef.value?.scrollToTop();
    } else {
      scrollToBottom();
    }
  } catch (error) {
    console.error(error);
    historyError.value = '聊天历史加载失败，请确认后端历史接口已启动。';
  } finally {
    session.historyLoading = false;
  }
}

async function loadOlderHistory() {
  const session = activeSession.value;
  if (!session || session.historyLoading || !session.historyHasMore || isStreaming.value) return;
  session.historyVisibleCount += 10;
  await loadHistory(session, { scroll: 'top' });
}

function appendMessage(role, content = '') {
  const session = activeSession.value;
  if (!session) return null;
  hydrateSession(session);
  const message = {
    id: `${role}_${Date.now()}_${Math.random().toString(16).slice(2)}`,
    role,
    content,
    streaming: false,
    createdAt: new Date().toISOString()
  };
  session.messages.push(message);
  session.historyMessages.push(message);
  session.historyVisibleCount = Math.max(session.historyVisibleCount, session.messages.length);
  return message;
}

function closeStream() {
  if (streamConnection) {
    const connection = streamConnection;
    streamConnection = null;
    connection.close();
  }
  clearTypewriterTimer();
  assistantChunkBuffer = '';
  assistantStreamDone = false;
  if (activeAssistantMessage) {
    activeAssistantMessage.streaming = false;
    activeAssistantMessage = null;
  }
  isStreaming.value = false;
}

function clearTypewriterTimer() {
  if (!typewriterTimer) return;
  clearTimeout(typewriterTimer);
  typewriterTimer = null;
}

function getTypewriterStepSize() {
  const pendingLength = Array.from(assistantChunkBuffer).length;
  if (pendingLength > 120) return 4;
  if (pendingLength > 50) return 2;
  return TYPEWRITER_CHARS_PER_TICK;
}

function consumeAssistantBuffer() {
  const chars = Array.from(assistantChunkBuffer);
  const stepSize = getTypewriterStepSize();
  const nextText = chars.slice(0, stepSize).join('');
  assistantChunkBuffer = chars.slice(stepSize).join('');
  return nextText;
}

function runAssistantTypewriter(message) {
  if (typewriterTimer || activeAssistantMessage !== message) return;

  if (!assistantChunkBuffer) {
    if (assistantStreamDone) {
      finishAssistantStream(message);
    }
    return;
  }

  typewriterTimer = setTimeout(() => {
    typewriterTimer = null;
    if (activeAssistantMessage !== message) return;

    message.content += consumeAssistantBuffer();
    nextTick(scrollToBottom);
    runAssistantTypewriter(message);
  }, TYPEWRITER_INTERVAL);
}

function appendAssistantChunk(message, chunk) {
  if (!chunk || activeAssistantMessage !== message) return;
  assistantChunkBuffer += chunk;
  runAssistantTypewriter(message);
}

function markAssistantStreamDone(message, connection) {
  if (streamConnection !== connection || activeAssistantMessage !== message) return;
  connection.close();
  assistantStreamDone = true;
  runAssistantTypewriter(message);
}

function finishAssistantStream(message) {
  clearTypewriterTimer();
  assistantChunkBuffer = '';
  assistantStreamDone = false;
  message.streaming = false;
  streamConnection = null;
  activeAssistantMessage = null;
  isStreaming.value = false;
  nextTick(scrollToBottom);
}

function sendMessage(text) {
  const app = activeApp.value;
  const session = activeSession.value;
  if (!text || !app || !session || isStreaming.value) return;

  streamError.value = '';
  updateSessionTitle(session, text);
  appendMessage('user', text);
  // appendMessage 返回的是原始对象，需要从 reactive 数组中获取 proxy 来保证 Vue 响应性
  appendMessage('assistant', '');
  const sessionMessages = session.messages;
  const assistantMessage = sessionMessages[sessionMessages.length - 1];
  assistantMessage.streaming = true;
  activeAssistantMessage = assistantMessage;
  assistantChunkBuffer = '';
  assistantStreamDone = false;
  clearTypewriterTimer();
  nextTick(scrollToBottom);

  isStreaming.value = true;
  const url = app.buildUrl(text, session.chatId);
  let receivedMessage = false;

  const connection = connectSSE(url, {
    onMessage(chunk) {
      receivedMessage = true;
      appendAssistantChunk(assistantMessage, chunk);
    },
    onDone() {
      markAssistantStreamDone(assistantMessage, connection);
    },
    onError(error) {
      if (streamConnection !== connection) return;
      if (!receivedMessage && !assistantMessage.content && !assistantChunkBuffer) {
        console.error(error);
        streamError.value = '连接中断，请确认后端服务已启动并支持流式返回。';
      }
      markAssistantStreamDone(assistantMessage, connection);
    }
  });

  streamConnection = connection;
}

function scrollToBottom() {
  messageListRef.value?.scrollToBottom();
}
</script>

<template>
  <main v-if="activeApp" :class="['chat-shell', activeApp.theme]">
    <SessionSidebar
      :active-app="activeApp"
      :sessions="sessions"
      :active-chat-id="activeChatId"
      :is-streaming="isStreaming"
      @back="backHome"
      @create-session="createSession"
      @select-session="selectSession"
      @delete-session="deleteSession"
    />

    <section class="conversation-panel">
      <header class="chat-header">
        <div>
          <p>当前 ChatId</p>
          <strong>{{ activeChatId }}</strong>
        </div>
        <span :class="['status-pill', { live: isStreaming }]">
          {{ isStreaming ? '流式输出中' : '已就绪' }}
        </span>
      </header>

      <MessageList
        ref="messageListRef"
        :active-app="activeApp"
        :active-session="activeSession"
        :history-error="historyError"
        :is-streaming="isStreaming"
        @load-older-history="loadOlderHistory"
      />

      <p v-if="streamError" class="error-text">{{ streamError }}</p>

      <ChatComposer :placeholder="placeholder" :is-streaming="isStreaming" @send="sendMessage" />
    </section>
  </main>
</template>
