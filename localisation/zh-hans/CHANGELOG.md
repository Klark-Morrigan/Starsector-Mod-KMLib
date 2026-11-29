# 更新日志

KMLib 的所有重要变更都记录在此。格式遵循 [Keep a Changelog](https://keepachangelog.com/en/1.1.0/)，项目遵守[语义化版本](https://semver.org/)。KMLib 及其使用方 Mod 的版本号递增条件定义在 [docs/dev/versioning.md](../../docs/dev/versioning.md) 中。

可复用的发布工作流会把与所发布版本相匹配的章节提取到 GitHub 发布说明中，因此每个已发布的版本都必须在此有对应章节。

## 索引

- [未发布](#unreleased)
- [0.5.2](#052---2026-10-07)
- [0.5.1](#051---2026-10-06)
- [0.5.0](#050---2026-10-05)
- [0.4.0](#040---2026-09-15)
- [0.3.1](#031---2026-09-15)
- [0.3.0](#030---2026-09-15)
- [0.2.0](#020---2026-09-14)
- [0.1.0](#010---2026-09-14)

## [Unreleased]

### 修复

- **更新检查器会以中文打开中文压缩包的更新日志**。
- **中文压缩包的控制台文字在英文旁附有中文译文**：KMLib 控制台指令的帮助在英文之上显示中文，指令输出的每条消息则显示其英文，待 Console Commands 的中文版能够显示中文时即可阅读。在此之前，中文会显示为 `?`，这是其 [Fossic 帖子中列出的已知问题](https://www.fossic.org/forum.php?mod=redirect&goto=findpost&ptid=14602&pid=299524)。

### 面向开发者

<details>
<summary>API、构建工具与测试夹具</summary>

#### 修复

- **中文更新日志链接：** 给定默认语言区域以外的 `locale` 时，`fill-version-file-template` 会把 `changelogURL` 指向 `localisation/<locale>/CHANGELOG.md`，即该语言区域的压缩包所附带的更新日志。不以 `CHANGELOG.md` 结尾的地址保持不变，并给出警告。
- **空白的势力 ID 视为没有势力**：`FactionRelations.createDispositionReader(SectorAPI)`、`NexerelinColoniser.establishColony(SectorAPI, MarketAPI, String, int)` 和 `NexerelinMarketTransfer.transferOwnership(SectorAPI, MarketAPI, String)` 不再把它交给星域查询。
- **`FactionAlliances.buildFrom(List)` 会跳过为 null 的记录**，`AllianceRecord(String, String, List)` 也把为 null 的成员列表读作空列表，与 `FactionAlliances` 读取为 null 的映射的方式一致。
- **`HighlightedMessage` 按片段在文本中出现的顺序将每行的片段交给游戏**，与 `HighlightedParagraph` 在其他各处的做法一致。此前，调换了槽位顺序的译文会在战役消息中丢失这些高亮。
- **`StarsectorFormat.formatPercent(float)` 四舍五入到最接近的整数百分比**，不再截断。浮点数把 `0.53` 存为 `0.52999997`，此前会显示为 52%。
- **`StarsectorPlayerFactionResolver.isPlayerFactionEstablished(SectorAPI)` 遵循游戏自身的规则**：判断星域的记忆中是否存有 `$shownFactionConfigDialog`，即 `Misc.isPlayerFactionSetUp()` 所读取的键。它原先的占位名称列表从未包含原版未命名时的 `"Your"`，因此未命名的玩家势力会被视为已设立。
- **`EntityOrbits.readFocusChain(SectorEntityToken)` 在遇到第二次出现的天体时结束**，此前一个循环会重复到深度上限为止。它的文档原先写着由外向内排列；实际上天体本身排在最前。
- **`RecordingListenerManager` 像游戏自身的管理器一样回答 `getListeners(Class)`、`hasListener(Object)` 和 `hasListenerOfClass(Class)`**：依据它所持有的、属于所查询类型的监听器作答，存档的排在临时的之前，不再一律回答为空。
- **每个地点的经济系统列表只读取一次**：`LocationMarkets.findNearestMarket(SectorAPI, LocationAPI, SectorEntityToken, Predicate)`、殖民地集合与 `SectorMarkets.readMarketIds(SectorAPI)` 此前各读取两次，使 `markets` 计数器把已列出的市场计了两遍。
- **`SectorStarSystems` 的批量读取对未列出任何星系的星域回答为空**，不再出错。
- **`KmlibStrings.splitIntoWords(String)` 和 `abbreviateToInitials(String)` 按 `Character.isWhitespace` 划分词**，即 `hasText(String)` 所读取的规则。此前它们不会在词之间的全角空格处划分，并会去掉首尾的控制字符。
- **`KmlibStrings.collectTexts(Iterable, Function)` 会去除所保留的每个文本的首尾空白**，与 `normaliseText(String)` 的做法一致。
- **在 `VanillaClaimBreakdownReader` 中，未指向任何势力的宣称势力标记会让星系无人宣称**，与原版的读法一致：标记为空白，或指向星域不认识的势力时，星系在权衡任何市场之前就判给了无人。此前读取器会把标记的文本报告为宣称方。
- **`RingPath.traceInsetRing(List, double, double, double[])` 会保留带有细长伸出部分的环的主体。** 内缩留下的折叠按环被赋予的绕行方向剔除，而不是按净面积。此前，伸出部分的折叠所围面积一旦大于主体，主体就会被剔除，路径沿折叠延伸。
- **`RingPath.getPoints()` 和 `collectPointsBetween(double, double)` 交回的是路径拐角的副本**，`collectStretchPoints(List)` 和 `collectSpansEndToEnd(double, double[])` 也是如此。此前，移动交回的点会连带移动路径自身的拐角。
- **`ScriptClasses.instantiateScript(String, Class)` 在类无法加载、或其用到的类型缺失时指出类名**：静态初始化器抛出异常、所需类型没有任何已安装的 Mod 提供，或该类型是游戏不允许 Mod 代码使用的。此前这些情况以 JVM 自身的错误抛出，不含类名。
- **`PlayerFleetOrbit.isPlayerFleetInOrbitOf(SectorAPI, SectorEntityToken, float)` 在玩家舰队位于另一个星系或超空间时返回 false。** 坐标只在所处位置内有效，而此前以旧名称存在时，该检查会跨位置比较坐标。

#### 新增

- **`AllianceRecord.findLeadFactionId()`**：联盟的盟主；联盟没有成员时为空。
- **`BaseProfilingReportCommand`**（位于 `kmlib.mods.console.commands`）：把性能分析器的采集结果写入游戏日志或将其清空的控制台指令。子类指定自己的指令名、通知所带的标签，以及逐帧视图所除以的 `ProfileSection`。
- **`Bounds.computeUnionBounds(List)`**：能容纳一组边界框的最小边界框。
- **`CampaignMapView.resolveClosingSectorMapState(GameReachReporter)`**：星图被关闭时所处的状态，用于玩家离开后仍在淡出的星图面板。
- **`ClaimBreakdownReaderSource`**（位于 `kmlib.starsector.systems.claims`）：一种 `ClaimReaderSource`，它打开的读取器还能解释所读取的宣称，因此一个来源即可同时服务星图的填充和解释填充的悬停框。
- **`ClaimDecreeReader`**（位于 `kmlib.starsector.systems.claims`）：星系的宣称势力标记所强加的势力，只需一次记忆读取，无需遍历殖民地。`StarSystems::readDecreedFactionId` 是原版绑定。
- **`ClockedTraverseFraction`**（位于 `kmlib.animation`）：按自上次转向以来经过的时间计算的 `TraverseFraction`，因此无需逐帧推进。中途转向时从过渡已到达的位置出发。
- **`ClosingCoreTabs`**（位于 `kmlib.starsector.ui.coreui`）：游戏已不再将其列为当前面板、却仍在绘制的面板。游戏会在已关闭面板的淡出结束之前，就将其从当前面板中清除。
- **`Colours.normaliseChannel(int)`**：把一个 0-255 的颜色通道换算为 GL 使用的 0..1 比例。
- **`CommodityBasePrices.findBasePrice(SettingsAPI, String)`**：商品的 `basePrice`；商品本身没有时，取其 `demandClass` 同类商品的值；两者都不为正时为空。
- **`CommodityMarketPrices`**（位于 `kmlib.starsector.commodities`）：各市场对一种商品的买入与卖出价格；非有限的报价视为没有报价。
  - `findUnitPrice(MarketAPI, String, PlayerTradeSide)`：单个市场的每单位价格。
  - `findAverageUnitPrice(List, String, PlayerTradeSide)` 和 `computeAverageUnitPrices(List, Collection, PlayerTradeSide)`：多个市场的平均价格。
  - `findLocalUnitPrice(SectorAPI, MarketAPI, LocationAPI, String, PlayerTradeSide)`：某处的价格：经济系统运行该处的市场时取其价格，否则取其所在位置的平均价格，再否则取整个星域的平均价格；以 `LocalUnitPrice` 返回，并注明其 `UnitPriceScope`。
- **控制台指令参数**（位于 `kmlib.mods.console.commands.parsing`）：
  - `Parameter.markStandalone()`：本身即构成一次完整调用的参数，例如重置。与它一同提供的任何参数都会被解析器拒绝。
  - `ParameterSpec.acceptsKeyword(String, Map)`：取值为一组固定关键词之一的位置参数，每个关键词代表它所选中的值。`ParameterValues.oneOfKeywords(Map)` 是它的值解析器。
- **`ConsoleCommandsTable`**（位于 `kmlib.testfixtures.mods.console.commands`）：按 Console Commands 的读取方式读取 Mod 的 `data/console/commands.csv`，每一行以其指令为键，并给出各列的名称。
- **`ConsoleStrings`**（位于 `kmlib.mods.console`）：控制台指令输出的每个字符串的读取方式。`get(String, String)` 和 `format(String, String, Object...)` 返回译文在 `ENGLISH_COPY_MARKER` 之后附带的英文，没有标记时返回整个字符串，因此一条消息会以控制台能显示的同一种语言组合而成。控制台字符串的键以 `CONSOLE_KEY_PREFIX` 开头。
- **`DialogHandOff`**（位于 `kmlib.starsector.dialogs.handoff`）：把已打开的交互对话框移交给另一个对话框插件并启动它；仅设置插件并不会启动它。`clearAndHandDialogTo(InteractionDialogAPI, InteractionDialogPlugin)` 先清空选项并隐藏视觉面板；`handDialogTo(InteractionDialogAPI, InteractionDialogPlugin)` 保持对话框原样。
- **`EconomyIterations.isLastIterationOfMonth(SettingsAPI, int)`**（位于 `kmlib.starsector.economy`）：某次经济步进是否为当月最后一次，即游戏结算并支付当月收支之前的那一步。
- **`EntityOrbits.findOutermostFocus(SectorEntityToken)`**：天体轨道焦点链最远端的天体；天体不绕任何天体运行时为 null。
- **`FactionClaimStanding.isWeighed()`**：争夺是否为该势力权衡过某个市场，供只需按种类分支的读取方使用。
- **`FactionKnowledge.isEverythingTaughtKnown(FactionAPI, SpecialItemPlugin)`**：势力是否已掌握一件物品所传授的全部内容：蓝图提供的一切，或船体插件物品对应的舰船插件。
- **`FactionNames.resolveDisplayNameOrId(SectorAPI, FactionAPI)`**：势力的显示名称；`resolveDisplayName(SectorAPI, FactionAPI, String)` 退回后备值时，改为显示其 ID。
- **`FactionNames.resolveLabel(FactionAPI, String)`**：命名单个势力的行所显示的文字：该势力的长名称；势力没有长名称时，显示所查询的 ID。
- **`FactionSetFriendliness`**（位于 `kmlib.starsector.factions.relation`）：一组势力是否对另一组友好，即两组之间的每一对都高于中立，以及每组中有多少势力未达到。`createForSector(SectorAPI)` 把它绑定到该星域的关系。
- **`ForeignMapPassWarning`**（位于 `kmlib.starsector.ui.map.probes`）：星图渲染钩子在没有原版星图正在绘制时运行（玩家离开后仍在淡出的星图也算作正在绘制），每次游戏期间警告一次，并在调用方自己的消息后附上嵌入星图的宿主和该渲染通道的调用栈。存在性读取在每个渲染通道中传入，因此调用方在同一帧的其他地方询问时可共用一个答案。
- **`GlLineHatchStroke`**（位于 `kmlib.opengl.hatch`）：以 GL 线条描画的斜线段，线宽按图样间距的比例设定，因此在任何缩放下都保持一致。
- **`GlVertexRuns.VERTICES_PER_TRIANGLE`** 和 **`FLOATS_PER_TRIANGLE`**：逐个三角形遍历三角形列表时的步长。
- **`HighlightedParagraph.addTo(MessageIntel)`**：把段落作为战役消息中的一行。
- **`HighlightedParagraph.createUniformlyHighlightedParagraph(String, Color, String...)`**：所有片段共用同一种高亮颜色的段落。
- **`HighlightedTextPanelMock`**（位于 `kmlib.testfixtures.starsector.ui.label`）：保留每个加入其中的高亮段落的对话框文本面板，使其高亮可以被检查，如同 `HighlightedTooltipMock` 之于提示框。
- **`IdentityMemo`**（位于 `kmlib.cache.memo`）：缓存最近一次由某个对象得出的值，调用方交来同一实例时直接返回，因此由整体替换而非修改的对象得出的值，每帧只需按对象身份比较一次。
- **`InteractionDialogMock`**（位于 `kmlib.testfixtures.starsector.dialogs`）：交互对话框的替身，其每个面板各由一个替身应答，交互目标由用例指定。
- **`InteractionTargets.findTargetPlanet(InteractionDialogAPI)`**：对话框所对应的行星；没有对话框或交互目标，或交互目标不是行星时为空。
- **`InteractionTargets.readTargetId(InteractionDialogAPI)`**（位于 `kmlib.starsector.dialogs`）：对话框所对应实体的 ID；没有对话框或交互目标时为 null。
- **`KmlibStrings`** 中按 `hasText(String)` 所用的同一条空白规则作答的读取：
  - `normaliseText(String)`、`convertToOptionalText(String)` 和 `getTextOrEmpty(String)`：去除首尾空白后的文本；空白时分别回答 null、空的 Optional 或 `""`。
  - `joinWithParenthetical(String, String)`：把两个文本合成“主文本（括注）”的形式，只有一个有文本时取那一个。
  - `requireFieldText(String, String)`：即 `requireText(String, String)`，其异常消息写明字段名。
- **`KmlibStringKeys` 列出 KMLib 控制台指令输出的文字**：以 `CONSOLE_` 常量列出，通过 `ConsoleStrings` 读取，包括拒绝、纠正和报告。
- **`KmlibStringsSettingsFake`**（位于 `kmlib.testfixtures.starsector.strings`）：在 Mod 的测试套件中提供 KMLib 的字符串，供基于 KMLib 指令、会输出这些字符串的指令使用。`KMLIB_STRINGS` 在 Mod 自身的类别之外响应 KMLib 的类别，`openGlobalAnsweringStrings()` 打开一个响应这些字符串的 `Global` 静态替身。
- **`Lines`** 改为公开，新增 **`computeOrientation(double[], double[], double[])`**：点落在有向直线的哪一侧，左侧为正，在线上为零。
- **`ListSortComparators`**（位于 `kmlib.starsector.ui.widgets.lists`）：排序模式依据其指标构建的排名，名称及其后的 ID 用于打破每一个平局。
  - `assembleComparator(ToIntFunction, List, SortDirection)`：先按所要求的方向比较该模式的指标，再比较指标链，最后打破平局。
  - `appendNameAndIdTail(Comparator)`：在调用方构建的顺序之后接上同样的平局规则。
  - `resolveDefaultDirection(ToIntFunction)`：有指标时为降序，没有指标时按名称升序。
- **`LogAppenderFake.getMessagesAt(Level)`**：一次捕获中各条目在某一级别下记录的内容，用于在某个类同时写入其他级别的日志时，只关注它警告了什么。
- **`LocaleParity` 以默认语言区域核对控制台指令表**：`findConsoleCommandRowMismatches()` 找出某个语言区域缺少或多出的指令，`findConsoleCommandBehaviourMismatches()` 找出类、语法或标签不同的指令，因为只有帮助文字需要翻译。`findAllMismatches()` 会运行这两项检查；未指定核心本地化的语言区域，其帮助文字限于 Latin-1。`LocaleBundle.readConsoleCommands()` 读取单个语言区域的指令表。
- **`LocaleParity` 以默认语言区域核对控制台文字的英文副本**：`findConsoleHelpEnglishCopyMismatches()` 检查指令表的帮助文字，`findConsoleStringEnglishCopyMismatches()` 检查每个 `console_` 字符串，找出含有 Latin-1 以外字符却没有英文副本的译文，以及副本与默认语言区域不同的译文。`findAllMismatches()` 会运行这两项检查，`findFormatArgumentMismatches()` 只比较控制台字符串的译文部分。
- **`LocationMarketListings`**（位于 `kmlib.starsector.markets`）：一个地点中的市场，按来源分列：经济系统列出的，以及经济系统未列出的；`listPresentMarkets()` 把两者合为一个列表。`LocationMarkets.readMarketListings(SectorAPI, LocationAPI)` 只读取一次经济系统即得到它。
- **`MapPresence` 的绘制读取**：是否有原版星图正在绘制，包括玩家离开后仍在淡出的星图。它们回答与绘制有关的问题，显示读取则回答与输入有关的问题，因为正在关闭的星图不接收任何输入。
  - `isAnyVanillaMapDrawn()`：任一外观。
  - `isStarscapeVanillaMapDrawn()`：星景模式下。
- **`MapPresence(GameReachReporter, VanillaIntelScreenView)`**：基于调用方已持有的情报信息面板视图进行实时读取，因此同时直接读取情报信息面板的 Mod 只保留一个视图，其每条警告也只说一次。
- **`MarketSubmarkets.findSubmarket(MarketAPI, String)`** 与 **`findSubmarketCargo(MarketAPI, String)`**：市场的某个子市场，以及其中的货物；市场没有该子市场时为空。
- **`MarketTransferListener`**（位于 `kmlib.starsector.listeners`）：在殖民地易手时得到通知，原版不为此触发任何监听器。
  - 启用 Nexerelin 时，KMLib 会在每次读取存档时于该星域上放置一个转发器，把 Nexerelin 的殖民地易手转告这些监听器，因此 Mod 只需注册自己的监听器。
- **`MonthlyReportRows.openFleetRow(MonthlyReport, String, String)`**（位于 `kmlib.starsector.economy.report`）：Mod 自己在月度收支报告舰队条目下的条目，首次写入时命名；无人设置舰队条目时，按原版的方式设置它。
- **`MonthlyReports.findCurrentReport(SectorAPI)`**（位于 `kmlib.starsector.economy`）：从传入的星域读取当月的报告，而原版的 `SharedData.getData()` 读取的是正在运行的星域；星域没有该报告时为空，且从不创建它。
- **`ModalPanel`**（位于 `kmlib.starsector.ui.modal`）：核心界面中与屏幕同尺寸的面板，升起时占用输入，淡入淡出，并随其宿主屏幕一同撤下。
  - `ModalPanelBody`：面板显示的内容，以及绘制在其下方的填充。
  - 由调用方指定哪些按键关闭面板。`CLOSED_BY_ESCAPE` 是游戏自身的对话框所用的那组按键。
  - `GAME_PROMPT_DURATIONS`：游戏自身的提示窗口淡入淡出的节奏。
  - 按下关闭键，以及面板从屏幕上撤下，都会报告给调用方。
- **`ObservationStore`**、**`ObservationCodec`** 和 **`RecordedObservations`**（位于 `kmlib.starsector.memory.observations`）：在星域记忆中以调用方给定的键保存某一类观察记录的登记表，以文本形式存储，因此不会有类名写入存档。
- **`Percentages`**（位于 `kmlib.math.percentages`）：`[0, 1]` 比例与百分比之间的换算。
  - `convertFractionToPercent(double)`：比例对应的百分比，保留全部位数。
  - `convertFractionToWholePercent(double)` 和 `convertFractionToWholePercent(float)`：比例对应的最接近的整数百分比，供自行组织文本的调用方使用。
  - `convertPercentToFraction(double)`：百分比（例如设置滑块所存的值）对应的比例。
- **`PlayerCredits`**（位于 `kmlib.starsector.fleet`）：玩家的星币，存放于玩家舰队的货舱中。`findPlayerCredits(SectorAPI)` 是实时余额，没有玩家舰队时为空；`canPlayerAfford(SectorAPI, float)` 判断余额是否足以支付某个价格。
- **`PlayerCreditsFixture`**（位于 `kmlib.testfixtures.starsector.fleet`）：星域替身背后的玩家星币，沿玩家舰队货舱的每一次读取都得到同一个星币替身。
- **`PlayerPriceOverrides`**（位于 `kmlib.starsector.commodities.pricing`）：`overrideUnitPrice(MarketAPI, String, PlayerTradeSide, String, float)` 把市场向玩家报出的商品价格设为指定数值，无论该市场原本如何报价；`clearUnitPriceOverride(MarketAPI, String, PlayerTradeSide, String)` 将其撤回。
- **`PlayerTradeSide`**（位于 `kmlib.starsector.commodities`）：玩家买入或卖出，以及这一方向读取的市场价格与玩家价格修正。
- **`PolygonOffsets.COMPARE_EVERY_EDGE_PAIR`**：`removeReversedLoops(List, boolean, int)` 比较每一对边时所用的窗口。
- **`PolygonRegions`** 中关于环的读取：
  - `findRingHolding(List, double, double)`：第一个包含该点的环，没有时为 `NO_RING`。
  - `findSmallestEnclosingRing(List, double, double)`：包含该点且面积最小的环，因此嵌套的环解析为最内层。
  - `isPointInsideAnyRing(List, double, double)`：是否有任何一个环单独包含该点，而不是对所有环做奇偶计数。
  - `orientRing(List, boolean)`：按逆时针或顺时针方向绕行的环的副本。
- **`PolygonTessellator.tessellateToBoundaryLoopsWithinLoop(List, float[])`**：一组范围被限制在一个外围环之内后的轮廓；环为 null 时不作限制。
- **`RevisionStamp`**（位于 `kmlib.cache.revisions`）：一次读取所依据的有序修订号，按内容比较，因此两次不同的读取永远不会被判为相同。`of(int...)` 构建一个修订号戳，`EMPTY` 是不采样任何实时数据的读取的修订号戳，`append(RevisionStamp)` 把某个来源的修订号戳接在调用方自己的之后。
- **`RingPath`** 一次调用遍历多个路段：
  - `collectStretchPoints(List)`：每个路段各为一条折线，包含它在其中转折的拐角。
  - `collectSpansEndToEnd(double, double[])`：从一个弧长位置起首尾相接地铺设给定长度的各个跨度，每个跨度从前一个结束处开始。
- **`RingStretch.selectLongest(List)`**：一组路段中最长的一段；长度相同时取靠前的一段。
- **`SalvageDrops`**：供游戏的掉落抽取器使用的掉落列表，以及抽取本身。
  - `buildRandomDrop(String, int)` 和 `buildRandomDrop(String, int, float)`：按权重抽取的随机掉落，其价值可按倍率缩放。
  - `buildValueDrop(String, int)`：花在一个掉落组上的星币预算。
  - `rollDrops(Random, float, List, List)`：执行抽取，除总倍率外的所有倍率均保持中性。
- **`ScriptClasses.requireScriptClass(String, Class)`**：检查数据文件所指的类能否作为某个类型构建，但不实际构建，让加载器在文件加载时就拒绝错误的类名。
- **`SectorFactions.findFaction(SectorAPI, String)`**：ID 所指的势力；星域为 null、ID 为空白或星域不认识该 ID 时为 null。
- **`SectorMarkets.readMarketIds(SectorAPI)`**：星域中每一个市场的 ID，无论经济系统是否列出该市场。
- **`SectorMarkets.readMarkets(SectorAPI)`**：星域经济系统列出的每一个市场。
- **`SectorWalks.walkStarSystems(SectorAPI, Consumer)`**（位于 `kmlib.starsector`）：所有星域范围的读取共用的、对星域星系列表的唯一一次遍历，计为一次 walk。星域为 null 或未列出任何星系时不访问任何星系。
- **`Segment`** 跨线段方向的读取，以及经由中点构造和读回线段：
  - `computeLeftUnitNormal()`：位于行进方向左侧的单位法向量；线段过短、无法确定方向时为 null。`Segments.computeLeftUnitNormal(double[], double[])` 对两个单独的端点给出同样的结果。
  - `computeOffsetSegment(double)`：侧向平移后的线段；距离为正时移向左侧，为负时移向右侧。
  - `computeLaneDividers(double, int)`：把以该线段为中心线的带状区域分成等宽分道的分隔线。
  - `createCentredOn(double, double, double, double)`：以某点为中心、沿给定方位（以弧度表示）、具有给定长度的线段。`computeCentre()` 和 `computeDirectionRadians()` 读回这两者。
- **`ShownMapTab.isSectorMapTab(Object)`**：某个面板是否为 `M` 界面的星图，无论它是否为当前打开的面板。
- **`StarsectorFormat.formatTrimmedNumber(float)`**：不带末尾零的数值，显示 `2` 而不是 `2.0`，且从不使用科学计数法。
- **`StarsectorPlayerFactionResolver.findEstablishedPlayerFactionId(SectorAPI)`**：星域记录玩家势力已设立后，返回玩家势力的 ID，否则为 null。
- **`StarsectorSpecs`**（位于 `kmlib.starsector.specs`）：`findHullSpec(SettingsAPI, String)`、`findWeaponSpec(SettingsAPI, String)` 与 `findFighterWingSpec(SettingsAPI, String)`；没有已加载的 Mod 提供该 ID 时为空。游戏对未知的船体或武器 ID 会抛出异常，对未知的战机联队则返回 null。
- **`StarsectorStrings.fillTemplate(String, Object...)`**：填充一个已读取的模板，填充方式与 `format(String, String, Object...)` 填充它所读取的模板相同。
- **`StorageAccess.unlockStorage(MarketAPI, String)`**（位于 `kmlib.starsector.markets.storage`）：把市场的仓库标记为已付费解锁，使其无需原版的一次性使用费即可打开。插件被其他 Mod 替换的仓库保持不变。
- **`SystemClaimBreakdown`** 回答关于其宣称方的问题：
  - `findStanding(String)`：某个势力在争夺中的排名；该势力在星系中一无所有时为空。
  - `hasClaimant()`：是否有势力宣称该星系；空白的宣称方视为无人。
  - `isClaimedByScore(String)`：该势力是凭得分而非无条件宣称取得该星系的。
- **`ToggledFeature`**（位于 `kmlib.starsector.startup`）：由玩家开关建立或撤回的功能。`applyTo(SectorAPI)` 在载入时应用它，`applyToIfSwitched(SectorAPI)` 只在设置变更且正是这个开关改变时才动作。
- **`TooltipSpacing`**（位于 `kmlib.starsector.ui.tooltip`）：原版排布提示框所用的间距 `SMALL_PAD` 与 `OUTER_PAD`，以及提示框内按钮的高度 `BUTTON_HEIGHT`。
- **`UniformGrid`**（位于 `kmlib.math.geometry`）：正方形单元的哈希网格，把点、线段和边界框归入它们触及的每一个单元。`listItemsNear(double, double, double)` 和 `listCandidatePairs()` 对每个条目或每对条目只回答一次，`measureAdaptiveCellSide(Bounds, int)` 把单元大小定为大约每格一个条目。
- **`VanillaIntelScreenView.readMapVisorStateBelow(Object)`**：某个面板下的情报信息面板中地图视窗的状态，无论它是否为当前打开的面板。
- **`read-mod-info` 输出 `zip-name-regex`**：一个正则表达式，每个发布版本的压缩包名称都与之匹配，无论版本号和语言区域如何，而任何版本文件都不与之匹配。其命名分组 `locale` 存放本地化压缩包的语言区域标签。
- **`publish-download-badges.yml`**：可复用工作流，把 Mod 的下载量以 shields 端点文件的形式发布到其仓库的 `badges` 分支。只统计发布版本的压缩包，不统计更新检查器轮询的版本文件。未提交 `localisation/manifest.json` 的 Mod 不区分语言区域，每个发布版本只有一个下载量。
  - 若 Mod 的 `<mod-id>.version.template` 写明了 `modNexusId`，它还会统计该 Nexus Mods 页面上以 Mod 文件夹命名的文件，计入默认语言区域，各自累加到版本相同的发布版本上，因此一个页面可以存放多个 Mod 的文件。`read-mod-info` 以 `nexus-mod-id` 输出该页面的 ID，以 `nexus-game-id` 输出 Starsector 在 Nexus Mods 上的游戏 ID。
- **`mod-release.yml` 与 `publish-download-badges.yml` 运行的每个操作，都会在日志中记录它读取了什么、做出了什么判断，以及它的每一项输出**，因此仅凭一次运行的日志，就能看出后续步骤拿到了什么。
- **存档迁移工具（SMT）脚本**（位于 `tools/save-migration-tool/`），从仓库的检出副本运行，从不随压缩包发布：
  - `Invoke-SaveMigrationTool.ps1` 对一个存档做完整诊断：最新一次读取失败的存档，或指定的存档，给出其原因、每次重试以及失败所在的 Mod 类，再给出该存档的 Mod 与已安装的 Mod 有何不同。
  - `Get-SaveLoadAttempt.ps1` 列出游戏日志中的每一次存档读取，最新的在前，并给出读取失败时遇到的原因、该原因指出的缺失内容，以及失败所在的对象链，链中每个类都注明其 JAR 含有该类的 Mod。游戏自身的重试归入它们所属的那次读取。`-SaveFolder`、`-Outcome` 和 `-Newest` 在任何耗时的读取之前缩小列表，`-AsText` 则把列表写成供人阅读的文本。
  - `Get-SaveModDrift.ps1` 将存档最后一次写入时使用的 Mod 与已安装的 Mod 对比：给出每个已更改的 Mod 及其变更级别（主版本、次版本或修订，按游戏自身的规则判定），以及每个缺失或新增的 Mod。存档文件夹没有描述文件，或描述文件未列出已启用的 Mod 时，不做对比，并给出说明原因的警告。
  - `Get-ContentCatalogue.ps1` 列出游戏与已启用的 Mod 定义的每个内容 ID 及定义它的 Mod，涵盖游戏按 ID 存放的全部 45 个种类，从船体和武器到势力、技能、行星和规则。游戏在代码中生成的 (D) 船体、空船体变体和内置变体也一并列出。它按游戏的方式读取游戏自身和每个已启用 Mod 的数据：游戏读取表格的规则、游戏对多个 Mod 复制的同一文件的合并，以及 Mod 整体替换的文件。`-Kind` 和 `-Id` 缩小列表，`-GroupByOwner` 按 Mod 列出，`-OutFile` 把列表以 JSON 写入文件。每个数据文件只解析一次，无论有多少个种类读取它。它在标准错误输出中列出 Mod 整体替换的每个文件，按原因分组列出跳过的副本，并列出读取最慢的种类。每个种类都保存在 `%LOCALAPPDATA%` 下的缓存中，每个游戏安装一个文件夹，只有脚本的代码、Mod 或该种类的数据文件发生变化时才重新读取，因此再次运行只需几秒；标准错误输出说明哪些种类来自缓存、其余每个种类为何重新读取，`-Rebuild` 则重新读取全部种类。
  - `Find-SaveBrokenReferences.ps1` 列出存档中出现、但已没有任何已安装 Mod 定义的内容 ID：舰船、货物和势力已知列表中的船体、武器、战机联队和舰船插件，以及战役中出现的 `MarketCondition`、`Industry`、`SpecialItem`、`Commodity`、`Submarket`、`Faction`、`Skill`、`Personality`、`Ability`、`CustomEntity`、`Planet` 和 `Terrain`。每一行给出存档提及该 ID 的次数，以及它在 `campaign.xml` 中出现的位置。读取 300 MB 的存档约需五秒，内容目录取自缓存。
  - `Get-ModRoster.ps1` 列出游戏为每个已启用的 Mod 加载的文件夹、版本、声明的 JAR、排序字符串和整体替换的文件，并按游戏的方式读取每个 `mod_info.json`。同一 Mod 有多个副本时，选取游戏加载的那一个：文件系统最先列出的副本，无论其版本如何。游戏跳过的副本，即 `mod_info.json` 无法解析或缺少游戏必需的字段（例如 `name` 或 `description`）的副本，仍会列出，但绝不会被选取，并给出指明问题所在的警告。仅大小写不同的 Mod ID 是两个 Mod，与游戏一致。它按游戏的方式读取 `enabled_mods.json`，因此该文件缺失或无法解析时，不启用任何 Mod，并给出警告。没有 `mods` 文件夹时，不列出任何 Mod，并给出警告，因此每个脚本仍可运行。
  - 每个脚本都能读取游戏加载的 JSON 文件，无论写得多么宽松：`#` 注释按游戏的方式剥离；不带引号的值按游戏的方式读取，因此 `True` 是布尔值，`049` 是 49，`0.5f` 是 0.5；作为分隔符的 `;` 和 `=`；以及根层级之后的文本。每个脚本也都能读取仅大小写不同的键，与游戏一致。
  - 供人阅读的文本在终端中按每个值的种类着色，在其他地方不带颜色。
- **`ci-powershell.yml`**：通过 Common-PowerShell 的可复用工作流，在每个拉取请求上检查仓库的 PowerShell 代码，并运行其 Pester 测试套件。`mod-release.yml` 在打包前重新运行同一门禁，与其他门禁一样；不含 PowerShell 的 Mod 也能通过。
- **术语参考不得以引用的措辞作为选词理由**：Starsector 约定声明了这些短语（例如 `as the settings write it`），由 Common-Java 的 `enforceNoForbiddenPhrases` 在每个 KM Mod 的 `localisation/<locale>/README.md` 中检查，出现即构建失败。选词理由须说明这个词的含义，或指明其上游来源，因为发布的文字以术语参考为准。

#### 变更

- **KMLib 的控制台指令表按语言区域存放**：`localisation/<locale>/commands.csv` 会写入 `data/console/commands.csv`，后者不再提交到仓库。
- **`GlColour.set(Color, float)` 每次调用都不分配内存**，因此渲染器可以在每一帧为每次绘制设置颜色。

#### 公共契约变更（**破坏性**）

| 之前 | 之后 | 原因 |
| --- | --- | --- |
| `StarsectorPlayerFactionResolver.isPlayerFactionEstablished()` | `isPlayerFactionEstablished(SectorAPI)` | 该规则读取传入的星域，从不读取 `Global`。 |
| `StarsectorPlayerFactionResolver.setUnestablishedPlayerFactionNames(Set)` 和 `getUnestablishedPlayerFactionNames()` | 已移除，没有替代。 | 该规则不读取任何名称。 |
| `StarsectorPlayerFactionResolver.resolveDisplayName(FactionAPI, String)` | `FactionNames.resolveDisplayName(SectorAPI, FactionAPI, String)` | 它只在星域记录玩家势力已设立之前隐去玩家势力的名称。 |
| `FactionNames.listEveryName(SectorAPI)` | `SectorFactions.listFactionNames(SectorAPI)` | `FactionNames` 读取单个势力，`SectorFactions` 承担整个星域范围的读取。 |
| `StarsectorFactionColours.findPalette(SectorAPI, String)` 和 `resolvePalette(SectorAPI, String)` | `FactionColours.findPalette(FactionAPI)` 和 `resolvePalette(FactionAPI)`。用 `SectorFactions.findFaction(SectorAPI, String)` 查找势力。 | 按 ID 查找只存在于 `SectorFactions` 中。 |
| `StarsectorFactionColours.resolveNeutralColour(SectorAPI)` | `FactionColours.resolveBaseColour(FactionAPI)`，传入 `SectorFactions.findFaction(SectorAPI, String)` 为 `Factions.NEUTRAL` 找到的势力 | `FactionColours` 的每个读取都接受势力本身，按 ID 查找只存在于 `SectorFactions` 中。 |
| 位于 `kmlib.starsector.factions` 中的 `FactionPalette` | 位于 `kmlib.colour` 中的 `ColourPair` | 关系色调也会填入它，因此它并不专属于势力。 |
| `RelationExtremes.resolveBest(Collection)` 和 `resolveWorst(Collection)` | `resolveBestRelation(Collection)` 和 `resolveWorstRelation(Collection)` | 名称说明它们解析的是什么。 |
| `FactionSourceMods.readSourcesByFactionId()` | `readSourcesByFactionId(SettingsAPI)` | 由调用方决定读取哪份设置。 |
| `MarketOwnerTarget.readOwnerName()` | `readOwnerName(SectorAPI)` | 它向该星域询问玩家势力是否已设立。 |
| `StarsectorFactionColours`、`StarsectorFactionRelations`、`StarsectorPlayerRelations`、`StarsectorRelationColours` 和 `StarsectorRelationFormatter` | `FactionColours`、`FactionRelations`、`PlayerRelations`、`RelationColours` 和 `RelationFormatter` | `kmlib.starsector.factions` 中统一为一种命名形式，其包名已经点明了游戏。 |
| `HighlightedParagraph.getHighlightTexts()` 和 `getHighlightColours()` | `getHighlights()`，从每个高亮读取 `Highlight.getText()` 和 `getColour()` | 只有测试读取它们，而渲染方法会把按文本顺序排列的数组直接交给游戏。 |
| 位于 `kmlib.animation` 中的 `PulsePhaseClock`、`PhaseEnvelope`、`PhasePattern` 和 `PatternBeat` | 位于 `kmlib.animation.cycles` 中的 `PhaseClock`、`PhaseEnvelope`、`PhasePattern` 和 `PatternBeat` | 无人触发的循环与调用方触发的动画分开存放，`Pulse` 只用于被触发的包络。 |
| `PolygonRegions.findLineInteriorSpans(List, DirectedLine)` 和 `findBandInteriorSpans(List, DirectedLine, double)` | `RegionSpans.findLineInteriorSpans(List, DirectedLine)` 和 `findBandInteriorSpans(List, DirectedLine, double)` | `PolygonRegions` 测量环，而一条直线在区域内停留在哪里是另一个问题。 |
| `ParameterSpec(String)` 和 `ParameterSpec.takingNoArguments(String)`，接受完整的用法行 | 二者不变，改为接受只有一个词的指令名；多于一个词时抛出 `IllegalArgumentException`。`ParameterSpec(String, String)` 另外接受指令在解析前自行读取的词，例如 `<kind>`。 | 参数规范根据自身的参数组成用法行，因此用法行不会与解析器实际接受的内容脱节。 |
| `Markets.readSubmarketPlugin(MarketAPI, String, Class)`，无可作答时为 null | `MarketSubmarkets.findSubmarketPlugin(MarketAPI, String, Class)`，返回 `Optional` | `Markets` 读取市场是什么，而子市场属于市场的构成方式。 |
| 位于 `kmlib.starsector.ui.coreui` 中的 `CoreUiOverlayPanels` | 已从公共 API 中移除。改用 `ModalPanel`。 | 单独的面板既不占用输入，也不淡入淡出，因此每个调用方都得自行重建这两者。 |
| `MapPresence.isAnyMapShowing()`、`isSchematicMapShowing()` 和 `isStarscapeMapShowing()` | `isAnyVanillaMapShowing()`、`isSchematicVanillaMapShowing()` 和 `isStarscapeVanillaMapShowing()` | 它们只回答原版的星图界面，Mod 嵌入别处的星图不计在内。 |
| `ClaimBreakdownReader`，与 `ClaimReader` 互不相干，带有 `readCoreFactionId(StarSystemAPI)` | 继承 `ClaimReader` 和 `ClaimDecreeReader`：实现方要回答 `readClaimingFactionId(StarSystemAPI)` 和 `readDecreedFactionId(StarSystemAPI)`。`ClaimBreakdownReaderFake` 根据所给的明细回答这两者。 | 能说明星系为何被宣称的读取器，也能说出宣称方是谁，因此一个读取器即可同时服务填充和解释填充的悬停框。 |
| `SystemClaimBreakdown.overrideFactionId()` 和 `scores()` | `decreedFactionId()` 和 `standings()` | 列表存放的是排名，而该标记在其他所有名称中都叫无条件宣称。 |
| `StarSystems.readFactionClaimOverride(StarSystemAPI)` | `readDecreedFactionId(StarSystemAPI)` | 同上。 |
| `VanillaClaimBreakdownReader(KnownColonyReader)`，以及 `VanillaClaimBreakdownReader(KnownColonyReader, SectorPassIndex)` 中为 null 的索引 | 已移除：在一次遍历的 `SectorPassIndex` 之上打开读取器。只需无条件宣称时，把 `StarSystems::readDecreedFactionId` 当作 `ClaimDecreeReader` 读取。 | 没有遍历的读取器读取的是 `Global.getSector()`，而不是被询问的那个星域。 |
| `MarketTargetRequirement(Predicate, String)`，其 `requirementPhrase()` 返回短语 | `MarketTargetRequirement(Predicate, Supplier)`，通过 `readRequirementPhrase()` 读取短语 | 短语是翻译后的字符串，在拒绝的措辞成形时读取，而不是在构建要求时读取，后者可能早于游戏字符串加载。 |
| `Colours.getGlComponents(Color, float)` | 已移除。用 `GlColour.set(Color, float)` 绘制，或用 `Colours.normaliseChannel(int)` 逐个换算颜色通道。 | 它每次调用都会分配一个数组，而唯一调用它的渲染器在每次绘制时都要设置颜色。 |
| `RingPath.findClearArcs(List)` | `findClearStretches(List)` | 它返回的是 `RingStretch`，与路径上其他读取路段的方法的名称一致。 |
| 位于 `kmlib.starsector.scripts` 中的 `SectorScripts` 和 `InstalledTransientScript` | 位于 `kmlib.starsector.scripts.everyframe` 中的同名类 | 游戏所说的脚本指两样东西：数据文件所指的任何类，由 `ScriptClasses` 构建；以及星域上的逐帧脚本，由这两个类注册。 |
| `StarsectorPlayerFleetProximity.isPlayerFleetInOrbitOf(PlanetAPI, float)` | `PlayerFleetOrbit.isPlayerFleetInOrbitOf(SectorAPI, SectorEntityToken, float)` | `kmlib.starsector.fleet` 中统一为一种命名形式。该检查读取传入的星域，从不读取 `Global`，并可测量任何带半径的实体。 |
| 位于 `kmlib.starsector.ui.widgets.lists` 中的 `RevisionMemo`，其 `resolveValue(String, int, Supplier)` 以一个整数为键 | 位于 `kmlib.cache.memo` 中的同名类，其 `resolveValue(String, RevisionStamp, Supplier)` 以一个修订号戳为键 | 它可以缓存任何值，而不只是列表，并与 `IdentityMemo` 放在一起。把几个修订号合并成一个整数，可能与另一次读取相同，从而返回过时的值。 |
| 位于 `kmlib.math.hashing` 中的 `Fingerprints` | 已移除。改为以 `RevisionStamp` 交出修订号。 | 它把修订号合并成一个整数，而两次不同的读取可能合并成同一个整数。 |

</details>

## [0.5.2] - 2026-10-07

### 修复

- **[KMU]** 第二次修复 **开启战役加速时星图图层未绘制在星云之上** 的问题。_由 **MiniRockytheOracle** 在 [**USC**](https://discord.com/channels/187635036525166592/1549091275167240272/1557070590379032719) 报告。_

### 面向开发者

<details>
<summary>API、构建工具与测试夹具</summary>

#### 修复

- **加速下的星图图层：** 实体移出其位置期间，`MapIconReseater` 针对自身持有的实体询问图标的叠放情况，而不是针对调用方供应器的应答。遍历位置内容的供应器对已移出的实体应答 null，而针对 null 的叠放读取会读为无法定位，因此无论控件渲染了什么，放回都会在下一次推进时下达。

#### 新增

- **`Map icon reseat` 的放回日志行会附上本次抬升的读数**，从移出一直到放回。两者之间出现等待，说明战役每帧推进了多次，日志正是借此表明某次抬升是在加速下进行的。

</details>

## [0.5.1] - 2026-10-06

### 修复

- **[KMU] 星图标签的每个字形偶尔被绘制为实心矩形**，原因是在安装了 Fast Rendering 与 VRAM Optimizer 的游戏中，星图标签字体加载失败。_由 **lChronosl** 在 [**USC**](https://discord.com/channels/187635036525166592/1549091275167240272/1556768476436111471) 报告。_
- **`mod_info.json` 中含有对象数组的 JSON 字段会放在文件末尾**。有些第三方 Mod 安装工具只是简单地读取第一次出现的 `id` 字段，而不管它位于根层级，还是位于 `dependencies` 下嵌套的记录中。由 **NH4CI** 在 [**Fossic**](https://www.fossic.org/forum.php?mod=redirect&goto=findpost&ptid=21517&pid=405627) 报告。

### 面向开发者

<details>
<summary>API、构建工具与测试夹具</summary>

#### 修复

- **`writeLocaleFiles` 将 `mod_info.json` 中含有对象的成员写在最后**，排在其余已排序的成员之后。

#### 变更

- **`mod-release.yml` 在打包前会重新运行每个拉取请求门禁**：`ci-yaml` 与 `ci-bash`、`ci-gradle` 一同运行，因此会让拉取请求失败的 YAML 检查问题同样会让发布失败。
- **`mod-release.yml` 使用 Mod 运行器上的 JDK 打包**，即 `ci-gradle` 运行测试所用的 JDK，而不是在每次发布时下载一个 Temurin JDK。

</details>

## [0.5.0] - 2026-10-05

### 修复

- **Fast Rendering `0.9.0` 及更高版本下的崩溃。** 感谢 **Genir**，[Fast Rendering 已实现缺失的 OpenGL 方法](https://github.com/Halke1986/starsector-render/issues/11)，即未安装 Fast Rendering 时由游戏自身应答的那个方法。在 Fast Rendering 下，星图只在 `0.9.1rc1` 及更高版本中跟随光标。
- **开启战役加速时，通过 KMLib 绘制的星图图层会留在星云之上。** 每次打开星图，所有图层都停留在星云之下，重新读取存档或切换星景都无法恢复。由 **MiniRockytheOracle** 在 [**USC**](https://discord.com/channels/187635036525166592/1549091275167240272/1551829173037957170) 报告。
  - **已放弃的图层修正会在下次打开星图时重新尝试**，而不是在本次会话的剩余时间内一直停用。
- **写在按钮文字之后的快捷键会留在按钮上。** 在文字中不含该按键字母的译文中，或在英文中改绑按键之后，形如 `[M]` 的按键会换行到按钮之外的第二行。

### 新增

- **简体中文。** 第二个压缩包 `KMLib-<version>-zh-hans.zip` 中的兼容性通知、设置标签页以及 Mod 列表条目均为简体中文。请先将[中文本地化](https://github.com/TruthOriginem/Starsector-Localization-CN)覆盖到 `starsector-core` 上：游戏自身的字体不含中文字符，没有它，所有中文字符都会绘制为 `?`。日志详细程度设置的选项保留英文，因此该设置在两个压缩包之间可以沿用。
- **当使用 KMLib 的 Mod 无法与另一个 Mod、Fast Rendering 或游戏本身集成时，游戏内会弹出通知。** 通知会写明是哪个 Mod、两个版本、什么停止工作、什么不受影响，以及应当更新、降级还是等待。这类失败只会损失基于该集成构建的功能，并且每个失败在本次游戏期间只显示一次。
  - **该 Mod 自身的某项功能出错并被关闭时，也会以同样方式报告**，并请玩家向该 Mod 的开发者报告此问题。
  - **星图打开时发现的失败可以直接显示在星图之上**，无需等到回到战役界面。

### 面向开发者

<details>
<summary>API、构建工具与测试夹具</summary>

#### 修复

- **Fast Rendering 崩溃：** 星图的模型视图矩阵通过 `glGetFloat(GL_MODELVIEW_MATRIX)` 读取，`0.9.1rc1` 会就地应答这一调用。KMLib 不针对 `fr.jar` 的任何部分编译，因此 Fast Rendering 的内部重构不会破坏这次读取。
- **加速下的星图图层：** `MapIconReseater` 只在控件已丢弃图标后才将其放回，最多等待 `MAX_ADVANCES_DETACHED` 次推进，并在星图关闭时结束。加速会让脚本每帧推进多次，因此移除与放回落在同一帧内，控件从未重新叠放该图标。
- **按钮上的快捷键：** `VanillaButtonLabel.announceShortcut(String)` 会把标签加宽到其所承载的文字。游戏只按创建时的文字设定一次标签宽度，更长的内容会换行。
- **`GlRuns`、`GlLines`、`GlQuads` 和 `GlTriangles` 在 `finally` 块中调用 `glEnd`。** 抛出异常的绘制会让管线停留在 `glBegin` 内部，破坏其后绘制的所有内容的 GL 状态。
- **抛出异常的 `LunaSettingsReader.runOnSettingsChange(String, Runnable)` 回调会以 ERROR 级别连同堆栈跟踪记录。** LunaLib 只在 DEBUG 级别提及它，且不附堆栈跟踪。下一次变更照常尝试，日志级别绑定也使用同一中转机制。
- **对游戏界面的失败访问会在其边界处被捕获**，而不会终结这一帧。两种失败方式都会被捕获：以未声明方式抛出的游戏自身失败，以及游戏新版本移除的成员引发的 `LinkageError`。
  - `ShownMapTab.isMapTabShowing()`：通知面板和覆盖在星图之上的任何面板共同使用的界面检查。
  - `CoreUiTree.readHopIfOffered(Object, String)`：在返回 null 的那个 catch 内部获取方法名。
  - `CampaignMapView`：判定星图未显示，并发出一条警告。
  - `VanillaIntelScreenView`：情报面板的淡入淡出器无法链接时，返回无遮罩。
- **开启诊断会重置每个针对访问游戏控件的类级警告**：除星图探测器的警告外，还包括筛选栏控件、其标签以及 `CampaignMapView` 的警告。
- **`HighlightedParagraph` 按片段在文本中出现的顺序将其交给游戏**，因此译文可以按任意顺序为槽位编号。被提到两次的片段每次取其下一次出现，文本中没有的片段排在最后。

#### 新增

##### 兼容性

游戏内通知背后的 API。[`starsector/compatibility/`](../../src/main/java/kmlib/starsector/compatibility/README.md) 阐述了其工作方式以及为何如此设计。

- **`CompatibilityFailures`**：本次会话的失败记录，按第三方、使用方 Mod 和功能损失句子锁存。可从任意线程写入，并由报告器逐个取出失败。
  - `CompatibilityFailures.SESSION_RECORD`：每个绑定都写入的那一份记录。`KMLib_ModPlugin` 安装取出它的通知。
  - `recordFeatureFailureOnce(CompatibilityConsumer, Throwable)`：将 Mod 自身出错的功能记录为 `FeatureFailure`。
  - 一个 Mod 若为两个功能使用同一个功能键，两个功能都会被报告，第二个以 `<feature>-2` 报告。
- **`ReportedFailure`**：通知所绘制的密封类型。
  - `CompatibilityFailure`：对第三方的一个已失效的绑定。它以 `CompatibilityNoticeLine` 的形式组合通知的标题、诊断、各行内容和结束语。
  - `FeatureFailure`：Mod 自身抛出异常并被关闭的功能。
- **报告的组成部分**：
  - `CompatibilitySubject`：第三方，及其目标版本、已安装版本和两者的比较结果。
  - `CompatibilityBreakage`：哪个守卫捕获了绑定，以及什么不再成立。
  - `CompatibilityConsumer`：采用绑定的 Mod、该绑定服务的功能，以及说明它损失了什么、没有损失什么的句子。`resolveConsumerAtPosition(int)` 为重复使用的功能键编号。
- **启动接线**：
  - `WiringSteps`：在守卫之后运行单个启动步骤，位于 `starsector/startup/`。抛出异常或无法链接的步骤只损失它自己的注册。
  - `ModIntegration`：步骤所绑定的第三方 Mod，以及缺少它时执行接线的 Mod 所损失的内容。
  - `KMLib_ModPlugin` 以 KMLib 自己的 Mod ID，通过该渠道报告其 LunaLib、Nexerelin 和 Random Assortment of Things 接线。
- **首次调用时才失效的集成**：可选 Mod 的适配器若在建立殖民地、移交、计数器决策、可达性读取或联盟读取时失败，会在本次游戏期间被移除并报告一次。
  - `IntegrationFailureReporter`：无论由哪个边界捕获，都登记该失败，且绝不抛出异常。
  - `ExtensionPoint.offerWork(Function)`：在该边界内将工作交给已安装的实现。
  - `describeIntegration()`（位于 `NexerelinIntegration` 和 `RandomAssortmentOfThingsIntegration` 上）以及 `KmlibLunaSettings.describeLunaLibIntegration()`：每个集成的报告，与绑定它的代码放在一起。
- **对游戏自身代码的访问**：星图、情报界面、筛选栏、叠加层、数据百科、提示框和图标顺序背后的控件遍历与类读取，会以游戏作为第三方，通过因此受损的 Mod 报告。
  - `GameReachReporter`：单个 Mod 的报告器。`UNREPORTED` 不登记任何内容，用于诊断性读取。
  - `InstalledMods.readModGameVersion(String)`：某个 Mod 声明的游戏版本。
- **被 Fast Rendering 拒绝的读取**：`0.9.1rc1` 之前的发布版本在读取模型视图矩阵时会抛出异常。`FastRenderingModelviewMatrixReader` 会捕获它并记录一次失败；其机制详见 [docs/dev/rendering-environment.md](../../docs/dev/rendering-environment.md)。
  - `FastRendering.FIRST_MODELVIEW_READ_RELEASE` 和 `readInstalledVersion()`：报告被拒绝的读取时对比的两个版本。
  - `FastRendering.COMPATIBILITY_SUBJECT_KEY` 和 `COMPATIBILITY_SUBJECT_NAME`：该渲染器在报告中的身份。
  - `UnavailableModelviewMatrixReader`：每次读取都没有读数的读取器。
  - `ModelviewMatrixReaders.selectForActiveRenderer(CompatibilityConsumer)` 按使用方分别解析，因此每个遇到被拒绝读取的 Mod 都会被告知其损失。
- **通知的显示面**：
  - `CompatibilityNotice`：以游戏自身的单按钮确认对话框显示每个失败。
  - `ScreenCompatibilityNotices`：在星图界面上发现的失败，就在那里以 `CompatibilityNoticePanel` 显示。
  - `CompatibilityNoticePanel`：立于核心界面的控件树中，与游戏自身的提示窗口一样淡入淡出，可通过按钮、Escape、Enter 或空格键关闭。
  - `ShownMapTab.isMapTabShowing()`：星图是否显示在屏幕上，失败时按未显示处理。面板借此随星图一同撤下。
  - `ModalOverlays`：KMLib 用来占据核心界面的叠加层，位于 `starsector/ui/coreui/`。`CoreUiDialogView` 将它与游戏自身的模态窗口一同读取。
  - `OverlayPresence.isShowing()`：叠加层是否有任何部分显示在屏幕上，淡出过程也算在内。
  - 通知中的强调来自填入其模板的值，绝不通过解析措辞得出。
- **Mod 身份**，各自放在绑定它的代码旁边：
  - `KmlibMod.MOD_ID`：KMLib 自身的 ID，无需加载其插件类即可读取。
  - `NexerelinPresence.MOD_NAME` 和 `RandomAssortmentOfThingsPresence.MOD_NAME`。
  - `KmlibLunaSettings.LUNALIB_MOD_ID` 和 `LUNALIB_MOD_NAME`。
  - `InstalledMods.readModName(String)` 和 `readModVersion(String)`：游戏所保存的 Mod 显示名称和其声明的版本。

##### 字体

文本会回退到包含其全部字符的字体，因此已本地化的安装环境会绘制其自身的文字，而不是 `?`。

- **`FaceResolver`**：选择文本所用的字体。所请求字体的图集包含每个字符时保留该字体，否则沿回退路径向下，取第一个能绘制的字体。
  - `StarsectorFont.resolveLowerResolutionFont()`：字体家族中下一个更小的字号，即回退路径上的一步。
  - `FaceResolver.LAST_RESORT_FONT`：`insignia15LTaa`，在回退路径上没有任何字体能绘制该文本时返回。
  - `listFallbackWalk(StarsectorFont)`：一段文本依次尝试的字体。
  - `InstalledFaces.createFaceResolver()`：基于当前运行游戏图集的解析器。
- **`SettledFaceMemo`**：每种文本最终落定的字体，只解析一次，并保留到 `discardFaces()` 为止。每个星域持有一个，而不是每次绘制都重新解析。
  - `createUnsettled()`：保留每个所请求的字体，供没有文本可读的调用方使用。
  - `InstalledFaces.createFaceMemo(Function)`：基于当前运行游戏图集的备忘。
- **用于落定字体的文本读取器**。
  - `SectorStarSystems.listSystemNames(SectorAPI)` 和 `SectorMarkets.listMarketNames(SectorAPI)`：每个星系和每个市场的名称，无论是否已被发现。
  - `StarsectorStrings.listCategoryStrings(String)`：`data/strings/strings.json` 中的某一类别，即游戏在所有已启用 Mod 之间合并后的结果。
  - `KmlibStrings.collectTexts(Iterable, Function)`：按顺序取每一项的文本，省略 null 和空白。
- **`FontAtlas`**：文本绘制所用图集之上的密封类型：KM 指名的 `StarsectorFont`，或 `DeclaredFontAtlas`。
  - `DeclaredFontAtlas`：游戏 `defaultFont` 设置所指、且没有任何 `StarsectorFont` 对应的图集。
  - `AtlasSmoothing.resolveFromInfoLine(String)`：从图集描述文件第一行读取的平滑方式。
- **`StarsectorFont`**：
  - `getBasename()`：图集的基本文件名，日志行以此指明字体。
  - `findFontByPath(String)`：图集路径对应的字体（若枚举中有）。
  - `VANILLA_INSIGNIA_21` 和 `VANILLA_INSIGNIA_25`：正文字体的中号与较大字号，即从 `insignia42LTaa` 向下降级的各级。
- **`GameDefaultFontReader`**：游戏自身的 `defaultFont`，按原版 `Fonts.DEFAULT_SMALL` 的方式读取，结果为 `StarsectorFont` 或 `DeclaredFontAtlas`。
- **已安装图集读取器**：向已加载图集询问的端口，因为本地化会以原版的文件名替换图集。
  - `FaceLineHeightReader`：图集按 1:1 绘制时的行高；`isFaceLoadable(double)` 说明它是否已加载。
  - `LazyFontLineHeightReader`：其运行时适配器，对无法加载的字体返回 `NO_LINE_HEIGHT`。
  - `GlyphCoverageReader`：图集能否把一段文本的每个字符都按其本身绘制，而不是绘制为 `?`。
  - `LazyFontGlyphCoverageReader`：其运行时适配器。
- **原生字体**：按图集自身 1:1 尺寸构建的字体，供本身没有指定尺寸的调用方使用。
  - `TextFace.createNativeFace(FontAtlas, FaceLineHeightReader)`：使用调用方持有的行高。
  - `InstalledFaces.createNativeFace(FontAtlas)`：尺寸从当前运行游戏的安装环境读取。
- **`InstalledFaceCheck`**：在启动时将每种字体加载一次，并记录每种字体的行高或其无法加载。`KMLib_ModPlugin` 运行它。
- **字体构建门禁**：每次构建都需要网络和游戏的字体。
  - `test` 会检查每种字体：在构建自身的安装环境上、在锁文件固定的每个本地化版本分支上，以及在 `-PfontInstallRoots` 指定的任何安装环境上。
  - 上游版本分支发布新的描述文件时，`checkFontEditions` 会对照 `font-editions.lock.json` 中的 SHA 使构建失败；`writeFontEditionsLock` 负责更新锁文件。

##### 势力

- **联盟**：哪些势力站在一起，来自维护这种关系的任一 Mod。原版不保存这种关系。
  - `FactionAlliances`：每个结盟势力所属的联盟，提供 `areFactionsAllied(String, String)` 和 `buildFrom(List)`。
  - `AllianceRecord`：以纯数据表示的一个联盟：ID、显示名称，以及按市场规模降序排列的成员。
  - `AllianceSource`：这些记录传入所经由的端口。
  - `NexerelinAllianceSource`：Nexerelin 的实时联盟，位于存在性门禁之后。
- **`FactionNames`** 和 **`FactionNameForm`**：在一处读取势力的设定名称。
  - `resolveName(FactionAPI, FactionNameForm)`：按设定原样读取简称或全称。
  - `resolveFullestName(FactionAPI)`：全称，全称为空时为简称。
  - `listEveryName(SectorAPI)`：每个势力的全部名称，同一文本只读取一次。
- **`StarsectorFactionColours.findPalette(SectorAPI, String)`**：势力的亮色与暗色配对，没有灰色后备，势力不存在时为 null。`resolvePalette(SectorAPI, String)` 经由它进行后备。

##### 几何

- **`VertexWelder`**：按容差合并同一角点的多次报告，使分别计算出的边可以按精确 ID 比较。从 `EdgeRings` 中移出。
- **`Disk.measureSagitta(double, int)`**：近似圆盘的多边形在最坏处向内偏离圆盘多远，即针对该圆盘绘制的任何内容的实际分辨率。
- **`Segment`** 与 `{x, y}` 点：
  - `readStart()` 和 `readEnd()`：线段的两端，每次都是独立的数组。
  - `joinPoints(double[], double[])`：两点之间的线段。
- **多边形检查**：
  - `PolygonRegions.countSelfCrossings(List)`：一个环与自身相交的次数。开销为二次方，因此用于测试和探测器。
  - `PolygonOffsets.hasInsetCollapsed(List, List)`：斜接内缩是否把环折叠了，而不是对其偏移。
  - `PolygonOffsets.removeReversedLoops(List, boolean, int)`：被告知预期绕向的折叠拼接器，用于折叠超过主体的环。两种形式都会拼接跨越环起点的折叠，并且只拼接不自交的环路，先处理最内层。
- **`Points.measurePathLength(List)`**：不闭合路径从头到尾的长度。
- **`PolygonShapes.computeRegularVertices(double, double, double, int, double)`** 和 **`PolygonShapes.computeRegularVertices(Vector2f, float, int, double)`**：根据中心、半径、边数和起始角计算正多边形的顶点，形式为 `{x, y}` 对或 `Vector2f`。`LabelledPolygon.createRegularPolygon(Disk, int)` 通过它生成其裁剪形状。
- **`Vector2f` 形式**，用于在游戏的浮点界面坐标中布置形状：
  - `Points.computeMeanOfVectors(List)`
  - `PolygonRegions.isPointInsideRing(List, Vector2f)`
  - `Rectangle.computeEnclosingRectangle(List)`：返回按一个角和尺寸放置的 `Rectangle`。

##### 控件

- **单选组**：
  - `RadioSpec`：横向与纵向单选组之上的密封接口，承载重选规则。现有的 `HorizontalRadio` 调用点可原样编译。
  - `VerticalRadioSpec`：一列选项单元，其中一个亮起，用于一行放不下的选项组。
- **滚动**：
  - `ScrollingSectionSpec`：一起滚动的一段控件，例如标题、其下的列表以及旁边的行。
  - `Control.isScrolled()`：已布局的控件是否位于该区段内。未带此值构建的 `Control` 是固定的。
- **`InteractiveSpec.isSegmented()`** 和 **`reselectBehaviour()`**：控件自行说明其单元是否分别命中，以及重新选择已点亮的单元时会发生什么，使命中测试与按下行为保持一致。
- **`RowDimensions`**：每一行的高度与宽度，合为一个经过校验的值。
  - `ControlStripLayout.StripMeasurement.rowDimensions()`：以这种形态返回一次测量的各行。
- **`TooltipRow.createRow(List)`** 和 **`LabelledRow.createRow(List)`**：基于已组合成多个文本段的标签构建的行。

##### 战役与存档

- **按地址保存的内存值**：存储值按 Mod 声明的轴上的每个点各保存一份，而不是每个存档一份。
  - `MemoryKeyAddress`：在一处组合键，因此任何两个持有者都不会意外共用一个槽位。
  - `AddressedMemoryFlag` 和 `AddressedMemoryString`：持有者。
- **指明星域的形式**，供被传入星域、而不是读取当前运行星域的代码使用：
  - `SectorMemoryString` 和 `SectorMemoryFlag`：每次读写，基于 `SectorMemoryAccess.readSectorMemory(SectorAPI)`。
  - `BaseExpiringIntelPlugin.findActive(SectorAPI, Class)`、`isExpired(CampaignClockAPI)` 以及接收时钟的构造函数。
- **日历**：
  - `CampaignCountdown`：从起点开始的一段战役天数，可带完成余量，使其在玩家预期的那一帧完成。`BaseExpiringIntelPlugin` 通过它读取其时间窗口。
  - `CampaignMonth`：战役日历中的一个月。`formatKey()` 将其拼写为 `<cycle>-<month>`，即每月任务保存上次运行时所用的键。
- **`Colonies.selectColonies(Predicate)`** 和 **`Colonies.hasAnyColony(Predicate)`**：按集合自身顺序筛选殖民地，或在第一个匹配处停止。未提供测试条件时不通过任何殖民地。
- **`PersistedChoice`**、**`PersistedChoices.fromKey(PersistedChoice[], String, PersistedChoice)`** 和 **`PersistedChoices.fromKey(Iterable, String, PersistedChoice)`**：存档以其自身的键存储的选项，以及带回退的反向查找。`SortDirection`、`ListColumns` 和 `ListSortMode` 都是持久化选项。

##### 核心工具

- **字符串**：
  - `KmlibStringKeys.get(String)` 和 `format(String, Object...)`：在 KMLib 自身类别中的查找。
  - `KmlibStrings.requireText(String, String)`：拒绝为 null 或空白的名称或句子。
- **`GlMatrix`**：
  - `FLOAT_COUNT`：一个 GL 矩阵所占的十六个浮点数。`ModelviewMatrixReader.MATRIX_FLOAT_COUNT` 取自它。
  - `createIdentity()`：每次调用都返回一个新的单位矩阵。
- **数据文件**：
  - `SpreadsheetRows`：合并后电子表格的数据行，排除空 ID 分隔行和 `#` 注释行，并拆分列表值单元格。`FactionSourceMods` 通过它读取 `factions.csv`。
  - `ScriptClasses.instantiateScript(String, Class)`：不借助 `java.lang.reflect`（游戏不允许 Mod 代码使用它）构建数据文件中指名的类。错误的类名会被拒绝并指出类名。
- **`Jitter.roll(float, Random)`**：从调用方的 `Random` 抽取的抖动，可按种子重放。区间的上端是开区间。

##### 构建与发布

按语言划分的压缩包在构建与发布方面的部分。测试夹具一节中的本地化夹具会检查这些步骤写出的内容。

- **`writeLocaleFiles`**：为提交了 `localisation/manifest.json` 的 Mod，将一个语言区域的语言包写入游戏读取的文件。`-Plocale=<tag>` 用于选择语言区域，否则构建清单中的默认语言区域。
  - 若 Mod 提交了 `mod_info.base.json`，则将该语言区域的启动器片段合并到其上，仅限文本字段。
  - JSON 通过 `shipped-json-reader.gradle` 读取，与 `ShippedJson` 基于同一个 `json.jar`。
  - 切换语言区域时 `jar` 和 `test` 会重新运行。`localisation/` 或根目录的 `CHANGELOG.md` 变化时，`test` 也会重新运行。
- **`mod_info.base.json`**：按语言区域保存启动器文本的 Mod 提交该基础文件，并在 gitignore 中忽略由其写出的 `mod_info.json`。每个构建脚本和发布 Action 都会在基础文件存在时读取它。
  - `mod-info-reader.gradle`：读取一次该元数据，发布为 `modInfo` 和 `modInfoFile`，并提供用于读取另一个检出的 `readModInfo(File)`。
- **按语言区域发布**：对于提交了 `localisation/manifest.json` 的 Mod，`mod-release.yml` 用同一个 JAR 为每个语言区域发布一个压缩包和一个版本文件。未提交清单的 Mod 发布方式不变。
  - `read-locales`：Mod 发布的语言区域，默认语言区域排在首位。
  - `package-release`：为每个语言区域写出、压缩并填写版本文件。每个压缩包都带有本语言区域的 `CHANGELOG.md`。
  - `compose-locale-note`：发布说明中的 _Builds by language_ 列表（链接每个语言区域所需的核心本地化），以及折叠在各自名称之下的每份译文说明。译文缺少该版本的章节会使发布失败。
  - `fill-version-file-template` 接受可选的 `locale`，使安装轮询其自身语言的版本文件。
- **KMLib 按语言区域保存自己的文本**：字符串和设置位于 `localisation/<locale>/` 下，启动器文本位于 `mod_info.base.json` 中。
  - `localisation/zh-hans/CHANGELOG.md` 完整翻译了本更新日志。
  - `LocaleParityIntegrationTests` 以默认语言区域为准校验每个语言区域。
  - 中文语言包的 `README.md` 是基础术语参考，每个使用方 Mod 的参考都以它为基础。

##### 测试夹具

- **`SaveFormatFixture`**：通过 XStream（游戏写入存档所用的序列化器）驱动 Mod 的持久化对象，使会让已存值成为孤立值的类或字段改名在测试套件中失败。它列出对象图写出的元素路径，并以加载时的方式读回该对象图。
- **测试约定**，位于共享的 Starsector 约定中：
  - 每个测试任务都将 `java.util`、`java.lang.reflect`、`java.text` 和 `java.awt.font` 开放给未命名模块，与游戏自身的 `vmparams` 一致。XStream 1.4.10 需要这些开放。
  - 在 `StubbedGlobalLogger` 之外使用 `mockStatic(Global.class)`，或在任何地方使用 `openSeam(Global.class)`，都会使构建失败。不应答记录器的替身会让静态记录器在 JVM 的剩余生命周期内一直为 null。
- **静态接缝**：
  - `StaticSeams`：一个布置中已打开的接缝，由内向外依次关闭。`openSeam(Class)` 打开一个接缝，`holdSeam(MockedStatic)` 接管某个夹具打开的接缝，例如 `StubbedGlobalLogger.openGlobalAnsweringLoggers()` 的接缝。
  - `SalvageEntityMock`：将原版的掉落抽取器固定住，捕获每次抽取并锁定抽取次数。只固定七参数的抽取器。
- **游戏与 Mod 状态**：
  - `StarsectorSettingsFake`：`answerGameVersion(String)` 和 `answerModGameVersions(ModGameVersionsSource)` 应答游戏版本，`installSettingsWithModNames(ModNamesSource)` 按名称识别 Mod。
  - `ModStateScopes.runWithGameVersions(String, String, String, Runnable)` 和 `runWithModNamed(String, String, Runnable)`：为单个 Mod 设置上述内容。
  - `IntelManagerFake`：按游戏关于保留什么的规则，保存添加到其中的情报。
  - `StoredMemoryFake`：以映射为后备、背后没有其他东西的记忆，供已持有 `Global` 替身或将记忆挂在行星上的测试套件使用。`SectorMemoryFake` 基于它构建。
  - `MemoryKeyAddresses`：两个替身地址。
- **兼容性**：
  - `CompatibilityFailureFixture`：一个具有代表性的失败，每个槽位各有一个构建器，另有两个主体键和两个损失不同内容的使用方。`drainSessionRecord()`、`createFeatureFailure()` 和 `takeNextBindingFailure(CompatibilityFailures)` 用于重置和读取记录。
  - `CompatibilitySlotTemplates`：作为替身、暴露其槽位的通知模板。
  - `CoreUiReachFailures`：通过 `CoreUiTree` 的访问在未知游戏构建上失败的两种方式，用于必须同时捕获两者的边界。
  - `GameReachRecordFixture`：将游戏访问归档到用例自己的记录中的报告器。
- **日志**：
  - `LogAppenderFake.getThrowables()`：一次捕获中各条目记录日志时附带的异常。
  - `LogAppenderFake.captureLogOf(Class, Level, Runnable)`：在指定级别进行的捕获，用于关注某个级别放行什么。
- **界面**：
  - `TooltipMakerFake`：记录段落、间距、高亮片段和按钮而不进行布局的提示框元素。
  - `HighlightedTooltipMock`：为每个段落分配各自标签的提示框，使其高亮可以被检查。
  - `LabelHighlightRule`：游戏的高亮调用会让哪些片段保持原样，即两侧不是空白、ASCII 标点或文本首尾的片段，例如紧挨中文文字的片段。`UnhighlightedRun.describeIn(String)` 将这样的片段表述为一条发现项。
  - `ButtonLabelFake`：按钮的标签，按每个字符 `CHARACTER_WIDTH` 的宽度测量，并记录其被调整到的宽度。
  - `Anomaly`、`AnomalySortMode` 和 `ListPickerBlockReads`：选择器行、排序词汇，以及对已构建选择器区块的读取。
- **字体**：
  - `FaceLineHeightReaderFake`：从表中取得行高。`createVanillaLineHeights()` 应答原版的行高，`answeringLineHeight(FontAtlas, double)` 在同一基础名下声明另一个图集。
  - `LazyFontLineHeightReaderMock`：从 `FaceLineHeightReaderFake` 应答的实时行高读取器。
  - `GlyphCoverageReaderFake`：根据规则给出字形覆盖。`createLatinOnlyCoverage()` 代表原版安装，`coveringEveryCharacter(FontAtlas)` 扩大某一种字体的覆盖。
- **随附文件**，每种都按游戏的方式读取：
  - `ShippedJson`：在游戏自身 `json.jar` 之前执行引擎的 `#` 注释剥离。游戏拒绝的内容它也会拒绝，包括重复的键和字节顺序标记；其形状检查会让拼错的字段失败。
  - `ShippedStrings`：Mod 的 `data/strings/strings.json`（以 `STRINGS_JSON` 公开），以及其持有类列出的字符串 ID。
  - `ShippedSpreadsheet`：Mod 的 CSV，可按表头、按 ID 列、按单列或按位置读取，并正确解析加了引号的逗号。它以 `api` 依赖引入 Apache Commons CSV，`LunaSettingsTable` 通过它读取。
  - `StringTemplates.countFormatArguments(String)`：`String.format` 会从模板中取用多少个参数；重复的位置只计一次，`%%` 和 `%n` 不计入。
  - `LunaSettingsHighlights` 和 `LunaSettingsTable.readHighlightedTextsByFieldId()`：按 LunaLib 绘制方式读取的设置单元格，去掉方括号并列出其高亮的片段。

##### 本地化夹具

这些夹具读取 Mod 的 `localisation/` 布局（每个语言区域一个语言包，位于 `localisation/<locale>/` 下，由清单列出），并比较其中的语言区域。每个文件都按其随附副本的读取方式读取。

- **`LocaleParity`**：使每个语言区域与默认语言区域保持一致，每项发现都以应做的修改来表述。`findAllMismatches()` 汇集所有检查，使 Mod 的测试套件只需断言一次。
  - 在缺口没有后备的地方严格要求：缺失的文件、字符串或行，留空的字符串，取用不同参数的槽位，存储内容不同的行，被移动的标签页，未指明 `coreLocalisation` 时出现的 Latin-1 以外的文本，以及未声明的依赖项。
  - Radio 的选项须一致，因为 LunaLib 存储的是所选的标签。
  - 已翻译的更新日志必须与根目录的更新日志逐点一致。
  - 每个设置表中的每个方括号片段都必须是游戏能够高亮的。
- **布局读取器**：
  - `LocalisationDirectory`：Mod 的 `localisation/` 目录、其清单及其语言包。
  - `LocaleManifest`：各语言区域、默认语言区域，以及每个语言包文件的落点。未知的键会被拒绝，因此拼错的 `coreLocalization` 会失败。
  - `DeclaredLocale`：小写的 BCP 47 标签、以该语言自身书写的名称，以及其玩家覆盖安装到 `starsector-core` 上的核心本地化。
  - `LocaleBundle`：一个语言区域的目录。`readStringSource()` 为设置替身提供其字符串。
  - `ModInfoFragment`：语言区域所翻译的启动器文本：`name`、`description`、`author` 和依赖项名称。`listFallbackFieldNames(ModInfoBase)` 列出留给基础文件的字段。
  - `ModInfoBase`：片段能触及的 `mod_info.base.json` 内容。
- **比较读取器**：
  - `ChangelogOutline`：Keep a Changelog 文件的版本、各节、每一深度的列表项数量和代码片段，不读取行文。
  - `LunaSettingsTable.readBehavioursByFieldId()`、`readDisplayedTexts()` 和 `readTabsByFieldId()`：将设置行拆分为它做什么（由 `describeDifferencesFrom(FieldBehaviour)` 比较的 `FieldBehaviour`）、它说什么，以及其标签页。
  - `StringTemplates.readArgumentConversions(String)`：每个槽位取用哪个参数、以何种转换取用。
  - `ShippedJson.requireList(Object, String)` 和 `locateElement(String, int)`：对象检查与成员定位在数组上的对应方法。
- **`ShippedLocales`**：Mod 随附的语言区域，供按语言区域逐一运行的用例使用。`listLocaleTags()` 作为参数化来源，`installLocaleStrings(String)` 将某个语言区域的字符串设为游戏的字符串。

#### 变更

- **`MapIconReseater` 会在日志中说明它观察到的情况**，记录在 KMLib 自己的记录器上。包的 README 列出了这些日志行。
  - 星图的打开与关闭以 DEBUG 级别跟踪，每次都附带自上次观察到图标未被遮挡以来的抬升次数。
  - 两种状态每次会话警告一次：星图显示但没有可放置的图标；以及搁置，附带导致搁置的读数。
- **`VoronoiCellBuilder` 把相邻单元共享的角点放在两者中的同一位置**，该位置由两个站点和延伸半径计算得出。串接的边境边之间没有缺口，线段数只决定圆弧绘制得有多平滑。
  - 在这些角点处，单元顶点最多会移动一条弦的矢高：在随附的延伸半径和默认线段数下约为八个单位。以比这更严格的精度断言的使用方需要重新建立基线。
- **Starsector 约定通过游戏的 `json.jar` 读取 Mod 的元数据**，与启动器的方式相同，因此两者在文件能否解析上不会出现分歧。所以配置构建需要已安装的游戏。

#### 公共契约变更（**破坏性**）

| 之前 | 之后 | 原因 |
| --- | --- | --- |
| `CampaignMapView` 的三个星图读取及 `resolveSectorMapState()`、`MapFilterRows.resolveShownMapFilterRow()`、`MapFilterToggle.appendToRow(MapFilterRow, String, Runnable)`、`VanillaButtonLabel.resolveLabelOf(Object, String)`、`CoreUiOverlayPanels.attachOverlayPanel(UIComponentAPI)`、`CoreUiDialogView.isModalDialogShowing()` 和 `resolveModalPresence()`、`CodexView.isCodexShowing()`、`MapIconLayeringProbe.readLayeringOf(SectorEntityToken)` | 均以 `GameReachReporter` 作为最后一个参数。没有玩家可见损失时传入 `GameReachReporter.UNREPORTED`。 | 对游戏的失败访问会作为调用方 Mod 的损失报告。 |
| `MapPresence`、`VanillaIntelScreenView` 和 `VanillaMapTooltipProbe` 的无参构造函数 | 构造时传入 `GameReachReporter`。 | 同上。 |
| `ReflectiveCoreUiComponentRepainter.INSTANCE` | 用调用方的报告器构造一个实例。 | 失败的重绘作为调用方的损失归档。 |
| `CompatibilityFailures.takeNextUnreported()` 和 `CompatibilityNoticePanel.showFailure(CompatibilityFailure)` 使用 `CompatibilityFailure` | 二者都使用 `ReportedFailure`。读取 `subject()` 或 `breakage()` 之前，先确认它是 `CompatibilityFailure`。 | 记录也会保存 Mod 自身失败的功能。 |
| 无参的 `ModelviewMatrixReaders.selectForActiveRenderer()` | 传入使用该读数的 `CompatibilityConsumer`。 | 只有调用方知道读取被拒绝会让它损失什么。 |
| `FastRenderingModelviewMatrixReader.INSTANCE` | `ModelviewMatrixReaders` 为每个使用方构建一个实例。 | 读取器把拒绝记在它所服务的 Mod 名下。 |
| `ExtensionPoint.settleWorkOutcome(WorkOutcome)` | `offerWork(Function)`。`registerImplementation(String, Object, FallbackToDefaults, Consumer)` 接受第四个参数：注册方的实现被移除时告知注册方的内容。 | 对实现的调用在失败边界之内运行。 |
| `ColonisationRoutines.registerRoutine(String, ColonisationRoutine, FallbackToDefaults)`、`OwnershipTransferRoutines.registerRoutine(String, OwnershipTransferRoutine, FallbackToDefaults)`、`OwnerSubmarketRules.registerRule(String, OwnerSubmarketRule, FallbackToDefaults)`、`ModdedSystemAccessRoutes.registerRoute(String, ModdedSystemAccessRoute)` | 均接受一个 `Supplier<ModIntegration>`。 | 出错的实现会作为其集成的失败报告。 |
| `MapProbeWarnings` 和 `createSharedWarning(Logger)` | 位于 `kmlib.logging` 中的 `RearmableWarnings`，以及 `createRearmableWarning(Logger)`。`rearmAllWarnings()` 不变。 | 它汇集每个按类保留的警告，而不仅是星图探测器的警告。 |
| `KmLogging` | `LunaLogLevelBinding.bindLogLevel(String, String, String)`，默认级别为 `LunaLogLevelBinding.DEFAULT_LEVEL`。接受后备级别的重载已移除。 | 它与 KMLib 其余的 LunaLib 读取一起位于 `kmlib.settings` 中。 |
| `GlStateGuard` | `GlPasses.runWithSavedState(Runnable)` | 它只是转发到后者。 |
| `ControlSpec.Checkbox`、`ControlSpec.Interactive` 以及其余十个变体 | `CheckboxSpec`、`InteractiveSpec` 等，位于 `kmlib.starsector.ui.controls.specs` 中，`ControlAction`、`ControlHoverReport`、`RadioAlignment`、`ReselectBehaviour`、`RowGeometry` 和 `SegmentSizing` 也随之迁移。 | 每个变体一个文件，而不是一个 878 行的文件。 |
| `VerticalTableSpec` 的 `scrolls` 和 `asScrolling()` | 包装列表：`new ScrollingSectionSpec(List.of(list))`。规范构造函数接受七个参数。 | 可滚动区段容纳任意控件，而不只是一个表格。 |
| 接受高度与宽度列表的 `RowStack.layoutRows(float, float, float, List, List)`，及其统一高度的重载 | 传入 `RowDimensions`；各行高度相同时使用 `RowDimensions.createUniform(float, List)`。 | 两个重载的第三个浮点数，在一个中是行高，在另一个中是间距。 |
| 接受 `rowHeights` 和 `rowWidths` 的 `ControlStripLayout.layoutControls(Rectangle, List, List, List, StripTextMeasurers)` | 传入 `StripMeasurement`。 | 两个列表来自同一次测量，因此不会不一致。 |
| `SortDirection.fromKeyOrDefault(String, SortDirection)` 和 `ListColumns.fromKeyOrDefault(String)` | `PersistedChoices.fromKey(PersistedChoice[], String, PersistedChoice)`，例如 `PersistedChoices.fromKey(ListColumns.values(), key, ListColumns.DEFAULT)`。 | 所有带键选项集共用一个查找。 |
| `StarsectorFont.getNativeSize()` | `InstalledFaces.createNativeFace(FontAtlas)`，尺寸通过 `FaceLineHeightReader` 读取。 | 本地化安装会以相同的名称、不同的尺寸替换图集。 |
| 接受 `StarsectorFont` 的 `TextStyle.createStyle(StarsectorFont)` | 传入 `TextFace`，例如 `InstalledFaces.createNativeFace(FontAtlas)`。 | 样式不再知道原生尺寸。 |
| `TextFace.font()`，返回 `StarsectorFont` | `TextFace.atlas()`，返回 `FontAtlas`。`LazyFontCache.loadByFace(FontAtlas)`、`FaceLineHeightReader`、`GlyphCoverageReader`、`WidgetStyle.bodyFont` 和 `StripTextMeasurers.loadFaceMeasurers(TextFace, FontAtlas)` 也改为接受它。 | 文本可以用游戏声明的默认字体绘制。由 `StarsectorFont` 构建的字体可原样编译。 |
| 位于 `kmlib.starsector.ui.font` 中的 `LazyFontCache` 和 `DrawableStringCache` | `kmlib.starsector.ui.font.installed` | 运行中游戏图集的读取器与字体分开存放。 |
| 位于 `kmlib.starsector.ui.font` 中的 `LineWidthMeasurer`、`TextSpanMeasurer`、`LazyFontMeasurer`、`LazyFontSpanMeasurer` 和 `StripTextMeasurers`，以及夹具 `LineWidthMeasurerFake` | `kmlib.starsector.ui.font.measure`；夹具移至 `kmlib.testfixtures.starsector.ui.font.measure`。 | 测量与字体分开存放。 |
| `StubbedGlobalLogger.answerLoggersOn(MockedStatic)` | `openGlobalAnsweringLoggers()`，与其他接缝一起交给 `StaticSeams.holdSeam(MockedStatic)`。 | `Global` 只有一个替身，并与其他接缝一同关闭。 |
| `mod-release.yml` 将带有 `localisation/manifest.json` 的 Mod 发布为一个无后缀的压缩包 | 每个语言区域发布 `<folder>-<version>-<locale>.zip` 和 `<mod-id>-<locale>.version`。仍会附加 `<mod-id>.version`，因此旧的安装会继续轮询它。 | 每种语言一个压缩包。 |

</details>

## [0.4.0] - 2026-09-15

### 修复

- **发布流水线**此前会在推送到 master 但未提升版本号时运行，且未能检测到版本号降低。

### 新增

- **发布门禁**：带有 `## Index` 的 `CHANGELOG.md` 必须列出正在发布的版本，以免索引链接指向不存在的内容。没有索引的更新日志不受影响。

### 公共契约变更（**破坏性**）

- `check-version` 现在需要必填的 `version` 输入，且不再输出 `version`。它向 git 查询传入的版本，而不是自行读取 `mod_info.json`，因此门禁与流水线的其余部分不会针对不同的字符串作出判断。可复用的 `mod-release.yml` 的调用方无需更改；直接调用该 action 的工作流现在必须传入 `version`。
- `Hatching.computeHatchRun(float[], HatchPattern)` 现在接受一个 `HatchPattern`（新的记录类型，携带一次切割所依据的间距、角度和拼接容差），取代原先三个零散的 double 参数。调用方现在还可以将决定其斜线几何形状的参数与结果的描边方式分开持有，并以此作为缓存依据。

## [0.3.1] - 2026-09-15

### 依赖变更

- 按照 **Numan** [在 USC 上](https://discord.com/channels/187635036525166592/1549091275167240272/1549267098415403011)的建议，反射工具类从 **MagicLib** 移植而来（他正在参与 **MagicLib** 开发版本的工作）。其范围仅限于 **coreui** 包。
- 移除了对 **MagicLib** 的依赖。
- 本项目改为以 **LGPL-3.0-only** 许可证发布，以符合所移植代码的许可要求。

## [0.3.0] - 2026-09-15

### 修复

- **Linux 上的崩溃**。EventsPanel.getMap() 返回的混淆类型在不同平台上并不相同。由 [**Elia Rowan (zinzrinz)**](https://discord.com/channels/187635036525166592/1549091275167240272/1549127910084972614) 和 [**MattTheMatt2**](https://discord.com/channels/187635036525166592/1549091275167240272/1549149360644948121) 在 **USC** 报告，由 [**WolframSegler**](https://discord.com/channels/187635036525166592/1549091275167240272/1549130150312935506) 定位问题并提出修复建议。
- **崩溃**。**星景**星图的地形重新安置因控件签名不匹配而失败时，现在会被处理并记录到日志，随后地形重新安置会在本次游戏的剩余时间内停用。
- **地图渲染状态被改变**。地形重新安置失败时，现在会先将已重新安置的地形恢复到原位，再停用。
- **地图实体重复**。若某个位置拒绝交出某个实体，重新安置不再因此为一个从未离开的实体欠下一次放回操作；此前这会在下一次推进时为该实体添加第二个副本。

### 新增

- `IntelScreenView.readMapVisorState()` 和 `MapVisorState`：将视窗是否存在及其星景筛选状态作为一次读取返回。依次调用 `getMapVisorRect()` 和 `isMapStarscapeModeOn()` 回答的是同一个问题，却要为此遍历实时控件树两次，而 `MapPresence` 此前在战役的每一帧都要付出这一代价。
- `MapIconOrderWidgetFake`：代表地图控件图标顺序的测试夹具，无需运行游戏即可驱动关于图标所处位置的规则。

### 公共契约变更（**破坏性**）

- `MapIconReseater` 的第三个构造函数参数现为 `Function<SectorEntityToken, MapIconLayering>`（针对某个实体发起的读取），原先为 `Supplier<MapIconLayering>`：一个调用方必须自行保证与第二个参数指向同一实体的读数，却没有任何检查确保这一点。调用方直接传入位置读取本身（`MapIconLayeringProbe::readLayeringOf`），而不是包裹自身实体查找的闭包。

## [0.2.0] - 2026-09-14

### 新增

- `Ranges.clampInto(int, int, int)`：现有 clamp 的整数形式，与 double 形式条件相同，包括其空区间规则。值和边界均为整数的调用方（像素宽度、计数、以秒为单位的周期）此前必须在仅支持 double 的形式两端进行类型转换，因此这类调用方改为内联一对 `min`/`max`，使这唯一的 clamp 无人调用。新形式由 double 形式实现，而不是复制一份规则，因此两者在空区间情况下的行为不会出现偏差。

## [0.1.0] - 2026-09-14

首个打标签的发布版本，因此没有可供比较的先前版本：以下即为全部公共接口，包括玩家输入的指令、使用方导入的包，以及作为第二个构件发布、供使用方在自己的测试套件中使用的测试夹具。

### 新增

#### 控制台指令

七条仅限战役中使用的指令，通过 `data/console/commands.csv` 注册，仅在安装了 Console Commands 时可用。启用 Nexerelin 时，两条殖民地指令都会交由该 Mod 自身的殖民和移交流程处理。

- `kmlib_activate_gate`
- `kmlib_colonise`
- `kmlib_list_factions`
- `kmlib_list_map_spoilers`
- `kmlib_list_system_entities`
- `kmlib_spawn`
- `kmlib_transfer_market`

#### 与游戏无关的辅助工具

签名中不涉及 Starsector API。

- `kmlib.animation`
- `kmlib.collections`
- `kmlib.colour`
- `kmlib.extensions`
- `kmlib.input`
- `kmlib.logging`
- `kmlib.math.easing`
- `kmlib.math.geometry`
- `kmlib.math.hashing`
- `kmlib.math.motion`
- `kmlib.math.random`
- `kmlib.math.ranges`
- `kmlib.math.solving`
- `kmlib.opengl`
- `kmlib.opengl.hatch`
- `kmlib.profiling`
- `kmlib.profiling.budget`
- `kmlib.profiling.recording`
- `kmlib.profiling.report`
- `kmlib.profiling.snapshot`
- `kmlib.settings`
- `kmlib.text`
- `kmlib.time`

#### 面向 Starsector 的封装与接缝

- `kmlib`：启动器加载的 Mod 插件，而非供使用方导入的包
- `kmlib.mods.console`
- `kmlib.mods.console.commands`
- `kmlib.mods.console.commands.input`
- `kmlib.mods.console.commands.output`
- `kmlib.mods.console.commands.parsing`
- `kmlib.mods.console.commands.targets`
- `kmlib.mods.console.commands.validation`
- `kmlib.mods.nexerelin`
- `kmlib.mods.rat`
- `kmlib.starsector`
- `kmlib.starsector.entities`
- `kmlib.starsector.factions`
- `kmlib.starsector.factions.relation`
- `kmlib.starsector.fleet`
- `kmlib.starsector.geometry`
- `kmlib.starsector.graphics`
- `kmlib.starsector.intel`
- `kmlib.starsector.listeners`
- `kmlib.starsector.map`
- `kmlib.starsector.markets`
- `kmlib.starsector.markets.colonies`
- `kmlib.starsector.markets.colonisation`
- `kmlib.starsector.markets.ownership`
- `kmlib.starsector.memory`
- `kmlib.starsector.scripts`
- `kmlib.starsector.settings`
- `kmlib.starsector.settings.modmanager`
- `kmlib.starsector.strings`
- `kmlib.starsector.systems`
- `kmlib.starsector.systems.claims`
- `kmlib.starsector.time`
- `kmlib.starsector.ui.buttons`
- `kmlib.starsector.ui.colour`
- `kmlib.starsector.ui.controls`
- `kmlib.starsector.ui.coreui`
- `kmlib.starsector.ui.debug`
- `kmlib.starsector.ui.font`
- `kmlib.starsector.ui.highlight`
- `kmlib.starsector.ui.input`
- `kmlib.starsector.ui.intel`
- `kmlib.starsector.ui.label`
- `kmlib.starsector.ui.layout`
- `kmlib.starsector.ui.map`
- `kmlib.starsector.ui.map.controls`
- `kmlib.starsector.ui.map.icons`
- `kmlib.starsector.ui.map.presence`
- `kmlib.starsector.ui.map.probes`
- `kmlib.starsector.ui.map.transform`
- `kmlib.starsector.ui.render.gl`
- `kmlib.starsector.ui.render.gl.controls`
- `kmlib.starsector.ui.render.gl.panel`
- `kmlib.starsector.ui.render.gl.style`
- `kmlib.starsector.ui.render.gl.tabs`
- `kmlib.starsector.ui.render.gl.tooltip`
- `kmlib.starsector.ui.screen`
- `kmlib.starsector.ui.sound`
- `kmlib.starsector.ui.suppression`
- `kmlib.starsector.ui.text`
- `kmlib.starsector.ui.tooltip`
- `kmlib.starsector.ui.widgets`
- `kmlib.starsector.ui.widgets.lists`
- `kmlib.starsector.ui.widgets.scroll`
- `kmlib.starsector.ui.widgets.segments`
- `kmlib.starsector.ui.widgets.tabs`
- `kmlib.starsector.ui.widgets.tabs.style`
- `kmlib.starsector.ui.widgets.tooltip`

#### 测试夹具

作为 JAR 旁的第二个构件发布，供使用方自己的测试套件使用。伪实现充当程序库所反转的接缝的替身；夹具则构建测试用例所依托的世界。

- `kmlib.testfixtures.logging`
- `kmlib.testfixtures.mods.console`
- `kmlib.testfixtures.mods.console.commands.output`
- `kmlib.testfixtures.profiling`
- `kmlib.testfixtures.starsector`
- `kmlib.testfixtures.starsector.listeners`
- `kmlib.testfixtures.starsector.markets`
- `kmlib.testfixtures.starsector.markets.colonies`
- `kmlib.testfixtures.starsector.memory`
- `kmlib.testfixtures.starsector.settings`
- `kmlib.testfixtures.starsector.systems`
- `kmlib.testfixtures.starsector.systems.claims`
- `kmlib.testfixtures.starsector.ui.coreui`
- `kmlib.testfixtures.starsector.ui.font`
- `kmlib.testfixtures.starsector.ui.input`
- `kmlib.testfixtures.starsector.ui.intel`
- `kmlib.testfixtures.starsector.ui.label`
- `kmlib.testfixtures.starsector.ui.layout`
- `kmlib.testfixtures.starsector.ui.map`
- `kmlib.testfixtures.starsector.ui.map.controls`
- `kmlib.testfixtures.starsector.ui.map.presence`
- `kmlib.testfixtures.starsector.ui.map.probes`
- `kmlib.testfixtures.starsector.ui.map.transform`
- `kmlib.testfixtures.starsector.ui.sound`
