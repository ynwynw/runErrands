## 本项目完整源码是收费的  接毕业设计和论文

### 作者微信：grapro666 QQ：3642795578 (支持部署调试、支持代做毕设)

### 接javaweb、python、小程序、H5、APP、各种管理系统、单片机、嵌入式等开发

### 选题+开题报告+任务书+程序定制+安装调试+论文+答辩ppt

**博客地址：
[https://blog.csdn.net/2303_76227485/article/details/155937739](https://blog.csdn.net/2303_76227485/article/details/155937739)**

**视频演示：
[https://www.bilibili.com/video/BV1hPmCBxEsa/](https://www.bilibili.com/video/BV1hPmCBxEsa/)**

**毕业设计所有选题地址：
[https://github.com/ynwynw/allProject](https://github.com/ynwynw/allProject)**

## 基于Java+Springboot+vue的校园跑腿小程序(源代码+数据库)
**项目编号：256**
## 一、系统介绍
本项目前后端分离，分为用户、骑手、管理员3种角色。
### 1、用户：
- 注册登录、个人信息管理、充值、提现
- 订单发布：发布跑腿需求，设置取货地址、送达地址、服务费用
- 订单管理：查看订单状态、订单历史、订单详情
- 评价系统：对骑手服务进行评价和反馈
- 地址管理：管理常用收货地址和发货地址
- 通知公告查看
### 2、骑手：
- 骑手认证：实名认证、资质审核、认证状态管理
- 订单接取：浏览可接订单、接单管理
- 订单处理：更新订单状态
- 收入管理：查看收入明细、申请提现
- 个人中心：个人信息管理、认证信息维护
- 接单排行榜：查看骑手接单排名和统计数据
### 3、管理员：
- 数据统计：用户数量、订单数量、交易金额等数据可视化
- 用户管理：用户信息管理、角色权限分配
- 订单管理：管理订单
- 骑手认证审核：审核骑手认证申请、管理认证状态
- 收支管理：平台收支记录、财务数据统计
- 系统配置：公告管理、轮播图管理
- 评价管理：用户评价管理
### 4、亮点：
1、后端技术特色

- Sa-Token权限认证：实现JWT令牌认证和权限控制
- MyBatis-Plus：简化数据库操作，提供代码生成器
- Knife4j接口文档：自动生成API文档，便于前后端协作
- 统一异常处理：全局异常捕获和统一响应格式
- 数据库连接池：使用HikariCP提供高性能数据库连接

2、前端技术特色

- Vue3 Composition API：使用最新的Vue3语法和特性
- Element Plus组件库：提供丰富的UI组件和交互体验
- ECharts数据可视化：实现数据统计图表展示
- Pinia状态管理：轻量级的状态管理解决方案
- Vite构建工具：快速的开发构建和热更新
## 二、所用技术
后端技术栈：
- Springboot3
- mybatisPlus
- Jwt
- Sa-Token
- Mysql
- Maven
- Swagger

前端技术栈：
- Vue3
- elementPlus
- echarts
- Pinia
- Vue-router
- axios

移动端应用：
- UniApp
- Vue3
- Pinia

## 三、环境介绍
基础环境 :IDEA/eclipse, JDK1.8, Mysql5.7及以上, Maven3.6, node14, navicat, 微信开发者工具

所有项目以及源代码本人均调试运行无问题 可支持远程调试运行

## 四、页面截图
### 1、用户：
![contents](./picture/picture1.png)
![contents](./picture/picture2.png)
![contents](./picture/picture3.png)
![contents](./picture/picture4.png)
![contents](./picture/picture5.png)
![contents](./picture/picture6.png)
![contents](./picture/picture7.png)
![contents](./picture/picture8.png)
![contents](./picture/picture9.png)
![contents](./picture/picture10.png)
![contents](./picture/picture11.png)
![contents](./picture/picture12.png)
![contents](./picture/picture13.png)
![contents](./picture/picture14.png)
![contents](./picture/picture15.png)
![contents](./picture/picture16.png)
### 2、骑手：
![contents](./picture/picture17.png)
![contents](./picture/picture18.png)
![contents](./picture/picture19.png)
![contents](./picture/picture20.png)
![contents](./picture/picture21.png)
![contents](./picture/picture22.png)
![contents](./picture/picture23.png)
### 3、管理员：
![contents](./picture/picture24.png)
![contents](./picture/picture25.png)
![contents](./picture/picture26.png)
![contents](./picture/picture27.png)
![contents](./picture/picture28.png)
![contents](./picture/picture29.png)
![contents](./picture/picture30.png)
![contents](./picture/picture31.png)
![contents](./picture/picture32.png)
![contents](./picture/picture33.png)
![contents](./picture/picture34.png)
![contents](./picture/picture35.png)
![contents](./picture/picture36.png)
![contents](./picture/picture37.png)

## 五、浏览地址
前台地址：小程序直接打开

- 用户账号密码：zhangsan/123456

- 骑手账号密码：lisi/123

后台地址：http://localhost:8088

- 管理员账户密码：admin/admin123

## 六、部署教程
1. 使用Navicat或者其它工具，在mysql中创建对应名称的数据库，并执行项目的sql文件

2. 使用IDEA/Eclipse导入ddp-backend项目，若为maven项目请选择maven，等待依赖下载完成

3. 修改application-dev.yml里面的数据库配置，src/main/java/com/example/backend/Application.java启动后端项目

4. vscode或idea打开ddp-frontend项目

5. 在编译器中打开terminal，执行npm install 依赖下载完成后执行 npm run serve,执行成功后会显示访问后台地址

6. vscode或idea打开ddp-uniapp项目

7. 在编译器中打开terminal，执行npm install 依赖下载完成后执行 npm run serve,执行成功后会显示访问前台地址

8. 微信小程序打开ddp-uniapp\dist\dev\mp-weixin项目，编译完就能看到页面了
