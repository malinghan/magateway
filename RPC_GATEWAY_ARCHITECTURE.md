# RPC 与网关架构分析

## 一、MaGateway 在 RPC 调用中的作用

### 1.1 核心功能

#### 服务发现与路由
```java
// MaRpcPlugin.java:42-45
String service = exchange.getRequest().getPath().value().substring(prefix.length());
ServiceMeta serviceMeta = ServiceMeta.builder().name(service)
        .app("app1").env("dev").namespace("public").build();
List<InstanceMeta> instanceMetas = rc.fetchAll(serviceMeta);
```

**作用：**
- 动态获取服务实例列表
- 支持多环境隔离（dev/test/prod）
- 支持命名空间隔离

#### 负载均衡
```java
// MaRpcPlugin.java:48
InstanceMeta instanceMeta = loadBalancer.choose(instanceMetas);
```

**当前实现：**
- 轮询算法（RoundRibonLoadBalancer）

**可扩展：**
- 随机
- 加权轮询
- 最少连接
- 一致性哈希

#### 协议转换
```
HTTP/JSON (外部) ──网关转换──> RPC (内部)
```

**示例请求：**
```bash
# 外部 HTTP 请求
POST /gw/marpc/com.malinghan.marpc.demo.api.UserService
Content-Type: application/json

{
  "service": "com.malinghan.marpc.demo.api.UserService",
  "methodSign": "findById@1_int",
  "args": [100]
}

# 网关转发为 RPC 调用
→ UserService.findById(100)
```

#### 统一治理
```java
// 过滤器链
1. DemoFilter: 打印请求头
2. GatewayWebFilter: 前置处理
3. GatewayPostWebFilter: 后置处理
```

**可以添加：**
- 认证授权
- 限流熔断
- 日志监控
- 链路追踪

## 二、企业架构模式对比

### 2.1 模式一：内部 RPC 直连（推荐用于内部服务）

```
┌─────────────┐                    ┌─────────────┐
│  订单服务   │ ──Dubbo/gRPC──>   │  用户服务   │
│ (Order)     │                    │  (User)     │
└─────────────┘                    └─────────────┘
       │                                  │
       └──────────> 注册中心 <────────────┘
                   (Nacos/Consul)
```

**优点：**
- ✅ 性能最优（直连，无额外跳转）
- ✅ 延迟最低（通常 < 5ms）
- ✅ 服务发现自动化
- ✅ 负载均衡内置

**缺点：**
- ❌ 缺乏统一治理
- ❌ 监控分散
- ❌ 协议耦合

**适用场景：**
- 内部微服务间调用
- 对性能要求极高的场景
- 服务数量可控（< 100）

### 2.2 模式二：外部流量经过网关（MaGateway 模式）

```
┌──────────┐
│ 外部客户端 │
│ (Web/App)│
└────┬─────┘
     │ HTTP
     ▼
┌─────────────────────────────────────┐
│         API Gateway                  │
│  ┌──────────┐  ┌──────────────┐    │
│  │ 认证授权  │  │  限流熔断    │    │
│  └──────────┘  └──────────────┘    │
│  ┌──────────┐  ┌──────────────┐    │
│  │ 协议转换  │  │  负载均衡    │    │
│  └──────────┘  └──────────────┘    │
└────┬────────────────────────────────┘
     │ RPC
     ▼
┌─────────────┐    ┌─────────────┐
│  订单服务   │    │  用户服务   │
└─────────────┘    └─────────────┘
```

**优点：**
- ✅ 统一入口，便于管理
- ✅ 协议转换（HTTP → RPC）
- ✅ 统一鉴权、限流、监控
- ✅ 对外屏蔽内部架构

**缺点：**
- ❌ 增加一跳延迟（通常 +2-5ms）
- ❌ 网关成为单点（需要高可用）
- ❌ 增加运维复杂度

**适用场景：**
- 对外提供 API 服务
- 需要统一治理
- 多协议支持（HTTP/WebSocket/gRPC）

### 2.3 模式三：混合模式（企业常见）⭐

```
┌──────────┐
│ 外部客户端 │
└────┬─────┘
     │ HTTP
     ▼
┌─────────────┐
│ API Gateway │ ← 外部流量走网关
└────┬────────┘
     │ RPC
     ▼
┌─────────────┐  RPC直连  ┌─────────────┐
│  订单服务   │ <──────> │  用户服务   │ ← 内部流量直连
└─────────────┘          └─────────────┘
     │                          │
     └────> 注册中心 <───────────┘
```

**特点：**
- 外部流量：经过网关（安全、治理）
- 内部流量：RPC 直连（性能）

**这是大多数企业的选择！**

### 2.4 模式四：服务网格（Service Mesh）

```
┌─────────────┐              ┌─────────────┐
│  订单服务   │              │  用户服务   │
└──────┬──────┘              └──────┬──────┘
       │                            │
       ▼                            ▼
┌─────────────┐              ┌─────────────┐
│   Sidecar   │ ──────────> │   Sidecar   │
│   (Envoy)   │              │   (Envoy)   │
└─────────────┘              └─────────────┘
       │                            │
       └──────> 控制平面 <───────────┘
              (Istio/Linkerd)
```

**优点：**
- ✅ 服务无感知（零侵入）
- ✅ 统一治理（流量管理、安全、可观测性）
- ✅ 多语言支持

**缺点：**
- ❌ 复杂度高
- ❌ 性能损耗（每次调用多一跳）
- ❌ 学习成本高

