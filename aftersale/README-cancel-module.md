# 售后取消模块设计与实现总结 (Aftersale Cancel Module)

> **答辩专用文档**：本模块负责处理售后单的取消逻辑，支持顾客和商家在不同售后阶段终止售后流程。核心采用**策略模式**应对不同状态下的差异化业务处理。

## 1. 核心业务逻辑 (Core Business Logic)

根据老师的要求，取消行为严格依赖于**当前状态**和**售后类型**：

| 当前状态 (Status) | 允许操作方 | 允许售后类型 (Type) | 业务行为 (Behavior) |
| :--- | :--- | :--- | :--- |
| **待审核 (0)** | 顾客 | 任意 | 直接取消，记录顾客原因。 |
| **待退货 (2)** | 顾客 | 退货(0) / 换货(1) | 若已存在运单 (`expressId`)，先调用“商户取消运单”API 撤回，成功后清空 `expressId`，再取消；否则直接取消。类型不匹配（如维修单）报错。 |
| **待服务 (3)** | 顾客 / 商家 | 维修(2) | 若已存在服务单 (`serviceOrderId`)，先调用“商户/平台取消服务单”API 撤回，成功后清空 `serviceOrderId`，再取消。商家取消写 `reasonShop`，顾客取消写 `reasonCustomer`。类型不匹配报错。 |

**通用规则**：
1.  取消成功后，售后单状态变更为 `CANCELED (6)`。
2.  必须记录取消原因 (`reasonCustomer` 或 `reasonShop`)，长度 ≤ 200（在 Service 校验）。
3.  记录确认时间 (`confirmTime`)。
4.  **校验严格**：状态不符、类型不符、店铺不匹配、ID不存在均会抛出业务异常；商家仅能在待服务(3)取消。

**实现要点（与代码一致）**：
* Service 先校验 shopId、状态是否在 {0,2,3}，以及商家只能在待服务(3)取消，然后委派策略。
* 策略按状态各自处理：
    - 0 待审核：直接置取消，记录顾客原因，写 confirmTime。
    - 2 待退货：仅退/换；若有运单就清空 `expressId`，再置取消并写顾客原因+时间。
    - 3 待服务：仅维修；若有服务单就清空 `serviceOrderId`；商家发起写 `reasonShop`，顾客发起写 `reasonCustomer`，最后置取消+时间。
* DAO 在取消流程中只负责 `findById` 和 `save`，外部撤回动作通过 Feign 调用完成后再清空关联 ID。

---

## 2. 架构与设计模式 (Architecture & Patterns)

### A. 策略模式 (Strategy Pattern)
*   **痛点**：如果不使用模式，`cancelAftersale` 方法里会充斥着 `if (status == 0) ... else if (status == 2 && type == 0) ...` 的复杂嵌套逻辑，难以维护。
*   **解决方案**：定义 `AftersaleCancelStrategy` 接口，将不同状态的取消逻辑拆分到独立类中。
*   **类图结构**：
    *   `AftersaleCancelStrategy` (接口): 定义 `supports(status)` 和 `execute(...)`。
    *   `NewCancelStrategy`: 实现待审核取消。
    *   `ReturnPendingCancelStrategy`: 实现待退货取消（含类型校验、运单清理）。
    *   `ServicePendingCancelStrategy`: 实现待服务取消（含类型校验、服务单清理、商户/顾客区分）。
    *   `AftersaleCancelStrategyFactory`: **工厂类**，根据传入的 `status` 自动返回对应的策略实例。

### B. 领域模型 (Domain Model)
*   **`AftersaleType`**: 工具类，封装了类型的常量（0=退货, 1=换货, 2=维修）和校验逻辑 (`isReturnOrExchange`, `isRepair`)，避免魔法数字。
*   **`CancelOperator`**: 枚举，区分操作主体 (`CUSTOMER`, `SHOP`)，用于逻辑判断和日志记录。

---

## 3. 关键代码说明 (Key Implementation)

### Service 层 (`AftersaleService.java`)
入口方法 `cancelAftersale` 的执行流程：
1.  **参数校验**：检查 `reason` 是否为空。
2.  **获取单据**：查询数据库，校验 `shopId` 是否匹配，校验当前状态是否在允许列表（0, 2, 3）。
3.  **权限校验**：如果是商家操作 (`SHOP`)，强制要求状态必须是 `待服务 (3)`。
4.  **策略路由**：调用 `cancelStrategyFactory.getStrategy(status)` 获取策略。
5.  **执行策略**：调用 `strategy.execute(...)`，在策略内部进行**类型校验**（如待退货必须是退货/换货）、调用外部 API 撤回运单/服务单，并在成功后清理关联 ID。
6.  **持久化**：保存修改后的售后单。

