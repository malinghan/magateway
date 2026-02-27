# MaGateway 开发迭代计划

基于 Spring WebFlux 的响应式 API 网关开发计划，从 0 到 1 构建一个简单但完整的网关系统。

## 项目目标

构建一个轻量级、高性能的 API 网关，支持：
- 响应式编程模型（Spring WebFlux）
- 插件化架构
- 过滤器链机制
- 服务发现和负载均衡
- 直接代理和 RPC 代理

---

## 迭代 1：基础框架搭建（第 1 周）

### 目标
搭建项目基础架构，实现最简单的请求转发功能。

### 任务清单

#### 1.1 项目初始化
- [x] 创建 Spring Boot 项目（已完成）
- [ ] 添加 Spring WebFlux 依赖
- [ ] 添加 Lombok 依赖
- [ ] 配置 application.yml（端口 8888）
- [ ] 调整包结构为 `com.malinghan.magateway`

#### 1.2 核心接口定义
- [ ] 创建 `GatewayFilter` 接口
  - 定义 `filter(ServerWebExchange exchange)` 方法
- [ ] 创建 `GatewayPlugin` 接口
  - 定义 `getName()` 方法
  - 定义 `support(ServerWebExchange exchange)` 方法
  - 定义 `handle(ServerWebExchange exchange, GatewayPluginChain chain)` 方法
- [ ] 创建 `GatewayPluginChain` 接口
  - 定义 `handle(ServerWebExchange exchange)` 方法

#### 1.3 基础实现
- [ ] 实现 `AbstractGatewayPlugin` 抽象类
  - 提供通用的 `support()` 和 `handle()` 模板方法
  - 定义抽象方法 `doSupport()` 和 `doHandle()`
- [ ] 实现 `DefaultGatewayPluginChain` 插件链
  - 使用责任链模式管理插件列表
  - 按顺序执行匹配的插件

#### 1.4 Web 处理器
- [ ] 创建 `GatewayWebHandler` 类
  - 实现 `WebHandler` 接口
  - 处理 `/gw/**` 路径的请求
  - 执行过滤器链
  - 执行插件链

#### 1.5 配置类
- [ ] 创建 `GatewayConfig` 配置类
  - 注册 `GatewayWebHandler` Bean
  - 配置路由规则（`/gw/**`）
  - 注入过滤器和插件列表

### 验收标准
- 项目能够成功启动
- 访问 `http://localhost:8888/gw/test` 能够返回 404 或基础响应
- 代码结构清晰，接口定义完整

---

## 迭代 2：过滤器链实现（第 2 周）

### 目标
实现完整的过滤器链机制，支持请求前置处理和响应后置处理。

### 任务清单

#### 2.1 前置过滤器
- [ ] 创建 `GatewayWebFilter` 类
  - 实现 `GatewayFilter` 接口
  - 打印请求路径、方法、头信息
  - 记录请求开始时间

#### 2.2 后置过滤器
- [ ] 创建 `GatewayPostWebFilter` 类
  - 实现 `GatewayFilter` 接口
  - 添加自定义响应头（`ma.gw.version`）
  - 计算并打印请求处理时间

#### 2.3 示例过滤器
- [ ] 创建 `DemoFilter` 类
  - 打印所有请求头
  - 演示过滤器的使用方式

#### 2.4 过滤器链集成
- [ ] 在 `GatewayWebHandler` 中集成过滤器链
  - 按顺序执行所有过滤器
  - 使用 `Mono.when()` 组合多个过滤器

### 验收标准
- 所有请求都会经过过滤器链处理
- 控制台能够看到请求日志
- 响应头包含 `ma.gw.version` 信息

---

## 迭代 3：Direct 插件实现（第 3 周）

### 目标
实现 Direct 直接代理插件，支持请求转发到指定后端服务。

### 任务清单

#### 3.1 WebClient 配置
- [ ] 添加 WebClient 依赖
- [ ] 创建 WebClient Bean 配置
  - 配置连接超时
  - 配置读写超时

