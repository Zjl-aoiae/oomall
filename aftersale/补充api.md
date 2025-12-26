顾客取消售后单：https://s.apifox.cn/50bab3d7-c644-46bb-9c1f-97fa11326896/380685068e0
# 顾客取消售后单

## OpenAPI Specification

```yaml
openapi: 3.0.1
info:
  title: ''
  description: ''
  version: 1.0.0
paths:
  /aftersales/{id}:
    delete:
      summary: 顾客取消售后单
      deprecated: false
      description: '- 只可以在申请和处理中的状态取消'
      operationId: deleteAftersales
      tags:
        - aftersale
        - aftersale
      parameters:
        - name: id
          in: path
          description: 售后单id
          required: true
          example: 0
          schema:
            type: integer
        - name: authorization
          in: header
          description: 用户token
          required: true
          example: ''
          schema:
            type: string
      responses:
        '200':
          description: 成功
          content:
            application/json:
              schema:
                type: object
                properties:
                  errno:
                    type: integer
                    examples:
                      - 0
                  errmsg:
                    type: string
                    examples:
                      - 成功
                x-apifox-orders:
                  - errno
                  - errmsg
          headers: {}
          x-apifox-name: 成功
      security: []
      x-apifox-folder: aftersale
      x-apifox-status: released
      x-run-in-apifox: https://app.apifox.com/web/project/7451227/apis/api-380685068-run
components:
  schemas: {}
  securitySchemes: {}
servers: []
security: []

```
商户取消售后单：https://s.apifox.cn/50bab3d7-c644-46bb-9c1f-97fa11326896/380685071e0
# 商户取消售后单

## OpenAPI Specification

```yaml
openapi: 3.0.1
info:
  title: ''
  description: ''
  version: 1.0.0
paths:
  /shops/{shopId}/aftersales/{id}/{reason}/cancel:
    put:
      summary: 商户取消售后单
      deprecated: false
      description: '- 只可以在处理中的状态取消'
      operationId: deleteShopAftersales
      tags:
        - aftersale
        - aftersale
      parameters:
        - name: shopId
          in: path
          description: 店铺id
          required: true
          example: 0
          schema:
            type: integer
        - name: id
          in: path
          description: 售后单id
          required: true
          example: 0
          schema:
            type: integer
        - name: reason
          in: path
          description: 原因
          required: true
          schema:
            type: integer
        - name: authorization
          in: header
          description: 用户token
          required: true
          example: ''
          schema:
            type: string
      responses:
        '200':
          description: 成功
          content:
            application/json:
              schema:
                type: object
                properties:
                  errno:
                    type: integer
                    examples:
                      - 0
                  errmsg:
                    type: string
                    examples:
                      - 成功
                x-apifox-orders:
                  - errno
                  - errmsg
          headers: {}
          x-apifox-name: 成功
      security: []
      x-apifox-folder: aftersale
      x-apifox-status: released
      x-run-in-apifox: https://app.apifox.com/web/project/7451227/apis/api-380685071-run
components:
  schemas: {}
  securitySchemes: {}
servers: []
security: []

```
获得运单信息：https://s.apifox.cn/50bab3d7-c644-46bb-9c1f-97fa11326896/380685118e0
# 获得运单信息

## OpenAPI Specification

