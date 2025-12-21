# Service 模块

## 📋 项目说明

Service 模块提供服务单管理功能，包括：
- 创建服务单 API
- 取消服务单 API

---

## ⚙️ 配置说明

### 数据库配置

在 `application.yaml` 中，数据库配置使用了环境变量：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/service?serverTimezone=Asia/Shanghai
    username: ${DB_USERNAME:root}
    password: ${DB_PASSWORD:123456}
```

**说明：**
- `${DB_USERNAME:root}` 表示使用环境变量 `DB_USERNAME`，如果没有设置则默认使用 `root`
- `${DB_PASSWORD:123456}` 表示使用环境变量 `DB_PASSWORD`，如果没有设置则默认使用 `123456`

### 设置环境变量（可选）

**Windows:**
```cmd
set DB_USERNAME=root
set DB_PASSWORD=你的密码
```

**Linux/Mac:**
```bash
export DB_USERNAME=root
export DB_PASSWORD=你的密码
```

**或者直接修改 `application.yaml` 中的默认值。**

---

## 🗄️ 数据库准备

### 步骤1：创建数据库

执行 `oomall/conf/mysql/sql/database.sql` 创建数据库和用户。

### 步骤2：创建表结构

执行 `create-service-order-table.sql` 创建 `service_order` 表：

```bash
mysql -u root -p你的密码 service < create-service-order-table.sql
```

### 步骤3：准备测试数据

执行 `reset-test-data.sql` 准备测试数据：

**Windows:**
```cmd
mysql -u root -p你的密码 service < reset-test-data.sql
```

**Linux/Mac:**
```bash
mysql -u root -p你的密码 service < reset-test-data.sql
```

---

## 🚀 运行项目

### 启动服务

```bash
mvn spring-boot:run
```

服务将在 `http://localhost:8083` 启动。

---

## 🧪 测试

### 使用 HTTP Client 测试

1. 在 Cursor/VS Code 中安装 **REST Client** 插件
2. 打开 `api-test.http` 文件
3. 点击每个请求上方的 "Send Request" 按钮运行测试

### 测试数据说明

执行 `reset-test-data.sql` 后，会创建以下测试数据：

| ID | 服务单号 | 类型 | 状态 | 服务商ID | 说明 |
|----|---------|------|------|---------|------|
| 1 | SO20251221001 | 上门(0) | 0 | NULL | 尚未有服务商接单 |
| 2 | SO20251221002 | 上门(0) | 1 | 1 | 已接单未开始 |
| 3 | SO20251221003 | 上门(0) | 2 | 1 | 进行中 |
| 4 | SO20251221004 | 上门(0) | 4 | 1 | 已完成 |
| 5 | SO20251221005 | 寄件(1) | 1 | 1 | 寄件服务已接单 |

---

## 📝 API 说明

### 1. 创建服务单

**接口：** `POST /internal/shops/{shopId}/aftersales/{id}/serviceorders`

### 2. 取消服务单

**接口：** `PUT /internal/maintainers/{did}/service/{id}/cancel`

**请求体：**
```json
{
  "result": "取消原因"
}
```

**说明：**
- `result` 参数为可选
- 支持不同状态和类型的服务单取消
- 寄件服务取消时会调用快递模块

---

## ⚠️ 注意事项

1. **数据库名称：** `service`（不是 `oomall`）
2. **默认用户名：** `root`
3. **默认密码：** `123456`（可通过环境变量修改）
4. **测试前准备：** 确保已执行 `reset-test-data.sql` 准备测试数据

---

## 📁 文件说明

| 文件 | 说明 |
|------|------|
| `api-test.http` | HTTP Client 测试文件（必须保留） |
| `create-service-order-table.sql` | 创建表结构的 SQL 脚本 |
| `reset-test-data.sql` | 准备测试数据的 SQL 脚本 |
| `pom.xml` | Maven 项目配置文件 |
| `src/` | 源代码目录 |

