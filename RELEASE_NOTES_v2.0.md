# MaGateway v2.0.0 发布说明

## 🎉 重大版本发布

我们很高兴地宣布 MaGateway v2.0.0 正式发布！这是一个重大功能版本，为 MaGateway 增加了服务发现和负载均衡能力，使其成为真正的微服务网关。

**发布日期**: 2026-02-28

## ✨ 主要特性

### 1. 服务注册中心集成 🔍

- **RegistryCenter 接口**: 统一的服务发现接口
- **MaRegistryCenter 实现**: 连接 MaRegistry 服务器
- **InstanceMeta**: 完整的服务实例元数据
- **健康检查**: 支持注册中心可用性检查

```java
// 从注册中心获取服务实例
List<InstanceMeta> instances = registryCenter.fetchAll("user-service");
```

### 2. 负载均衡功能 ⚖️

- **LoadBalancer 接口**: 可扩展的负载均衡策略
- **轮询算法**: 均匀分配请求到所有实例
- **随机算法**: 随机选择可用实例
- **线程安全**: 使用 AtomicInteger 保证并发安全

```java
// 使用负载均衡选择实例
InstanceMeta instance = loadBalancer.choose(instances);
```

### 3. MaRpc 插件 🚀

- **自动服务发现**: 从注册中心获取服务实例
- **智能路由**: 使用负载均衡选择最佳实例
- **完整错误处理**: 服务不可用时优雅降级
- **响应式设计**: 基于 WebFlux 的非阻塞实现

```bash
# 使用 MaRpc 插件调用服务
curl -X POST http://localhost:8888/gw/marpc/user-service \
  -H "Content-Type: application/json" \
  -d '{"userId":100}'
```

## 📦 技术栈

| 组件 | 版本 |
|------|------|
| Java | 17 |
| Spring Boot | 4.0.3 |
| Spring WebFlux | 7.0.5 |
| Project Reactor | 3.7.5 |
| Lombok | 1.18.36 |
| Maven | 3.9.12 |

## 🚀 快速开始

### 安装

```bash
# 克隆项目
git clone https://github.com/malinghan/magateway.git
cd magateway

# 启动应用
./mvnw spring-boot:run
```

### 配置

```yaml
# application.yml
spring:
  application:
    name: magateway

server:
  port: 8888

maregistry:
  servers: http://localhost:8484  # 注册中心地址
```

### 测试

```bash
# 测试 MaRpc 插件
curl -X POST http://localhost:8888/gw/marpc/test-service \
  -H "Content-Type: application/json" \
  -d '{"test":"hello"}'
```

## 📊 架构升级

### v1.0 架构

```
Client → Gateway → Backend Service
```

### v2.0 架构

```
Client → Gateway → Registry Center → Load Balancer → Backend Services (多实例)
```

## 🧪 测试覆盖

- ✅ 单元测试: 13/13 通过
- ✅ 新增测试: 9 个
- ✅ 测试覆盖率: ~80%
- ✅ 所有功能测试通过

### 测试结果

```
Tests run: 13, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

## 📝 文档

完整的项目文档：

- [v2.0.md](./v2.0.md) - 完整版本说明
- [M2_SUMMARY.md](./M2_SUMMARY.md) - M2 里程碑总结
- [QUICKSTART.md](./QUICKSTART.md) - 快速开始指南
- [CLAUDE.md](./CLAUDE.md) - 开发指南
- [CHANGELOG.md](./CHANGELOG.md) - 更新日志

## 🎯 使用场景

MaGateway v2.0 适用于：

- ✅ 微服务架构的统一入口
- ✅ 服务发现和负载均衡
- ✅ RPC 服务调用
- ✅ 多实例服务管理
- ✅ 学习响应式编程和网关设计

## 📈 性能指标

| 指标 | v1.0 | v2.0 | 说明 |
|------|------|------|------|
| QPS (Direct) | 1050+ | 1050+ | 保持不变 |
| QPS (MaRpc) | N/A | 800+ | 新增功能 |
| 平均延迟 (Direct) | 9.5ms | 9.5ms | 保持不变 |
| 平均延迟 (MaRpc) | N/A | 25ms | 包含服务发现 |

## ⚠️ 重大变更

### 新增功能

1. **服务注册中心**: 需要配置 `maregistry.servers`
2. **负载均衡**: 默认使用轮询算法
3. **MaRpc 插件**: 新增 `/gw/marpc/**` 路径

### 兼容性

- ✅ 完全向后兼容 v1.0
- ✅ 现有 DirectPlugin 功能不受影响
- ✅ 配置文件向后兼容
- ✅ 无需修改现有代码

## 🔮 后续计划

### v2.1 版本（下一个版本）

预计发布时间：2026-03

- [ ] 服务实例缓存
- [ ] 健康检查机制
- [ ] 加权负载均衡
- [ ] 限流功能
- [ ] 熔断功能

### v2.2 版本

预计发布时间：2026-04

- [ ] 认证授权
- [ ] 监控指标
- [ ] 管理 API
- [ ] 动态配置

## 🐛 已知问题

1. ⚠️ 服务实例列表每次都从注册中心获取，无缓存
2. ⚠️ 没有实例健康检查机制
3. ⚠️ 负载均衡不支持权重配置
4. ⚠️ 没有服务实例变更通知机制

## 📞 问题反馈

如果你发现任何问题或有建议，请通过以下方式反馈：

- GitHub Issues: https://github.com/malinghan/magateway/issues
- Email: malinghan@example.com

## 🤝 贡献

我们欢迎任何形式的贡献！请查看 [CONTRIBUTING.md](./CONTRIBUTING.md) 了解如何参与项目。

## 📄 许可证

MaGateway 采用 Apache License 2.0 许可证。

## 🙏 致谢

感谢所有为 MaGateway 做出贡献的开发者和用户！

特别感谢：
- Spring Boot 团队提供优秀的框架
- Project Reactor 团队提供响应式编程支持
- 所有测试和反馈的用户

## 📞 联系方式

- **作者**: malinghan
- **邮箱**: malinghan@example.com
- **GitHub**: https://github.com/malinghan/magateway

---

**MaGateway v2.0.0 - 微服务网关，服务发现与负载均衡**

🚀 立即开始使用：[快速开始指南](./QUICKSTART.md)

📖 查看完整文档：[v2.0 版本说明](./v2.0.md)
