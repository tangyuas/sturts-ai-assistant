# 知序 · AI 学习工作室

这是一个用 **Apache Struts 2** 构建的 Web AI 学习助手。

完整说明请见 [README.md](README.md)。

## 最快启动

```powershell
.\mvnw.cmd spring-boot:run
```

打开 <http://localhost:8080>。

没有配置 `AI_API_KEY` 时会自动进入本地演示模式，所有页面和接口都可以直接体验。

## 接入真实模型

```powershell
$env:AI_BASE_URL="https://api.openai.com/v1"
$env:AI_API_KEY="sk-..."
$env:AI_MODEL="gpt-4o-mini"
.\mvnw.cmd spring-boot:run
```

## 测试

```powershell
.\mvnw.cmd test
```
