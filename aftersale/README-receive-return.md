# 验收退货商品模块设计与实现总结 (Aftersale Receive Module)

> 本模块覆盖“商家验收顾客退回的商品”场景：在待退货状态下，根据验收结果流转至完成或拒绝，并记录检查结论。逻辑对应代码，便于答辩讲解。

## 1. 核心业务逻辑 (Core Business Logic)

| 阶段 | 必要前置 | 业务行为 |
| :--- | :--- | :--- |
| **参数校验** | `qualified` 必填；`conclusion` 最长 500 字 | 失败抛 `FIELD_NOTVALID`。 |
| **单据校验** | `shopId` 必须匹配；状态必须是 **待退货 (2)**；售后类型必须是 **退货/换货** | 失败抛 `AFTERSALE_WRONG_STATUS` 或 `AFTERSALE_WRONG_SHOP_ID`。 |
| **验收通过** | `qualified=true` | 写 `confirmTime`、`reasonShop=composeReceiveMemo(goodsStatus, conclusion)`、`result=0`；状态置为 **FINISHED (5)**；日志模拟退款调用。 |
| **验收不通过** | `qualified=false` | 写 `confirmTime`、`reasonShop`、`result=1`；状态置为 **REJECTED (4)**；日志记录拒绝理由。 |
| **持久化** | — | 调用 DAO 保存更新后的售后单。 |

## 2. 设计要点 (Design Notes)
- **单一入口，无策略分发**：`receiveReturnedGoods` 在 Service 层一次性完成校验、赋值、状态流转，避免了额外的策略拆分，更贴合当前简单分支。
- **结论拼装**：`composeReceiveMemo` 负责将 `goodsStatus` 与 `conclusion` 拼成备注，空字段不写，避免脏数据。
- **类型/状态强校验**：状态限定为待退货(2)，并强制类型为退货/换货，防止维修单或其他异常单据误入验收流程。

## 3. 关键代码位置 (Code Pointers)
- 业务主流程：`receiveReturnedGoods` 在 [aftersale/src/main/java/cn/edu/xmu/oomall/aftersale/service/AftersaleService.java#L74-L103](aftersale/src/main/java/cn/edu/xmu/oomall/aftersale/service/AftersaleService.java#L74-L103)
- 备注拼装：`composeReceiveMemo` 在 [aftersale/src/main/java/cn/edu/xmu/oomall/aftersale/service/AftersaleService.java#L127-L139](aftersale/src/main/java/cn/edu/xmu/oomall/aftersale/service/AftersaleService.java#L127-L139)
- API 契约：`PUT /shops/{shopId}/aftersales/{id}/receive` 在 [aftersale/src/main/java/cn/edu/xmu/oomall/aftersale/controller/AftersaleController.java#L40-L51](aftersale/src/main/java/cn/edu/xmu/oomall/aftersale/controller/AftersaleController.java#L40-L51)

## 4. 时序图（对应代码）
- 精简版时序图： [aftersale/docs/receive-return-sequence.puml](aftersale/docs/receive-return-sequence.puml)
- 讲解要点：Controller 仅转发；Service 负责校验、赋值、状态流转；Dao 只做 `findById` 与 `save`；`result` 0/1 对应通过/不通过，状态进入 FINISHED 或 REJECTED。

## 5. 答辩速记 (Q&A)
- **Q: 为什么必须是退货/换货单才能验收？**
  **A:** 维修单不走退货物流，验收无意义；强校验能防止异常流转。
- **Q: 退款在哪里完成？**
  **A:** 当前实现以日志模拟外部退款调用，确保流程可在本地测试；真实环境可在通过分支处接入退款 Feign。 
