## Overview
修正 logistics 模块
## Changes Made
1. Internationalization (i18n) Support
参考 region 模块，将国际化拆分为 core 和 shop 两部分，创建了默认（英文）、中文、英文对应的 i18n 资源文件。
2. UserContext Integration
参考 region 模块处理当前登录用户信息，从 UserContext 获取 UserToken；
3. Test Code Refactoring
按新 API 整理并跑通测试，替换所有过时注解，将原 Mock 的数据库 mapper 改为真实数据库访问，仅保留外部服务（RedisUtil、RegionMapper、物流适配器）的 Mock；重写 / 更新多个测试类，创建 test 环境配置文件并配置各类真实服务连接，所有测试类添加@ActiveProfiles("test")。
4. MongoDB Integration
模块使用 MongoDB 并配置数据库访问，更新了application.yaml中的 MongoDB 连接配置，通过ExpressMapper将物流数据存储至 MongoDB。
5. RocketMQ Integration
测试时可 Mock RocketMQ，在pom.xml添加相关依赖，更新application.yaml中的 RocketMQ 配置，测试环境使用指定服务地址。
6. API Reorganization
按新 API 定义重新整理接口，保留店铺、内部、平台、客户相关的核心接口端点。
7. Configuration Updates
更新application.yaml，包含国际化、数据库（切换为 logistics、更新密码）、MongoDB、RocketMQ 相关配置。
## Server IPs Used for Testing
列出测试所用核心服务 IP 及端口：MySQL、Nacos、Redis、MongoDB（副本集）、RocketMQ。
## Running Tests
提供两种运行物流模块测试的mvn命令，可直接执行或指定 test 环境。
## Next Steps
运行测试验证整体功能
基于新 API 检查并补充 / 修改接口
按需验证 RocketMQ 消息生产 / 消费
