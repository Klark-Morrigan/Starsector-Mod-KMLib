# Changelog

All notable changes to KMLib are documented here. The format follows [Keep a Changelog](https://keepachangelog.com/en/1.1.0/) and the project adheres to [Semantic Versioning](https://semver.org/). Versioning triggers for KMLib and its consumer mods are defined in [docs/dev/versioning.md](docs/dev/versioning.md).

The reusable release workflow extracts the section matching the released version into the GitHub release body, so every released version must have a section here.

## Index

- [Unreleased](#unreleased)
- [0.5.2](#052---2026-10-07)
- [0.5.1](#051---2026-10-06)
- [0.5.0](#050---2026-10-05)
- [0.4.0](#040---2026-09-15)
- [0.3.1](#031---2026-09-15)
- [0.3.0](#030---2026-09-15)
- [0.2.0](#020---2026-09-14)
- [0.1.0](#010---2026-09-14)

## [Unreleased]

### Fixed

- **An update checker opens a Chinese ZIP's changelog in Chinese**.
- **The Chinese zip's console text carries a Chinese translation beside the English**: the help of KMLib's console commands shows the Chinese above the English, and every message they print shows its English, ready for when the Chinese version of Console Commands draws Chinese. Until then the Chinese shows as `?`, a [known issue on its Fossic thread](https://www.fossic.org/forum.php?mod=redirect&goto=findpost&ptid=14602&pid=299524).

### For developers

<details>
<summary>API, build tooling and test fixtures</summary>

#### Fixed

- **Chinese changelog link:** given a `locale` other than the default, `fill-version-file-template` points `changelogURL` at `localisation/<locale>/CHANGELOG.md`, the changelog that locale's zip carries. An address not ending in `CHANGELOG.md` is kept, with a warning.
- **A blank faction ID reads as no faction** in `FactionRelations.createDispositionReader(SectorAPI)`, `NexerelinColoniser.establishColony(SectorAPI, MarketAPI, String, int)` and `NexerelinMarketTransfer.transferOwnership(SectorAPI, MarketAPI, String)`, rather than being handed to the sector.
- **`FactionAlliances.buildFrom(List)` skips a null record**, and `AllianceRecord(String, String, List)` reads a null member list as empty, as `FactionAlliances` already reads a null map.
- **`HighlightedMessage` hands each line's runs to the game in text order**, as `HighlightedParagraph` does on every other surface. A translation that reordered its slots lost those highlights in campaign messages.
- **`StarsectorFormat.formatPercent(float)` rounds to the nearest whole percent** rather than truncating. A float stores `0.53` as `0.52999997`, which showed as 52%.
- **`StarsectorPlayerFactionResolver.isPlayerFactionEstablished(SectorAPI)` follows the game's own rule**: whether the sector's memory holds `$shownFactionConfigDialog`, which `Misc.isPlayerFactionSetUp()` reads. Its list of placeholder names never held vanilla's unnamed `"Your"`, so an unnamed player faction read as established.
- **`EntityOrbits.readFocusChain(SectorEntityToken)` ends at the first body it meets twice**, where a cycle repeated until the depth cap. Its documentation said outermost first; the body comes first.
- **`RecordingListenerManager` answers `getListeners(Class)`, `hasListener(Object)` and `hasListenerOfClass(Class)` as the game's own manager does**: from the listeners it holds of the type asked for, saved ones before transient ones, rather than with nothing.
- **A place's economy listing is read once** by `LocationMarkets.findNearestMarket(SectorAPI, LocationAPI, SectorEntityToken, Predicate)`, the colony sets and `SectorMarkets.readMarketIds(SectorAPI)`. Each read it twice, so the `markets` counter stated the listed markets twice.
- **`SectorStarSystems`'s bulk reads answer nothing for a sector listing no systems at all**, rather than failing on it.
- **`KmlibStrings.splitIntoWords(String)` and `abbreviateToInitials(String)` part words by `Character.isWhitespace`**, the rule `hasText(String)` reads. They missed a CJK ideographic space between words and stripped control characters off the ends.
- **`KmlibStrings.collectTexts(Iterable, Function)` strips each text it keeps**, as `normaliseText(String)` does.
- **A claiming-faction flag naming no faction leaves the system unclaimed** in `VanillaClaimBreakdownReader`, as vanilla reads it: a blank flag, or one naming a faction the sector does not know, settles the system on nobody before any market is weighed. The reader reported the flag's text as the claimant.
- **`RingPath.traceInsetRing(List, double, double, double[])` keeps the body of a ring with a long thin arm.** The folds of its inset are spliced out by the winding the ring was given, not by the net area. Where the arm's fold enclosed more than the body, the body was spliced out and the path ran along the fold.
- **`RingPath.getPoints()` and `collectPointsBetween(double, double)` hand back copies of the path's corners**, and so do `collectStretchPoints(List)` and `collectSpansEndToEnd(double, double[])`. Moving a returned point moved the path's own corner.
- **`ScriptClasses.instantiateScript(String, Class)` names the class when it cannot be loaded or a type it uses is missing**: a static initialiser that throws, a type no installed mod provides, or one the game refuses mod code. These escaped as the JVM's own error, without the class's name.
- **`PlayerFleetOrbit.isPlayerFleetInOrbitOf(SectorAPI, SectorEntityToken, float)` answers false while the player fleet is in another star system or in hyperspace.** Coordinates are local to a location, and under its old name the check compared them across locations.

#### Added

- **`AllianceRecord.findLeadFactionId()`**: the member that leads the alliance, empty where it has no members.
- **`BaseProfilingReportCommand`** in `kmlib.mods.console.commands`: a console command writing the profiler's capture to the game log, or clearing it. A subclass names its command word, the label its notices carry and the `ProfileSection` its per-frame view divides by.
- **`Bounds.computeUnionBounds(List)`**: the box a set of boxes fits inside.
- **`CampaignMapView.resolveClosingSectorMapState(GameReachReporter)`**: the state the sector map was left in, for its tab still fading out after the player left it.
- **`ClaimBreakdownReaderSource`** in `kmlib.starsector.systems.claims`: a `ClaimReaderSource` whose readers also explain the claims they read, so one source serves a map's fills and the box explaining them.
- **`ClaimDecreeReader`** in `kmlib.starsector.systems.claims`: the faction a system's claiming-faction flag imposes, one memory read with no colony walk. `StarSystems::readDecreedFactionId` is the vanilla binding.
- **`ClockedTraverseFraction`** in `kmlib.animation`: a `TraverseFraction` worked out from the time since it last turned, so nothing steps it per frame. A turn part-way sets off from where the traverse had reached.
- **`ClosingCoreTabs`** in `kmlib.starsector.ui.coreui`: the tabs the core UI is still drawing after it stopped naming them. The game clears a closed screen as the current tab before its fade ends.
- **`Colours.normaliseChannel(int)`**: one 0-255 colour channel as the 0..1 fraction GL takes.
- **`CommodityBasePrices.findBasePrice(SettingsAPI, String)`**: a commodity's `basePrice`, or its `demandClass` peer's where it carries none, empty where neither is positive.
- **`CommodityMarketPrices`** in `kmlib.starsector.commodities`: what markets ask and pay for a commodity, a non-finite quote read as none.
  - `findUnitPrice(MarketAPI, String, PlayerTradeSide)`: one market's price for one unit.
  - `findAverageUnitPrice(List, String, PlayerTradeSide)` and `computeAverageUnitPrices(List, Collection, PlayerTradeSide)`: the average across markets.
  - `findLocalUnitPrice(SectorAPI, MarketAPI, LocationAPI, String, PlayerTradeSide)`: the price at a place, from its own market while the economy runs it, else its location's average, else the sector's, as a `LocalUnitPrice` naming its `UnitPriceScope`.
- **Console command parameters** in `kmlib.mods.console.commands.parsing`:
  - `Parameter.markStandalone()`: a parameter that is a whole invocation by itself, such as a reset. The parser refuses anything supplied alongside it.
  - `ParameterSpec.acceptsKeyword(String, Map)`: a positional parameter whose value is one of a fixed set of words, each standing for the value it selects. `ParameterValues.oneOfKeywords(Map)` is its value parser.
- **`ConsoleCommandsTable`** in `kmlib.testfixtures.mods.console.commands`: a mod's `data/console/commands.csv` read the way Console Commands reads it, each row keyed by its command, with the names of its columns.
- **`ConsoleStrings`** in `kmlib.mods.console`: the read for every string a console command prints. `get(String, String)` and `format(String, String, Object...)` answer the English a translation carries after `ENGLISH_COPY_MARKER`, else the whole string, so a message composes in one language the console can draw. A console string's key starts with `CONSOLE_KEY_PREFIX`.
- **`DialogHandOff`** in `kmlib.starsector.dialogs.handoff`: hands an open interaction dialog to another plugin and starts it, which setting the plugin alone does not. `clearAndHandDialogTo(InteractionDialogAPI, InteractionDialogPlugin)` clears the options and hides the visual panel first; `handDialogTo(InteractionDialogAPI, InteractionDialogPlugin)` leaves the dialog as it stands.
- **`EconomyIterations.isLastIterationOfMonth(SettingsAPI, int)`** in `kmlib.starsector.economy`: whether an economy tick is the month's last, the step that runs just before the game totals and pays the month.
- **`EntityOrbits.findOutermostFocus(SectorEntityToken)`**: the body at the far end of a body's orbit-focus chain, null where it orbits nothing.
- **`FactionClaimStanding.isWeighed()`**: whether the contest weighed a market for the faction, for a reader that only branches on the kind.
- **`FactionKnowledge.isEverythingTaughtKnown(FactionAPI, SpecialItemPlugin)`**: whether a faction already knows everything an item teaches: all a blueprint provides, or a modspec's hullmod.
- **`FactionNames.resolveDisplayNameOrId(SectorAPI, FactionAPI)`**: a faction's display name, or its ID where `resolveDisplayName(SectorAPI, FactionAPI, String)` falls back.
- **`FactionNames.resolveLabel(FactionAPI, String)`**: what a row naming one faction shows: its long name, or the ID it was asked about where it carries none.
- **`FactionSetFriendliness`** in `kmlib.starsector.factions.relation`: whether one set of factions is friendly with another, every pair across them above neutral, with how many of either set fall short. `createForSector(SectorAPI)` binds it to that sector's relations.
- **`ForeignMapPassWarning`** in `kmlib.starsector.ui.map.probes`: warns once a session when the sector map's render hook runs with no vanilla map drawn, a map still fading out after the player left it counting as drawn, appending the embedded-map hosts and the pass's stack to the caller's own message. The presence read is handed in on each pass, so a caller asking it elsewhere in the frame shares one answer.
- **`GlLineHatchStroke`** in `kmlib.opengl.hatch`: hatch segments stroked as GL lines, at a width set as a share of the pattern's spacing so it holds at every zoom.
- **`GlVertexRuns.VERTICES_PER_TRIANGLE`** and **`FLOATS_PER_TRIANGLE`**: the strides a triangle list is walked by, one triangle at a time.
- **`HighlightedParagraph.addTo(MessageIntel)`**: the paragraph as one line of a campaign message.
- **`HighlightedParagraph.createUniformlyHighlightedParagraph(String, Color, String...)`**: a paragraph whose runs all share one highlight colour.
- **`HighlightedTextPanelMock`** in `kmlib.testfixtures.starsector.ui.label`: a dialog's text panel keeping each highlighted paragraph added to it, so its highlights can be checked, as `HighlightedTooltipMock` does for a tooltip.
- **`IdentityMemo`** in `kmlib.cache.memo`: the value last derived from an object, served again while the caller hands over the same instance, so a value worked out from an object that is replaced rather than edited costs one identity compare per frame.
- **`InteractionDialogMock`** in `kmlib.testfixtures.starsector.dialogs`: a stand-in interaction dialog answering a mock of each of its panels, open on whichever target a case names.
- **`InteractionTargets.findTargetPlanet(InteractionDialogAPI)`**: the planet a dialog is open on, empty without a dialog or a target, or on a target that is no planet.
- **`InteractionTargets.readTargetId(InteractionDialogAPI)`** in `kmlib.starsector.dialogs`: the ID of the entity a dialog is open on, null without a dialog or a target.
- **`KmlibStrings`** reads under the one blank rule `hasText(String)` uses:
  - `normaliseText(String)`, `convertToOptionalText(String)` and `getTextOrEmpty(String)`: a text trimmed, with blank answered as null, an empty optional or `""`.
  - `joinWithParenthetical(String, String)`: two texts as "main (parenthetical)", or whichever has text.
  - `requireFieldText(String, String)`: `requireText(String, String)` with a message naming the field.
- **`KmlibStringKeys` names what KMLib's console commands print**, as `CONSOLE_` constants read through `ConsoleStrings`: their refusals, their corrections and their reports.
- **`KmlibStringsSettingsFake`** in `kmlib.testfixtures.starsector.strings`: KMLib's strings in a mod's suites, for a command built on KMLib's that prints them. `KMLIB_STRINGS` answers KMLib's category beside a mod's own, and `openGlobalAnsweringStrings()` opens a static mock of `Global` answering them.
- **`Lines`** is public, with **`computeOrientation(double[], double[], double[])`**: which side of a directed line a point falls on, positive on the left and zero on the line.
- **`ListSortComparators`** in `kmlib.starsector.ui.widgets.lists`: the ranking a sort mode builds from its metrics, with the item's name and then its ID breaking every tie.
  - `assembleComparator(ToIntFunction, List, SortDirection)`: the mode's metric in the direction asked, then the metric chain, then the tie-break.
  - `appendNameAndIdTail(Comparator)`: the same tie-break after an order the caller built.
  - `resolveDefaultDirection(ToIntFunction)`: descending for a metric, ascending by name where there is none.
- **`LogAppenderFake.getMessagesAt(Level)`**: what a capture's entries said at one level, for a case asking what a class warned of while it also writes lines at other levels.
- **`LocaleParity` holds a console command table to the default**: `findConsoleCommandRowMismatches()` finds a command a locale lacks or adds, and `findConsoleCommandBehaviourMismatches()` one whose class, syntax or tags differ, since only the help is translated. `findAllMismatches()` runs both, and a locale naming no core localisation has its help held to Latin-1. `LocaleBundle.readConsoleCommands()` reads one locale's table.
- **`LocaleParity` holds a console text's English copy to the default**: `findConsoleHelpEnglishCopyMismatches()` over the command table's help, and `findConsoleStringEnglishCopyMismatches()` over every `console_` string, find a translation drawing past Latin-1 with no copy, or a copy differing from the default. `findAllMismatches()` runs both, and `findFormatArgumentMismatches()` compares a console string's translation alone.
- **`LocationMarketListings`** in `kmlib.starsector.markets`: the markets in one place by listing, the economy's and the ones it does not list; `listPresentMarkets()` is both as one list. `LocationMarkets.readMarketListings(SectorAPI, LocationAPI)` reads it with one read of the economy.
- **`MapPresence` drawn reads**: whether a vanilla map is being painted, one still fading out after the player left it included. They answer questions about painting, and the showing reads the ones about input, since a closing map takes none.
  - `isAnyVanillaMapDrawn()`: either look.
  - `isStarscapeVanillaMapDrawn()`: in Starscape mode.
- **`MapPresence(GameReachReporter, VanillaIntelScreenView)`**: the live reads over an intel screen view the caller already holds, so a mod reading the intel screen directly as well keeps one view and says each of its warnings once.
- **`MarketSubmarkets.findSubmarket(MarketAPI, String)`** and **`findSubmarketCargo(MarketAPI, String)`**: one of a market's trading counters, and the goods at it, empty where the market has no such counter.
- **`MarketTransferListener`** in `kmlib.starsector.listeners`: told when a colony changes hands, which vanilla fires no listener for.
  - Where Nexerelin is enabled, KMLib puts a relay on each loaded sector that passes Nexerelin's colony transfers on to these listeners, so a mod only registers its own.
- **`MonthlyReportRows.openFleetRow(MonthlyReport, String, String)`** in `kmlib.starsector.economy.report`: a mod's own row under the monthly report's fleet line, named on its first write, with the fleet line set up as vanilla sets it where no one has yet.
- **`MonthlyReports.findCurrentReport(SectorAPI)`** in `kmlib.starsector.economy`: the month's report read off the sector handed in, where vanilla's `SharedData.getData()` reads the running one; empty where the sector holds none, which it never creates.
- **`ModalPanel`** in `kmlib.starsector.ui.modal`: a screen-sized panel in the core UI that claims input while raised, fades in and out, and comes down with its host screen.
  - `ModalPanelBody`: what the panel shows, and the fills painted under it.
  - The caller states which keys close the panel. `CLOSED_BY_ESCAPE` is the set the game's own dialogs close on.
  - `GAME_PROMPT_DURATIONS`: the pace the game's own prompts fade in and out at.
  - A press on the way out, and the panel coming off the screen, are reported back to the caller.
- **`ObservationStore`**, **`ObservationCodec`** and **`RecordedObservations`** in `kmlib.starsector.memory.observations`: a register of one family's observations in sector memory under the caller's key, stored as text so no class name enters a save.
- **`Percentages`** in `kmlib.math.percentages`: conversions between `[0, 1]` fractions and percents.
  - `convertFractionToPercent(double)`: a fraction as a percent, every digit kept.
  - `convertFractionToWholePercent(double)` and `convertFractionToWholePercent(float)`: a fraction as the nearest whole percent, for a caller that builds its own text.
  - `convertPercentToFraction(double)`: a percent, such as a settings slider holds, as a fraction.
- **`PlayerCredits`** in `kmlib.starsector.fleet`: the player's credits, kept in the player fleet's cargo. `findPlayerCredits(SectorAPI)` is the live balance, empty without a player fleet, and `canPlayerAfford(SectorAPI, float)` whether it covers a price.
- **`PlayerCreditsFixture`** in `kmlib.testfixtures.starsector.fleet`: the player's credits behind a sector mock, one credits mock that every walk down the player fleet's cargo reaches.
- **`PlayerPriceOverrides`** in `kmlib.starsector.commodities.pricing`: `overrideUnitPrice(MarketAPI, String, PlayerTradeSide, String, float)` sets the price a market quotes the player for a commodity to a chosen figure, whatever it would quote on its own; `clearUnitPriceOverride(MarketAPI, String, PlayerTradeSide, String)` takes it back.
- **`PlayerTradeSide`** in `kmlib.starsector.commodities`: the player buying or selling, with the market price and the player price modifier that side reads.
- **`PolygonOffsets.COMPARE_EVERY_EDGE_PAIR`**: the window at which `removeReversedLoops(List, boolean, int)` compares every pair of edges.
- **`PolygonRegions`** ring reads:
  - `findRingHolding(List, double, double)`: the first ring holding a point, or `NO_RING`.
  - `findSmallestEnclosingRing(List, double, double)`: the holding ring of smallest area, so nested rings resolve to the innermost.
  - `isPointInsideAnyRing(List, double, double)`: whether any one ring holds the point, rather than an even-odd count across them.
  - `orientRing(List, boolean)`: a copy of a ring wound counter-clockwise or clockwise.
- **`PolygonTessellator.tessellateToBoundaryLoopsWithinLoop(List, float[])`**: the outlines of a set of extents clamped to one enclosing loop, or unclamped for a null loop.
- **`RevisionStamp`** in `kmlib.cache.revisions`: the ordered revisions a reading was taken under, compared by content, so two readings that differ never compare equal. `of(int...)` builds one, `EMPTY` is the stamp of a reading that samples nothing live, and `append(RevisionStamp)` joins a source's stamp after a caller's own.
- **`RingPath`** walks several stretches in one call:
  - `collectStretchPoints(List)`: each stretch as a polyline, the corners it turns at included.
  - `collectSpansEndToEnd(double, double[])`: spans of the given lengths laid end to end from one arc length, each opening where the one before it closed.
- **`RingStretch.selectLongest(List)`**: the longest of a set of stretches, the first where two tie.
- **`SalvageDrops`**: drop lists for the game's salvage roller, and the roll.
  - `buildRandomDrop(String, int)` and `buildRandomDrop(String, int, float)`: a random drop by weight, its value optionally scaled.
  - `buildValueDrop(String, int)`: a credit budget spent on one drop group.
  - `rollDrops(Random, float, List, List)`: the roll, with every multiplier but the overall one neutral.
- **`ScriptClasses.requireScriptClass(String, Class)`**: checks that a class a data file names could be built as a type, without building one, so a loader can refuse a bad name while the file loads.
- **`SectorFactions.findFaction(SectorAPI, String)`**: the faction an ID names, null for a null sector, a blank ID or an ID the sector does not know.
- **`SectorMarkets.readMarketIds(SectorAPI)`**: the ID of every market in the sector, whether the economy lists it or not.
- **`SectorMarkets.readMarkets(SectorAPI)`**: every market the sector's economy lists.
- **`SectorWalks.walkStarSystems(SectorAPI, Consumer)`** in `kmlib.starsector`: the one traversal of the sector's system list every sector-wide read goes through, charged as one walk. A null sector, or one listing no systems, visits nothing.
- **`Segment`** reads across a segment, and a way in and out by its middle:
  - `computeLeftUnitNormal()`: the unit vector on the left of the direction of travel, null for a segment too short to take a direction from. `Segments.computeLeftUnitNormal(double[], double[])` is the same for two loose endpoints.
  - `computeOffsetSegment(double)`: the segment moved sideways, to its left for a positive distance and its right for a negative one.
  - `computeLaneDividers(double, int)`: the lines splitting the band the segment is the centreline of into lanes of equal girth.
  - `createCentredOn(double, double, double, double)`: the segment of a given length centred on a point, along a bearing in radians. `computeCentre()` and `computeDirectionRadians()` read both back.
- **`ShownMapTab.isSectorMapTab(Object)`**: whether a core tab is the `M` screen's map, whether or not it is the tab that is up.
- **`StarsectorFormat.formatTrimmedNumber(float)`**: a figure without trailing zeros, `2` rather than `2.0`, never in scientific notation.
- **`StarsectorPlayerFactionResolver.findEstablishedPlayerFactionId(SectorAPI)`**: the player faction's ID once the sector records it as set up, else null.
- **`StarsectorSpecs`** in `kmlib.starsector.specs`: `findHullSpec(SettingsAPI, String)`, `findWeaponSpec(SettingsAPI, String)` and `findFighterWingSpec(SettingsAPI, String)`, empty for an ID no loaded mod registers. The game throws for an unknown hull or weapon ID and returns null for an unknown wing.
- **`StarsectorStrings.fillTemplate(String, Object...)`**: a template already read, filled as `format(String, String, Object...)` fills the one it reads.
- **`StorageAccess.unlockStorage(MarketAPI, String)`** in `kmlib.starsector.markets.storage`: marks a market's storage as paid to unlock, so it opens without vanilla's access fee. A storage whose plugin a mod replaced is left alone.
- **`SystemClaimBreakdown`** answers about its claimant:
  - `findStanding(String)`: one faction's standing, empty where it holds nothing in the system.
  - `hasClaimant()`: whether anybody claims the system, a blank claimant read as nobody.
  - `isClaimedByScore(String)`: whether the faction took the system on score rather than by decree.
- **`ToggledFeature`** in `kmlib.starsector.startup`: a feature a player switch stands up or takes back. `applyTo(SectorAPI)` applies it on a load, and `applyToIfSwitched(SectorAPI)` acts on a settings change only where this switch moved.
- **`TooltipSpacing`** in `kmlib.starsector.ui.tooltip`: the pads vanilla lays its tooltips out on, `SMALL_PAD` and `OUTER_PAD`, and its in-tooltip `BUTTON_HEIGHT`.
- **`UniformGrid`** in `kmlib.math.geometry`: a square-cell hash grid filing points, segments and bounds under every cell they touch. `listItemsNear(double, double, double)` and `listCandidatePairs()` answer each item or pair once, and `measureAdaptiveCellSide(Bounds, int)` sizes the cells to about one item each.
- **`VanillaIntelScreenView.readMapVisorStateBelow(Object)`**: what the map visor of an intel screen below a core tab is doing, whether or not it is the tab that is up.
- **`read-mod-info` emits `zip-name-regex`**: a regex that every release's zip name matches, whatever its version and locale, and no version file does. Its named group `locale` holds a localised zip's locale tag.
- **`publish-download-badges.yml`**: a reusable workflow publishing a mod's download counts to its repository's `badges` branch as shields endpoint files. It counts the release zips, not the version files update checkers poll. A mod committing no `localisation/manifest.json` keeps no locales, and gets one count per release.
  - When the mod's `<mod-id>.version.template` states `modNexusId`, it also counts the files on that Nexus Mods page named after the mod's folder, under the default locale, each added to the release of the same version, so one page can host several mods. `read-mod-info` emits the page's ID as `nexus-mod-id`, and Starsector's game ID on Nexus Mods as `nexus-game-id`.
- **Every action `mod-release.yml` and `publish-download-badges.yml` run logs what it read, what it decided and each output it emits**, so a run's log alone explains what a later step was handed.
- **Save Migration Tool (SMT) scripts** in `tools/save-migration-tool/`, run from a checkout and never shipped:
  - `Invoke-SaveMigrationTool.ps1` diagnoses one save end to end: the newest failed load, or a named save, with its cause, each retry and the mod classes the failure sat in, then how its mods differ from the installed ones.
  - `Get-SaveLoadAttempt.ps1` lists every save load in the game's logs, newest first, with the cause a failed load hit, the content that cause names as missing, and the chain of objects the failure sat in, each class with the mods whose JARs hold it. The game's own retries fold into the load they belong to. `-SaveFolder`, `-Outcome` and `-Newest` narrow the list before any slow read, and `-AsText` writes it as text for a person.
  - `Get-SaveModDrift.ps1` compares the mods a save was last written with against the installed ones: each changed mod with the level of its change, major, minor or patch, as the game ranks it, and each mod missing or added. A save folder with no descriptor, or a descriptor listing no enabled mods, compares nothing and warns why.
  - `Get-ContentCatalogue.ps1` lists every content ID the install defines, of each of the 45 kinds the game keeps by ID, from hulls and weapons to factions, skills, planets and rules, each with the mods that define it. The d-hulls, empty hull variants and built-in variants the game makes in code are included. It reads the game's data and every enabled mod's as the game does: its spreadsheet rules, its merge of a file several mods copy, and the files a mod replaces outright. `-Kind` and `-Id` narrow the list, `-GroupByOwner` lists it by mod, and `-OutFile` writes it as JSON to a file. It parses each data file once, however many kinds read it. Its log on stderr names each file a mod replaces, groups the copies it skips by reason, and names the kinds slowest to read. Each kind is kept in a cache under `%LOCALAPPDATA%`, one folder per install, and read again only when the scripts' code, the mods or that kind's data files change, so a repeat run takes seconds; stderr says which kinds the cache served and why each other one was read, and `-Rebuild` reads them all.
  - `Find-SaveBrokenReferences.ps1` lists the content IDs a save names that no installed mod defines any more: hulls, weapons, fighter wings and hullmods on ships, in cargo and in the factions' known lists, and the `MarketCondition`, `Industry`, `SpecialItem`, `Commodity`, `Submarket`, `Faction`, `Skill`, `Personality`, `Ability`, `CustomEntity`, `Planet` and `Terrain` IDs the campaign names. Each row gives how often the save names the ID, and at which places in `campaign.xml`. It reads a 300 MB save in about five seconds, and takes the catalogue from the cache.
  - `Get-ModRoster.ps1` lists the folder, version, declared JARs, sort string and replaced files the game loads for each enabled mod, reading each `mod_info.json` as the game does. Of several copies of one mod, it picks the one the game loads: the first the file system lists, whatever its version. A copy the game skips, as nothing parses its `mod_info.json` or it lacks a field the game requires, such as `name` or `description`, stays listed but never wins, with a warning naming what is wrong. Mod IDs that differ only in case name two mods, as they do to the game. It reads `enabled_mods.json` as the game does, so a missing or unparsable one enables no mods, with a warning. An install with no `mods` folder lists no mods, with a warning, so every script still runs on it.
  - Every script reads a JSON file the game loads, however loosely written: `#` comments, stripped as the game strips them; unquoted values, read as the game reads them, so `True` is a boolean, `049` is 49 and `0.5f` is 0.5; `;` and `=` as separators; and text after the root. Every script also reads keys that differ only in case, as the game does.
  - Text for a person is coloured by the kind of each value in a console, and plain everywhere else.
- **`ci-powershell.yml`**: lints the repository's PowerShell and runs its Pester suites on every pull request, through Common-PowerShell's reusable workflow. `mod-release.yml` re-runs the same gate before packaging, as it does the others; a mod carrying no PowerShell passes it.
- **A localisation reference may not cite wording as a reason**: the Starsector conventions declare the phrases, such as `as the settings write it`, for Common-Java's `enforceNoForbiddenPhrases` to fail in every KM mod's `localisation/<locale>/README.md`. A reason says what the word means, or names its upstream source, since the shipped text follows the reference.

#### Changed

- **KMLib's console command table is kept per locale**: `localisation/<locale>/commands.csv` is written to `data/console/commands.csv`, which is no longer committed.
- **`GlColour.set(Color, float)` allocates nothing per call**, so a renderer can set a colour per draw every frame.

#### Public contracts changed (**breaking**)

| Before | After | Why |
| --- | --- | --- |
| `StarsectorPlayerFactionResolver.isPlayerFactionEstablished()` | `isPlayerFactionEstablished(SectorAPI)` | The rule reads the sector it is handed, never `Global`. |
| `StarsectorPlayerFactionResolver.setUnestablishedPlayerFactionNames(Set)` and `getUnestablishedPlayerFactionNames()` | Removed, with nothing in their place. | The rule reads no names. |
| `StarsectorPlayerFactionResolver.resolveDisplayName(FactionAPI, String)` | `FactionNames.resolveDisplayName(SectorAPI, FactionAPI, String)` | It holds back only the player faction's name, until the sector records it as set up. |
| `FactionNames.listEveryName(SectorAPI)` | `SectorFactions.listFactionNames(SectorAPI)` | `FactionNames` reads one faction, and `SectorFactions` holds the sector-wide reads. |
| `StarsectorFactionColours.findPalette(SectorAPI, String)` and `resolvePalette(SectorAPI, String)` | `FactionColours.findPalette(FactionAPI)` and `resolvePalette(FactionAPI)`. Look the faction up with `SectorFactions.findFaction(SectorAPI, String)`. | The ID lookup lives in `SectorFactions` alone. |
| `StarsectorFactionColours.resolveNeutralColour(SectorAPI)` | `FactionColours.resolveBaseColour(FactionAPI)`, handed what `SectorFactions.findFaction(SectorAPI, String)` finds for `Factions.NEUTRAL` | Every read in `FactionColours` takes the faction, and the ID lookup lives in `SectorFactions` alone. |
| `FactionPalette` in `kmlib.starsector.factions` | `ColourPair` in `kmlib.colour` | Relation shades fill it too, so it is not a faction's. |
| `RelationExtremes.resolveBest(Collection)` and `resolveWorst(Collection)` | `resolveBestRelation(Collection)` and `resolveWorstRelation(Collection)` | The names say what they resolve. |
| `FactionSourceMods.readSourcesByFactionId()` | `readSourcesByFactionId(SettingsAPI)` | The caller decides which settings are read. |
| `MarketOwnerTarget.readOwnerName()` | `readOwnerName(SectorAPI)` | It asks that sector whether the player faction is set up. |
| `StarsectorFactionColours`, `StarsectorFactionRelations`, `StarsectorPlayerRelations`, `StarsectorRelationColours` and `StarsectorRelationFormatter` | `FactionColours`, `FactionRelations`, `PlayerRelations`, `RelationColours` and `RelationFormatter` | One naming shape across `kmlib.starsector.factions`, whose package already names the game. |
| `HighlightedParagraph.getHighlightTexts()` and `getHighlightColours()` | `getHighlights()`, reading `Highlight.getText()` and `getColour()` from each | Only tests read them, and the render methods hand the game its own text-ordered arrays. |
| `PulsePhaseClock`, `PhaseEnvelope`, `PhasePattern` and `PatternBeat` in `kmlib.animation` | `PhaseClock`, `PhaseEnvelope`, `PhasePattern` and `PatternBeat` in `kmlib.animation.cycles` | Cycles nobody triggered live apart from the animations a caller triggers, and `Pulse` names only the triggered envelopes. |
| `PolygonRegions.findLineInteriorSpans(List, DirectedLine)` and `findBandInteriorSpans(List, DirectedLine, double)` | `RegionSpans.findLineInteriorSpans(List, DirectedLine)` and `findBandInteriorSpans(List, DirectedLine, double)` | `PolygonRegions` measures rings, and where a line stays inside a region is a question of its own. |
| `ParameterSpec(String)` and `ParameterSpec.takingNoArguments(String)`, taking the whole usage line | The same, taking the one-word command name; a longer one throws `IllegalArgumentException`. `ParameterSpec(String, String)` adds the word a command reads before the parse, such as `<kind>`. | The spec composes the usage line from its parameters, so the line cannot drift from what the parser accepts. |
| `Markets.readSubmarketPlugin(MarketAPI, String, Class)`, null where nothing answers | `MarketSubmarkets.findSubmarketPlugin(MarketAPI, String, Class)`, returning `Optional` | `Markets` reads what a market is, and a trading counter is part of how one is put together. |
| `CoreUiOverlayPanels` in `kmlib.starsector.ui.coreui` | Removed from the public API. Stand a `ModalPanel` instead. | A bare panel claims no input and fades nothing, so every caller had to rebuild both. |
| `MapPresence.isAnyMapShowing()`, `isSchematicMapShowing()` and `isStarscapeMapShowing()` | `isAnyVanillaMapShowing()`, `isSchematicVanillaMapShowing()` and `isStarscapeVanillaMapShowing()` | They answer for the vanilla map screens only, and a map a mod embeds elsewhere is not counted. |
| `ClaimBreakdownReader`, standing apart from `ClaimReader`, with `readCoreFactionId(StarSystemAPI)` | Extends `ClaimReader` and `ClaimDecreeReader`: an implementer answers `readClaimingFactionId(StarSystemAPI)` and `readDecreedFactionId(StarSystemAPI)`. `ClaimBreakdownReaderFake` answers both off the breakdown it was given. | A reader that can say why a system is claimed can say who claims it, so one reader serves a fill and the box explaining it. |
| `SystemClaimBreakdown.overrideFactionId()` and `scores()` | `decreedFactionId()` and `standings()` | The list holds standings, and the flag is a decree in every other name it carries. |
| `StarSystems.readFactionClaimOverride(StarSystemAPI)` | `readDecreedFactionId(StarSystemAPI)` | The same. |
| `VanillaClaimBreakdownReader(KnownColonyReader)`, and a null index in `VanillaClaimBreakdownReader(KnownColonyReader, SectorPassIndex)` | Removed: open the reader over a pass's `SectorPassIndex`. For the decree alone, read `StarSystems::readDecreedFactionId` as a `ClaimDecreeReader`. | A reader with no pass read `Global.getSector()` rather than the sector it was asked about. |
| `MarketTargetRequirement(Predicate, String)`, its `requirementPhrase()` answering the phrase | `MarketTargetRequirement(Predicate, Supplier)`, its phrase read by `readRequirementPhrase()` | The phrase is a translated string, read when a refusal is worded rather than when the requirement is built, which may be before the game's strings load. |
| `Colours.getGlComponents(Color, float)` | Removed. Draw with `GlColour.set(Color, float)`, or convert each channel with `Colours.normaliseChannel(int)`. | It allocated an array per call, and the one renderer calling it set a colour every draw. |
| `RingPath.findClearArcs(List)` | `findClearStretches(List)` | It answers `RingStretch`es, as the path's other stretch reads name them. |
| `SectorScripts` and `InstalledTransientScript` in `kmlib.starsector.scripts` | The same, in `kmlib.starsector.scripts.everyframe` | The game says script for two things: any class a data file names, which `ScriptClasses` builds, and a per-frame script on a sector, which these two register. |
| `StarsectorPlayerFleetProximity.isPlayerFleetInOrbitOf(PlanetAPI, float)` | `PlayerFleetOrbit.isPlayerFleetInOrbitOf(SectorAPI, SectorEntityToken, float)` | One naming shape across `kmlib.starsector.fleet`. The check reads the sector it is handed, never `Global`, and measures any entity with a radius. |
| `RevisionMemo` in `kmlib.starsector.ui.widgets.lists`, its `resolveValue(String, int, Supplier)` keyed on one int | The same, in `kmlib.cache.memo`, its `resolveValue(String, RevisionStamp, Supplier)` keyed on a stamp | It memoises any value, not only a list, and sits beside `IdentityMemo`. Several revisions folded into one int can match a different reading and serve a stale value. |
| `Fingerprints` in `kmlib.math.hashing` | Removed. Hand over the revisions as a `RevisionStamp`. | It folded revisions into one int, and two different readings could fold to the same one. |

</details>

## [0.5.2] - 2026-10-07

### Fixed

- **[KMU]** 2nd fix for **map layers not being drawn above the nebulae with the campaign speed-up on**. - _Reported by **MiniRockytheOracle** [at **USC**](https://discord.com/channels/187635036525166592/1549091275167240272/1557070590379032719)._

### For developers

<details>
<summary>API, build tooling and test fixtures</summary>

#### Fixed

- **Map layers under the speed-up:** while an entity is out of its location, `MapIconReseater` asks where the icon sits about the entity it holds, not the caller's supplier. A supplier that walks the location answers null for an entity taken out, and a placement read about null reads unplaceable, so the put-back was ordered on the very next advance whatever the widget had rendered.

#### Added

- **The `Map icon reseat` reattach line carries the lift's readings**, from the removal to the put-back. A wait between the two shows the campaign ran several advances per frame, which is how the log tells that a lift ran under the speed-up.

</details>

## [0.5.1] - 2026-10-06

### Fixed

- **[KMU] Occasional drawing of every map label letter as a solid filled rectangle** caused by failed load of the map label font on an install with Fast Rendering and VRAM Optimiser. _Reported by **lChronosl** [at **USC**](https://discord.com/channels/187635036525166592/1549091275167240272/1556768476436111471)._
- **JSON fields carrying object-holding arrays in `mod_info.json` are put at the bottom of the file**. There are third-party mod installers that naively read the first occurrence of the `id` field whether it's at the root or at records nested under `dependencies`. _Reported by **NH4CI** [at **Fossic**](https://www.fossic.org/forum.php?mod=redirect&goto=findpost&ptid=21517&pid=405627)._

### For developers

<details>
<summary>API, build tooling and test fixtures</summary>

#### Fixed

- **`writeLocaleFiles` writes the members of `mod_info.json` that hold objects last**, after the sorted rest.

#### Changed

- **`mod-release.yml` re-runs every PR gate before it packages**: `ci-yaml` runs beside `ci-bash` and `ci-gradle`, so a YAML lint error that fails a pull request also fails the release.
- **`mod-release.yml` packages with the JDK on the mod's runner**, the one `ci-gradle` tests with, rather than downloading a Temurin JDK on every release.

</details>

## [0.5.0] - 2026-10-05

### Fixed

- **A crash under Fast Rendering `0.9.0` and later.** Thanks to **Genir**, [Fast Rendering now implements the missing OpenGL method](https://github.com/Halke1986/starsector-render/issues/11), the one the game itself answers when Fast Rendering is not installed. Under Fast Rendering, the map follows the cursor only from `0.9.1rc1` on.
- **Map layers drawn through KMLib stay above the nebulae with the campaign speed-up on.** Every layer stayed under the nebulae on every map open, and neither a save reload nor a Starscape toggle cleared it. - Reported by **MiniRockytheOracle** [at **USC**](https://discord.com/channels/187635036525166592/1549091275167240272/1551829173037957170).
  - **A layering fix that gave up is tried again on the next map open**, rather than staying off for the rest of the session.
- **A shortcut key shown after a button's words stays on the button.** In a translation whose words lack the key's letter, or in English with the key rebound, a key such as `[M]` wrapped onto a second line outside the button.

### Added

- **Simplified Chinese (简体中文).** A second zip, `KMLib-<version>-zh-hans.zip`, carries the compatibility notice, the settings tab and the mod list entry in Simplified Chinese. Install the [Chinese localisation](https://github.com/TruthOriginem/Starsector-Localization-CN) over `starsector-core` first: the game's own fonts hold no Chinese characters, so without it every one draws as `?`. The Log verbosity options stay in English, so the setting carries over between the two zips.
- **An in-game notice says when a mod using KMLib cannot integrate with another mod, Fast Rendering or the game itself.** It names the mod, both versions, what stops working and what does not, and whether to update, downgrade or wait. The failure costs only the feature built on that integration, and each one shows once per session.
  - **That mod's own feature that fails and is switched off is reported the same way**, asking for a report to the mod's developer.
  - **A failure found while a map is open can show over the map**, without waiting for the campaign screen.

### For developers

<details>
<summary>API, build tooling and test fixtures</summary>

#### Fixed

- **Fast Rendering crash:** the map's modelview is read through `glGetFloat(GL_MODELVIEW_MATRIX)`, which `0.9.1rc1` answers inline. KMLib compiles against no part of `fr.jar`, so a refactor inside Fast Rendering cannot break the read.
- **Map layers under the speed-up:** `MapIconReseater` puts an icon back only once the widget has dropped it, bounded by `MAX_ADVANCES_DETACHED` advances and ended when the map closes. The speed-up advances scripts several times a frame, so a removal and a put-back landed in one frame and the widget never re-layered the icon.
- **Shortcut key on a button:** `VanillaButtonLabel.announceShortcut(String)` widens the label to the words it carries. The game sizes a label once, to the words it was built with, and wraps anything longer.
- **`GlRuns`, `GlLines`, `GlQuads` and `GlTriangles` call `glEnd` in a `finally` block.** A draw that threw left the pipeline inside `glBegin`, spoiling the GL state of everything drawn after it.
- **A `LunaSettingsReader.runOnSettingsChange(String, Runnable)` callback that throws is logged at error with its trace.** LunaLib reports it only at debug, without the trace. The next change is tried as usual, and the log-level binding uses the same relay.
- **A failed reach into the game's screens is caught at its boundary** instead of ending the frame. Both ways it fails are caught: the game's own failure thrown undeclared, and a `LinkageError` from a member a new game build dropped.
  - `ShownMapTab.isMapTabShowing()`: the screen check the notice panel and any panel over a map make.
  - `CoreUiTree.readHopIfOffered(Object, String)`: asks for the method name inside the catch that answers null.
  - `CampaignMapView`: answers the map as not showing, with one warning.
  - `VanillaIntelScreenView`: answers no visor where the intel panel's fader will not link.
- **Switching a diagnostic on re-arms every class-wide warning about a reach into the game's widgets**: the filter-row control's, its label's and `CampaignMapView`'s as well as the map probes'.
- **`HighlightedParagraph` hands its runs to the game in text order**, so a translation may number its slots in any order. A run named twice takes its next occurrence each time, and one the text lacks goes last.

#### Added

##### Compatibility

The API behind the in-game notice. [`starsector/compatibility/`](src/main/java/kmlib/starsector/compatibility/README.md) sets out how it works and why.

- **`CompatibilityFailures`**: the session's record of failures, latched per third party, consuming mod and lost-feature sentence. Any thread writes it, and a reporter drains it one failure at a time.
  - `CompatibilityFailures.SESSION_RECORD`: the one record every binding writes into. `KMLib_ModPlugin` installs the notice that drains it.
  - `recordFeatureFailureOnce(CompatibilityConsumer, Throwable)`: records a mod's own failed feature as a `FeatureFailure`.
  - A mod that reuses one feature key for two features has both reported, the second under `<feature>-2`.
- **`ReportedFailure`**: the sealed type the notice draws.
  - `CompatibilityFailure`: one binding to a third party that stopped holding. It composes the notice's heading, diagnosis, rows and closing line as `CompatibilityNoticeLine`s.
  - `FeatureFailure`: a mod's own feature that threw and was switched off.
- **What a report is made of**:
  - `CompatibilitySubject`: the third party, with the targeted and installed versions and how they compare.
  - `CompatibilityBreakage`: which guard caught a binding and what no longer holds.
  - `CompatibilityConsumer`: the mod that took the binding, the feature it serves, and the sentences naming what it loses and what it does not. `resolveConsumerAtPosition(int)` numbers a reused feature key.
- **Start-up wiring**:
  - `WiringSteps`: runs one start-up step behind a guard, in `starsector/startup/`. A step that throws or fails to link costs only its own registration.
  - `ModIntegration`: the third-party mod a step binds to, and what the wiring mod loses without it.
  - `KMLib_ModPlugin` reports its LunaLib, Nexerelin and Random Assortment of Things wiring through the channel, under KMLib's own mod ID.
- **Integrations that break on first call**: an optional-mod adapter that fails at a founding, a hand-over, a counters decision, a reachability read or an alliance read is taken out for the session and reported once.
  - `IntegrationFailureReporter`: files that failure from whichever boundary caught it, never throwing.
  - `ExtensionPoint.offerWork(Function)`: offers work to the installed implementation inside that boundary.
  - `describeIntegration()` on `NexerelinIntegration` and `RandomAssortmentOfThingsIntegration`, and `KmlibLunaSettings.describeLunaLibIntegration()`: each integration's report, beside the code that binds it.
- **Reaches into the game's own code**: the widget walks and class reads behind the map, the intel screen, the filter row, overlays, the codex, tooltips and icon order report through the mod that loses something, with the game as the third party.
  - `GameReachReporter`: one mod's reporter. `UNREPORTED` files nothing, for diagnostic reads.
  - `InstalledMods.readModGameVersion(String)`: the game version a mod declares.
- **Fast Rendering's refused read**: a release before `0.9.1rc1` throws on the modelview read. `FastRenderingModelviewMatrixReader` catches it and records one failure; [docs/dev/rendering-environment.md](docs/dev/rendering-environment.md) sets out the mechanism.
  - `FastRendering.FIRST_MODELVIEW_READ_RELEASE` and `readInstalledVersion()`: the two versions a refused read is reported between.
  - `FastRendering.COMPATIBILITY_SUBJECT_KEY` and `COMPATIBILITY_SUBJECT_NAME`: the renderer's identity in a report.
  - `UnavailableModelviewMatrixReader`: the reader whose every read is no reading.
  - `ModelviewMatrixReaders.selectForActiveRenderer(CompatibilityConsumer)` resolves per consumer, so each mod over a refused read is told what it lost.
- **Notice surfaces**:
  - `CompatibilityNotice`: shows each failure as the game's own one-button confirm dialog.
  - `ScreenCompatibilityNotices`: shows a failure found on a map screen there, in a `CompatibilityNoticePanel`.
  - `CompatibilityNoticePanel`: stands in the core UI's widget tree, fades like the game's own prompts, and closes on the button, escape, enter or space.
  - `ShownMapTab.isMapTabShowing()`: whether a map is on screen, failing closed. The panel comes down with the map through it.
  - `ModalOverlays`: the overlays KMLib holds a core screen with, in `starsector/ui/coreui/`. `CoreUiDialogView` reads it beside the game's own modals.
  - `OverlayPresence.isShowing()`: whether any of an overlay is on screen, fading included.
  - Emphasis in the notice comes from the values filled into its templates, never from parsing its wording.
- **Mod identities**, each beside the code that binds to it:
  - `KmlibMod.MOD_ID`: KMLib's own ID, readable without loading its plugin class.
  - `NexerelinPresence.MOD_NAME` and `RandomAssortmentOfThingsPresence.MOD_NAME`.
  - `KmlibLunaSettings.LUNALIB_MOD_ID` and `LUNALIB_MOD_NAME`.
  - `InstalledMods.readModName(String)` and `readModVersion(String)`: a mod's display name and declared version, as the game holds them.

##### Fonts

Text falls back to a face that holds every character of it, so a localised install draws its script rather than `?`.

- **`FaceResolver`**: picks the face a text draws in. It keeps the face asked for where its atlas holds every character, and otherwise walks down to the first face that does.
  - `StarsectorFont.resolveLowerResolutionFont()`: the next smaller cut of a face's family, one step of that walk.
  - `FaceResolver.LAST_RESORT_FONT`: `insignia15LTaa`, answered where nothing on the walk draws the text.
  - `listFallbackWalk(StarsectorFont)`: the faces a text is tried in, in order.
  - `InstalledFaces.createFaceResolver()`: the resolver over the running game's atlases.
- **`SettledFaceMemo`**: the face each kind of text settles on, resolved once and held until `discardFaces()`. Hold one per sector rather than resolving per paint.
  - `createUnsettled()`: keeps every face as asked, for a caller with no texts to read.
  - `InstalledFaces.createFaceMemo(Function)`: the memo over the running game's atlases.
- **Text readers** to settle a face against.
  - `SectorStarSystems.listSystemNames(SectorAPI)` and `SectorMarkets.listMarketNames(SectorAPI)`: every star system's and market's name, discovered or not.
  - `StarsectorStrings.listCategoryStrings(String)`: one category of `data/strings/strings.json`, as the game merges it across enabled mods.
  - `KmlibStrings.collectTexts(Iterable, Function)`: each item's text in order, nulls and blanks left out.
- **`FontAtlas`**: the sealed type over the atlases text draws in - a `StarsectorFont` KM names, or a `DeclaredFontAtlas`.
  - `DeclaredFontAtlas`: the atlas the game's `defaultFont` setting names, where no `StarsectorFont` does.
  - `AtlasSmoothing.resolveFromInfoLine(String)`: an atlas's smoothing, read off its descriptor's first line.
- **`StarsectorFont`**:
  - `getBasename()`: the atlas's basename, how a log line names a face.
  - `findFontByPath(String)`: the face at an atlas path, if the enum names one.
  - `VANILLA_INSIGNIA_21` and `VANILLA_INSIGNIA_25`: the body face's middle and larger cuts, the steps down from `insignia42LTaa`.
- **`GameDefaultFontReader`**: the game's own `defaultFont`, read the way vanilla's `Fonts.DEFAULT_SMALL` is, as a `StarsectorFont` or a `DeclaredFontAtlas`.
- **Installed-atlas readers**: ports that ask the loaded atlas, since a localisation replaces atlases under vanilla's file names.
  - `FaceLineHeightReader`: the line height an atlas draws 1:1 at; `isFaceLoadable(double)` says whether it loaded.
  - `LazyFontLineHeightReader`: its live adapter, answering `NO_LINE_HEIGHT` for a face that will not load.
  - `GlyphCoverageReader`: whether an atlas draws every character of a text as itself rather than as `?`.
  - `LazyFontGlyphCoverageReader`: its live adapter.
- **Native faces**: a face at its atlas's own 1:1 size, for a caller with no size of its own.
  - `TextFace.createNativeFace(FontAtlas, FaceLineHeightReader)`: from line heights the caller holds.
  - `InstalledFaces.createNativeFace(FontAtlas)`: sized off the running game's install.
- **`InstalledFaceCheck`**: loads every face once at start-up and logs each one's line height, or that it would not load. `KMLib_ModPlugin` runs it.
- **Font build gates**: every build needs the network and the game's fonts.
  - `test` checks every face on the build's install, on each localisation edition the lock pins and on any install `-PfontInstallRoots` names.
  - `checkFontEditions` fails the build when an edition publishes new descriptors, against the SHAs in `font-editions.lock.json`; `writeFontEditionsLock` updates the lock.

##### Factions

- **Alliances**: which factions stand together, from whichever mod keeps them. Vanilla keeps none.
  - `FactionAlliances`: the alliance each allied faction belongs to, with `areFactionsAllied(String, String)` and `buildFrom(List)`.
  - `AllianceRecord`: one alliance as plain data: ID, display name, and members by descending market size.
  - `AllianceSource`: the port the records arrive through.
  - `NexerelinAllianceSource`: Nexerelin's live alliances, behind the presence gate.
- **`FactionNames`** and **`FactionNameForm`**: a faction's authored names, read in one place.
  - `resolveName(FactionAPI, FactionNameForm)`: the short or the long name, as authored.
  - `resolveFullestName(FactionAPI)`: the long name, or the short one where the long is blank.
  - `listEveryName(SectorAPI)`: every faction's names, each text once.
- **`StarsectorFactionColours.findPalette(SectorAPI, String)`**: a faction's bright and dark pair with no grey fallback, null where the faction is absent. `resolvePalette(SectorAPI, String)` falls back through it.

##### Geometry

- **`VertexWelder`**: merges reports of a corner within a tolerance, so edges computed apart compare by exact ID. Moved out of `EdgeRings`.
- **`Disk.measureSagitta(double, int)`**: how far a disk's polygon falls inside the disk at worst - the resolution anything drawn against it really has.
- **`Segment`** and `{x, y}` points:
  - `readStart()` and `readEnd()`: a segment's ends, each a fresh array.
  - `joinPoints(double[], double[])`: the segment between two points.
- **Polygon checks**:
  - `PolygonRegions.countSelfCrossings(List)`: how many times a ring crosses itself. Quadratic, so for tests and probes.
  - `PolygonOffsets.hasInsetCollapsed(List, List)`: whether a miter inset folded a ring over rather than offsetting it.
  - `PolygonOffsets.removeReversedLoops(List, boolean, int)`: the fold splicer told the intended winding, for a ring whose folds outweigh its body. Both forms splice a fold that straddles the ring's start, and only a loop that does not cross itself, innermost first.
- **`Points.measurePathLength(List)`**: an open path's length, end to end.
- **`PolygonShapes.computeRegularVertices(double, double, double, int, double)`** and **`PolygonShapes.computeRegularVertices(Vector2f, float, int, double)`**: a regular polygon's vertices from a centre, radius, side count and start angle, as `{x, y}` pairs or `Vector2f`s. `LabelledPolygon.createRegularPolygon(Disk, int)` seeds its clips through it.
- **`Vector2f` forms**, for shapes laid out in the game's float UI coordinates:
  - `Points.computeMeanOfVectors(List)`
  - `PolygonRegions.isPointInsideRing(List, Vector2f)`
  - `Rectangle.computeEnclosingRectangle(List)`: answers a `Rectangle`, placed by a corner and a size.

##### Controls

- **Radios**:
  - `RadioSpec`: the sealed interface over horizontal and vertical radios, carrying the re-pick rule. Existing `HorizontalRadio` call sites compile unchanged.
  - `VerticalRadioSpec`: a column of option cells, one lit, for option sets too long for a row.
- **Scrolling**:
  - `ScrollingSectionSpec`: a run of controls that scrolls together, such as a heading, its list and the row beside it.
  - `Control.isScrolled()`: whether a laid-out control sits in that section. A `Control` built without it is pinned.
- **`InteractiveSpec.isSegmented()`** and **`reselectBehaviour()`**: a control states whether its cells are hit separately and what re-picking a lit cell does, so the hit-test and the press agree.
- **`RowDimensions`**: each row's height and width as one checked value.
  - `ControlStripLayout.StripMeasurement.rowDimensions()`: a measurement's rows in that shape.
- **`TooltipRow.createRow(List)`** and **`LabelledRow.createRow(List)`**: a row over a label already composed as runs.

##### Campaign and saves

- **Memory per address**: a stored value held once per point on an axis the mod declares, rather than once per save.
  - `MemoryKeyAddress`: composes the key in one place, so no two holders share a slot by accident.
  - `AddressedMemoryFlag` and `AddressedMemoryString`: the holders.
- **Forms naming a sector**, for code handed its sector rather than reading the running one:
  - `SectorMemoryString` and `SectorMemoryFlag`: every read and write, over `SectorMemoryAccess.readSectorMemory(SectorAPI)`.
  - `BaseExpiringIntelPlugin.findActive(SectorAPI, Class)`, `isExpired(CampaignClockAPI)` and a constructor taking the clock.
- **Calendar**:
  - `CampaignCountdown`: a span of campaign days from a start, with an optional completion slack so it finishes on the frame the player expects. `BaseExpiringIntelPlugin` reads its window through one.
  - `CampaignMonth`: one month of the campaign calendar. `formatKey()` spells it `<cycle>-<month>`, the key a monthly job saves its last run under.
- **`Colonies.selectColonies(Predicate)`** and **`Colonies.hasAnyColony(Predicate)`**: filter a colony set in its own order, or stop at the first match. An absent test passes nothing.
- **`PersistedChoice`**, **`PersistedChoices.fromKey(PersistedChoice[], String, PersistedChoice)`** and **`PersistedChoices.fromKey(Iterable, String, PersistedChoice)`**: an option a save stores by its own key, and the lookup back with a fallback. `SortDirection`, `ListColumns` and `ListSortMode` are persisted choices.

##### Core utilities

- **Strings**:
  - `KmlibStringKeys.get(String)` and `format(String, Object...)`: lookups in KMLib's own category.
  - `KmlibStrings.requireText(String, String)`: rejects a null or blank name or sentence.
- **`GlMatrix`**:
  - `FLOAT_COUNT`: the sixteen floats a GL matrix takes. `ModelviewMatrixReader.MATRIX_FLOAT_COUNT` reads off it.
  - `createIdentity()`: a fresh identity matrix each call.
- **Data files**:
  - `SpreadsheetRows`: a merged spreadsheet's data rows, without blank-ID spacers and `#` comments, with list-valued cells split. `FactionSourceMods` reads `factions.csv` through it.
  - `ScriptClasses.instantiateScript(String, Class)`: builds a class a data file names without `java.lang.reflect`, which the game refuses mod code. A bad name is refused naming the class.
- **`Jitter.roll(float, Random)`**: a jitter drawn from a caller's `Random`, to replay from a seed. The band's upper end is open.

##### Build and release

The build and release side of the per-language zips. The localisation fixtures under Test fixtures check what these write.

- **`writeLocaleFiles`**: writes one locale's bundle into the files the game reads, for a mod committing `localisation/manifest.json`. `-Plocale=<tag>` picks the locale, and the manifest's default is built otherwise.
  - Where the mod commits `mod_info.base.json`, the locale's launcher fragment is merged over it, text fields only.
  - JSON is read through `shipped-json-reader.gradle`, over the same `json.jar` as `ShippedJson`.
  - `jar` and `test` re-run on a locale switch. `test` also re-runs when `localisation/` or the root `CHANGELOG.md` changes.
- **`mod_info.base.json`**: a mod with per-locale launcher text commits the base and gitignores the `mod_info.json` written from it. Every build script and release action reads the base where one exists.
  - `mod-info-reader.gradle`: reads that metadata once, as `modInfo` and `modInfoFile`, with `readModInfo(File)` for another checkout.
- **Per-locale releases**: `mod-release.yml` releases a mod committing `localisation/manifest.json` as one zip and one version file per locale, from one JAR. A mod with no manifest releases as before.
  - `read-locales`: the locales a mod releases in, default first.
  - `package-release`: writes, zips and fills the version file for each locale. Each zip carries its own locale's `CHANGELOG.md`.
  - `compose-locale-note`: the release body's _Builds by language_ list, linking each locale's core localisation, and each translation's notes collapsed under its name. A translation missing the version's section fails the release.
  - `fill-version-file-template` takes an optional `locale`, so an install polls its own language's version file.
- **KMLib's own text per locale**: strings and settings under `localisation/<locale>/`, launcher text in `mod_info.base.json`.
  - `localisation/zh-hans/CHANGELOG.md` translates this changelog in full.
  - `LocaleParityIntegrationTests` holds every locale to the default.
  - The Chinese bundle's `README.md` is the base terminology reference each consumer mod's builds on.

##### Test fixtures

- **`SaveFormatFixture`**: drives a mod's persisted objects through XStream, the game's save serialiser, so a class or field rename that would orphan saved values fails a suite. It lists the element paths a graph writes and reads the graph back as a load does.
- **Test conventions**, in the shared Starsector conventions:
  - Every test task opens `java.util`, `java.lang.reflect`, `java.text` and `java.awt.font` to unnamed modules, as the game's `vmparams` does. XStream 1.4.10 needs them.
  - `mockStatic(Global.class)` outside `StubbedGlobalLogger`, or any `openSeam(Global.class)`, fails the build. A stand-in answering no logger leaves a static logger null for the rest of the JVM.
- **Static seams**:
  - `StaticSeams`: the seams one arrangement has open, closed innermost first. `openSeam(Class)` opens one, and `holdSeam(MockedStatic)` takes one a fixture opened, such as `StubbedGlobalLogger.openGlobalAnsweringLoggers()`'s.
  - `SalvageEntityMock`: vanilla's drop roller held still, capturing each roll and pinning the roll count. Seven-argument roller only.
- **Game and mod state**:
  - `StarsectorSettingsFake`: `answerGameVersion(String)` and `answerModGameVersions(ModGameVersionsSource)` answer game versions, and `installSettingsWithModNames(ModNamesSource)` knows mods by name.
  - `ModStateScopes.runWithGameVersions(String, String, String, Runnable)` and `runWithModNamed(String, String, Runnable)`: stand those up for one mod.
  - `IntelManagerFake`: holds the intel added to it, by the game's rules for what it keeps.
  - `StoredMemoryFake`: map-backed memory with nothing behind it, for a suite that already stands in for `Global` or hangs memory off a planet. `SectorMemoryFake` is built from it.
  - `MemoryKeyAddresses`: two stand-in addresses.
- **Compatibility**:
  - `CompatibilityFailureFixture`: a representative failure with a builder per slot, two subject keys, and two consumers that lose different things. `drainSessionRecord()`, `createFeatureFailure()` and `takeNextBindingFailure(CompatibilityFailures)` reset and read records.
  - `CompatibilitySlotTemplates`: the notice's templates as stand-ins exposing their slots.
  - `CoreUiReachFailures`: the two ways a reach through `CoreUiTree` fails on an unknown game build, for a boundary that must catch both.
  - `GameReachRecordFixture`: a game-reach reporter filing into a record of the case's own.
- **Logging**:
  - `LogAppenderFake.getThrowables()`: the throwables a capture's entries were logged with.
  - `LogAppenderFake.captureLogOf(Class, Level, Runnable)`: a capture at a stated level, for what a level lets through.
- **UI**:
  - `TooltipMakerFake`: a tooltip element recording paragraphs, spacing, highlighted runs and buttons, without layout.
  - `HighlightedTooltipMock`: a tooltip giving each paragraph its own label, so its highlights can be checked.
  - `LabelHighlightRule`: which runs the game's highlight call leaves plain - any run not bordered by whitespace, ASCII punctuation or the text's ends, such as one touching Chinese text. `UnhighlightedRun.describeIn(String)` words one as a finding.
  - `ButtonLabelFake`: a button's label, measured at `CHARACTER_WIDTH` per character, recording the width it was fitted to.
  - `Anomaly`, `AnomalySortMode` and `ListPickerBlockReads`: a picker row, a sort vocabulary, and reads into a built picker block.
- **Fonts**:
  - `FaceLineHeightReaderFake`: line heights from a table. `createVanillaLineHeights()` answers vanilla's, and `answeringLineHeight(FontAtlas, double)` states another atlas under one basename.
  - `LazyFontLineHeightReaderMock`: the live line-height reader, answering from a `FaceLineHeightReaderFake`.
  - `GlyphCoverageReaderFake`: glyph coverage by rule. `createLatinOnlyCoverage()` is a vanilla install, and `coveringEveryCharacter(FontAtlas)` widens one face.
- **Shipped files**, each read the way the game reads it:
  - `ShippedJson`: the engine's `#` comment strip in front of the game's own `json.jar`. It refuses what the game refuses, a duplicate key and a byte-order mark included, and its shape checks fail a misspelt field.
  - `ShippedStrings`: a mod's `data/strings/strings.json`, published as `STRINGS_JSON`, and the string IDs its holder class names.
  - `ShippedSpreadsheet`: a mod's CSVs by header, by ID column, by one column or by position, with quoted commas parsed right. It brings Apache Commons CSV as an `api` dependency, and `LunaSettingsTable` reads through it.
  - `StringTemplates.countFormatArguments(String)`: how many arguments `String.format` takes from a template, counting a repeated position once and `%%` and `%n` not at all.
  - `LunaSettingsHighlights` and `LunaSettingsTable.readHighlightedTextsByFieldId()`: a settings cell as LunaLib draws it, brackets removed and highlighted runs listed.

##### Localisation fixtures

These read a mod's `localisation/` layout - one bundle per locale under `localisation/<locale>/`, named by a manifest - and compare its locales. Each file is read the way its shipped copy is.

- **`LocaleParity`**: holds every locale to the default, wording each finding as the edit to make. `findAllMismatches()` gathers every check, so a mod's suite asserts once.
  - Strict where a gap has no fallback: a missing file, string or row, a blank string, a slot taking another argument, a row storing something else, a moved tab, non-Latin-1 text with no `coreLocalisation`, an undeclared dependency.
  - A Radio's options must match, since LunaLib stores the label picked.
  - A translated changelog must match the root one point for point.
  - Every bracketed run in every settings table must be one the game can highlight.
- **Layout readers**:
  - `LocalisationDirectory`: a mod's `localisation/` directory, its manifest and its bundles.
  - `LocaleManifest`: the locales, the default, and where each bundle file lands. An unknown key is refused, so a misspelt `coreLocalization` fails.
  - `DeclaredLocale`: a lowercased BCP 47 tag, the locale's own name, and the core localisation its players install over `starsector-core`.
  - `LocaleBundle`: one locale's directory. `readStringSource()` stands its strings up for the settings stand-in.
  - `ModInfoFragment`: the launcher text a locale translates: `name`, `description`, `author` and dependency names. `listFallbackFieldNames(ModInfoBase)` names the fields left to the base.
  - `ModInfoBase`: what a fragment reaches of `mod_info.base.json`.
- **Comparison readers**:
  - `ChangelogOutline`: a Keep a Changelog file's versions, sections, list items per depth and code spans, without its prose.
  - `LunaSettingsTable.readBehavioursByFieldId()`, `readDisplayedTexts()` and `readTabsByFieldId()`: a settings row split into what it does, as a `FieldBehaviour` that `describeDifferencesFrom(FieldBehaviour)` compares, what it says, and its tab.
  - `StringTemplates.readArgumentConversions(String)`: which argument each slot takes and as what.
  - `ShippedJson.requireList(Object, String)` and `locateElement(String, int)`: the array counterparts of the object check and the member location.
- **`ShippedLocales`**: the locales a mod ships, for a case run once per locale. `listLocaleTags()` is a parameterised source, and `installLocaleStrings(String)` stands one locale's strings up as the game's.

#### Changed

- **`MapIconReseater` logs what it saw**, on KMLib's own logger. The package README lists the lines.
  - Map open and close are traced at DEBUG, each with the lift count since the icon was last seen clear.
  - Two states warn once per session: a map up with no placeable icon, and a stand-down, with the readings behind it.
- **`VoronoiCellBuilder` puts a corner adjacent cells share in the same place in both**, worked out from the two sites and the reach. Chained frontier edges meet without gaps, and the segment count sets only how smoothly an arc is drawn.
  - Cell vertices move by up to a chord's sagitta at those corners: about eight units at the shipped reach and default count. Re-baseline any assertion tighter than that.
- **The Starsector conventions read a mod's metadata through the game's `json.jar`**, as the launcher does, so the two agree on whether it parses. Configuring the build therefore needs the install.

#### Public contracts changed (**breaking**)

| Before | After | Why |
| --- | --- | --- |
| `CampaignMapView`'s three map reads and `resolveSectorMapState()`, `MapFilterRows.resolveShownMapFilterRow()`, `MapFilterToggle.appendToRow(MapFilterRow, String, Runnable)`, `VanillaButtonLabel.resolveLabelOf(Object, String)`, `CoreUiOverlayPanels.attachOverlayPanel(UIComponentAPI)`, `CoreUiDialogView.isModalDialogShowing()` and `resolveModalPresence()`, `CodexView.isCodexShowing()`, `MapIconLayeringProbe.readLayeringOf(SectorEntityToken)` | Each takes a `GameReachReporter` as its last argument. Pass `GameReachReporter.UNREPORTED` where nothing player-visible is lost. | A failed reach into the game is reported as the calling mod's loss. |
| No-argument constructors of `MapPresence`, `VanillaIntelScreenView` and `VanillaMapTooltipProbe` | Construct each with a `GameReachReporter`. | The same. |
| `ReflectiveCoreUiComponentRepainter.INSTANCE` | Construct one with the caller's reporter. | A failed repaint is filed as the caller's loss. |
| `CompatibilityFailures.takeNextUnreported()` and `CompatibilityNoticePanel.showFailure(CompatibilityFailure)` use `CompatibilityFailure` | Both use `ReportedFailure`. Check for a `CompatibilityFailure` before reading `subject()` or `breakage()`. | The record also holds a mod's own failed features. |
| `ModelviewMatrixReaders.selectForActiveRenderer()` with no argument | Pass the `CompatibilityConsumer` taking the reading. | Only the caller knows what a refused read costs it. |
| `FastRenderingModelviewMatrixReader.INSTANCE` | `ModelviewMatrixReaders` builds one per consumer. | A reader records a refusal against the mod it serves. |
| `ExtensionPoint.settleWorkOutcome(WorkOutcome)` | `offerWork(Function)`. `registerImplementation(String, Object, FallbackToDefaults, Consumer)` takes a fourth argument: what the registrant is told when its implementation is taken out. | The call into the implementation runs inside the failure boundary. |
| `ColonisationRoutines.registerRoutine(String, ColonisationRoutine, FallbackToDefaults)`, `OwnershipTransferRoutines.registerRoutine(String, OwnershipTransferRoutine, FallbackToDefaults)`, `OwnerSubmarketRules.registerRule(String, OwnerSubmarketRule, FallbackToDefaults)`, `ModdedSystemAccessRoutes.registerRoute(String, ModdedSystemAccessRoute)` | Each takes a `Supplier<ModIntegration>`. | A failing implementation is reported as its integration's. |
| `MapProbeWarnings` and `createSharedWarning(Logger)` | `RearmableWarnings` in `kmlib.logging`, and `createRearmableWarning(Logger)`. `rearmAllWarnings()` is unchanged. | It gathers every per-class warning, not only the map probes'. |
| `KmLogging` | `LunaLogLevelBinding.bindLogLevel(String, String, String)`, defaulting to `LunaLogLevelBinding.DEFAULT_LEVEL`. The fallback-level overload is gone. | It sits in `kmlib.settings` with KMLib's other LunaLib reads. |
| `GlStateGuard` | `GlPasses.runWithSavedState(Runnable)` | It only forwarded there. |
| `ControlSpec.Checkbox`, `ControlSpec.Interactive` and the other ten variants | `CheckboxSpec`, `InteractiveSpec` and so on, in `kmlib.starsector.ui.controls.specs`, with `ControlAction`, `ControlHoverReport`, `RadioAlignment`, `ReselectBehaviour`, `RowGeometry` and `SegmentSizing`. | One file per variant, instead of one 878-line file. |
| `VerticalTableSpec`'s `scrolls` and `asScrolling()` | Wrap the list: `new ScrollingSectionSpec(List.of(list))`. The canonical constructor takes seven arguments. | A scrolling section holds any controls, not one table. |
| `RowStack.layoutRows(float, float, float, List, List)` with height and width lists, and its uniform-height overload | Pass a `RowDimensions`, or `RowDimensions.createUniform(float, List)` for one height. | The overloads' third float was a row height in one and the gap in the other. |
| `ControlStripLayout.layoutControls(Rectangle, List, List, List, StripTextMeasurers)` with `rowHeights` and `rowWidths` | Pass the `StripMeasurement`. | The two lists come from one measurement, so they cannot disagree. |
| `SortDirection.fromKeyOrDefault(String, SortDirection)` and `ListColumns.fromKeyOrDefault(String)` | `PersistedChoices.fromKey(PersistedChoice[], String, PersistedChoice)`, such as `PersistedChoices.fromKey(ListColumns.values(), key, ListColumns.DEFAULT)`. | One lookup for every keyed option set. |
| `StarsectorFont.getNativeSize()` | `InstalledFaces.createNativeFace(FontAtlas)`, sized through `FaceLineHeightReader`. | A localised install replaces atlases under the same names at other sizes. |
| `TextStyle.createStyle(StarsectorFont)` with a `StarsectorFont` | Pass a `TextFace`, such as `InstalledFaces.createNativeFace(FontAtlas)`. | The style no longer knows a native size. |
| `TextFace.font()`, a `StarsectorFont` | `TextFace.atlas()`, a `FontAtlas`. `LazyFontCache.loadByFace(FontAtlas)`, `FaceLineHeightReader`, `GlyphCoverageReader`, `WidgetStyle.bodyFont` and `StripTextMeasurers.loadFaceMeasurers(TextFace, FontAtlas)` take one too. | Text can draw in the game's declared default face. A face built from a `StarsectorFont` compiles unchanged. |
| `LazyFontCache` and `DrawableStringCache` in `kmlib.starsector.ui.font` | `kmlib.starsector.ui.font.installed` | Readers of the running game's atlases live apart from the faces. |
| `LineWidthMeasurer`, `TextSpanMeasurer`, `LazyFontMeasurer`, `LazyFontSpanMeasurer` and `StripTextMeasurers` in `kmlib.starsector.ui.font`, and the fixture `LineWidthMeasurerFake` | `kmlib.starsector.ui.font.measure`, and `kmlib.testfixtures.starsector.ui.font.measure` for the fixture. | Measuring lives apart from the faces. |
| `StubbedGlobalLogger.answerLoggersOn(MockedStatic)` | `openGlobalAnsweringLoggers()`, handed to `StaticSeams.holdSeam(MockedStatic)` alongside other seams. | One stand-in for `Global`, closed with the other seams. |
| `mod-release.yml` releasing a mod with `localisation/manifest.json` as one unsuffixed zip | `<folder>-<version>-<locale>.zip` and `<mod-id>-<locale>.version` per locale. `<mod-id>.version` is still attached, so older installs keep polling it. | One zip per language. |

</details>

## [0.4.0] - 2026-09-15

### Fixed

- **Release pipeline** ran on pushes to master carrying no version bump, and didn't detect version numbers going down.

### Added

- **Release gate**: a `CHANGELOG.md` carrying an `## Index` must list the version being released, so an index link cannot resolve to nothing. Changelogs with no index are unaffected.

### Public contracts changed (**breaking**)

- `check-version` takes a required `version` input and no longer emits `version`. It asks git about the version it is given rather than reading `mod_info.json` itself, so the gate and the rest of the pipeline cannot rule on different strings. Callers of the reusable `mod-release.yml` need no change; a workflow calling the action directly must now pass `version`.
- `Hatching.computeHatchRun(float[], HatchPattern)` takes a `HatchPattern` - the new record carrying the spacing, angle and join tolerance a cut is made to - in place of those three loose doubles. A caller can now also hold what shapes its hatch geometry apart from how it strokes the result, and cache against it.

## [0.3.1] - 2026-09-15

### Dependency changes

- Reflection utils are lifted from **MagicLib** per **Numan**'s recommendation [at USC](https://discord.com/channels/187635036525166592/1549091275167240272/1549267098415403011) (he's working on dev builds of **MagicLib**). Scoped to **coreui** package.
- **MagicLib** dependency is removed.
- The project is relicenced under under **LGPL-3.0-only** to comply with licencing of donor code.

## [0.3.0] - 2026-09-15

### Fixed

- **Crash on Linux**. EventsPanel.getMap() returns an obfuscated type that isn't the same on different platforms. - Reported at **USC** by [**Elia Rowan (zinzrinz)**](https://discord.com/channels/187635036525166592/1549091275167240272/1549127910084972614) and [**MattTheMatt2**](https://discord.com/channels/187635036525166592/1549091275167240272/1549149360644948121), localised and fix suggested by [**WolframSegler**](https://discord.com/channels/187635036525166592/1549091275167240272/1549130150312935506).
- **Crash**. **Starscape** Map terrain reseat failure on a mismatched widget signature is now handled and logged, resulting in terrain reseating standing down for the rest of the section.
- **Altered map render state**. Failed terrain reseating now restores reseated terrain placement before standing down.
- **Duplicate map entity**. A location that refuses to give an entity up no longer leaves the reseat owing a put-back for an entity that never left, which added a second copy of it on the next advance.

### Added

- `IntelScreenView.readMapVisorState()` and `MapVisorState` - the visor's presence and its Starscape filter as one reading. Asking `getMapVisorRect()` and `isMapStarscapeModeOn()` in turn answers the same question and walks the live widget tree twice to do it, which `MapPresence` was paying for on every frame of a campaign.
- `MapIconOrderWidgetFake` - a test fixture standing for the map widget's icon order, so a rule about where an icon sits can be driven without a running game.

### Public contracts changed (**breaking**)

- `MapIconReseater`'s third constructor argument is now `Function<SectorEntityToken, MapIconLayering>` - a read asked about an entity - where it was `Supplier<MapIconLayering>`, a reading that a caller had to keep aimed at the same entity as the second argument with nothing checking that it was. Callers pass the placement read itself (`MapIconLayeringProbe::readLayeringOf`) rather than a closure over their own entity lookup.

## [0.2.0] - 2026-09-14

### Added

- `Ranges.clampInto(int, int, int)` - the integer form of the existing clamp, on the same terms as the double one and including its empty-range rule. A caller whose value and bounds are all integers - a pixel width, a count, a cadence in seconds - had to cast at each end of the double-only form, which is why such callers inlined a `min`/`max` pair instead and left the one clamp unread. The new form is answered by the double one rather than by a second copy of the rule, so the empty case cannot drift between them.

## [0.1.0] - 2026-09-14

First tagged release, so there is no prior version to diff against: this is the whole public surface - the commands a player types, the packages a consumer imports, and the test fixtures that ship as a second artifact for consumers' own suites.

### Added

#### Console commands

Seven campaign-only commands, registered through `data/console/commands.csv` and reached only where Console Commands is installed. Both colony commands defer to Nexerelin's own colonisation and transfer where that mod is enabled.

- `kmlib_activate_gate`
- `kmlib_colonise`
- `kmlib_list_factions`
- `kmlib_list_map_spoilers`
- `kmlib_list_system_entities`
- `kmlib_spawn`
- `kmlib_transfer_market`

#### Game-agnostic helpers

No Starsector API on the signature.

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

#### Starsector-facing wrappers and seams

- `kmlib` - the mod plugin the launcher loads, rather than a package a consumer imports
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

#### Test fixtures

Shipped as a second artifact beside the JAR, for a consumer's own suites. Fakes stand in for a seam the library inverted; fixtures build a world a case is posed against.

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
