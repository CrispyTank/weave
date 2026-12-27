# Weave —— JVM Mixin / 类注入框架 测试与加固

本文是 [English README](README.md) 的中文版。

本仓库面向 **Weave**——一个在本树内从零编写的 JVM Mixin / 类注入框架（ADR-0002）。
仓库包含可复用的核心管线、合成验证目标与 runner、测试脚手架、特征测试计划、
评审台账与治理记录。

## 当前状态（W-2.1）

- **核心**：`src/main/java/weave/` 下为可复用、由描述符驱动的 ASM 管线：公共门面/注册表、
  有序转换管线、访问器/调用器/HEAD/RETURN_MODIFY/CANCEL/THROW/REDIRECT/MODIFY_ARG 转换器、
  有效性门禁与加载器钩子；HEAD 钩子也可作用于构造器（`<init>`）。
  绑定按匹配器 + 描述符注册；新增目标无需改动转换器内部。
- **已验证**：管线在隔离加载器内对合成目标 `weave.synthetic.SyntheticModItem` 端到端跑通。
  独立 runner 报告 43/43 观测（单线程访问器/调用器/拦截 + 8 线程并发注册/加载/使用探针；
  已确认每个加载身份只转换一次）。观测日志有界（超容量淘汰最旧条目，容量可配置）；
  THROW 钩子捕获逃逸异常，回调可原样重抛，也可吞掉异常并返回替换值。
  REDIRECT 跳过匹配到的内部调用并返回回调替换值；MODIFY_ARG 以回调调整后的参数继续原调用。
  绑定按 阶段 → 优先级 → 注册 ID 的确定性顺序解析；同一方法上的多个 HEAD 钩子按声明顺序触发；
  调用桩为合成静态方法，接收者作为显式首参，外部对象接收者保持类型兼容；
  对接口（INVOKEINTERFACE）调用的 MODIFY_ARG 绑定会被优雅拒绝。
- **工具链**：按 ADR-0003 采用 JDK 17 基线（`/home/user/jdk/jdk-17.0.21.1+2/`，
  `--release 17`）；PATH 上的 Java 11 JRE 不是受支持的运行时。唯一第三方依赖是内置的
  ASM 9.7 jar（BSD-3-Clause）。
- **脚手架**：7 个特征测试占位骨架 + 4 个纯 POJO 演示目标。演示 POJO 仍保持 18/18 冒烟；
  计划中的 harness 断言**尚未执行**（占位类可编译，但没有任何 JUnit 断言被加载或运行）。
- **延后**：WRAP 嵌套调用包裹；`@ModifyVariable` 局部变量钩子；字段访问重定向；
  shadow 绑定；`@WrapOperation`；接口（INVOKEINTERFACE）调用上的 MODIFY_ARG；
  SafeClassWriter 公共父类解析（当前回落 `Object`）；
  真实 Minecraft / Fabric / NeoForge / Forge 运行时注入；重载重定义。本文档不宣称
  任何 Minecraft 或模组加载器兼容性。
- **W-1.1 对接**：接缝已与自研加载器联合验证（仓库 `CrispyTank/we_loader`，加载器 2.0.0
  `53ba8d9`）：离线联合构建编译干净，加载器内置套件对本树 vendored 核心报告 234 项检查
  全部通过、0 失败。SPI 与适配器保持不变；经本管线对真实 MC 目标的注入仍未验证。详见
  `docs/orchestration/W-1.1-LOADER-RECON.md`。
- **评审**：W-001 冷评审 **ship**；W-002 冷复审 **ship**；W-003 冷评审 **ship**；
  W-1.0 冷评审 **PASS-WITH-MINORS**，次要问题已修复并复测通过。评审方为内部冷上下文子代理，只读不改码。

## 目录结构

