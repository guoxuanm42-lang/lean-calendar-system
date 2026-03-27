# 精益日历系统任务清单（三阶段）

## 阶段一：后端与数据库最小闭环（可提供可用接口）
### 1. 数据库
- 执行建表脚本 create_lean_calendar.sql（Ethan_ 前缀表）
- 补齐基础初始化数据
- 验证索引满足核心查询（按月、按部门、按状态、未读通知）
- 明确数据库连接与环境配置（dev/prod）

### 2. 后端基础能力
- 新增实体与映射（下划线字段显式映射）
  - EthanEvent、EthanEventParticipant、EthanNotification
  - EthanDepartment、EthanUser、EthanRole、EthanUserRole、EthanOperationLog
- 新增 Mapper 与 XML（以查询月度活动、通知列表为核心）
- 新增 Service 与实现类
  - 活动查询（按 month 聚合 start_date 范围）
  - 活动新增（校验枚举与日期范围）
  - 通知查询、标记已读
  - 部门列表查询
  - 操作日志写入（创建活动、标记已读）
- 新增 Controller 与接口（统一返回结构）
  - GET /events
  - POST /events
  - GET /events/stats
  - GET /kanban
  - GET /timeline
  - GET /notifications
  - POST /notifications/read
  - GET /departments

### 3. 后端自测与联调准备
- 用最小测试数据验证：新增活动后可查询到、统计正确、看板分组正确、时间轴分组正确
- 启动后端并确保跨域可用（前端开发联调）

## 阶段二：前端页面落地与核心功能联调（可用产品雏形）
### 1. 前端工程接入
- 新增“精益日历”路由与菜单入口
- 新增服务层 API（活动、统计、看板、时间轴、通知、部门）
- 配置代理或 baseURL 指向后端 /api

### 1.1 静态页落地（选 A）
- 将 Lean Calendar HTML.HTML 复制为 springboot-init-master/src/main/resources/static/lean-calendar.html
- 确认访问路径可用：http://localhost:8101/api/lean-calendar.html
- 只修改 <script> 的数据来源与少量适配，不修改 DOM/class/id/交互函数

### 2. 页面结构与交互（对齐 Lean Calendar HTML）
- UI 与页面逻辑完全以 Lean Calendar HTML.HTML 为准（单一真源）
  - 保持 DOM 结构、id、class（Tailwind）、图标库与脚本引入方式一致
  - 保持交互函数名与行为一致（toggleView / changeMonth / openModal / saveEvent / renderCalendar 等）
  - 保持前端内存数据结构一致（events、filters、currentView、currentDate 等）
  - 禁止为了“工程化”而拆分组件、重写样式、改交互流程（只允许做数据源替换与少量适配）
- 页面落地方式：A（已选）
  - 直接复用 Lean Calendar HTML.HTML 作为运行页面（静态资源方式）
  - 只允许改动 <script> 中的数据来源与少量适配
    - 将 events 静态数组替换为从后端接口拉取并映射为原 events 结构
    - 将部门下拉选项替换为从后端部门接口拉取并渲染为原 option 结构
    - 其余 DOM、class、id、函数名与交互流程保持不变
- 数据适配层（只做映射，不改 UI 逻辑）
  - 后端 Event DTO → 前端 events[] 结构：startDate/endDate → start/end（YYYY-MM-DD），deptId → dept（code）
  - 部门下拉与筛选：部门表 → 下拉选项，选择值仍保持 HTML 的 dept code
  - 时间轴接口：将后端返回映射为 { date, events: [] } 结构，保持 HTML 渲染函数不变
- 统计卡片“较上月/周”显示真实对比数，按涨跌着色（涨红、跌绿、持平灰）

### 3. 新建活动（核心闭环）
- 复用 HTML 的新建/编辑模态框与详情弹窗（eventModal/detailModal）
  - 允许扩展但不改变既有字段与交互顺序
  - 字段：title/type/dept/start/end/priority/status/description/participants
- 保存逻辑保持 saveEvent(event) 入口不变
  - 内部调用 POST /events（必要时做 dept code ↔ deptId 映射）
  - 保存成功后沿用原逻辑刷新：renderCalendar/renderKanban/renderTimeline/updateStats 与通知未读数

## 阶段三：增强与交付（可持续迭代）
### 1. 权限与账号（按需落地）
- 鉴权策略：先无登录（MVP 阶段所有接口默认可访问）
- 若接入登录
  - 用户登录与会话（沿用模板能力）
  - 角色权限：ADMIN/MANAGER/USER 的访问控制
  - 写接口从登录态获取 creatorId/receiverId

### 2. 数据质量与约束增强
- 关键字段强校验（deptId、creatorId、receiverId 的存在性）
- 必要唯一约束与数据清理策略
- 操作日志完善（新增、删除、修改、标记已读等）

### 3. 可用性与验收
- 完整流程验收：新增活动、筛选、视图切换、通知已读、统计更新
- 性能检查：按月查询与看板/时间轴聚合响应时间
- UI 细节对齐 Lean Calendar HTML（交互、样式、空态、加载态）
