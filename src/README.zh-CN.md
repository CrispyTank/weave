# 源码布局说明（W-001 → W-1.0）

本文是 [英文源码布局说明](README.md) 的中文版。

## 目录结构

- `src/main/java/weave/` —— 框架核心。
  - `core/` —— 公共门面/注册表（`WeaveFramework`）、有序转换管线
    （`TransformPipeline`）、生成成员命名约定（`GeneratedMemberNames`）。
  - `registry/` —— 不可变的访问器/调用器/拦截绑定记录。
  - `internal/` —— ASM 转换器（访问器、调用器、拦截器）与字节码发射辅助；
    不属于公共 API。
  - `intercept/` —— 钩子种类、回调形状、宿主侧分发器与不可变观测记录。
  - `loading/` —— 加载器钩子、转换类加载器、类字节来源、重载身份与支持标记。
  - `validity/` —— 门禁契约与 ASM 有效性门禁。
  - `descriptor/`、`registration/`、`transform/`、`accessor/`、`invoker/` ——
    W-003 保留的模型契约。
- `src/demo/java/weave/demo/` —— 未改动的纯脚手架 POJO：
  - `DemoTargetPlain` —— 实例字段、私有方法、公开返回值、可覆写方法。
  - `DemoTargetStateful` —— 可变计数器 + 有序副作用日志。
  - `DemoTargetInheritance` —— 父类/子类层级关系。
  - `DemoTargetStatic` —— 静态字段与静态方法。
- `src/demo/java/weave/synthetic/` —— W-1.0 合成 MC 模组样目标
  （`SyntheticModItem`）与独立验证 runner（`SyntheticVerificationRunner`）。
- `src/test/java/weave/harness/` —— 占位特征测试类，每个框架面一个。Javadoc
  列出计划断言；方法体为空 TODO。

## 状态

- 核心管线：在 JDK 17 基线下经 `scripts/check.sh` 编译干净（`--release 17`
  `-Xlint:all`）；runner 在隔离加载器内对合成目标端到端跑通（43/43 观测，
  含 8 线程并发探针）。
- 演示 POJO：已编译并通过运行时冒烟测试（JDK 17，18/18 冒烟检查通过）；
  未对其施加任何 Weave 转换。
- 计划测试断言：**尚未执行**。占位类可编译，但没有 JUnit 断言被加载或运行。
- 延后：WRAP 嵌套调用包裹、`@ModifyVariable`、字段访问重定向、shadow 绑定、
  `@WrapOperation`、真实 Minecraft/模组加载器运行时、重载重定义。
- 计划断言、测试面与演示目标映射，见
  `docs/orchestration/W-001-HARNESS-CONTRACT.md`。
