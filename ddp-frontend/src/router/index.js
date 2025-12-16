import { createRouter, createWebHistory } from "vue-router";

const routes = [
  {
    path: "/",
    name: "Layout",
    redirect: "/home",
    component: () => import("../layouts/index.vue"),
    meta: {
      title: "入口",
    },
    children: [
      {
        path: "/home",
        name: "Home",
        component: () => import("@/views/home/home.vue"),
        meta: {
          title: "首页",
        },
      },
      {
        path: "/chart",
        name: "Chart",
        component: () => import("@/views/chart-page.vue"),
        meta: {
          title: "数据统计",
        },
      },
      {
        path: "/user",
        name: "User",
        component: () => import("@/views/system/user.vue"),
        meta: {
          title: "用户管理",
        },
      },
      {
        path: "/notice",
        name: "Notice",
        component: () => import("@/views/system/notice.vue"),
        meta: {
          title: "公告管理",
        },
      },
      {
        path: "/role",
        name: "Role",
        component: () => import("@/views/system/role.vue"),
        meta: {
          title: "角色管理",
        },
      },
      {
        path: "/person",
        name: "Person",
        component: () => import("@/views/person.vue"),
        meta: {
          title: "个人信息",
        },
      },
      {
        path: "/orders",
        name: "Orders",
        component: () => import("@/views/system/orders.vue"),
        meta: {
          title: "订单管理",
        },
      },
      {
        path: "/address",
        name: "Address",
        component: () => import("@/views/system/address.vue"),
        meta: {
          title: "地址管理",
        },
      },
      {
        path: "/certification",
        name: "certification",
        component: () => import("../views/system/certification.vue"),
        meta: { title: "骑手认证" },
      },
      {
        path: "/record",
        name: "Record",
        component: () => import("../views/system/record.vue"),
        meta: { title: "收支管理" },
      },
      {
        path: "/comment",
        name: "Comment",
        component: () => import("../views/system/comment.vue"),
        meta: { title: "评价管理" },
      },
      {
        path: "/banner",
        name: "Banner",
        component: () => import("../views/system/banner.vue"),
        meta: { title: "轮播图管理" },
      },
    ],
  },
  {
    path: "/login",
    name: "Login",
    component: () => import("../views/login.vue"),
    meta: {
      title: "登录",
    },
  },
  {
    path: "/:pathMatch(.*)*",
    name: "NotFound",
    component: () => import("../views/notFound.vue"),
    meta: {
      title: "404",
    },
  },
];

const router = createRouter({
  history: createWebHistory(),
  routes,
});

// 全局前置守卫
router.beforeEach((to, from, next) => {
  // 设置页面标题
  document.title = to.meta.title || "Vue App";
  next();
});

export default router;
