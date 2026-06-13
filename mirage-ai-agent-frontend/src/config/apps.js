import { API_BASE_URL } from './api';

export const apps = {
  love: {
    key: 'love',
    title: '智能伴侣小九',
    subtitle: '温馨聊天室',
    intro: '把日常、情绪和灵感慢慢说给小九听。',
    routeLabel: '进入小九',
    storageKey: 'mirage-love-sessions',
    theme: 'warm',
    endpoint: '/ai/little_nine/chat/sse',
    buildUrl(message, chatId) {
      const params = new URLSearchParams({ message, chatId });
      return `${API_BASE_URL}${this.endpoint}?${params.toString()}`;
    }
  },
  manus: {
    key: 'manus',
    title: 'AI超级智能体',
    subtitle: '未来科技风',
    intro: '面向复杂任务的智能执行、规划与连续推理。',
    routeLabel: '启动智能体',
    storageKey: 'mirage-manus-sessions',
    theme: 'future',
    endpoint: '/ai/manus/chat',
    buildUrl(message) {
      const params = new URLSearchParams({ prompt: message });
      return `${API_BASE_URL}${this.endpoint}?${params.toString()}`;
    }
  }
};

export const appList = Object.values(apps);
