# 书架 Web 版

一个用 Spring Boot + MySQL 做的图书管理后端，带一个原生 HTML 的单页界面。
从 JDBC 控制台版一步步改造而来。

## 功能
- 图书 CRUD（新增 / 查询 / 修改 / 删除）
- 分页（page/size，默认每页 10 条，上限 100）
- 关键词搜索 + 类型筛选（可组合）
- 参数校验（@Valid，非法输入返回 400）
- 统一异常处理（400 / 404 / 409 / 500）

## 技术栈
Java 21 · Spring Boot 3.3 · Spring JDBC (JdbcTemplate) · MySQL 8 · 原生 HTML/JS

## 怎么跑起来
1. 建库建表（见 `sql/schema.sql`）
2. 改 `src/main/resources/application.properties` 里的数据库账号密码
3. `mvn spring-boot:run`
4. 浏览器打开 http://localhost:8080/index.html

## API
| 方法 | 路径 | 说明 |
|---|---|---|
| GET | /books?type=&keyword=&page=1&size=10 | 分页 + 搜索 |
| GET | /books/{id} | 查一本 |
| POST | /books | 新增 |
| PUT | /books/{id} | 全量更新 |
| DELETE | /books/{id} | 删除（有关联作者时 409）|

## 踩过的坑
- `UPDATE` 里 WHERE 用 id 但漏了 `price` 的占位符 → 更新"成功"但价格没变
- `PUT` 返回 200 却返回请求体而不是数据库实际状态 → 客户端看到的和库里的不一致
- 外键冲突时不能直接删图书 → 转成 409 而不是 500
- 分页参数 size 不设上限，`size=999999` 能一次拖垮数据库