```yaml
openapi: 3.0.1
info:
  title: ''
  description: ''
  version: 1.0.0
paths:
  /packages/{id}:
    get:
      summary: 获得运单信息
      deprecated: false
      description: |-
        - 在UNSHIPPED, SHIPPED,  REJECTED三个状态的运单，需用物流平台的信息更新快递单的信息
        - 其他状态的运单直接返回本系统中的运单信息
        - package用mongo存储
      operationId: getPackageById
      tags:
        - logistics
        - freight
      parameters:
        - name: id
          in: path
          description: 运单id
          required: true
          example: 0
          schema:
            type: integer
        - name: authorization
          in: header
          description: 用户token
          required: true
          example: ''
          schema:
            type: string
      responses:
        '200':
          description: 成功
          content:
            application/json:
              schema:
                type: object
                properties:
                  errno:
                    type: integer
                    examples:
                      - 0
                  errmsg:
                    type: string
                    examples:
                      - 成功
                  data:
                    $ref: '#/components/schemas/Package'
                x-apifox-orders:
                  - errno
                  - errmsg
                  - data
                x-apifox-ignore-properties: []
          headers: {}
          x-apifox-name: 成功
      security: []
      x-apifox-folder: logistics
      x-apifox-status: released
      x-run-in-apifox: https://app.apifox.com/web/project/7451227/apis/api-380685118-run
components:
  schemas:
    Package:
      type: object
      properties:
        id:
          type: integer
        billCode:
          type: string
          description: 运单号
        logistics:
          $ref: '#/components/schemas/SimpleLogistics'
        shipper: &ref_0
          $ref: '#/components/schemas/Consignee'
        receiver: *ref_0
        payMethod:
          type: integer
          description: 1:寄方付 2:收方付
        cargoDetails:
          $ref: '#/components/schemas/PackageItem'
        status:
          type: integer
          description: 订单状态
        creator: &ref_1
          $ref: '#/components/schemas/IDName'
        modifier: *ref_1
        gmtCreate:
          type: string
          format: datetime
          description: 创建时间
        gmtModified:
          type: string
          format: datetime
          description: 修改时间
      x-apifox-orders:
        - id
        - billCode
        - logistics
        - shipper
        - receiver
        - payMethod
        - cargoDetails
        - status
        - creator
        - modifier
        - gmtCreate
        - gmtModified
      x-apifox-ignore-properties: []
      x-apifox-folder: ''
    IDName:
      type: object
      properties:
        id:
          type: integer
          format: int64
          description: Product ID
        name:
          type: string
          description: 名称
      x-apifox-orders:
        - id
        - name
      x-apifox-ignore-properties: []
      x-apifox-folder: ''
    PackageItem:
      type: object
      properties:
        id:
          type: integer
        name:
          type: string
          description: 货物名称
        count:
          type: integer
          description: 数量
        unit:
          type: string
          description: 单位
        weight:
          type: integer
          description: 重量（克）
        amount:
          type: integer
          description: 单价（分）
      x-apifox-orders:
        - id
        - name
        - count
        - unit
        - weight
        - amount
      x-apifox-ignore-properties: []
      x-apifox-folder: ''
    Consignee:
      type: object
      properties:
        name:
          type: string
          description: 姓名
        mobile:
          type: string
          description: 电话
        regionId:
          type: integer
          description: 地区id
        address:
          type: string
          description: 详细地址
      x-apifox-orders:
        - name
        - mobile
        - regionId
        - address
      x-apifox-ignore-properties: []
      x-apifox-folder: ''
    SimpleLogistics:
      description: 物流
      type: object
      properties:
        id:
          type: integer
        name:
          description: 物流渠道名称
          type: string
      x-apifox-orders:
        - id
        - name
      x-apifox-ignore-properties: []
      x-apifox-folder: ''
  securitySchemes: {}
servers: []
security: []

```
商户取消运单：https://s.apifox.cn/50bab3d7-c644-46bb-9c1f-97fa11326896/380685121e0
# 商户取消运单

## OpenAPI Specification

```yaml
openapi: 3.0.1
info:
  title: ''
  description: ''
  version: 1.0.0
paths:
  /internal/shops/{shopId}/packages/{id}/cancel:
    put:
      summary: 商户取消运单
      deprecated: false
      description: '- package用mongo存储'
      operationId: cancelPackage
      tags:
        - logistics
        - freight
      parameters:
        - name: shopId
          in: path
          description: 商户id
          required: true
          example: 0
          schema:
            type: integer
        - name: id
          in: path
          description: 运单id
          required: true
          example: 0
          schema:
            type: integer
        - name: authorization
          in: header
          description: 用户token
          required: true
          example: ''
          schema:
            type: string
      responses:
        '200':
          description: 成功
          content:
            application/json:
              schema:
                type: object
                properties:
                  errno:
                    type: integer
                    examples:
                      - 0
                  errmsg:
                    type: string
                    examples:
                      - 成功
                x-apifox-orders:
                  - errno
                  - errmsg
          headers: {}
          x-apifox-name: 成功
        x-200:成功:
          description: '007: %s对象（id=%d）%s状态禁止此操作'
          headers: {}
          x-apifox-name: 成功
      security: []
      x-apifox-folder: logistics
      x-apifox-status: released
      x-run-in-apifox: https://app.apifox.com/web/project/7451227/apis/api-380685121-run
components:
  schemas: {}
  securitySchemes: {}
servers: []
security: []

```
获得货品的所有状态：https://s.apifox.cn/50bab3d7-c644-46bb-9c1f-97fa11326896/380685142e0
# 获得货品的所有状态

## OpenAPI Specification

```yaml
openapi: 3.0.1
info:
  title: ''
  description: ''
  version: 1.0.0
paths:
  /products/states:
    get:
      summary: 获得货品的所有状态
      deprecated: false
      description: ''
      operationId: getgoodspustate
      tags:
        - product
        - product
      parameters: []
      responses:
        '200':
          description: ''
          content:
            application/json:
              schema:
                type: object
                properties:
                  errno:
                    type: integer
                  errmsg:
                    type: string
                  data:
                    type: array
                    items:
                      $ref: '#/components/schemas/State'
                x-apifox-orders:
                  - errno
                  - errmsg
                  - data
                x-apifox-ignore-properties: []
          headers: {}
          x-apifox-name: 成功
      security: []
      x-apifox-folder: product
      x-apifox-status: released
      x-run-in-apifox: https://app.apifox.com/web/project/7451227/apis/api-380685142-run
components:
  schemas:
    State:
      type: object
      properties:
        code:
          type: integer
          description: 状态码
        name:
          type: string
          description: 状态描述
      x-apifox-orders:
        - code
        - name
      x-apifox-ignore-properties: []
      x-apifox-folder: ''
  securitySchemes: {}
servers: []
security: []

```
平台和商家取消服务单：https://s.apifox.cn/50bab3d7-c644-46bb-9c1f-97fa11326896/380685239e0
# 平台和商家取消服务单

