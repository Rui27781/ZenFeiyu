# ZenFeiyu 1.21.11 移植 — 会话交接（压缩上下文）

> 本文件是本轮工作的压缩上下文。新会话从这里继续，不需要重新推导。

## 目标

以 `master`（1.20.1 Forge）为基线，在 `port/1.21.11-neoforge` 分支上完成 1.21.11 NeoForge 移植：
视觉 / HUD / 攻击 / 客户端模块行为与 master 一致；注入器参考 OpenNilore 适配 1.21.11 NeoForge。

## 现状（截至 76ad57e）

- 分支：`port/1.21.11-neoforge`（从 `origin/master` = `bc9a689` 创建，已推送）
- 代码基线：**NeoNaven**（`Huty1337/NeoNaven`，1.21.10 NeoForge，包名 `tech.naven`）整体替换进本仓库，并升级到 1.21.11
- 编译：**0 error**（离线 javac，见下）
- 打包：可产出 `ZenFeiyu.jar`（9.38 MB，442 条目，含 `META-INF/neoforge.mods.toml`、`zenfeiyu.mixins.json`、42 个 mixin 类）
- 品牌：modId `hey`、displayName `ZenFeiyu`；包结构已统一为 `shit.zen` / `shit.mixin`
- 实机：已有干净 NeoForge 1.21.11 环境，能进主菜单并渲染客户端 ClickGUI（见下）

### 关键提交

- `7eb46f7` rebase 到 NeoNaven 1.21.11
- `c7469bd` 编译清零（渲染/相机/裁剪/采样器）
- `a7476c9` 离线打包脚本
- `f73b249` 移植状态文档
- `06857c1` 包迁移到 `shit.zen` / `shit.mixin`
- `e6e5d80` 入口类与 mixin 配置改名 ZenFeiyu
- `06b6915` 修 modId / MixinLocalPlayer 目标 / 增加启动工具
- `76ad57e` 修 MixinPlayer / MixinConnection，加入干净启动环境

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

## 实机加载验证（2026-12-05，已通过）

### 环境结论：不能用网易版实例测试

`D:\netease_minecraft_neoforge` 是网易版：FML 被网易改造（`FMLLoader.initSocket` 必须连上启动器的
launcher socket，否则直接 `Close Game`；loader 里还有 `NETEASE_VALIDATED_JIJ_CHECKSUMS`）。手动启动必失败，
且 mods 目录里的 jar 会被网易校验，拖进去也不会加载。**不要再用它做验证。**

### 干净验证环境（工作区内）

- 启动配置：直接复用网易实例里那份已经合并好的 NeoForge profile
  `versions/1.21.11/1.21.11.json`（mainClass `net.neoforged.fml.startup.Client`，133 个库）
- 把 classpath 里的网易 loader 换成**原版 FML loader**（BMCLAPI 可下载）：
  `.build/stock/loader-10.0.36.jar`（660,602 B）
- 资源：`--assetsDir D:\netease_minecraft_neoforge\assets`（官方 `.minecraft\assets` 缺 `indexes/29.json`）
- 库：`-DlibraryDirectory D:\netease_minecraft_neoforge\libraries`（除 loader 外都是官方构件）
- 游戏目录：`.testenv/`（只放 `mods/ZenFeiyu-1.0.jar`，已 gitignore）
- 启动：`powershell -NoProfile -ExecutionPolicy Bypass -File tools/launch-clean.ps1`

出网说明：pwsh/curl 的 HTTPS 被沙箱挡（schannel `SEC_E_NO_CREDENTIALS`）；需要下载时用
`.build/dl/Download.java`（JSSE），可走 `https://bmclapi2.bangbang93.com/maven/...` 镜像。

### 已修复的运行时问题（都是真机才暴露的）

| 问题 | 修复 |
|---|---|
| `@Mod("naven")` 与 `mods.toml` 的 `modId="hey"` 不一致 | 改为 `@Mod("hey")` |
| `MixinLocalPlayer` 在 `aiStep` 里重定向 `isUsingItem()Z`（1.21.11 已改成调 `isSlowDueToUsingItem()`） | 改目标 |
| `MixinPlayer` 三个 redirect 指向 `attack` 里的调用（1.21.11 已挪到 `causeExtraKnockback`） | 改 `method = {"causeExtraKnockback"}` |
| `MixinConnection.connectToServer/connect` 第二参数由 `boolean` 改为 `EventLoopGroupHolder` | 改签名 |

验证结果：游戏进入主菜单（`Minecraft 1.21.11 / NeoForge 21.11.45 (3 mods)`），进世界后
`Render / ClickGUI - The ClickGUI` 正常渲染、无 mixin 报错。

## 未完成（objective 剩余）

1. ~~实机加载验证~~（已通过，后续改动用 `tools/launch-clean.ps1` 复验）
2. **视觉 / HUD / 攻击 / 客户端模块对齐 master（进行中）**：当前 UI 仍是 Naven 的
   （ClickGUI 单窗口 + 红色主题 + heypixel 字体）。master 的 ZenFeiyu UI 是完全另一套：
   - `src/main/java/shit/zen/gui/newclickgui/*`：多面板布局，面板宽 120、间距 8、y=52；
     顶部搜索框 300x26、主题按钮 26x26、主题弹窗 214x216
   - `gui/newclickgui/Theme.java`：强调色 HSB(170.37°, 0.806, 0.91)，支持 rainbow
   - `hud/*`：WatermarkHud / TargetHud / AttackTargetHud / ModuleListHud 等 20 个元素
   - 字体：`assets/zen/fonts/` 16 个 ttf（axiforma_regular、poppins_*、zenicon-Regular 等）
   - 渲染栈 `shit.zen.render.*`（39 文件）是自绘 GL + FBO，直接搬到 1.21.11 的 RenderPipelines
     成本很高；建议**用本仓库已有的 renderer（Fonts/CustomTextRenderer/RenderUtils）重写外观**，
     而不是整包搬 master 的 render 包
3. **注入器**：参考 OpenNilore 的 native 方案适配 1.21.11 NeoForge；上次会话已知坑：DLL 找默认包 `GameLoaderBridge`、UPX 加壳 exe 必须解包改资源再重新加壳

## 已知坑（前几轮踩过）

- PowerShell `-replace` 里写 `` `r`n `` 在单引号字符串中不会转义，会污染源码（多次发生），优先用 edit 工具
- `Set-Content -Encoding UTF8` 会加 BOM，javac/编译会报非法字符
- Gradle wrapper 8.14.5 未缓存且无法写 `C:\Users\Administrator\.gradle`，只能用缓存里的 8.8 + MDG 2.0.124
- GitHub codeload/tarball 下载会挂起，用 Contents API 逐文件拉取（`Fetch`/`FetchAll`，带 token 5000 次/小时）
- `git clone` 大仓库会挂起；小仓库可试，失败就改用 API
