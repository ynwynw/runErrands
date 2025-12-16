export const menuList = [
  {
    roleFlag: "admin",
    name: "管理员",
    backMenu: [
      {
        name: "首页",
        path: "/home",
        icon: "HomeFilled",
        tableName: "",
        buttons: [],
      },
      {
        name: "数据统计",
        path: "/chart",
        icon: "TrendCharts",
        tableName: "person",
        buttons: [],
      },
      {
        name: "个人信息",
        path: "/person",
        icon: "UserFilled",
        tableName: "person",
        buttons: [],
      },
      {
        name: "系统管理",
        path: "/system",
        icon: "Setting",
        children: [
          {
            name: "用户管理",
            path: "/user",
            tableName: "user",
            buttons: ["新增", "编辑", "删除"],
          },
          {
            name: "角色管理",
            path: "/role",
            tableName: "role",
            buttons: ["新增", "编辑", "删除"],
          },
          {
            name: "公告管理",
            path: "/notice",
            tableName: "notice",
            buttons: ["新增", "编辑", "删除"],
          },
          {
            name: "轮播图管理",
            path: "/banner",
            tableName: "banner",
            buttons: ["新增", "编辑", "删除"],
          },
        ],
      },
      {
        name: "信息管理",
        path: "/info",
        icon: "Tickets",
        children: [
          {
            name: "订单管理",
            path: "/orders",
            tableName: "orders",
            buttons: ["新增", "编辑", "删除"],
          },
          {
            name: "地址管理",
            path: "/address",
            tableName: "address",
            buttons: ["新增", "编辑", "删除"],
          },
          {
            name: "骑手认证",
            path: "/certification",
            tableName: "certification",
            buttons: ["新增", "编辑", "删除", "审核"],
          },
          {
            name: "收支管理",
            path: "/record",
            tableName: "records",
            buttons: ["新增", "编辑", "删除"],
          },
          {
            name: "评论管理",
            path: "/comment",
            tableName: "comment",
            buttons: ["删除"],
          },
        ],
      },
    ],
  },
];
