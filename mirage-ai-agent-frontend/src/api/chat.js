import axios from 'axios';
import { API_BASE_URL } from '../config/api';

export const request = axios.create({
  baseURL: API_BASE_URL,
  timeout: 30000
});

export function getChatHistory(chatId) {
  return request.get('/ai/chat/history', {
    params: { chatId }
  });
}

export function isDoneMessage(text) {
  return ['[DONE]', 'DONE', 'done', 'complete', '[complete]'].includes(String(text).trim());
}

function readJsonContent(value) {
  if (!value || typeof value !== 'object') return '';
  const content = value.content ?? value.text ?? value.message ?? value.data ?? value.result ?? value.output;
  return content === undefined || content === null ? '' : String(content);
}

export function normalizeStreamPayload(payload) {
  const text = String(payload || '');
  if (!text || isDoneMessage(text)) return '';

  try {
    const parsed = JSON.parse(text);
    return readJsonContent(parsed);
  } catch {
    return text;
  }
}

export function connectSSE(url, { onMessage, onDone, onError } = {}) {
  const eventSource = new EventSource(url);

  eventSource.onmessage = (event) => {
    const data = event.data;
    if (isDoneMessage(data)) {
      onDone?.();
      return;
    }

    const payload = normalizeStreamPayload(data);
    if (payload) {
      onMessage?.(payload);
    }
  };

  eventSource.onerror = (error) => {
    onError?.(error);
  };

  return eventSource;
}
