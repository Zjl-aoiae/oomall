# 售后取消模块设计与实现总结 (Aftersale Cancel Module)

> **答辩专用文档**：本模块负责处理售后单的取消逻辑，支持顾客和商家在不同售后阶段终止售后流程。核心采用**策略模式**应对不同状态下的差异化业务处理。

## 1. 核心业务逻辑 (Core Business Logic)

根据老师的要求，取消行为严格依赖于**当前状态**和**售后类型**：

| 当前状态 (Status) | 允许操作方 | 允许售后类型 (Type) | 业务行为 (Behavior) |
| :--- | :--- | :--- | :--- |
| **待审核 (0)** | 顾客 | 任意 | 直接取消，记录顾客原因。 |
| **待退货 (2)** | 顾客 | 退货(0) / 换货(1) | 若已存在运单 (`expressId`)，**撤回运单**；否则直接取消。若类型不匹配（如维修单）则报错。 |
| **待服务 (3)** | 顾客 / 商家 | 维修(2) | 若已存在服务单 (`serviceOrderId`)，**撤回服务单**；否则直接取消。商家取消需记录商家原因。若类型不匹配（如退货单）则报错。 |

**通用规则**：
1.  取消成功后，售后单状态变更为 `CANCELED (6)`。
2.  必须记录取消原因 (`reasonCustomer` 或 `reasonShop`)。
3.  记录确认时间 (`confirmTime`)。
4.  **校验严格**：状态不符、类型不符、店铺不匹配、ID不存在均会抛出业务异常。

**实现要点（与代码一致）**：
* Service 先校验 shopId、状态是否在 {0,2,3}，以及商家只能在待服务(3)取消，然后委派策略。
* 策略按状态各自处理：
    - 0 待审核：直接置取消，记录顾客原因，写 confirmTime。
    - 2 待退货：仅退/换；若有运单就清空 `expressId`，再置取消并写顾客原因+时间。
    - 3 待服务：仅维修；若有服务单就清空 `serviceOrderId`；商家发起写 `reasonShop`，顾客发起写 `reasonCustomer`，最后置取消+时间。
* DAO 在取消流程中只负责 `findById` 和 `save`，外部撤回动作在当前实现里体现为清空关联 ID。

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
5.  **执行策略**：调用 `strategy.execute(...)`，在策略内部进行**类型校验**（如待退货必须是退货/换货）和**资源清理**。
6.  **持久化**：保存修改后的售后单。

### Controller 层 (`AftersaleController.java`)
*   API: `PUT /shops/{shopId}/aftersales/{id}/cancel`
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
    *   `AftersaleControllerTest`: 使用 **MockMvc** 模拟 HTTP 请求，验证 API 契约。
*   **代码覆盖率**:
    *   **JaCoCo** 报告显示核心业务逻辑分支覆盖率极高（接近 100%），证明代码健壮性。

---

## 5. 答辩 Q&A 速查 (Defense Cheat Sheet)

**Q: 为什么要区分顾客取消和商家取消？**
**A:** 权限不同。商家只能在无法提供服务（如维修缺货）时取消“待服务”的单子；顾客可以在更多阶段取消。且记录的原因字段不同（`reasonShop` vs `reasonCustomer`），方便后续追溯。

**Q: 如果取消时，关联的运单或服务单撤回失败怎么办？**
**A:** 目前是在策略中同步处理。在分布式场景下，这应该是一个分布式事务。当前设计保证了业务逻辑的完整性，即“取消动作”包含了“资源清理”。

**Q: 为什么待退货状态不能取消维修单？**
**A:** 这是业务规则的一致性校验。维修单的流程是“待审核 -> 待服务”，不会进入“待退货”状态。如果数据库中出现了“待退货的维修单”，说明数据异常，拒绝取消是保护机制。

**Q: 策略模式相比 if-else 有什么优势？**
**A:** 符合**开闭原则 (OCP)**。如果未来新增一个“待上门取件”的状态也允许取消，我只需要新增一个策略类，而不需要修改 Service 的核心代码，降低了出错风险和维护成本。

---

## 6. 时序图讲解（对应代码逻辑）

参见精简版时序图： [aftersale/docs/cancel-sequence-ref-homework.puml](aftersale/docs/cancel-sequence-ref-homework.puml)

* 参与者：
    - Controller：接收请求，转交 Service。
    - Service：只做校验与编排（shopId、状态 {0,2,3}、SHOP 仅能取消 3），然后选择策略、保存。
    - Factory：按售后单当前状态返回策略实例。
    - Strategy：真正的业务分支，直接修改 BO（状态、原因、confirmTime，清空 express/serviceId）。
    - BO：AftersaleOrder，内存中的售后单。
    - Dao：仅在取消流程中负责 `findById` 与 `save`。

* 时序步骤：
    1) Controller 调用 Service.cancelAftersale。
    2) Service 让 Dao 取 BO；随后校验 shopId/状态/操作方权限。
    3) Service 通过 Factory 获取对应状态的策略。
    4) Service 调用 Strategy.execute(bo, reason, operator)；
         - status=0：直接取消，写顾客原因、时间。
         - status=2：如有运单清空 expressId，再取消并写顾客原因、时间。
         - status=3：如有服务单清空 serviceOrderId，按操作方写 reasonShop 或 reasonCustomer，再取消并写时间。
         （注意：分支在策略内，多态替代 if-else。）
    5) Service 将修改后的 BO 交由 Dao.save 持久化。

* 讲稿要点：强调 Service 无业务分支，分发由工厂+策略完成；外部资源撤回在当前实现中体现为清空关联 ID，符合代码。 