**适用场景：**
- 大规模微服务（> 100）
- 多语言混合架构
- 需要高级流量管理

## 三、MaGateway 的定位和价值

### 3.1 适用场景

#### ✅ 适合使用 MaGateway 的场景

1. **对外 API 服务**
   ```
   移动端/Web ──> MaGateway ──> 内部 RPC 服务
   ```

2. **协议转换**
   ```
   HTTP/REST ──> MaGateway ──> Dubbo/gRPC
   ```

3. **统一治理入口**
   - 认证授权
   - 限流熔断
   - 日志监控
   - API 版本管理

4. **多租户隔离**
   ```
   租户A ──> MaGateway ──> 服务实例组A
   租户B ──> MaGateway ──> 服务实例组B
   ```

#### ❌ 不适合使用 MaGateway 的场景

1. **内部服务间调用**
   ```
   订单服务 ──直接RPC──> 用户服务  (更快)
   ```

2. **对延迟极度敏感的场景**
   - 高频交易系统
   - 实时竞价系统
   - 游戏服务器

3. **大数据传输**
   - 文件上传/下载
   - 流媒体传输

### 3.2 性能对比

| 调用方式 | 平均延迟 | QPS | 适用场景 |
|---------|---------|-----|---------|
| RPC 直连 | 1-3ms | 10000+ | 内部服务 |
| 经过网关 | 3-8ms | 5000+ | 外部 API |
| 服务网格 | 2-5ms | 8000+ | 大规模微服务 |

### 3.3 企业实践建议

#### 小型团队（< 10 人，< 20 服务）
```
推荐：RPC 直连 + 简单网关
- 内部：Dubbo/gRPC 直连
- 外部：Nginx + MaGateway
```

#### 中型团队（10-50 人，20-100 服务）
```
推荐：混合模式
- 内部：RPC 直连
- 外部：API 网关（MaGateway/Spring Cloud Gateway）
- 治理：统一配置中心 + 监控
```

#### 大型团队（> 50 人，> 100 服务）
```
推荐：服务网格
- 所有流量：Service Mesh (Istio)
- 边缘流量：API 网关
- 治理：全链路追踪 + 可观测性平台
```

## 四、MaGateway 的改进建议

### 4.1 当前架构的优势

1. ✅ 插件化设计，易于扩展
2. ✅ 响应式编程，性能优秀
3. ✅ 过滤器链，灵活处理
4. ✅ 集成服务发现和负载均衡

### 4.2 可以增强的功能

#### 1. 认证授权
```java
@Component
public class AuthFilter implements GatewayFilter {
    @Override
    public Mono<Void> filter(ServerWebExchange exchange) {
        String token = exchange.getRequest().getHeaders().getFirst("Authorization");
        if (!validateToken(token)) {
            exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
            return exchange.getResponse().setComplete();
        }
        return Mono.empty();
    }
}
```

#### 2. 限流熔断
```java
@Component
public class RateLimitFilter implements GatewayFilter {
    private final RateLimiter rateLimiter = RateLimiter.create(1000); // 1000 QPS

    @Override
    public Mono<Void> filter(ServerWebExchange exchange) {
        if (!rateLimiter.tryAcquire()) {
            exchange.getResponse().setStatusCode(HttpStatus.TOO_MANY_REQUESTS);
            return exchange.getResponse().setComplete();
        }
        return Mono.empty();
    }
}
```

#### 3. 链路追踪
```java
@Component
public class TracingFilter implements GatewayFilter {
    @Override
    public Mono<Void> filter(ServerWebExchange exchange) {
        String traceId = UUID.randomUUID().toString();
        exchange.getRequest().mutate()
            .header("X-Trace-Id", traceId)
            .build();
        MDC.put("traceId", traceId);
        return Mono.empty();
    }
}
```

#### 4. 缓存支持
```java
@Component
public class CachePlugin extends AbstractGatewayPlugin {
    private final Cache<String, String> cache = CacheBuilder.newBuilder()
        .maximumSize(10000)
        .expireAfterWrite(5, TimeUnit.MINUTES)
        .build();

    @Override
    public Mono<Void> doHandle(ServerWebExchange exchange, GatewayPluginChain chain) {
        String cacheKey = buildCacheKey(exchange);
        String cached = cache.getIfPresent(cacheKey);
        if (cached != null) {
            return writeResponse(exchange, cached);
        }
        // 继续处理并缓存结果
        return chain.handle(exchange);
    }
}
```

## 五、总结

### RPC 是否都经过网关？

**答案：看场景**

| 流量类型 | 是否经过网关 | 原因 |
|---------|------------|------|
| 外部 → 内部 | ✅ 是 | 需要统一治理 |
| 内部 → 内部 | ❌ 否 | 性能优先 |
| 跨集群调用 | ✅ 可选 | 看安全需求 |

### MaGateway 的价值

1. **对外服务的统一入口**
2. **协议转换的桥梁**
3. **服务治理的载体**
4. **架构演进的基础**

### 最佳实践

```
┌────────────────────────────────────────┐
│         外部流量（经过网关）              │
│  移动端/Web ──> API Gateway ──> 服务    │
└────────────────────────────────────────┘

┌────────────────────────────────────────┐
│         内部流量（RPC 直连）              │
│  服务A ──> 注册中心 ──> 服务B           │
└────────────────────────────────────────┘
```

**这就是企业级微服务架构的标准做法！**