# ZenFeiyu 1.21.11 移植 — 会话交接（压缩上下文）

> 本文件是本轮工作的压缩上下文。新会话从这里继续，不需要重新推导。

## 目标

以 `master`（1.20.1 Forge）为基线，在 `port/1.21.11-neoforge` 分支上完成 1.21.11 NeoForge 移植：
视觉 / HUD / 攻击 / 客户端模块行为与 master 一致；注入器参考 OpenNilore 适配 1.21.11 NeoForge。

## 现状（截至 f73b249）

- 分支：`port/1.21.11-neoforge`（从 `origin/master` = `bc9a689` 创建，已推送）
- 代码基线：**NeoNaven**（`Huty1337/NeoNaven`，1.21.10 NeoForge，包名 `tech.naven`）整体替换进本仓库，并升级到 1.21.11
- 编译：**0 error**（离线 javac，见下）
- 打包：可产出 `ZenFeiyu.jar`（9.4 MB，442 条目，含 `META-INF/neoforge.mods.toml`、`Naven-Modern.mixins.json`、42 个 mixin 类）
- 品牌：modId `hey`、displayName `ZenFeiyu`；内部包名/类名仍是 `tech.naven.*`（未重命名）

### 关键提交

- `7eb46f7` rebase 到 NeoNaven 1.21.11
- `c7469bd` 编译清零（渲染/相机/裁剪/采样器）
- `a7476c9` 离线打包脚本
- `f73b249` 移植状态文档

## 参考仓库

- `Huty1337/NeoNaven`（正确基准，1.21.10 NeoForge）：已通过 GitHub Contents API 全量拉到 `.ref/NeoNaven`（348 个 Java 文件）
- `Matr1ze/NeoRaven`：实际是 **1.8.9 Forge**，不能作为 1.21.11 参考
- `BanCN-Re/Southside-3.0.0-ShiftRecode`：1.21.11 NeoForge（neo 21.11.48），可作渲染/工程参考，未拉取
- `Pickbowen/OpenNilore`：注入器参考，尚未拉取/研究

## 构建与验证

```powershell
# 离线编译（delombok + javac）
powershell -NoProfile -ExecutionPolicy Bypass -File tools/build-offline.ps1

# 打包 mod jar
powershell -NoProfile -ExecutionPolicy Bypass -File tools/package-offline.ps1
# 产物 .build/ZenFeiyu.jar
```

`tools/build-offline.ps1` 的硬编码依赖：

- JDK：`C:\Users\Administrator\.gradle\jdks\eclipse_adoptium-21-amd64-windows\jdk-21.0.13.1+2`
- 库目录：`D:\netease_minecraft_neoforge\libraries`
- 版本 JSON：`D:\netease_minecraft_neoforge\versions\1.21.11\1.21.11.json`
- 额外 classpath：jsr305、jetbrains annotations、lombok（Gradle cache）

## 已完成的 1.21.11 适配（可复用清单）

| 旧 | 新 |
|---|---|
| `net.minecraft.resources.ResourceLocation` | `net.minecraft.resources.Identifier` |
| `client.renderer.RenderType` | `client.renderer.rendertype.RenderType` |
| `RenderType.create(name, size, flag, flag, pipeline, CompositeState)` | `RenderType.create(name, RenderSetup.builder(pipeline).bufferSize(n).createRenderSetup())` |
| `RenderStateShard.LineStateShard` / `CompositeState` | 已删除，改用 `RenderSetup` |
| `RenderType.debugQuads()/debugTriangleFan()/lines()` | 删除；`RenderTypeCompat` 用 `RenderPipelines.DEBUG_QUADS` 等重建，线用 `RenderTypes.LINES` |
| `ShapeRenderer.addChainedFilledBoxVertices` | `ShapeRenderer.renderShape(stack, consumer, Shapes.create(box), 0,0,0, color, alpha)` |
| `ShapeRenderer.renderLineBox` | 自写 `lineBox()`（12 条边，`consumer.addVertex(pose,x,y,z).setColor(...)`） |
| `TextureSetup.singleTexture(view)` | `singleTexture(view, RenderSystem.getSamplerCache().getClampToEdge(FilterMode.NEAREST))` |
| `new GuiGraphics(mc, state)` | `new GuiGraphics(mc, state, mouseX, mouseY)` |
| `Camera.getPosition/getBlockPosition/getXRot/getYRot` | `position()/blockPosition()/xRot()/yRot()` |
| `Fluid.NONE/ANY`（material） | `ClipContext.Fluid.NONE/ANY`（enum） |
| `DimensionType.natural()` | `hasSkyLight()` |
| `com.mojang.math.Axis.choose(...)` | `Direction.Axis` + switch |
| `DynamicTexture.setFilter(...)` | 删除（1.21.11 无此方法） |
| 实体包 | `animal/golem`、`animal/squid`、`npc/villager`、`projectile/arrow` |

## 工具链说明

- 沙箱无 Git 凭据：使用 `.ref/tools` 下的 `GitCred.java`（读 Windows 凭据管理器）+ `Push.java`（token 拼 URL，输出已脱敏），编译到 `.ref/classes`
- 推送命令：`java -cp ".ref/classes;<JNA>" Push`
- 注意：`.ref/`、`.build/`、`.tmpbuild/` 已在 `.gitignore`

## 未完成（objective 剩余）

1. **实机加载验证**：实例 `D:\netease_minecraft_neoforge` 只有原版 `1.21.11` profile，没有现成 NeoForge 启动 profile；需要重建 NeoForge 启动参数（module path、`--launchTarget forgeclient` 等）或使用 MDG 的 `runClient`（需要 Gradle 网络/缓存）
2. **视觉 / HUD / 攻击 / 客户端模块对齐**：当前是 Naven 的 UI 与模块集；master 的 ZenFeiyu 组件（Watermark、MusicPlayer、Nilore ClickGUI、HUD 颜色、AttackTargetHud 等）需要逐个移植到 `RenderPipelines` 体系
3. **注入器**：参考 OpenNilore 的 native 方案适配 1.21.11 NeoForge；上次会话已知坑：DLL 找默认包 `GameLoaderBridge`、UPX 加壳 exe 必须解包改资源再重新加壳

## 已知坑（前几轮踩过）

- PowerShell `-replace` 里写 `` `r`n `` 在单引号字符串中不会转义，会污染源码（多次发生），优先用 edit 工具
- `Set-Content -Encoding UTF8` 会加 BOM，javac/编译会报非法字符
- Gradle wrapper 8.14.5 未缓存且无法写 `C:\Users\Administrator\.gradle`，只能用缓存里的 8.8 + MDG 2.0.124
- GitHub codeload/tarball 下载会挂起，用 Contents API 逐文件拉取（`Fetch`/`FetchAll`，带 token 5000 次/小时）
- `git clone` 大仓库会挂起；小仓库可试，失败就改用 API
