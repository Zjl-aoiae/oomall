# 取消售后接口（PUT /shops/{shopId}/aftersales/{id}/{reason}/cancel）

本文档对齐最新代码和课堂需求，覆盖不同状态下的差异化取消行为。

**接口定义**
- 路由：PUT /shops/{shopId}/aftersales/{id}/{reason}/cancel
- 参数：`shopId`、`id`、`reason` 为路径参数；`reason` 不可为空或空白。
- 请求头：可选 `X-Operator: CUSTOMER|SHOP`，默认 `CUSTOMER`（顾客）。
- 返回：`200 OK` 无体；业务异常由全局异常处理器返回对应错误码。

**权限与校验**
- 归属校验：售后单的 `shopId` 必须与路径一致，否则 `AFTERSALE_WRONG_SHOP_ID`。
- 存在性：售后单不存在则 `AFTERSALE_NULL_ID`。
- 状态校验：仅 0待审核、2待退货、3待服务 可取消，其余抛 `AFTERSALE_WRONG_STATUS`。若操作方为商户（`SHOP`），仅允许 3待服务 取消。
- 原因校验：`reason` 为空或空白抛 `FIELD_NOTVALID`。

**状态化处理（策略模式）**
- 入口：`AftersaleService.cancelAftersale` 经校验后，调用 `AftersaleCancelStrategyFactory.getStrategy(status)` 分发到具体策略类。
- 状态 0 待审核（顾客取消）：撤回申请，写入 `reasonCustomer`，置状态为 `6已取消`，记录 `confirmTime`。见 [NewCancelStrategy](aftersale/src/main/java/cn/edu/xmu/oomall/aftersale/service/strategies/NewCancelStrategy.java).
- 状态 2 待退货（顾客取消）：
	- 若存在 `expressId`，日志打印“撤回运单”并置空 expressId。
	- 若无运单，直接取消。
	- 通知商户（日志记录），写入 `reasonCustomer`，状态改为 `6已取消`，记录 `confirmTime`。见 [ReturnPendingCancelStrategy](aftersale/src/main/java/cn/edu/xmu/oomall/aftersale/service/strategies/ReturnPendingCancelStrategy.java).
- 状态 3 待服务（顾客或商户取消）：
	- 若存在 `serviceOrderId`，日志打印“撤回服务单”并置空 serviceOrderId；否则直接取消。
	- 顾客取消：写入 `reasonCustomer`，通知商户（日志）。
	- 商户取消：写入 `reasonShop`，通知顾客（日志）。
	- 置状态为 `6已取消`，记录 `confirmTime`。见 [ServicePendingCancelStrategy](aftersale/src/main/java/cn/edu/xmu/oomall/aftersale/service/strategies/ServicePendingCancelStrategy.java).

**错误码（取消相关）**
- `FIELD_NOTVALID`：取消原因为空/非法操作方。
- `AFTERSALE_NULL_ID`：售后单不存在。
- `AFTERSALE_WRONG_SHOP_ID`：售后单不属于该商户。
- `AFTERSALE_WRONG_STATUS`：当前状态或操作方不允许取消。

**设计要点（OO & 4层模型）**
- Controller：仅路由、解析路径与请求头，调用 Service；Swagger 注解位于 [AftersaleController](aftersale/src/main/java/cn/edu/xmu/oomall/aftersale/controller/AftersaleController.java)。
- Service：`cancelAftersale` 校验归属/状态/操作方/原因，分发策略并持久化。
- DAO/Mapper：`AftersaleDao` 封装 Repository 访问与 BO/PO 转换，[AftersaleRepository](aftersale/src/main/java/cn/edu/xmu/oomall/aftersale/mapper/AftersaleRepository.java) 负责数据库交互。
- 面向对象：取消流程通过 `AftersaleCancelStrategy` + `AftersaleCancelStrategyFactory` 实现状态模式，职责分离、可扩展；常量集中于 `AftersaleStatus` 防止魔法数字。
- 外部依赖未落地的部分（撤回运单/服务单、通知商户或顾客）以 `log.info` 形式占位，便于后续对接快递/服务/消息模块。

