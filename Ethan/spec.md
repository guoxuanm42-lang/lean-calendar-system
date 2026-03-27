# 精益日历系统 /spec

## 1. 目标
- 将 Lean Calendar HTML 页面落地为可运行的前后端项目
- 后端基于 springboot-init-master
- 前端基于 yupi-antd-frontend-init-master
- 数据以 Ethan_ 前缀数据库表为唯一来源

## 2. 范围与优先级
### 2.1 必做（MVP）
- 活动管理：新增、查询、筛选（部门/类型/状态/优先级）
- 三种视图：日历视图、看板视图、时间轴视图
- 统计卡片：本月活动总数、按类型统计、部门统计
- 通知中心：通知列表展示与已读状态
- 组织结构：部门可用于筛选
- 权限基础：用户、角色、用户角色
- 操作日志：关键操作记录

### 2.2 可选（后续）
- 审批流
- 导出
- 多组织/多租户

## 3. 技术栈
- 后端：Spring Boot 2.7.x + MyBatis Plus + MySQL
- 前端：Umi + Ant Design + 自定义页面结构
- 接口规范：REST JSON

## 3.1 开发约定
### 3.1.1 字段映射
- 数据库字段使用下划线命名（例如 start_date、is_delete）
- 后端实体使用驼峰命名（例如 startDate、isDelete）
- 后端采用显式映射方式：对所有下划线字段使用 MyBatis Plus 的字段映射注解进行绑定
- 不修改全局 map-underscore-to-camel-case 配置，避免影响模板已有模块

### 3.1.2 主键策略
- Ethan_ 系列表使用数据库自增主键（auto_increment）
- 后端实体主键策略与数据库一致，使用 MyBatis Plus 的 AUTO 方式

### 3.1.3 软删除
- 统一使用 is_delete（tinyint）作为逻辑删除字段
- 业务查询默认只返回 is_delete = 0 数据
- 后端实体字段 isDelete 必须显式映射到 is_delete，否则逻辑删除不生效

### 3.1.4 日期与时间
- start_date / end_date：date（仅日期，不含时间）
- create_time / update_time / join_time：datetime（服务器本地时间）

## 3.2 运行方式（选 A：Spring Boot 静态资源）
- 将 Lean Calendar HTML.HTML 作为静态页面托管到 Spring Boot
  - 放置位置：springboot-init-master/src/main/resources/static/
  - 建议文件名：lean-calendar.html（内容与参考 HTML 完全一致，仅改动 <script> 数据源）
  - 访问方式：启动后端后，通过 http://localhost:8101/api/lean-calendar.html 访问页面
- 前后端同工程运行
  - 页面与接口同域，默认不需要额外跨域配置
  - 页面内 fetch 直接请求 /api 下的接口

## 4. 数据模型
### 4.1 表名规范
- 全部表名采用 Ethan_ 前缀

### 4.2 核心表
#### Ethan_event
- 活动核心表，页面 events 数据来源

字段与约束
- id bigint PK
- title varchar(200) not null
- type varchar(50) not null（training/kaizen/audit/project）
- dept_id bigint
- start_date date not null
- end_date date
- priority varchar(20) not null（high/medium/low）
- status varchar(20) not null（planned/ongoing/review/completed）
- description text
- creator_id bigint
- create_time datetime
- update_time datetime
- is_delete tinyint

#### Ethan_event_participant
- 活动参与人员表

字段与约束
- id bigint PK
- event_id bigint not null
- user_id bigint not null
- join_time datetime
- create_time datetime
- update_time datetime
- is_delete tinyint

#### Ethan_notification
- 通知表

字段与约束
- id bigint PK
- title varchar(200) not null
- content text not null
- type varchar(50) not null（training/audit/project/other）
- event_id bigint
- receiver_id bigint
- is_read tinyint default 0
- create_time datetime
- update_time datetime
- is_delete tinyint

### 4.3 组织与权限
#### Ethan_department
- id, name, parent_id, leader_id, create_time, update_time, is_delete

#### Ethan_user
- id, username, password, real_name, dept_id, role_id, avatar, status, create_time, update_time, is_delete

#### Ethan_role
- id, role_name, role_code, create_time, update_time, is_delete

#### Ethan_user_role
- id, user_id, role_id, create_time, update_time, is_delete

### 4.4 运维
#### Ethan_operation_log
- id, user_id, operation, method, ip, create_time, update_time, is_delete

## 5. 接口规格
### 5.1 活动
- GET /api/events
  - 参数：month=YYYY-MM, deptId, type, status, priority
  - 返回：活动数组

- POST /api/events
  - 参数：title, type, deptId, startDate, endDate, priority, status, description
  - 返回：新活动 id

### 5.2 统计
- GET /api/events/stats
  - 参数：month=YYYY-MM
  - 返回：total, trainingCount, kaizenCount, auditCount, projectCount, deptCount

### 5.3 看板
- GET /api/kanban
  - 参数：month=YYYY-MM
  - 返回：planned, ongoing, review, completed 四列活动数组

### 5.4 时间轴
- GET /api/timeline
  - 参数：month=YYYY-MM
  - 返回：按日期分组且按日期升序的列表

### 5.5 通知
- GET /api/notifications
  - 参数：receiverId, isRead
  - 返回：通知数组

- POST /api/notifications/read
  - 参数：notificationId
  - 返回：更新结果

### 5.6 鉴权与操作日志
- MVP 阶段默认不接入登录态校验
  - 写接口允许通过请求体传入 creatorId/receiverId 进行归属标记
  - 后续接入登录后，creatorId/receiverId 由后端从登录态获取并忽略前端传参
- 需要记录操作日志的行为（MVP）
  - 创建活动
  - 删除活动（后续接口提供时）
  - 标记通知已读

## 6. 初始化数据
- 部门：初始化 5 个部门（生产制造部、质量管理部、供应链物流、工程技术部、行政人事部）
- 部门固定映射（用于与参考 HTML 的 dept code 对齐）
  - production → deptId=1
  - quality → deptId=2
  - logistics → deptId=3
  - engineering → deptId=4
  - admin → deptId=5
- 约束：部门 id 必须固定不变，否则参考 HTML 的 dept code 映射会失效
- 角色：初始化 ADMIN、MANAGER、USER 三种角色
- 用户：初始化管理员账号（可选，用于联调）
- 初始化 SQL：执行 springboot-init-master/sql/create_lean_calendar_seed.sql
  - 仅用于开发联调，生产环境必须移除或修改管理员默认密码

## 7. 错误处理与校验规则
- month 参数必须符合 YYYY-MM
- type / status / priority 必须在枚举范围内
- startDate 必填；endDate 可为空，若不为空需满足 startDate <= endDate
- deptId / receiverId / creatorId 为外键语义字段，MVP 阶段允许不存在（便于联调），后续可升级为强校验

## 8. 前端页面映射
- 统计卡片：/api/events/stats
- 日历视图：/api/events
- 看板视图：/api/kanban
- 时间轴视图：/api/timeline
- 通知中心：/api/notifications
- 新建活动：/api/events

## 9. 验收标准
- 页面视觉结构与 Lean Calendar HTML 一致
- 可新增活动并在日历、看板、时间轴同步展示
- 筛选项可用，数据从后端实时获取
- 通知中心可显示数据并支持已读