```
src/
  main/java/weave/
    core/        # 门面/注册表、有序管线、生成成员命名
    registry/    # 不可变的访问器/调用器/拦截绑定记录
    internal/    # ASM 转换器与字节码发射辅助
    intercept/   # 钩子类型、回调、分发器、观测记录
    loading/     # 加载器钩子、转换类加载器、重载身份
    validity/    # 门禁契约 + ASM 有效性门禁
    accessor/ invoker/ descriptor/ registration/ transform/  # 模型契约
  demo/java/
    weave/demo/       # 未改动的纯 POJO 脚手架目标
    weave/synthetic/  # 合成 MC 模组样目标 + 验证 runner
  test/java/weave/harness/  # 占位测试骨架（断言 NOT EXECUTED）
scripts/
  check.sh             # 编译门禁：main+demo+test，类路径含 ASM jar，-Xlint:all
  run-synthetic.sh     # 编译并在 JDK 17 下运行合成验证
docs/
  orchestration/       # 目标、发现、评审简报/报告、状态、交付协议
  decisions/           # ADR 决策记录
  modules/             # 模块 FOR / NOT FOR 边界
  THIRD_PARTY_NOTICES.md  # ASM 9.7 BSD-3-Clause 归属说明
AGENTS.md                  # 协作纪律
SECURITY-ASSESSMENT.md     # 安全基线（首包交付）
LICENSE                    # Weave 自研许可证
```

## 如何编译 / 使用

1. **编译门禁**：在工作树根目录运行 `scripts/check.sh`。脚本显式钉住 JDK 17 编译器
   （可用 `WEAVE_JDK_HOME` 或 `JAVAC` 覆盖），把内置 ASM jar 放到编译类路径，将
   `src/main`、`src/demo`、`src/test` 编译到私有 `/tmp` 目录，采用 `--release 17
   -Xlint:all`；任一编译/告警失败即以非零码退出。构建产物不写入源码树。
2. **合成验证**：运行 `scripts/run-synthetic.sh`。它把 main + demo 编译到私有 `/tmp` 目录，
   在 JDK 17 JRE 上运行 `SyntheticVerificationRunner`；任一观测不符即以非零码退出。
   门禁在行为断言之前运行；并发探针确认无竞态、每个加载身份只转换一次。
3. **演示冒烟**：四个纯 POJO 目标由独立的 `/tmp` 冒烟探针校验（18/18 基线）；
   它们不含框架代码。
4. **评审**：所有改动走内部冷上下文评审；评审方只读，返回证据 + 严重度 + 裁决。

### 编译命令速查

```bash
# 编译门禁（默认使用盘外 JDK 17.0.21.1）
./scripts/check.sh

# 合成目标验证（单线程观测 + 8 线程探针）
./scripts/run-synthetic.sh

# 若本机另有 JDK 17+，可覆盖工具链
WEAVE_JDK_HOME=/path/to/jdk17-or-newer ./scripts/check.sh
JAVAC=/path/to/javac ./scripts/check.sh
```

## 并发与冲突隔离（1.0）

- 注册表使用 copy-on-write 列表；管线发布不可变快照，并发注册不会在共享数组上产生竞态。
- 加载器在标准类加载锁守卫下按名称缓存转换结果；每个加载身份只转换一次，
  保存的字节为防御性拷贝。
- 每个绑定绑定到自己的目标 + 描述符；绑定之间不共享可变状态。生成的访问器/调用器
  成员带 `weave$` 命名空间，命名冲突时拒绝该绑定，而不是覆盖既有成员。
- 与真实 Fabric/NeoForge/Forge/加载器 API 之间的行为型 mixin 冲突属于 W-1.1 验证，
  1.0 既未解决也未宣称已解决。

## 关键文档

- [English README](README.md)
- [贡献者列表](CONTRIBUTORS.md) — 所有提交的作者与提交者均为 `mctlc2333`
- [第三方归属说明](docs/THIRD_PARTY_NOTICES.md)
- [交付协议](docs/orchestration/DELIVERY.md)
- [编排状态 / 环境事实](docs/orchestration/STATUS.md)
- [W-1.0 发现记录](docs/orchestration/W-1.0-FINDINGS.md)
- [脚手架测试面契约](docs/orchestration/W-001-HARNESS-CONTRACT.md)
- [评审台账](docs/orchestration/REVIEW_LEDGER.md)
