# 书架 Web 版

一个用 Spring Boot + MySQL 做的图书管理后端，配一个原生 HTML 单页界面。
从纯 JDBC 的控制台版一步步改造而来，覆盖了 CRUD、分页、搜索、参数校验、统一异常处理、分层重构。

## 功能

- 图书 CRUD：新增 / 查询 / 修改 / 删除
- 分页：`page` / `size`，默认每页 10 条，`size` 上限 100
- 关键词搜索 + 类型筛选，可组合
- 参数校验（`@Valid`），非法输入返回 400 并给出具体字段
- 统一异常处理：400 / 404 / 409 / 500
- 前端支持「每页 5 / 10 / 20 / 50 条」切换

## 技术栈

| | |
|---|---|
| 语言 | Java 17 |
| 框架 | Spring Boot 3.3.5（Web + JDBC） |
| 数据库 | MySQL 8（InnoDB，utf8mb4） |
| 构建 | Maven |
| 前端 | 原生 HTML / CSS / JavaScript，无框架 |

## 目录结构

```
src/main/java/com/bookshelf/
├── BookshelfApplication.java      启动类
├── controller/
│   ├── BookController.java        HTTP 入口，只做参数接收和响应包装
│   ├── BookRequest.java           新增/修改请求体（含校验注解）
│   └── HelloController.java       /hello 探活
├── service/
│   └── BookService.java           业务逻辑、分页参数兜底、抛业务异常
├── dao/
│   └── BookDao.java               JdbcTemplate 访问数据库
├── model/
│   ├── Book.java / PaperBook.java / EBook.java
│   ├── BookType.java              类型常量与中文映射
│   └── PageResult.java            分页响应包装
└── exception/
    ├── BookNotFoundException.java  404 业务异常
    └── GlobalExceptionHandler.java 统一异常 → HTTP 状态码

src/main/resources/
├── application.properties         端口与数据源
└── static/index.html              单页前端

sql/schema.sql                     建库建表 + 示例数据
```

## 怎么跑起来

1. 准备一个 MySQL 8 实例，执行建表脚本：

   ```powershell
   mysql -u root -p < sql/schema.sql
   ```

2. 修改 `src/main/resources/application.properties` 里的数据库账号密码。

3. 启动：

   ```powershell
   mvn spring-boot:run
   ```

   或者打包后独立运行：

   ```powershell
   mvn package
   java -jar target/bookshelf-web-0.0.1-SNAPSHOT.jar
   ```

4. 浏览器打开 <http://localhost:8080/index.html>

## API

| 方法 | 路径 | 说明 |
|---|---|---|
| GET | `/books?type=&keyword=&page=1&size=10` | 分页 + 搜索，返回 `{list, total, page, size, totalPages}` |
| GET | `/books/{id}` | 查一本，不存在 404 |
| POST | `/books` | 新增，成功 201，校验失败 400 |
| PUT | `/books/{id}` | 全量更新，返回数据库里的真实状态 |
| DELETE | `/books/{id}` | 删除，成功 204；不存在 404；有关联作者 409 |
| GET | `/hello` | 探活 |

错误响应统一为：

```json
{"code": 400, "message": "name: 书名不能为空", "path": "/books"}
```

## 设计取舍

- **分层**：Controller 只负责 HTTP，Service 返回数据或抛异常，DAO 只管 SQL。
- **PUT 是全量替换**：返回的是「写完之后从数据库读回来」的对象，
  而不是「你请求里的那个对象」—— 避免客户端看到 200 但实际值已被数据库精度/默认值改过。
- **分页 size 封顶 100**：防止 `size=999999` 一次拖垮数据库。
- **外键冲突转 409**：不删除有关联作者的图书，把 `DataIntegrityViolationException` 翻译成业务错误。
- **`total` 和列表用同一套筛选条件**：都走同一个 `appendConditions`，避免「第 2 页是空的但说共 110 条」。

## 踩过的坑

- `UPDATE` 里 `WHERE id = ?` 对了，但 `SET price = ?` 漏了占位符，更新「成功」但价格没变。
- `@RequestParam` 和 `@RequestBody` 只差一个词，前者读 query string，后者读 JSON body，写错就是 400。
- `findByType()` 声明了参数却没传，两个错误互相掩盖，编译能过，运行时才 500。
- `PUT` 返回 200 却返回请求体而不是数据库实际值 → 客户端看到的和库里的不一致，而且不报错。
- `204` 没有响应体，硬调 `res.json()` 会抛解析异常。
- 分页参数 `size` 不设上限，`size=999999` 能一次拖垮数据库。
