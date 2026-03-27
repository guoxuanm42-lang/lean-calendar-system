# 精益日历系统接口文档

## 1. 基础信息
- 基础路径：/api
- 响应格式：JSON
- 鉴权说明（MVP）：默认不做登录校验；写接口允许通过请求体传入 creatorId/receiverId
- 字段命名：接口层统一使用 camelCase；数据库字段使用 snake_case
- 日期格式：date 使用 YYYY-MM-DD；datetime 使用 YYYY-MM-DD HH:mm:ss（示例）
- 页面托管方式：Spring Boot 静态资源（resources/static/lean-calendar.html）
- 部门映射：参考 HTML 的 dept code 固定映射为 deptId（production=1, quality=2, logistics=3, engineering=4, admin=5）
- 静态页访问地址：http://localhost:8101/api/lean-calendar.html

## 2. 通用响应结构
- 以下接口示例默认展示 data 字段，完整响应均由统一返回结构包装
```json
{
  "code": 0,
  "data": {},
  "message": "ok"
}
```

## 2.1 业务枚举
- 活动类型 type：training / kaizen / audit / project
- 优先级 priority：high / medium / low
- 状态 status：planned / ongoing / review / completed
- 通知已读 isRead：0（未读）/ 1（已读）

## 2.2 错误码约定
- 0：成功
- 40000：请求参数错误
- 40100：未登录
- 40101：无权限
- 40300：禁止访问
- 40400：请求数据不存在
- 50000：系统内部异常
- 50001：操作失败

## 3. 活动接口
### 3.1 查询活动列表
- 方法：GET
- 路径：/events
- 参数：
  - month（必填，YYYY-MM）
  - deptId（可选）
  - type（可选：training/kaizen/audit/project）
  - status（可选：planned/ongoing/review/completed）
  - priority（可选：high/medium/low）
- 返回 data：
```json
[
  {
    "id": 1,
    "title": "5S现场管理培训",
    "type": "training",
    "deptId": 1,
    "startDate": "2026-03-10",
    "endDate": "2026-03-10",
    "priority": "high",
    "status": "planned",
    "description": "面向生产一线",
    "creatorId": 1001
  }
]
```

### 3.2 新增活动
- 方法：POST
- 路径：/events
- 请求体：
```json
{
  "title": "生产线平衡改善",
  "type": "kaizen",
  "deptId": 1,
  "startDate": "2026-03-18",
  "endDate": "2026-03-20",
  "priority": "medium",
  "status": "planned",
  "description": "节拍优化与工序平衡",
  "creatorId": 1001
}
```
- 返回 data：
```json
123
```

### 3.3 导出活动明细（Excel）
- 方法：GET
- 路径：/events/export
- 用途：导出“用户当前看到/筛选出来”的活动明细清单，用于线下汇总、归档、流转审批。
- 统计口径：
  - 时间范围：由前端根据当前日历模式计算后传入
    - 月视图：当月 1 日 ～ 当月月末
    - 周视图：当周 7 天（周日～周六；如后续改为周一为首日，则按周一～周日）
  - 筛选条件：跟随页面筛选（部门、类型；如后续增加状态/优先级筛选，同步传入）
  - 时间交集规则：活动与时间范围存在交集则计入（用于处理跨天/跨周活动）
    - startDate ≤ rangeEnd 且（endDate 为空或 endDate ≥ rangeStart）
- 参数：
  - rangeStart（必填，YYYY-MM-DD）
  - rangeEnd（必填，YYYY-MM-DD）
  - deptId（可选）
  - type（可选：training/kaizen/audit/project）
  - status（可选：planned/ongoing/review/completed）
  - priority（可选：high/medium/low）
- 响应：
  - Content-Type：application/vnd.openxmlformats-officedocument.spreadsheetml.sheet
  - Content-Disposition：attachment; filename="精益日历_活动明细_YYYY-MM.xlsx"（示例）
  - 文件内容：Excel（.xlsx）
- Excel 字段（建议列顺序）：
  - 活动ID、标题、类型、部门、开始日期、结束日期、优先级、状态
  - 描述、参与人员（用逗号拼接，如“张三,李四”）
  - 创建人ID（MVP 可选）
- 说明：
  - MVP：后端实时生成 Excel 并直接下载到用户电脑，不在服务器持久化文件；如需留痕/审计，可后续扩展为“生成后上传对象存储并记录导出历史”。

## 4. 统计接口
### 4.0 统计口径（顶部卡片）
- 统计范围：仅统计未删除活动（is_delete=0）
- 时间范围：跟随页面当前日历模式
  - 月视图：当月 1 日 ～ 当月月末
  - 周视图：当周 7 天（周日～周六；如后续改为周一为首日，则按周一～周日）
- 筛选条件：跟随页面筛选（部门、类型等）
- 时间交集规则：活动与时间范围存在交集则计入（用于处理跨天/跨周活动）
  - startDate ≤ rangeEnd 且（endDate 为空或 endDate ≥ rangeStart）