## OpenAPI Specification

```yaml
openapi: 3.0.1
info:
  title: ''
  description: ''
  version: 1.0.0
paths:
  /shops/{did}/services/{id}:
    delete:
      summary: 平台和商家取消服务单
      deprecated: false
      description: 商家只能取消自己的服务单，平台可以取消所有的
      operationId: deleteService
      tags:
        - service
        - service
      parameters:
        - name: did
          in: path
          description: 店铺id
          required: true
          example: ''
          schema:
            type: string
        - name: id
          in: path
          description: 服务单id
          required: true
          example: 0
          schema:
            type: integer
        - name: authorization
          in: header
          description: 用户token
          required: true
          example: ''
          schema:
            type: string
      responses:
        '200':
          description: 成功
          content:
            application/json:
              schema:
                type: object
                properties:
                  errno:
                    type: integer
                    examples:
                      - 0
                  errmsg:
                    type: string
                    examples:
                      - 成功
                x-apifox-orders:
                  - errno
                  - errmsg
          headers: {}
          x-apifox-name: 成功
      security: []
      x-apifox-folder: service
      x-apifox-status: released
      x-run-in-apifox: https://app.apifox.com/web/project/7451227/apis/api-380685239-run
components:
  schemas: {}
  securitySchemes: {}
servers: []
security: []

```
服务商拒绝服务单信息：https://s.apifox.cn/50bab3d7-c644-46bb-9c1f-97fa11326896/380685243e0
# 服务商拒绝服务单信息

## OpenAPI Specification

```yaml
openapi: 3.0.1
info:
  title: ''
  description: ''
  version: 1.0.0
paths:
  /maintainers/{did}/services/{id}/refuse:
    put:
      summary: 服务商拒绝服务单信息
      deprecated: false
      description: '- 重新派单， 派给下一优先级的服务商'
      operationId: getRefuseService
      tags:
        - service
        - service
      parameters:
        - name: did
          in: path
          description: 服务商id
          required: true
          example: ''
          schema:
            type: string
        - name: id
          in: path
          description: 服务单id
          required: true
          example: ''
          schema:
            type: string
        - name: authorization
          in: header
          description: 用户token
          required: true
          example: ''
          schema:
            type: string
      responses:
        '200':
          description: ''
          content:
            application/json:
              schema:
                type: object
                properties:
                  errno:
                    type: object
                    x-apifox-orders: []
                  errmsg:
                    type: string
                x-apifox-orders:
                  - errno
                  - errmsg
          headers: {}
          x-apifox-name: 成功
      security: []
      x-apifox-folder: service
      x-apifox-status: released
      x-run-in-apifox: https://app.apifox.com/web/project/7451227/apis/api-380685243-run
components:
  schemas: {}
  securitySchemes: {}
servers: []
security: []

```
服务商取消服务：https://s.apifox.cn/50bab3d7-c644-46bb-9c1f-97fa11326896/380685246e0
# 服务商取消服务

## OpenAPI Specification

```yaml
openapi: 3.0.1
info:
  title: ''
  description: ''
  version: 1.0.0
paths:
  /maintainers/{did}/service/{id}/cancel:
    put:
      summary: 服务商取消服务
      deprecated: false
      description: ''
      operationId: maintainerCancel
      tags:
        - service
        - service
      parameters:
        - name: did
          in: path
          description: 服务商id
          required: true
          example: 0
          schema:
            type: integer
        - name: id
          in: path
          description: 服务单id
          required: true
          example: 0
          schema:
            type: integer
        - name: authorization
          in: header
          description: 用户token
          required: true
          example: ''
          schema:
            type: string
      requestBody:
        content:
          application/json:
            schema:
              $ref: '#/components/schemas/maintainerFinishBody'
      responses:
        '200':
          description: 成功
          content:
            application/json:
              schema:
                type: object
                properties:
                  errno:
                    type: integer
                    examples:
                      - 0
                  errmsg:
                    type: string
                    examples:
                      - 成功
                x-apifox-orders:
                  - errno
                  - errmsg
                x-apifox-ignore-properties: []
          headers: {}
          x-apifox-name: 成功
      security: []
      x-apifox-folder: service
      x-apifox-status: released
      x-run-in-apifox: https://app.apifox.com/web/project/7451227/apis/api-380685246-run
components:
  schemas:
    maintainerFinishBody:
      properties:
        result:
          type: string
          description: 服务结果描述
      x-apifox-orders:
        - result
      type: object
      x-apifox-ignore-properties: []
      x-apifox-folder: ''
  securitySchemes: {}
servers: []
security: []

```