**流程概览**
1) Controller 解析 `shopId`/`id`/`reason`/`X-Operator` 并调用 `cancelAftersale`。
2) Service 校验存在、归属、状态、操作方与原因。
3) 策略根据状态执行撤回运单/服务单、写入对应原因、通知日志、置状态为 6 已取消并记录时间。
4) DAO 保存更新。

**示例（本地 http client）**
- 顾客取消待审核：PUT /shops/1/aftersales/100/用户撤回/cancel
- 顾客取消待退货（有运单）：PUT /shops/1/aftersales/101/不想退货了/cancel
- 顾客取消待服务：PUT /shops/1/aftersales/102/自行解决了/cancel
- 商户取消待服务：PUT /shops/1/aftersales/103/商品无法维修/cancel ，请求头 `X-Operator: SHOP`






精简总结：
好的。计划：用精炼的要点分区总结“取消售后”模块的设计与操作路径，涵盖路由、角色、状态策略、校验、异常与日志、测试。

**路由与协议**
- 接口：PUT AftersaleController.java 的 `cancelAftersale()`，路径为 `/shops/{shopId}/aftersales/{id}/{reason}/cancel`。
- 头部：`X-Operator: CUSTOMER|SHOP`（可选，默认顾客）。
- 返回：成功与失败统一 `HTTP 200`，失败信息置于 `ReturnObject` 的 body（见 GlobalExceptionHandler.java）。

**角色与权限**
- `CUSTOMER`：可在状态 `NEW(0)`、`RETURN_PENDING(2)`、`SERVICE_PENDING(3)` 发起取消。
- SHOP：仅可在 `SERVICE_PENDING(3)` 发起取消（其他状态触发业务拒绝）。

**状态与策略**
- 工厂选择：`AftersaleCancelStrategyFactory.getStrategy(status)` 决定具体策略（见 strategies）。
- `NewCancelStrategy`：待审核(0)，记录顾客原因，状态置为已取消，打时间戳。
- `ReturnPendingCancelStrategy`：待退货(2)，如存在运单则撤回；记录顾客原因，状态置为已取消，打时间戳。
- `ServicePendingCancelStrategy`：待服务(3)，如存在服务单则撤回；按操作方分别记录原因（商户/顾客），状态置为已取消，打时间戳。

**校验与错误处理**
- `AftersaleService.cancelAftersale()`：统一入口（见 AftersaleService.java）。
- 参数校验：`reason` 不能为空；售后单必须存在；`shopId` 必须匹配；状态必须在允许集合内。
- 失败抛出：`BusinessException(ReturnNo.···)`；由全局异常处理改造为 `HTTP 200` + 带错误码的 body，并以 `error` 日志输出原因。

**日志与外部调用**
- 日志级别：合法流程使用 `info|debug` 描述状态变化与撤回动作；非法请求使用 `error` 输出原因。
- 外部依赖：服务确认策略中的外部调用（服务单创建）在本地测试阶段以 `log.info()` 模拟，不真实调用（见 `ServiceConfirmStrategy`）。

**测试支持**
- 本地 HTTP 用例：统一在 aftersale/api-test.http。
- 变量：`@baseUrl`（网关或统一入口）、`@auditBaseUrl`（模块直连端口8082，可与网关统一）、`@shopId`、操作方变量 `@customerOp`/`@shopOp`。
- 覆盖：合法取消与非法取消（原因为空、店铺不匹配、操作方不合法）全部请求返回 200；非法场景通过 body 与 `error` 日志体现。

如果需要，我可以再把审核接口的端口变量与取消接口统一到一个 `@baseUrl`，进一步简化你的本地测试入口。