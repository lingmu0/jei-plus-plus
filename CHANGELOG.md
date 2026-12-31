# 更新日志 / Changelog

## 1.1.3 — 2027-01-01

### 中文

- 创造物品分类栏、右键分类选择弹窗及其翻页按钮、全部标签图标改为由资源文件驱动（`assets/jei_plus_plus/textures/gui/creative_tab*.png`），支持通过材质包完整替换。
- 修复部分模组料理/菜品配方（例如同时注册锅内预览槽与装碗产出槽的烹饪锅配方）在配方树中重复累加输出槽导致制作产出数量计算错误的问题。
- 修复在配方树中左键点击通用机械（Mekanism）气体/化学品节点无响应、无法打开 JEI 选择制作来源的问题；支持化学产出配方识别、Shift 自动解析、默认配方与 AE2 化学产出样板编码，并在 1.20.1 扩展支持气体、颜料、浆液与气体转换。
- 验证并适配最新 JEI 版本（1.20.1：`15.75.0.244`，1.21.1：`19.76.1.484`，26.1.2：`29.54.0.123`），保留对旧版 JEI 的兼容性。

### English

- Replaced hardcoded fills and icons in the creative-tab strip, right-click category selector, page buttons, and All-tab icon with resource-pack textures (`assets/jei_plus_plus/textures/gui/creative_tab*.png`).
- Fixed duplicated output counts in the recipe tree for modded cooking recipes that register identical display and output slots under `RecipeIngredientRole.OUTPUT` (such as cooking pot preview and plated result slots).
- Fixed left-clicking Mekanism gas/chemical nodes in the recipe tree doing nothing and preventing recipe source selection; added chemical output snapshot support, Shift auto-resolution, default recipes, AE2 chemical output pattern encoding, and full Gas/Pigment/Slurry/Gas Conversion support on 1.20.1.
- Verified compatibility with the latest JEI builds (1.20.1: `15.75.0.244`, 1.21.1: `19.76.1.484`, 26.1.2: `29.54.0.123`) while retaining legacy JEI compatibility.

## 1.1.2 — 2026-12-06

### 中文

- 修复同时安装 ExtendedAE Plus 时，配方树制作模式会导致 AE2 终端无法用 JEI 的「+」按钮转移配方的问题。
- AE2 终端的两种批量样板编码操作可以单独改键或禁用。按钮提示会显示配置中的按键。

### English

- Fixed JEI's recipe transfer button in AE2 terminals when ExtendedAE Plus is installed and recipe-tree crafting mode is active.
- Both AE2 bulk pattern encoding shortcuts can be rebound or disabled individually. The Encode button tooltip shows the configured keys.

## 1.1.1 — 2026-12-05

### 中文

- 修复旧版 JEI（包括 `15.20.0.132`）配方页的按钮重叠和悬浮提示叠字。
- 修复 JEI `15.56.0.205` 和 `15.62.0.219` 上隐藏原生配方书签按钮的选项。支持额外按钮接口的 JEI 版本会统一排列配方页按钮。

### English

- Fixed overlapping recipe buttons and tooltips on older JEI builds, including `15.20.0.132`.
- Fixed the option to hide JEI's native recipe bookmark button on `15.56.0.205` and `15.62.0.219`. Recipe buttons use JEI's layout when its extra-button API is available.

## 1.1.0a — 2026-11-22

### 中文

