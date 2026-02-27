# MaGateway

基于 Spring WebFlux 的响应式 API 网关，支持插件化架构和过滤器链，可与 MaRpc 框架无缝集成。

## 项目介绍

MaGateway 是一个轻量级、高性能的 API 网关，采用响应式编程模型构建。它提供了灵活的插件机制和过滤器链，支持多种路由策略和负载均衡算法，可以作为微服务架构中的统一入口。

### 核心特性

- **响应式架构**: 基于 Spring WebFlux 和 Project Reactor，支持高并发非阻塞处理
- **插件化设计**: 支持自定义插件扩展，内置 Direct 和 MaRpc 两种插件
- **过滤器链**: 支持请求前置处理和响应后置处理
- **服务发现**: 集成 MaRegistry 注册中心，自动发现服务实例
- **负载均衡**: 支持轮询等多种负载均衡策略
- **灵活路由**: 支持基于路径的动态路由

## 项目架构

### 架构图

```
┌─────────────────────────────────────────────────────────┐
│                      Client Request                      │
└───────────────────────────┬─────────────────────────────┘
                            │
                            ▼
┌─────────────────────────────────────────────────────────┐
│                  GatewayWebHandler                       │
│                  (Port: 8888)                            │
└───────────────────────────┬─────────────────────────────┘
                            │
                            ▼
┌─────────────────────────────────────────────────────────┐
│                   GatewayFilter Chain                    │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐  │
│  │  DemoFilter  │→ │ PreWebFilter │→ │PostWebFilter │  │
│  └──────────────┘  └──────────────┘  └──────────────┘  │
└───────────────────────────┬─────────────────────────────┘
                            │
                            ▼
┌─────────────────────────────────────────────────────────┐
│                  GatewayPlugin Chain                     │
│  ┌──────────────┐         ┌──────────────┐             │
│  │ DirectPlugin │         │ MaRpcPlugin  │             │
│  │  /gw/direct  │         │  /gw/marpc   │             │
│  └──────┬───────┘         └──────┬───────┘             │
│         │                        │                      │
│         │                        ▼                      │
│         │              ┌──────────────────┐             │
│         │              │ RegistryCenter   │             │
│         │              │ (MaRegistry)     │             │
│         │              └──────────────────┘             │
└─────────┼────────────────────────┼───────────────────────┘
          │                        │
          ▼                        ▼
┌──────────────────┐    ┌──────────────────┐
│  Backend Service │    │  RPC Provider    │
│  (Direct Proxy)  │    │  (Load Balanced) │
└──────────────────┘    └──────────────────┘
```

### 核心组件

#### 1. GatewayWebHandler
- 网关请求处理入口
- 管理过滤器链和插件链的执行
- 路径: `/gw/**`

#### 2. GatewayFilter
过滤器接口，用于请求预处理和响应后处理：
- `DemoFilter`: 示例过滤器，打印请求头信息
- `GatewayWebFilter`: 前置 Web 过滤器
- `GatewayPostWebFilter`: 后置 Web 过滤器

#### 3. GatewayPlugin
插件接口，实现具体的路由和代理逻辑：
- `DirectPlugin`: 直接代理插件，支持指定后端服务地址
- `MaRpcPlugin`: RPC 插件，集成服务发现和负载均衡

#### 4. GatewayPluginChain
插件责任链，按顺序执行匹配的插件

#### 5. RegistryCenter
服务注册中心，用于服务发现和实例管理

### 目录结构

```
magateway/
├── src/
│   ├── main/
│   │   ├── java/com/malinghan/magateway/
│   │   │   ├── MagatewayApplication.java          # 应用启动类
│   │   │   ├── GatewayConfig.java                 # 网关配置
│   │   │   ├── GatewayFilter.java                 # 过滤器接口
│   │   │   ├── GatewayPlugin.java                 # 插件接口
│   │   │   ├── GatewayPluginChain.java            # 插件链接口
│   │   │   ├── AbstractGatewayPlugin.java         # 抽象插件基类
│   │   │   ├── DefaultGatewayPluginChain.java     # 默认插件链实现
│   │   │   ├── filter/
│   │   │   │   └── DemoFilter.java                # 示例过滤器
│   │   │   ├── plugin/
│   │   │   │   ├── DirectPlugin.java              # 直接代理插件
│   │   │   │   └── MaRpcPlugin.java               # RPC 插件
│   │   │   └── web/
│   │   │       ├── handler/
│   │   │       │   └── GatewayWebHandler.java     # Web 处理器
│   │   │       └── filter/
│   │   │           ├── GatewayWebFilter.java      # 前置过滤器
│   │   │           └── GatewayPostWebFilter.java  # 后置过滤器
│   │   └── resources/
│   │       └── application.yml                     # 应用配置
│   └── test/
│       └── java/com/malinghan/magateway/
│           └── MagatewayApplicationTests.java      # 测试类
├── gw.http                                         # HTTP 测试文件
└── pom.xml                                         # Maven 配置
```

## 功能清单

### 已实现功能

- [x] 响应式 Web 处理器
- [x] 过滤器链机制
- [x] 插件链机制（责任链模式）
- [x] Direct 直接代理插件
- [x] MaRpc 插件（支持服务发现）
- [x] 轮询负载均衡
- [x] 服务注册中心集成
- [x] 自定义响应头（版本、插件信息）
- [x] 基于路径的路由匹配

