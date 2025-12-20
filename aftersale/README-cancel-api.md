# 取消售后接口（PUT /shops/{shopId}/aftersales/{id}/{reason}/cancel）

## 设计需求
- 支持状态：0待审核、1待退款、2待退货、3待服务四种状态可取消；其余状态拒绝。
- 权限校验：售后单必须属于店铺 `shopId`。
- 领域规则：未审核写入 `reasonCustomer`，其余写入 `reasonShop`，最终状态置为 6已取消。

## 错误码
- 706 AFTERSALE_NULL_ID：售后单不存在
- 707 AFTERSALE_WRONG_SHOP_ID：售后单不属于该商户
- 709 AFTERSALE_CANCEL_NOT_ALLOWED：当前状态不可取消

## 面向对象设计要点
- 状态模式：`AftersaleState` + `CancelableState` + `AftersaleStateFactory` 封装状态机，避免在 Service 中出现分支膨胀。
- 单一职责：Controller 只路由入参；Service 负责领域规则与状态分发；DAO 负责持久化。
- 不变式维护：状态常量集中于 `AftersaleStatus`，防止魔法数字；工厂未匹配时抛出语义化错误码。

## Swagger/OpenAPI
在 `AftersaleController` 的取消接口上添加了 @Operation/@ApiResponses 注解，描述路由与错误码。

## 流程
1) Controller 调用 `cancelAftersale` 校验存在与归属。
2) 工厂根据状态分发到对应 State；State 写入原因并置为已取消。
3) DAO 保存变更。