- 修复 Fabric 1.20.1、1.21.1 和 26.1.2 的 JEI++ 插件注册，恢复配方树、配方页的默认配方按钮及左下角的配方树图标。 [Issue #14](https://github.com/lingmu0/jei-plus-plus/issues/14)

### English

- Fixed JEI++ plugin registration on Fabric 1.20.1, 1.21.1, and 26.1.2, restoring recipe trees, the default-recipe button on recipe pages, and the sidebar recipe-tree icon. [Issue #14](https://github.com/lingmu0/jei-plus-plus/issues/14)

## 1.1.0 — 2026-11-21

### 中文

- 配方树支持通用机械的灌注材料。冶金灌注配方可以选用固体材料或灌注材料，候选材料提示框会显示正确的图标。
- 在 AE2 能识别通用机械化学品的环境中，配方树可批量制作包含灌注材料的处理样板。此功能需要服务端安装 JEI++。
- 支持精妙存储和精妙背包的合成升级。打开合成升级后，可以转移配方、按槽位容量分批自动合成，并高亮相关槽位。
- 修复新版 JEI 初始化物品列表和书签时的字节码校验错误，包括 1.21.1 的 JEI 19.70.0.469。保留旧版 JEI 兼容性。
- 调整合成模式书签的工作方块小图标层级，让悬浮提示显示在其上方。

### English

- Added Mekanism infusion chemicals to the recipe tree. Metallurgic Infuser recipes can use either solid materials or infusion chemicals, with the correct icons in the alternatives tooltip.
- When AE2 supports Mekanism chemical keys, recipe-tree bulk pattern encoding can include infusion chemicals in processing patterns. This feature requires JEI++ on the server.
- Added support for Crafting Upgrades in Sophisticated Storage and Sophisticated Backpacks. With the crafting upgrade open, the recipe tree can transfer recipes, craft in batches sized to the available slots, and highlight relevant slots.
- Fixed a bytecode verification error during ingredient-list and bookmark initialization on newer JEI builds, including JEI 19.70.0.469 on Minecraft 1.21.1. Older JEI releases remain supported.
- Moved the workstation icon on crafting-mode bookmarks below the tooltip layer.

## 1.0.8a — 2026-10-26

### 中文

- 修复新版 JEI 先按原生输入区域筛选事件，导致配方树按钮和创造物品分类栏无法响应的问题。
- 分类选择弹窗打开时优先接收输入，避免点击穿透到配方、书签或容器；移至最终绘制阶段，避免被配方界面覆盖。
- 恢复左下角配方树按钮的 JEI 原生皮肤、悬停和选中状态；侧栏没有空间时不再绘制悬空按钮。
- 修复分类页码行和分类图标行的滚轮事件被配方翻页处理器提前消耗的问题。
- 恢复额外滚轮导航：物品列表页码区域整页翻页，配方导航行与分类图标行切换。
- 保留旧版 JEI 输入分支，新增真实 JEI 输入场景的无游戏启动回归检查。

### English

- Fixed the recipe-tree button and creative item tabs not responding because newer JEI filters events against native input areas.
- Give the open category picker input priority over recipes, bookmarks, and containers, and render it in the final screen pass so recipes cannot cover it.
- Restore the native JEI skin, hover and selection states of the lower-left recipe-tree button, and hide it when the sidebar has no room.
- Handle category-page and category-icon wheel input before JEI's generic recipe-page handler consumes it.
- Restored extra wheel navigation for full-page ingredient-list paging and recipe/category navigation rows.
- Retained legacy JEI input paths and added headless regression coverage using real JEI input scenes.

## 1.0.8 — 2026-10-25

### 中文

- 额外适配 JEI 15.74.0.229（1.20.1）、19.70.0.458（1.21.1）与 29.47.0.111（26.1.2）的新版输入交互、分类导航和书签接口，保留旧版接口分支。
- 修复多级配方将同一输出槽的互斥候选当作同时产出，导致其他分支复用不存在的副产物而少算材料的问题；真正的多输出槽仍保留副产物。
- 快照使用无焦点的标准布局，并区分不同配方对象，避免界面打开顺序影响缓存内容。
- 修复旧节点需求数量残留和库存统计读取已扣除工作副本的问题；暂停界面内的库存刷新不再依赖游戏时间推进。
- 新增无图形界面的材料计算、JEI 输入桥和注入目标/直接调用兼容性检查。不将构建检查等同于游戏内整合包验证。

### English

- Added compatibility with JEI 15.74.0.229 (1.20.1), 19.70.0.458 (1.21.1), and 29.47.0.111 (26.1.2), including the new input interaction, category navigation, and bookmark paths, while retaining legacy API branches.
- Fixed nested recipes treating mutually exclusive alternatives in one output slot as simultaneous products, which could undercount materials in sibling branches. Genuine separate output slots still contribute byproducts.
- Cache canonical, unfocused recipe layouts and distinguish recipe objects so opening order does not contaminate snapshots.
- Clear stale node demand, retain the original inventory for stock totals, and refresh inventory in paused interfaces without relying on world ticks.
- Added headless material-planning, JEI input bridge, injection-target, and direct-call compatibility checks. Build checks are not an in-game modpack test.

## 1.0.7-1.20.1-fabric — 2026-10-11

### 中文

- 新增 Minecraft 1.20.1 的 Fabric 移植版本，保留对应分支的配方树、目录、分组、书签、分类弹窗、高亮与制作助手。
- 使用 Fabric 网络和可选服务端 AE2 样板通道；服务器未安装 JEI++ 时，其他客户端功能仍可用。
- 改用可热重载的原生 JSON 配置；分组、默认配方与配方树的存储位置保持不变。
- 适配 Fabric 流体容器、JEI 流体类型及 AE2 库存的流体计量单位，保留 JEI 新旧签名选择逻辑。
- 添加无游戏启动的配置回归、发布 JAR、客户端/服务端隔离与 JEI Mixin 目标检查。

### English

- Added the Minecraft 1.20.1 Fabric port, retaining recipe trees, ingredient directories, groups, bookmarks, the category picker, highlighting and crafting assistance.
- Switched to Fabric networking with an optional server-side AE2 pattern channel; other client features remain usable without server-side JEI++.
- Added native, live-reloading JSON settings; existing group, default-recipe and tree-session paths are unchanged.
- Adapted Fabric fluid containers, JEI fluid ingredients and AE2 fluid inventory units while retaining version-selected JEI signatures.
- Added non-launch config regression tests and release-JAR, sidedness and required JEI Mixin target checks. Optional mod integrations require a compatible Fabric release.

## 1.0.6 — 2026-09-27

### 中文

- 创造物品分类栏支持循环翻页，并新增分类选择弹窗：每行四个分类，左键切换，右键置顶/取消置顶；置顶顺序会影响分类显示顺序。
- 新增页码显示开关，以及配方多候选物品目录功能开关。
- 修复分类弹窗被底层物品贴图、高亮轮廓和 tooltip 遮挡的问题；弹窗打开时阻止选择底层物品。
- 打开容器中的物品现在会参与配方树库存计算，并按配方树需求高亮。
- 缓存配方快照和配方状态，减少多候选配方页面渲染时的重复扫描。
- Forge 1.20.1 与 NeoForge 1.21.1 版本号均更新至 1.0.6。

### English

- Creative item tabs now wrap when paging and include a category picker with four entries per row. Left-click selects a category; right-click pins or unpins it, and pin order determines display order.
- Added separate toggles for the page indicator and the multi-candidate recipe ingredient directory.
- Fixed the category picker being obscured by underlying item sprites, highlight outlines, and tooltips. Underlying items can no longer be selected while the picker is open.
- Items in an open container now count toward recipe-tree inventory and are highlighted according to recipe-tree requirements.
- Cached recipe snapshots and recipe status to reduce repeated scans while rendering recipe pages with many candidates.
- Updated both Forge 1.20.1 and NeoForge 1.21.1 builds to version 1.0.6.
