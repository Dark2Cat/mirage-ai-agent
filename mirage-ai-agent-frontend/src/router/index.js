import { createRouter, createWebHistory } from 'vue-router';

const routes = [
  {
    path: '/',
    name: 'home',
    component: () => import('../views/HomeView.vue'),
    meta: {
      title: 'Mirage AI Agent'
    }
  },
  {
    path: '/chat/:appKey',
    name: 'chat',
    component: () => import('../views/ChatView.vue'),
    meta: {
      title: 'Mirage AI Agent - Chat'
    }
  },
  {
    path: '/:pathMatch(.*)*',
    redirect: '/'
  }
];

const router = createRouter({
  history: createWebHistory(),
  routes
});

router.beforeEach((to) => {
  document.title = to.meta.title || 'Mirage AI Agent';
});

export default router;
