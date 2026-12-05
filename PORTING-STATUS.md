# 1.21.11 NeoForge 移植状态

基线：`master`（1.20.1 Forge）→ 分支 `port/1.21.11-neoforge`
当前代码基线：NeoNaven（NeoForge 1.21.10 工程）已升级到 1.21.11。

## 已完成

- 构建骨架：ModDevGradle 2.0.124、Java 21、NeoForge `21.11.45`、`neoforge.mods.toml`（modId `hey`）
- 映射迁移：`ResourceLocation → Identifier`、1.21.11 实体包重组（`animal/golem`、`animal/squid`、`npc/villager`、`projectile/arrow`）
- 渲染迁移：
  - `RenderType` → `client.renderer.rendertype.RenderType`
  - `RenderType.CompositeState` / `RenderStateShard` → `RenderSetup.builder(pipeline)`
  - `RenderType.debugQuads/lines` → `RenderTypeCompat`（`RenderPipelines.DEBUG_QUADS` 等）
  - `ShapeRenderer.addChainedFilledBoxVertices/renderLineBox` → `renderShape` + 手写线框
  - `TextureSetup.singleTexture` 需要 `GpuSampler`
  - `GuiGraphics` 构造新增 mouse 坐标
- 其他 API：`Camera.position()/blockPosition()/xRot()/yRot()`、`ClipContext.Fluid`、`DimensionType.hasSkyLight()`
- 离线构建：
  - `tools/build-offline.ps1`：delombok + javac（对 `minecraft-client-patched-21.11.45.jar` + NeoForge jar）
  - `tools/package-offline.ps1`：产出 `.build/ZenFeiyu.jar`
- 编译结果：**0 error**

## 未完成

1. 实机加载验证（mod 加载、mixin 生效、ClickGUI/HUD 渲染）
2. 与 `master` 的 ZenFeiyu 视觉/HUD/攻击/客户端模块对齐（当前仍是 Naven 的品牌与 UI）
3. 注入器按 OpenNilore 适配到 1.21.11 NeoForge

## 构建命令

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File tools/build-offline.ps1
powershell -NoProfile -ExecutionPolicy Bypass -File tools/package-offline.ps1
```

产物：`.build/ZenFeiyu.jar`（放入 1.21.11 NeoForge 实例 `mods/` 验证）

## 注意

- 离线构建依赖本机 `D:\netease_minecraft_neoforge\libraries` 与 JDK 21 路径，脚本内已写死，换机器需修改。
- 1.21.11 的渲染层与 1.20.1 差异很大，视觉模块需按 `RenderPipelines` 重写而不是简单改 import。
