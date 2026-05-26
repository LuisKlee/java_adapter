# Java Adapter 插件

这是一个独立目录的 Neo-MoFox 适配器插件，用于把 Java 服务接入现有插件系统。

## 目录结构

- `plugin.py`：Python 侧 Adapter（继承 `BaseAdapter`）
- `config.py`：插件配置定义
- `manifest.json`：插件声明
cd plugins/multilingual_adapters/java_adapter/java_bridge

## 工作方式

1. Java 服务通过 `POST /ingest` 写入平台事件。
2. Python Adapter 定时调用 `GET /poll` 拉取事件，转换为 `MessageEnvelope` 推给 Core。
 `plugins/multilingual_adapters/java_adapter/MOD使用与开发指南.md`
## 使用步骤

1. 启动 Java 示例服务：

```bash
cd plugins/java_adapter/java_bridge
mvn spring-boot:run
```

2. 启动 Neo-MoFox：

```bash
uv run main.py
```

3. 根据生成的配置文件调整参数：

- `config/plugins/java_adapter/config.toml`
- `bridge.base_url` 指向 Java 服务地址，默认 `http://127.0.0.1:18080`

4. 模拟上行事件：

```bash
curl -X POST http://127.0.0.1:18080/ingest \
  -H "Content-Type: application/json" \
  -d "{\"messageId\":\"m-1\",\"userId\":\"u-1\",\"text\":\"hello from java\"}"
```

## 说明

- 当前示例以文本消息为主，便于先跑通链路。
- 若要支持富文本或平台协议映射，可在 `JavaBridgeAdapter.from_platform_message()` 和 `_send_platform_message()` 中扩展。

## 开发文档

- 详见《MOD使用与开发指南》：`plugins/java_adapter/MOD使用与开发指南.md`