#### 3.2 DirectPlugin 实现
- [ ] 创建 `DirectPlugin` 类
  - 继承 `AbstractGatewayPlugin`
  - 支持路径：`/gw/direct/{service}`
  - 解析 `backend` 查询参数
  - 如果没有指定 backend，回显请求体
  - 如果指定 backend，转发请求到后端服务

#### 3.3 请求转发逻辑
- [ ] 读取请求体（JSON 格式）
- [ ] 构建转发请求
  - 复制请求头
  - 复制请求体
  - 设置目标 URL
- [ ] 发送请求并返回响应
- [ ] 添加响应头 `ma.gw.plugin: direct`

#### 3.4 错误处理
- [ ] 处理后端服务不可用
- [ ] 处理请求超时
- [ ] 处理 JSON 解析错误
- [ ] 返回友好的错误信息

### 验收标准
- 能够回显请求体（无 backend 参数）
- 能够转发请求到指定后端（有 backend 参数）
- 错误情况能够正确处理并返回错误信息

---

## 迭代 4：服务注册中心集成（第 4 周）

### 目标
集成服务注册中心，实现服务发现功能。

### 任务清单

#### 4.1 注册中心依赖
- [ ] 添加 MaRpc Core 依赖（或自定义注册中心客户端）
- [ ] 配置注册中心地址（application.yml）

#### 4.2 RegistryCenter 接口
- [ ] 创建 `RegistryCenter` 接口
  - 定义 `fetchAll()` 方法：获取所有服务
  - 定义 `fetch(String service)` 方法：获取指定服务实例列表

#### 4.3 RegistryCenter 实现
- [ ] 创建 `MaRegistryCenter` 实现类
  - 使用 WebClient 调用注册中心 API
  - 解析服务实例列表
  - 缓存服务实例（可选）

#### 4.4 配置和测试
- [ ] 在 `GatewayConfig` 中注册 `RegistryCenter` Bean
- [ ] 编写单元测试验证服务发现功能

### 验收标准
- 能够从注册中心获取服务列表
- 能够获取指定服务的实例列表
- 注册中心不可用时能够优雅降级

---

## 迭代 5：负载均衡实现（第 5 周）

### 目标
实现负载均衡算法，支持多实例服务调用。

### 任务清单

#### 5.1 LoadBalancer 接口
- [ ] 创建 `LoadBalancer` 接口
  - 定义 `choose(List<String> urls)` 方法

#### 5.2 轮询负载均衡
- [ ] 创建 `RoundRobinLoadBalancer` 实现类
  - 使用 `AtomicInteger` 实现轮询计数
  - 线程安全的实例选择

#### 5.3 随机负载均衡（可选）
- [ ] 创建 `RandomLoadBalancer` 实现类
  - 使用 `Random` 随机选择实例

#### 5.4 集成测试
- [ ] 启动多个后端服务实例
- [ ] 验证负载均衡效果
- [ ] 验证请求分布均匀性

### 验收标准
- 轮询算法能够均匀分配请求
- 多实例场景下负载均衡正常工作
- 单实例场景下不会出错

---

## 迭代 6：MaRpc 插件实现（第 6 周）

### 目标
实现 MaRpc 插件，集成服务发现和负载均衡。

### 任务清单

#### 6.1 MaRpcPlugin 实现
- [ ] 创建 `MaRpcPlugin` 类
  - 继承 `AbstractGatewayPlugin`
  - 支持路径：`/gw/marpc/{service}`
  - 注入 `RegistryCenter` 和 `LoadBalancer`

#### 6.2 服务发现逻辑
- [ ] 从请求路径解析服务名
- [ ] 调用 `RegistryCenter.fetch(service)` 获取实例列表
- [ ] 处理服务不存在的情况

#### 6.3 负载均衡逻辑
- [ ] 使用 `LoadBalancer.choose()` 选择实例
- [ ] 构建目标 URL
- [ ] 转发请求到选中的实例

#### 6.4 响应处理
- [ ] 添加响应头 `ma.gw.plugin: marpc`
- [ ] 返回后端服务响应
- [ ] 处理异常情况

