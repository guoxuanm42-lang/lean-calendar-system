# 精益日历系统（LCI）

## 项目简介
精益日历系统用于统一管理精益活动，提供日历、看板与时间轴三种视图，并支持通知中心、部门筛选与统计展示。项目以 Lean Calendar HTML 为视觉与交互基准，后端基于 Spring Boot 提供 REST 接口，前端以静态页面方式托管在后端工程中。
<img width="1920" height="929" alt="image" src="https://github.com/user-attachments/assets/da95013e-f3a7-48e0-95fc-0ca719e9504e" />
<img width="1914" height="925" alt="image" src="https://github.com/user-attachments/assets/b13f8414-8fd6-426d-84ff-f2daf64c8663" />
<img width="1915" height="903" alt="image" src="https://github.com/user-attachments/assets/b96b2964-333b-46e8-a434-f1c8aac0f4c4" />
<img width="1915" height="962" alt="image" src="https://github.com/user-attachments/assets/fc60a920-cdce-413d-b929-6fd9c0dbec69" />
<img width="1920" height="817" alt="image" src="https://github.com/user-attachments/assets/994f6972-ef7f-4705-9c3b-5426e765d110" />



## 目标与范围
- MVP 必做：活动管理、三种视图、统计卡片、通知中心、部门筛选、基础权限与操作日志
- 可选迭代：审批流、导出、多组织/多租户

## 技术栈
- 后端：Spring Boot 2.7.x、MyBatis Plus、MySQL
- 前端：Lean Calendar HTML 静态页面（Spring Boot 资源托管）
- 接口：REST JSON

## 运行方式
- 页面托管：springboot-init-master/src/main/resources/static/lean-calendar.html
- 访问地址：http://localhost:8101/api/lean-calendar.html
- 接口基础路径：/api

## 数据模型（核心）
- Ethan_event：活动核心数据（type/priority/status 枚举）
- Ethan_notification：通知数据（支持通知中心展示）
- Ethan_department / Ethan_user / Ethan_role / Ethan_user_role：组织与权限
- Ethan_operation_log：操作日志

## 接口概览
- 活动：GET /api/events，POST /api/events，GET /api/events/export
- 统计：GET /api/events/stats
- 看板：GET /api/kanban
- 时间轴：GET /api/timeline
- 通知：GET /api/notifications，POST /api/notifications/read

## 数据与映射约定
- 表名统一 Ethan_ 前缀
- 数据库字段使用下划线，后端实体使用显式映射
- 部门 code ↔ id 固定映射：
  - production=1，quality=2，logistics=3，engineering=4，admin=5

## 初始化与安全提示
- 初始化数据脚本：springboot-init-master/sql/create_lean_calendar_seed.sql
- 默认管理员账号仅用于开发联调，生产环境需移除或修改默认密码

## 文档入口
- 规格说明：spec.md
- 接口文档：api-doc.md
- 任务清单：tasks.md
- 交付检查：checklist.md
