# 前端协作层

`docs/api/openapi.yaml` 是前后端唯一契约。前端不手写 API 类型。

## 一次性安装

```bash
npm install
```

## 日常使用

```bash
npm run api:gen    # 从契约生成 TS 类型 + fetch client（后端改契约后必跑）
npm run mock       # 起 mock 服务 http://localhost:4010，后端没写完也能联调
npm run typecheck  # 类型检查
```

生成物在 `src/api/generated/`，已纳入版本管理，**不要手改**。

## 协作时序

1. 后端改 Controller/DTO 注解（真相源），跑 `make api:gen` 生成并提交 `docs/api/openapi.yaml`。
2. 前端跑 `npm run api:gen`，拿到类型和 client，同时 `npm run mock` 起假后端并行开发。
3. 后端接口有变更就重新生成契约并提交；前端重新 `npm run api:gen` 同步类型。
4. CI 检查契约是否与后端代码一致（漂移门禁）+ 是否破坏前端（破坏性变更门禁），两者失败都会拦截。
