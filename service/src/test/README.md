# 服务模块测试说明

## 测试结构

本模块包含以下测试类：

### Service层测试
- `ServiceOrderServiceTest.java` - 服务单服务业务逻辑测试
  - 测试创建服务单
  - 测试商户和服务商查询服务单列表
  - 测试查询服务单详情
  - 测试接受/拒绝服务单
  - 测试收到寄出商品
  - 测试完成服务单
  - 测试取消服务单
  - 测试状态机转换和异常情况

### Controller层测试
- `ShopControllerTest.java` - 商户端控制器测试
  - 测试商户查询服务单列表
  - 测试商户查询服务单详情
  - 测试商户取消服务单

- `MaintainerControllerTest.java` - 服务商端控制器测试
  - 测试服务商查询服务单列表
  - 测试服务商查询服务单详情
  - 测试服务商接受服务单
  - 测试服务商拒绝服务单
  - 测试服务商收到寄出商品
  - 测试服务商完成服务
  - 测试服务商取消服务单

- `InternalControllerTest.java` - 内部接口控制器测试
  - 测试创建服务单（内部接口）
  - 测试不同服务类型的创建

## 运行测试

### 运行所有测试
```bash
mvn test
```

### 运行特定测试类
```bash
mvn test -Dtest=ServiceOrderServiceTest
mvn test -Dtest=ShopControllerTest
mvn test -Dtest=MaintainerControllerTest
mvn test -Dtest=InternalControllerTest
```

### 生成JaCoCo覆盖率报告
```bash
mvn clean test jacoco:report
```

报告位置：`target/site/jacoco/index.html`

## 测试覆盖率目标

- **行覆盖率（Line Coverage）**: ≥ 80%
- **分支覆盖率（Branch Coverage）**: ≥ 75%
- **方法覆盖率（Method Coverage）**: ≥ 85%
- **类覆盖率（Class Coverage）**: ≥ 90%

## 测试环境

- 使用H2内存数据库，无需真实MySQL数据库
- 使用MockMvc进行Controller层测试
- 使用真实的Service和Dao层，确保代码覆盖率统计准确
- 每个测试方法使用`@Transactional`和`@Rollback`确保数据隔离

## 测试数据

测试使用以下测试数据：
- ShopId: 1L
- ProductId: 100L-500L（不同测试使用不同ID）
- MaintainerId: 10L
- UserToken: 测试用户token（ID: 1L, Name: "testUser"）

## 注意事项

1. 测试使用H2数据库，表结构由JPA自动创建
2. 每个测试方法独立运行，使用事务回滚确保数据隔离
3. Controller测试需要JWT Token，使用JwtHelper生成测试token
4. 测试覆盖了正常流程和异常流程，包括状态机验证