### 验收标准
- 能够通过服务名调用 RPC 服务
- 负载均衡正常工作
- 服务不存在时返回友好错误

---

## 迭代 7：测试和优化（第 7 周）

### 目标
完善测试用例，优化性能和代码质量。

### 任务清单

#### 7.1 单元测试
- [ ] 为所有核心类编写单元测试
  - `GatewayWebHandler` 测试
  - `DirectPlugin` 测试
  - `MaRpcPlugin` 测试
  - `LoadBalancer` 测试
  - `RegistryCenter` 测试

#### 7.2 集成测试
- [ ] 编写端到端集成测试
- [ ] 测试完整的请求流程
- [ ] 测试异常场景

#### 7.3 性能测试
- [ ] 使用 Apache Bench 进行压力测试
- [ ] 分析性能瓶颈
- [ ] 优化响应时间

#### 7.4 代码优化
- [ ] 代码审查和重构
- [ ] 添加必要的注释
- [ ] 优化异常处理
- [ ] 优化日志输出

#### 7.5 文档完善
- [ ] 编写 HTTP 测试文件（gw.http）
- [ ] 更新 README.md
- [ ] 更新 CLAUDE.md

### 验收标准
- 测试覆盖率达到 80% 以上
- 所有测试用例通过
- 性能满足预期（QPS > 1000）
- 文档完整清晰

---

## 迭代 8：扩展功能（第 8 周及以后）

### 可选功能列表

#### 8.1 更多负载均衡策略
- [ ] 加权轮询
- [ ] 一致性哈希
- [ ] 最少连接数

#### 8.2 限流熔断
- [ ] 基于令牌桶的限流
- [ ] 基于滑动窗口的限流
- [ ] 熔断器实现（Circuit Breaker）

#### 8.3 认证授权
- [ ] JWT Token 验证
- [ ] API Key 认证
- [ ] OAuth2 集成

#### 8.4 监控和日志
- [ ] 集成 Micrometer 指标
- [ ] 请求日志记录
- [ ] 性能监控面板

#### 8.5 动态配置
- [ ] 动态路由配置
- [ ] 插件热加载
- [ ] 配置中心集成

---

## 技术栈

### 核心依赖
- Spring Boot 4.0.3
- Spring WebFlux
- Project Reactor
- Java 17
- Maven

### 可选依赖
- MaRpc Core（RPC 框架）
- Lombok（代码简化）
- Micrometer（监控指标）
- Resilience4j（熔断限流）

---

## 开发规范

### 代码规范
- 使用 Lombok 简化代码
- 所有公共方法添加 Javadoc 注释
- 遵循 Spring Boot 最佳实践
- 使用响应式编程风格（Mono/Flux）

### 命名规范
- 包名：`com.malinghan.magateway`
- 过滤器：`*Filter`
- 插件：`*Plugin`
- 配置类：`*Config`

### Git 提交规范
- feat: 新功能
- fix: 修复 bug
- refactor: 重构
- test: 测试
- docs: 文档

---

## 里程碑

- **M1（第 2 周）**: 基础框架 + 过滤器链
- **M2（第 4 周）**: Direct 插件 + 服务注册中心
- **M3（第 6 周）**: 负载均衡 + MaRpc 插件
- **M4（第 7 周）**: 测试完善 + 文档完善
- **M5（第 8 周+）**: 扩展功能

---

## 风险和挑战

### 技术风险
1. **响应式编程学习曲线**: 团队需要熟悉 Reactor 编程模型
2. **性能优化**: 需要持续监控和优化性能
3. **异常处理**: 响应式流中的异常处理较为复杂

### 解决方案
1. 提供响应式编程培训和文档
2. 使用性能测试工具持续监控
3. 建立统一的异常处理机制

---

## 总结

本计划将 MaGateway 的开发分为 8 个迭代，每个迭代聚焦一个核心功能模块。前 7 周完成核心功能，第 8 周开始可以根据实际需求添加扩展功能。整个开发过程遵循敏捷开发原则，每个迭代都有明确的目标和验收标准。