### 待扩展功能

- [ ] 更多负载均衡策略（随机、加权、一致性哈希）
- [ ] 限流熔断
- [ ] 认证授权
- [ ] 请求日志和监控
- [ ] 动态路由配置
- [ ] 插件热加载
- [ ] 缓存支持
- [ ] 协议转换（HTTP/gRPC）

## 快速开始

### 环境要求

- JDK 17+
- Maven 3.6+
- MaRegistry 注册中心（用于 MaRpc 插件）

### 安装步骤

1. 克隆项目

```bash
git clone <repository-url>
cd magateway
```

2. 编译项目

```bash
mvn clean install
```

3. 配置注册中心

编辑 `src/main/resources/application.yml`：

```yaml
spring:
  application:
    name: magateway

server:
  port: 8888

maregistry:
  servers: http://localhost:8484
```

4. 启动网关

```bash
mvn spring-boot:run
```

或者运行打包后的 jar：

```bash
java -jar target/ma-gateway-0.0.1-SNAPSHOT.jar
```

### 使用示例

#### 1. Direct 插件 - 直接代理

不指定后端地址（回显请求体）：

```bash
curl -X POST http://localhost:8888/gw/direct/com.malinghan.marpc.demo.api.UserService \
  -H "Content-Type: application/json" \
  -d '{
    "service": "com.malinghan.marpc.demo.api.UserService",
    "methodSign": "findById@1_int",
    "args": [100]
  }'
```

指定后端地址：

```bash
curl -X POST "http://localhost:8888/gw/direct/com.malinghan.marpc.demo.api.UserService?backend=http://localhost:8081/marpc" \
  -H "Content-Type: application/json" \
  -d '{
    "service": "com.malinghan.marpc.demo.api.UserService",
    "methodSign": "findById@1_int",
    "args": [100]
  }'
```

#### 2. MaRpc 插件 - 服务发现和负载均衡

```bash
curl -X POST http://localhost:8888/gw/marpc/com.malinghan.marpc.demo.api.UserService \
  -H "Content-Type: application/json" \
  -d '{
    "service": "com.malinghan.marpc.demo.api.UserService",
    "methodSign": "findById@1_int",
    "args": [100]
  }'
```

该请求会：
1. 从注册中心获取服务实例列表
2. 使用轮询算法选择一个实例
3. 转发请求到选中的实例
4. 返回响应结果

#### 响应头说明

网关会在响应中添加以下自定义头：

- `ma.gw.version`: 网关版本号
- `ma.gw.plugin`: 处理请求的插件名称

## 测试流程

### 单元测试

运行所有测试：

```bash
mvn test
```

运行特定测试：

```bash
mvn test -Dtest=MagatewayApplicationTests
```

### 集成测试

1. 启动 MaRegistry 注册中心

```bash
# 确保注册中心运行在 http://localhost:8484
```

2. 启动 RPC 服务提供者

```bash
# 启动至少一个 RPC 服务实例，并注册到注册中心
```

3. 启动网关

```bash
mvn spring-boot:run
```

4. 使用 HTTP 客户端测试

项目提供了 `gw.http` 文件，可以使用 IntelliJ IDEA 或 VS Code 的 REST Client 插件直接运行测试：

- 测试 Direct 插件（无后端）
- 测试 Direct 插件（指定后端）
- 测试 MaRpc 插件

### 性能测试

使用 Apache Bench 进行压力测试：

```bash
ab -n 10000 -c 100 -p request.json -T application/json \
  http://localhost:8888/gw/direct/com.malinghan.marpc.demo.api.UserService
```

## 技术栈

- **Spring Boot 4.0.3**: 应用框架
- **Spring WebFlux**: 响应式 Web 框架
- **Project Reactor**: 响应式编程库
- **MaRpc Core**: RPC 框架和服务发现
- **Lombok**: 简化 Java 代码
- **Maven**: 项目构建工具

## 开发指南

### 自定义过滤器

实现 `GatewayFilter` 接口：

```java
@Component
public class CustomFilter implements GatewayFilter {
    @Override
    public Mono<Void> filter(ServerWebExchange exchange) {
        // 前置处理逻辑
        System.out.println("Custom filter processing...");
        return Mono.empty();
    }
}
```

### 自定义插件

继承 `AbstractGatewayPlugin` 类：

```java
@Component("custom")
public class CustomPlugin extends AbstractGatewayPlugin {

    @Override
    public String getName() {
        return "custom";
    }

    @Override
    public boolean doSupport(ServerWebExchange exchange) {
        return exchange.getRequest().getPath().value()
            .startsWith(GATEWAY_PREFIX + "/custom/");
    }

    @Override
    public Mono<Void> doHandle(ServerWebExchange exchange, GatewayPluginChain chain) {
        // 插件处理逻辑
        return chain.handle(exchange);
    }
}
```

## 配置说明

### application.yml

```yaml
spring:
  application:
    name: magateway          # 应用名称

server:
  port: 8888                 # 网关监听端口

maregistry:
  servers: http://localhost:8484  # 注册中心地址
```

## 许可证

本项目采用 Apache License 2.0 许可证。

## 作者

malinghan (malinghan@example.com)

## 贡献

欢迎提交 Issue 和 Pull Request！