### Controller 层 (`AftersaleController.java`)
*   API: `PUT /shops/{shopId}/aftersales/{id}/cancel`（请求体 JSON `{ "reason": "..." }`，不再放在路径中，避免编码问题）。
*   从请求头 `X-Operator` 解析操作人（顾客或商家）。
*   全局异常处理 (`GlobalExceptionHandler`) 将业务异常转换为统一的 JSON 格式 (errno/errmsg)。

---

## 4. 测试策略 (Testing Strategy)

本项目采用了高覆盖率的测试策略，确保业务逻辑无死角：

*   **单元测试 (Unit Testing)**:
    *   `AftersaleServiceTest`: 使用 **Mockito** 模拟 DAO 和 Factory，重点测试流程控制（如跨店拦截、状态检查、权限拦截）。
    *   `AftersaleCancelStrategyTest`: 独立测试各个策略的逻辑。
        *   *亮点*：专门测试了“待退货状态下取消维修单”抛出异常的分支，确保类型校验生效。
        *   *亮点*：测试了“有运单”和“无运单”两种情况的资源清理逻辑。
*   **集成测试 (Integration Testing)**:
    *   `AftersaleControllerTest`: 使用 **MockMvc** 模拟 HTTP 请求，验证 API 契约（已更新为请求体携带取消原因）。
*   **代码覆盖率**:
    *   **JaCoCo** 报告显示核心业务逻辑分支覆盖率极高（接近 100%），证明代码健壮性。

---

## 5. 答辩 Q&A 速查 (Defense Cheat Sheet)

**Q: 为什么要区分顾客取消和商家取消？**
**A:** 权限不同。商家只能在无法提供服务（如维修缺货）时取消“待服务”的单子；顾客可以在更多阶段取消。且记录的原因字段不同（`reasonShop` vs `reasonCustomer`），方便后续追溯。

**Q: 如果取消时，关联的运单或服务单撤回失败怎么办？**
**A:** 策略中同步调用外部取消 API，失败会抛业务异常阻断取消（不清空关联 ID）。分布式场景可再加重试/补偿/告警。

**Q: 为什么待退货状态不能取消维修单？**
**A:** 这是业务规则的一致性校验。维修单的流程是“待审核 -> 待服务”，不会进入“待退货”状态。如果数据库中出现了“待退货的维修单”，说明数据异常，拒绝取消是保护机制。

**Q: 策略模式相比 if-else 有什么优势？**
**A:** 符合**开闭原则 (OCP)**。如果未来新增一个“待上门取件”的状态也允许取消，我只需要新增一个策略类，而不需要修改 Service 的核心代码，降低了出错风险和维护成本。

---

## 6. 时序图讲解（对应代码逻辑）

参见多态时序图（3 个文件，对应不同策略类）：
* [aftersale/docs/cancel-sequence-status-0.puml](aftersale/docs/cancel-sequence-status-0.puml)
* [aftersale/docs/cancel-sequence-status-2.puml](aftersale/docs/cancel-sequence-status-2.puml)
* [aftersale/docs/cancel-sequence-status-3.puml](aftersale/docs/cancel-sequence-status-3.puml)

**为什么要拆成三张图？**
* 老师要求“用多态表达不同处理”，所以每个状态对应一个具体策略类（各画一张时序图）：
    - Diagram 1：`NewCancelStrategy`（status=0）
    - Diagram 2：`ReturnPendingCancelStrategy`（status=2）
    - Diagram 3：`ServicePendingCancelStrategy`（status=3）
* 这样就不是在一张图里画 `alt` 分支，而是用“不同对象的同一接口调用”来体现多态。

**每一页的结构都一致（讲给老师听的重点）**：
1) Controller 调用 `AftersaleService.cancelAftersale`。
2) Service 让 Dao `findById` 得到 BO，并做校验（shopId、允许状态 {0,2,3}、SHOP 仅能取消 3）。
3) Service 调用 Factory `getStrategy(status)` 得到“具体策略对象”。
4) Service 调用策略 `execute(bo, reason, operator)`，由策略类直接修改 BO（清空 express/serviceOrderId、写原因、写时间、置为 CANCELED）。
5) Service 调用 Dao `save(bo)` 持久化。

**三页差异点（对应三种业务规则）**：
* Diagram 1（status=0）：三种类型统一，直接取消 + `reasonCustomer` + `confirmTime`。
* Diagram 2（status=2）：仅退/换；若 `expressId!=null` 则清空，再取消。
* Diagram 3（status=3）：仅维修；若 `serviceOrderId!=null` 则清空；按 `operator` 写 `reasonShop` 或 `reasonCustomer`，再取消。
