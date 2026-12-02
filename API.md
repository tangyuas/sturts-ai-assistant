# 知序 API 手册

基础地址：

```text
http://localhost:8080/learning-assistant
```

所有业务接口统一返回 JSON 信封：

```json
{ "ok": true, "data": {} }
```

失败时：

```json
{ "ok": false, "code": "BAD_REQUEST", "error": "先写下你想学的问题吧。" }
```

HTTP 状态码与 `code`：

| HTTP | `code` | 场景 |
|---|---|---|
| 400 | `BAD_REQUEST` | 参数缺失、JSON 格式错误、长度/范围不合法 |
| 404 | `NOT_FOUND` | 会话或测验不存在/已过期 |
| 500 | `INTERNAL_ERROR` | 未预期异常 |
| 503 | `AI_UNAVAILABLE` | 预留：AI 不可用且无法降级 |

---

## GET /api/health

服务健康检查。

```json
{
  "ok": true,
  "data": {
    "status": "ok",
    "service": "知序 · AI 学习工作室",
    "time": "2026-12-01T17:47:24.833+08:00",
    "ai": {
      "mode": "demo",
      "model": "本地演示引擎",
      "provider": "demo",
      "label": "本地演示模式"
    }
  }
}
```

`mode` 为 `demo` 或 `live`。

---

## GET /api/bootstrap

首页初始化数据，等价于 `dashboard` + 最近会话 + AI 状态。

```json
{
  "ok": true,
  "data": {
    "stats": {
      "streakDays": 0,
      "todayMinutes": 0,
      "weekMinutes": 0,
      "totalMinutes": 0,
      "sessions": 0,
      "quizAccuracy": 0,
      "quizCorrect": 0,
      "quizTotal": 0,
      "topicsTracked": 0,
      "planCount": 0
    },
    "weekly": [
      { "date": "2026-11-26", "label": "周三", "minutes": 0, "today": false }
    ],
    "topics": [],
    "activity": [],
    "plans": [],
    "sessions": [],
    "ai": { "mode": "demo", "model": "本地演示引擎", "provider": "demo", "label": "本地演示模式" },
    "generatedAt": "2026-12-01T17:47:24.833+08:00"
  }
}
```

---

## POST /api/chat

请求：

```json
{
  "sessionId": "可省略；省略时新建会话",
  "mode": "tutor",
  "message": "我想理解 Java 的 HashMap 扩容机制"
}
```

- `mode`：`tutor` / `explain` / `plan` / `quiz`，非法值回退 `tutor`。
- `message`：必填，最长 4000 字。

响应：

```json
{
  "ok": true,
  "data": {
    "sessionId": "81fb2ef8-1c3e-43ad-8076-0d1ef8536144",
    "sessionTitle": "我想理解 Java 的 HashMap 扩容机制",
    "mode": "tutor",
    "reply": "先不急着背定义。……",
    "followUps": ["用一个生活类比解释", "给我一个最小例子", "我试着复述，你来纠错"],
    "degraded": false,
    "createdAt": 1764575244833,
    "createdAtIso": "2026-12-01T17:47:24.833+08:00"
  }
}
```

`degraded=true` 表示本次回答由本地演示内容兜底。

---

## GET /api/history?sessionId=

响应：

```json
{
  "ok": true,
  "data": {
    "id": "81fb2ef8-1c3e-43ad-8076-0d1ef8536144",
    "title": "我想理解 Java 的 HashMap 扩容机制",
    "mode": "tutor",
    "createdAt": 1764575244833,
    "updatedAt": 1764575244833,
    "messages": [
      {
        "id": 1,
        "role": "user",
        "content": "我想理解 Java 的 HashMap 扩容机制",
        "createdAt": 1764575244833,
        "createdAtIso": "2026-12-01T17:47:24.833+08:00"
      }
    ]
  }
}
```

---

## POST /api/plan

请求：

```json
{
  "goal": "掌握 Java 并发编程",
  "level": "intermediate",
  "weeklyHours": 6,
  "weeks": 4
}
```

- `weeklyHours`：1–40，默认 6。
- `weeks`：1–12，默认 4。
- `level`：`beginner` / `basic` / `intermediate` / `advanced`。

响应 `data`：

```json
{
  "id": "uuid",
  "goal": "掌握 Java 并发编程",
  "level": "intermediate",
  "weeklyHours": 6,
  "weeks": 4,
  "overview": "用 4 周、每周 6 小时……",
  "milestones": [
    {
      "week": 1,
      "title": "第 1 周 · 搭好全局地图",
      "focus": "扫清术语，画出知识地图……",
      "outcomes": ["……"],
      "practice": ["……"]
    }
  ],
  "tips": ["……"],
  "source": "demo",
  "createdAt": 1764575244833,
  "createdAtIso": "2026-12-01T17:47:24.833+08:00"
}
```

`source` 为 `demo` 或 `ai`。

---

## GET /api/plans?limit=

返回最近学习路线数组，`limit` 默认 5、范围 1–20。

---

## POST /api/quiz

请求：

```json
{
  "topic": "Java",
  "difficulty": "medium",
  "count": 3
}
```

- `count`：3–6，默认 5。
- `difficulty`：`easy` / `medium` / `hard`。

响应 `data`：

```json
{
  "id": "quiz-uuid",
  "topic": "Java",
  "difficulty": "medium",
  "count": 3,
  "questions": [
    {
      "index": 0,
      "question": "在 Java 中，ArrayList 按下标随机访问元素的时间复杂度通常是？",
      "options": ["O(1)", "O(log n)", "O(n)", "O(n log n)"]
    }
  ],
  "createdAt": 1764575244833,
  "createdAtIso": "2026-12-01T17:47:24.833+08:00"
}
```

**注意**：下发给前端的题目不包含 `answerIndex` / `explanation`，答案只存在服务端 `quiz_set` 中。

---

## POST /api/quiz/grade

请求：

```json
{
  "quizId": "quiz-uuid",
  "answers": [0, 1, 2]
}
```

响应 `data`：

```json
{
  "id": "attempt-uuid",
  "topic": "Java",
  "difficulty": "medium",
  "total": 3,
  "correct": 3,
  "score": 100,
  "reviews": [
    {
      "index": 0,
      "question": "……",
      "options": ["……"],
      "selectedIndex": 0,
      "correctIndex": 0,
      "correct": true,
      "explanation": "……"
    }
  ],
  "createdAt": 1764575244833,
  "createdAtIso": "2026-12-01T17:47:24.833+08:00"
}
```

未作答或越界的 `selectedIndex` 记为 `-1`。

---

## GET /api/dashboard

返回学习统计：`stats`、`weekly`、`topics`、`activity`、`plans`，字段同 `bootstrap` 中对应部分。

---

## 调用示例（PowerShell）

```powershell
$base = "http://localhost:8080/learning-assistant"

$body = @{
  mode = "tutor"
  message = "我想理解 Java 的 HashMap 扩容机制"
} | ConvertTo-Json

$chat = Invoke-RestMethod -Method Post -Uri "$base/api/chat" `
  -ContentType "application/json; charset=utf-8" `
  -Body ([Text.Encoding]::UTF8.GetBytes($body))

$chat.data.sessionId
$chat.data.reply
```

## 调用示例（curl）

```bash
curl -s http://localhost:8080/learning-assistant/api/health

curl -s -X POST http://localhost:8080/learning-assistant/api/chat \
  -H 'Content-Type: application/json; charset=utf-8' \
  -d '{"mode":"tutor","message":"我想理解 Java 的 HashMap 扩容机制"}'
```