卡片指标建议口径：
- 本期活动总数：按交集规则计数（去重按 event.id）
- 类型卡片（培训/改善/审核/项目）主数字：该 type 的活动数量（按交集规则）
- 类型卡片副文案（如“X 个正在进行”）：该 type 且 status=ongoing 的数量（按交集规则）
- 参与部门：distinct deptId 数量（按交集规则）

说明：
- 同比/环比展示（如“较上月增长 12%”）当前由前端固定数据展示，不属于接口返回范围。

### 4.1 获取月度统计
- 方法：GET
- 路径：/events/stats
- 参数：
  - month（必填，YYYY-MM）
- 返回 data：
```json
{
  "total": 24,
  "trainingCount": 8,
  "kaizenCount": 12,
  "auditCount": 2,
  "projectCount": 2,
  "deptCount": 6
}
```

## 5. 看板接口
### 5.1 获取看板数据
- 方法：GET
- 路径：/kanban
- 参数：
  - month（必填，YYYY-MM）
- 返回 data：
```json
{
  "planned": [],
  "ongoing": [],
  "review": [],
  "completed": []
}
```

## 6. 时间轴接口
### 6.1 获取时间轴数据
- 方法：GET
- 路径：/timeline
- 参数：
  - month（必填，YYYY-MM）
- 返回 data：
```json
[
  {
    "date": "2026-03-10",
    "events": [
      {
        "id": 1,
        "title": "5S现场管理培训",
        "type": "training",
        "priority": "high"
      }
    ]
  }
]
```

## 7. 通知接口
### 7.0 设计说明（通知 CRUD，暂不涉及角色）
- 目标：实现通知的增删改查，并让通知进入右上角通知中心展示。
- 权限说明（MVP）：暂不做登录与角色权限校验；写接口允许通过请求体传入 senderId / receiverIds。
- 数据模型（建议在 Ethan_notification 基础上扩展）：
  - noticeId：同一次发布的分组 id（管理员“修改/撤回”按 noticeId 批量作用）
  - senderId：发布人（管理员）
  - publishTime：发布时间（立即发布=now）
  - readTime：已读时间（可选）
- 接收范围（MVP）：全员 / 指定用户
  - receiverIds 为空：视为全员，后端按用户表生成每个用户一条通知记录
  - receiverIds 非空：仅为指定用户生成通知记录

### 7.1 查询通知列表
- 方法：GET
- 路径：/notifications
- 参数：
  - receiverId（建议必填）
  - isRead（可选：0/1）
- 返回 data：
```json
[
  {
    "id": 1,
    "noticeId": 10001,
    "title": "培训提醒",
    "content": "明天上午9:00有5S现场管理培训",
    "type": "training",
    "eventId": 1,
    "receiverId": 1001,
    "senderId": 9001,
    "isRead": 0,
    "publishTime": "2026-03-09 09:00:00",
    "readTime": "2026-03-09 10:00:00",
    "createTime": "2026-03-09 09:00:00"
  }
]
```

### 7.2 标记已读
- 方法：POST
- 路径：/notifications/read
- 请求体：
```json
{
  "notificationId": 1
}
```
- 返回 data：
```json
true
```

### 7.3 未读数量
- 方法：GET
- 路径：/notifications/unread/count
- 参数：
  - receiverId（必填）
- 返回 data：
```json
3
```

### 7.4 管理员发布通知（生成通知中心可见记录）
- 方法：POST
- 路径：/notifications
- 请求体：
```json
{
  "title": "系统公告",
  "content": "本周五下午进行系统升级，请提前保存数据。",
  "type": "notice",
  "eventId": 1,
  "senderId": 9001,
  "receiverIds": [1001, 1002],
  "publishTime": "2026-03-09 09:00:00"
}
```
- 说明：
  - receiverIds 为空时视为全员发布（后端生成全员通知记录）
  - publishTime 不传或为当前时间即“立即发布”
- 返回 data：
```json
{
  "noticeId": 10001,
  "totalReceivers": 2
}
```

### 7.5 管理员修改通知（按 noticeId 批量生效）
- 方法：POST
- 路径：/notifications/update
- 请求体：
```json
{
  "noticeId": 10001,
  "title": "系统公告（更新）",
  "content": "升级时间调整为本周五 18:00。",
  "type": "notice",
  "eventId": 1,
  "publishTime": "2026-03-09 09:00:00"
}
```
- 返回 data：
```json
true
```

### 7.6 管理员撤回/删除通知（按 noticeId 批量逻辑删除）
- 方法：POST
- 路径：/notifications/delete
- 请求体：
```json
{
  "noticeId": 10001
}
```
- 返回 data：
```json
true
```

## 8. 组织与用户
### 8.1 查询部门列表
- 方法：GET
- 路径：/departments
- 返回 data：
```json
[
  { "id": 1, "name": "生产制造部", "parentId": 0 },
  { "id": 2, "name": "质量管理部", "parentId": 0 }
]
```

### 8.2 查询用户列表
- 方法：GET
- 路径：/users
- 参数：
  - deptId（可选）
  - status（可选）
- 返回 data：
```json
[
  { "id": 1001, "username": "admin", "realName": "管理员", "deptId": 1, "status": 1 }
]
```
