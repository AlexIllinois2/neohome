/*
 *
 *   Copyright 2023 Einstein Blanco
 *
 *   Licensed under the GNU General Public License v3.0 (the "License");
 *   you may not use this file except in compliance with the License.
 *   You may obtain a copy of the License at
 *
 *       https://www.gnu.org/licenses/gpl-3.0
 *
 *   Unless required by applicable law or agreed to in writing, software
 *   distributed under the License is distributed on an "AS IS" BASIS,
 *   WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 *   See the License for the specific language governing permissions and
 *   limitations under the License.
 *
 */
package com.github.AlexIllinois2.neohome.domain.usecase.launcherapps

import com.github.AlexIllinois2.neohome.domain.common.Dispatcher
import com.github.AlexIllinois2.neohome.domain.common.EblanDispatchers
import com.github.AlexIllinois2.neohome.domain.model.application.EblanApplicationInfo
import com.github.AlexIllinois2.neohome.domain.model.application.SyncEblanApplicationInfo
import com.github.AlexIllinois2.neohome.domain.model.grid.ApplicationInfoGridItem
import com.github.AlexIllinois2.neohome.domain.model.grid.Associate
import com.github.AlexIllinois2.neohome.domain.model.grid.GridItemData
import com.github.AlexIllinois2.neohome.domain.model.grid.GridItemSettings
import com.github.AlexIllinois2.neohome.domain.model.iconpackinfo.EblanIconPackInfo
import com.github.AlexIllinois2.neohome.domain.model.shortcutconfig.EblanShortcutConfig
import com.github.AlexIllinois2.neohome.domain.model.userdata.ColorSchemeSettings
import com.github.AlexIllinois2.neohome.domain.model.userdata.ColorSource
import com.github.AlexIllinois2.neohome.domain.model.userdata.EblanAction
import com.github.AlexIllinois2.neohome.domain.model.userdata.EblanActionType
import com.github.AlexIllinois2.neohome.domain.model.userdata.ExperimentalSettings
import com.github.AlexIllinois2.neohome.domain.model.userdata.GeneralSettings
import com.github.AlexIllinois2.neohome.domain.model.userdata.IconShape
import com.github.AlexIllinois2.neohome.domain.model.userdata.Theme
import com.github.AlexIllinois2.neohome.domain.platform.AppWidgetManagerWrapper
import com.github.AlexIllinois2.neohome.domain.platform.FileManager
import com.github.AlexIllinois2.neohome.domain.platform.IconKeyGenerator
import com.github.AlexIllinois2.neohome.domain.platform.LauncherAppsWrapper
import com.github.AlexIllinois2.neohome.domain.platform.PackageManagerWrapper
import com.github.AlexIllinois2.neohome.domain.repository.ApplicationInfoGridItemRepository
import com.github.AlexIllinois2.neohome.domain.repository.EblanAppWidgetProviderInfoRepository
import com.github.AlexIllinois2.neohome.domain.repository.EblanApplicationInfoRepository
import com.github.AlexIllinois2.neohome.domain.repository.EblanIconPackInfoRepository
import com.github.AlexIllinois2.neohome.domain.repository.EblanShortcutConfigRepository
import com.github.AlexIllinois2.neohome.domain.repository.EblanShortcutInfoRepository
import com.github.AlexIllinois2.neohome.domain.repository.FolderGridItemRepository
import com.github.AlexIllinois2.neohome.domain.repository.GridRepository
import com.github.AlexIllinois2.neohome.domain.repository.ShortcutConfigGridItemRepository
import com.github.AlexIllinois2.neohome.domain.repository.ShortcutInfoGridItemRepository
import com.github.AlexIllinois2.neohome.domain.repository.UserDataRepository
import com.github.AlexIllinois2.neohome.domain.repository.WidgetGridItemRepository
import com.github.AlexIllinois2.neohome.domain.usecase.cache.CleanUpCacheUseCase
import com.github.AlexIllinois2.neohome.domain.usecase.folder.CleanupFolderEblanApplicationInfosUseCase
import com.github.AlexIllinois2.neohome.domain.usecase.folder.CleanupFolderGridItemsUseCase
import com.github.AlexIllinois2.neohome.domain.usecase.iconpack.UpdateIconPacksUseCase
import com.github.AlexIllinois2.neohome.domain.usecase.util.isTopLevel
import com.github.AlexIllinois2.neohome.domain.usecase.util.toGridItems
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import java.io.File
import javax.inject.Inject
import kotlin.uuid.Uuid

/** Reconciles persisted application, widget, shortcut, and icon-pack data with installed packages. */
class SyncDataUseCase @Inject constructor(
    private val userDataRepository: UserDataRepository,
    private val eblanApplicationInfoRepository: EblanApplicationInfoRepository,
    private val launcherAppsWrapper: LauncherAppsWrapper,
    private val fileManager: FileManager,
    private val eblanAppWidgetProviderInfoRepository: EblanAppWidgetProviderInfoRepository,
    private val appWidgetManagerWrapper: AppWidgetManagerWrapper,
    private val packageManagerWrapper: PackageManagerWrapper,
    private val eblanShortcutInfoRepository: EblanShortcutInfoRepository,
    private val applicationInfoGridItemRepository: ApplicationInfoGridItemRepository,
    private val widgetGridItemRepository: WidgetGridItemRepository,
    private val shortcutInfoGridItemRepository: ShortcutInfoGridItemRepository,
    private val eblanShortcutConfigRepository: EblanShortcutConfigRepository,
    private val shortcutConfigGridItemRepository: ShortcutConfigGridItemRepository,
    private val iconKeyGenerator: IconKeyGenerator,
    private val folderGridItemRepository: FolderGridItemRepository,
    private val gridRepository: GridRepository,
    private val updateIconPacksUseCase: UpdateIconPacksUseCase,
    private val eblanIconPackInfoRepository: EblanIconPackInfoRepository,
    private val cleanupFolderGridItemsUseCase: CleanupFolderGridItemsUseCase,
    private val cleanupFolderEblanApplicationInfosUseCase: CleanupFolderEblanApplicationInfosUseCase,
    private val cleanUpCacheUseCase: CleanUpCacheUseCase,
    @param:Dispatcher(EblanDispatchers.IO) private val ioDispatcher: CoroutineDispatcher,
) {
    /** Refreshes launcher data and icon-pack caches using the current user settings. */
    suspend operator fun invoke() {
        withContext(ioDispatcher) {
            val userData = userDataRepository.userDataFlow.first()

            updateEblanApplicationInfos(
                experimentalSettings = userData.experimentalSettings,
                addNewAppsToHomeScreen = userData.homeSettings.addNewAppsToHomeScreen,
                initialPage = userData.homeSettings.initialPage,
                gridItemSettings = userData.homeSettings.gridItemSettings,
                pageCount = userData.homeSettings.pageCount,
                columns = userData.homeSettings.columns,
                rows = userData.homeSettings.rows,
                dockGridItemSettings = userData.homeSettings.dockGridItemSettings,
                dockColumns = userData.homeSettings.dockColumns,
                maxFolderColumns = userData.folderSettings.maxFolderColumns,
                maxFolderRows = userData.folderSettings.maxFolderRows,
                iconTint = userData.generalSettings.iconTint,
                colorSource = userData.generalSettings.colorSource,
                customSeedColor = userData.generalSettings.customSeedColor,
                iconShape = userData.generalSettings.iconShape,
                theme = userData.generalSettings.theme,
                colorSchemeSettings = userData.generalSettings.colorSchemeSettings,
            )

            updateAppWidgetProviderInfos()

            updateEblanLauncherShortcutInfos()

            updateEblanIconPackInfos(userData.generalSettings)

            cleanupFolderGridItemsUseCase()

            if (userData.experimentalSettings.cleanCache) {
                cleanUpCacheUseCase()
            }
        }
    }

    /** Reconciles stored icon-pack entries with installed packages and refreshes active caches. */
    private suspend fun updateEblanIconPackInfos(generalSettings: GeneralSettings) {
        val personalApplicationInfosByPackageName =
            eblanApplicationInfoRepository.getEblanApplicationInfos()
                .filter { currentEblanApplicationInfo ->
                    currentEblanApplicationInfo.serialNumber == 0L
                }
                .associateBy { currentEblanApplicationInfo ->
                    currentEblanApplicationInfo.packageName
                }

        eblanIconPackInfoRepository.getEblanIconPacks().forEach { currentEblanIconPackInfo ->
            currentCoroutineContext().ensureActive()

            val eblanApplicationInfo =
                personalApplicationInfosByPackageName[currentEblanIconPackInfo.packageName]

            if (eblanApplicationInfo == null) {
                eblanIconPackInfoRepository.deleteEblanIconPackInfo(currentEblanIconPackInfo)
            } else if (currentEblanIconPackInfo.packageName != generalSettings.iconPackPackageName) {
                val iconFile = File(
                    fileManager.getFilesDirectory(FileManager.ICONS_DIR),
                    iconKeyGenerator.getActivityIconKey(
                        serialNumber = 0L,
                        componentName = eblanApplicationInfo.componentName,
                    ),
                )

                val icon = packageManagerWrapper.getApplicationIconCache(
                    packageName = eblanApplicationInfo.packageName,
                    file = iconFile,
                    serialNumber = 0L,
                )

                eblanIconPackInfoRepository.upsertEblanIconPackInfo(
                    EblanIconPackInfo(
                        packageName = eblanApplicationInfo.packageName,
                        icon = icon,
                        label = eblanApplicationInfo.label,
                    ),
                )
            }
        }

        val activeIconPackPackageName = generalSettings.iconPackPackageName

        if (activeIconPackPackageName.isNotEmpty() &&
            activeIconPackPackageName !in personalApplicationInfosByPackageName
        ) {
            userDataRepository.updateGeneralSettings(
                generalSettings.copy(iconPackPackageName = ""),
            )
        } else {
            updateIconPacksUseCase(
                iconPackPackageName = activeIconPackPackageName,
            )
        }
    }

    /** Synchronizes installed applications and their related shortcut-configuration records. */
    private suspend fun updateEblanApplicationInfos(
        experimentalSettings: ExperimentalSettings,
        addNewAppsToHomeScreen: Boolean,
        initialPage: Int,
        gridItemSettings: GridItemSettings,
        pageCount: Int,
        columns: Int,
        rows: Int,
        dockGridItemSettings: GridItemSettings,
        dockColumns: Int,
        maxFolderColumns: Int,
        maxFolderRows: Int,
        iconTint: Boolean,
        colorSource: ColorSource,
        customSeedColor: Int,
        iconShape: IconShape,
        theme: Theme,
        colorSchemeSettings: ColorSchemeSettings,
    ) {
        val newEblanShortcutConfigs = mutableSetOf<EblanShortcutConfig>()

        val newApplicationInfoGridItems = mutableListOf<ApplicationInfoGridItem>()

        val oldSyncEblanApplicationInfos =
            eblanApplicationInfoRepository.getEblanApplicationInfos().map { currentEblanApplicationInfo ->
                currentEblanApplicationInfo.toSyncEblanApplicationInfo()
            }

        val newSyncEblanApplicationInfos = buildList {
            launcherAppsWrapper.getActivityListWithCacheIcons(
                iconTint = iconTint,
                colorSource = colorSource,
                customSeedColor = customSeedColor,
                iconShape = iconShape,
                theme = theme,
                colorSchemeSettings = colorSchemeSettings,
            )
                .forEach { launcherAppsActivityInfo ->
                    currentCoroutineContext().ensureActive()

                    newEblanShortcutConfigs.addAll(
                        launcherAppsWrapper.getShortcutConfigActivityListWithCacheIcons(
                            serialNumber = launcherAppsActivityInfo.serialNumber,
                            packageName = launcherAppsActivityInfo.packageName,
                        ).map { currentShortcutConfigActivityInfo ->
                            currentCoroutineContext().ensureActive()

                            currentShortcutConfigActivityInfo.toEblanShortcutConfig(
                                fileManager = fileManager,
                                launcherAppsWrapper = launcherAppsWrapper,
                                packageManagerWrapper = packageManagerWrapper,
                                iconKeyGenerator = iconKeyGenerator,
                            )
                        },
                    )

                    add(launcherAppsActivityInfo.toSyncEblanApplicationInfo())
                }
        }

        val oldDeleteEblanApplicationInfos = oldSyncEblanApplicationInfos
            .differenceByIdentity(newSyncEblanApplicationInfos) { currentSyncEblanApplicationInfo ->
                currentSyncEblanApplicationInfo.serialNumber to currentSyncEblanApplicationInfo.componentName
            }
            .map { currentSyncEblanApplicationInfo ->
                currentSyncEblanApplicationInfo.toDeleteEblanApplicationInfo()
            }

        eblanApplicationInfoRepository.deleteSyncEblanApplicationInfos(oldDeleteEblanApplicationInfos)

        // 卸载后清除“已从桌面移除”记录，重新安装时按新应用重新出现。
        if (oldDeleteEblanApplicationInfos.isNotEmpty()) {
            val deletedComponentNames = oldDeleteEblanApplicationInfos
                .map { currentDeleteEblanApplicationInfo ->
                    currentDeleteEblanApplicationInfo.componentName
                }
                .toSet()

            val homeSettings = userDataRepository.userDataFlow.first().homeSettings

            val removedFromHomeComponentNames =
                homeSettings.removedFromHomeComponentNames - deletedComponentNames

            if (removedFromHomeComponentNames != homeSettings.removedFromHomeComponentNames) {
                userDataRepository.updateHomeSettings(
                    homeSettings.copy(
                        removedFromHomeComponentNames = removedFromHomeComponentNames,
                    ),
                )
            }
        }

        eblanApplicationInfoRepository.upsertSyncEblanApplicationInfos(newSyncEblanApplicationInfos)

        cleanupFolderEblanApplicationInfosUseCase()

        updateEblanShortcutConfigs(newEblanShortcutConfigs)

        updateApplicationInfoGridItems(
            eblanApplicationInfos = eblanApplicationInfoRepository.getEblanApplicationInfos(),
            applicationInfoGridItemRepository = applicationInfoGridItemRepository,
        )

        insertApplicationInfoGridItems(
            eblanApplicationInfos = eblanApplicationInfoRepository.getEblanApplicationInfos(),
            experimentalSettings = experimentalSettings,
            columns = columns,
            dockColumns = dockColumns,
            gridItemSettings = gridItemSettings,
            dockGridItemSettings = dockGridItemSettings,
        )

        applicationInfoGridItemRepository.insertApplicationInfoGridItems(newApplicationInfoGridItems)

        populateHomeScreenWithAllApplications(
            eblanApplicationInfos = eblanApplicationInfoRepository.getEblanApplicationInfos(),
            initialPage = initialPage,
            gridItemSettings = gridItemSettings,
            columns = columns,
            rows = rows,
            maxFolderColumns = maxFolderColumns,
            maxFolderRows = maxFolderRows,
        )
    }

    /**
     * 抽屉移除后，桌面需要承载所有已安装应用。
     *
     * 对齐国产无抽屉桌面：未隐藏且未被用户移除的应用，按安装/同步顺序追加到最后一页；
     * 末页已满则新建一页，不回填前面页面的空位。
     */
    private suspend fun populateHomeScreenWithAllApplications(
        eblanApplicationInfos: List<EblanApplicationInfo>,
        initialPage: Int,
        gridItemSettings: GridItemSettings,
        columns: Int,
        rows: Int,
        maxFolderColumns: Int,
        maxFolderRows: Int,
    ) {
        val homeSettings = userDataRepository.userDataFlow.first().homeSettings

        val allGridItems = gridRepository.getGridItems().toGridItems()

        val existingComponentNames = allGridItems
            .mapNotNull { currentGridItem ->
                (currentGridItem.data as? GridItemData.ApplicationInfo)
                    ?.takeIf { applicationInfo -> applicationInfo.serialNumber == 0L }
                    ?.componentName
            }
            .toSet()

        val missingApplications = eblanApplicationInfos.filter { currentEblanApplicationInfo ->
            currentEblanApplicationInfo.serialNumber == 0L &&
                !currentEblanApplicationInfo.isHidden &&
                currentEblanApplicationInfo.packageName != packageManagerWrapper.packageName &&
                currentEblanApplicationInfo.componentName !in existingComponentNames &&
                currentEblanApplicationInfo.componentName !in homeSettings.removedFromHomeComponentNames
        }

        if (missingApplications.isEmpty()) return

        val gridItems = allGridItems
            .filter { currentGridItem ->
                currentGridItem.isTopLevel() && currentGridItem.associate == Associate.Grid
            }
            .toMutableList()

        val newApplicationInfoGridItems = mutableListOf<ApplicationInfoGridItem>()

        var currentPageCount = homeSettings.pageCount

        missingApplications.forEach { currentEblanApplicationInfo ->
            currentCoroutineContext().ensureActive()

            currentPageCount = addNewApplicationToHomeScreen(
                gridItems = gridItems,
                componentName = currentEblanApplicationInfo.componentName,
                packageName = currentEblanApplicationInfo.packageName,
                icon = currentEblanApplicationInfo.icon,
                label = currentEblanApplicationInfo.label,
                initialPage = initialPage,
                gridItemSettings = gridItemSettings,
                pageCount = currentPageCount,
                columns = columns,
                rows = rows,
                applicationInfoGridItems = newApplicationInfoGridItems,
                folderGridItemRepository = folderGridItemRepository,
                maxFolderColumns = maxFolderColumns,
                maxFolderRows = maxFolderRows,
            )
        }

        applicationInfoGridItemRepository.insertApplicationInfoGridItems(newApplicationInfoGridItems)

        if (currentPageCount != homeSettings.pageCount) {
            userDataRepository.updateHomeSettings(
                homeSettings.copy(pageCount = currentPageCount),
            )
        }
    }

    /** Adds newly installed non-system applications to the home screen when configured to do so. */
    private suspend fun addNewApplicationsToHomeScreen(
        addNewAppsToHomeScreen: Boolean,
        initialPage: Int,
        gridItemSettings: GridItemSettings,
        pageCount: Int,
        columns: Int,
        rows: Int,
        firstLaunch: Boolean,
        newSyncEblanApplicationInfos: List<SyncEblanApplicationInfo>,
        oldSyncEblanApplicationInfos: List<SyncEblanApplicationInfo>,
        applicationInfoGridItems: MutableList<ApplicationInfoGridItem>,
        maxFolderColumns: Int,
        maxFolderRows: Int,
    ) {
        if (!addNewAppsToHomeScreen ||
            firstLaunch ||
            oldSyncEblanApplicationInfos.isEmpty()
        ) {
            return
        }

        val gridItems = gridRepository.getGridItems().toGridItems()
            .filter { currentGridItem ->
                currentGridItem.isTopLevel() && currentGridItem.associate == Associate.Grid
            }
            .toMutableList()

        val oldNonSystemApplications =
            oldSyncEblanApplicationInfos.filterNot { currentSyncEblanApplicationInfo ->
                currentCoroutineContext().ensureActive()

                packageManagerWrapper.isSystem(currentSyncEblanApplicationInfo.flags)
            }

        val newNonSystemApplications =
            newSyncEblanApplicationInfos.filterNot { currentSyncEblanApplicationInfo ->
                currentCoroutineContext().ensureActive()

                packageManagerWrapper.isSystem(currentSyncEblanApplicationInfo.flags)
            }

        val newAddNewEblanApplicationInfos = newNonSystemApplications
            .differenceByIdentity(oldNonSystemApplications) { currentSyncEblanApplicationInfo ->
                currentSyncEblanApplicationInfo.serialNumber to currentSyncEblanApplicationInfo.componentName
            }
            .map { currentSyncEblanApplicationInfo ->
                currentSyncEblanApplicationInfo.asAddNewEblanApplicationInfo()
            }

        newAddNewEblanApplicationInfos.forEach { currentAddNewEblanApplicationInfo ->
            currentCoroutineContext().ensureActive()

            addNewApplicationToHomeScreen(
                gridItems = gridItems,
                componentName = currentAddNewEblanApplicationInfo.componentName,
                packageName = currentAddNewEblanApplicationInfo.packageName,
                icon = currentAddNewEblanApplicationInfo.icon,
                label = currentAddNewEblanApplicationInfo.label,
                initialPage = initialPage,
                gridItemSettings = gridItemSettings,
                pageCount = pageCount,
                columns = columns,
                rows = rows,
                applicationInfoGridItems = applicationInfoGridItems,
                folderGridItemRepository = folderGridItemRepository,
                maxFolderColumns = maxFolderColumns,
                maxFolderRows = maxFolderRows,
            )
        }
    }

    /** Synchronizes installed widget providers and updates their persisted grid-item metadata. */
    private suspend fun updateAppWidgetProviderInfos() {
        if (!packageManagerWrapper.hasSystemFeatureAppWidgets) return

        val appWidgetManagerAppWidgetProviderInfos =
            appWidgetManagerWrapper.getInstalledProvidersForProfilesWithCacheIcons()

        val oldEblanAppWidgetProviderInfos =
            eblanAppWidgetProviderInfoRepository.getEblanAppWidgetProviderInfos()

        val newEblanAppWidgetProviderInfos =
            appWidgetManagerAppWidgetProviderInfos.map { currentAppWidgetManagerAppWidgetProviderInfo ->
                currentAppWidgetManagerAppWidgetProviderInfo.toEblanAppWidgetProviderInfo(
                    fileManager = fileManager,
                    launcherAppsWrapper = launcherAppsWrapper,
                    packageManagerWrapper = packageManagerWrapper,
                    iconKeyGenerator = iconKeyGenerator,
                )
            }

        val deleteEblanAppWidgetProviderInfos =
            oldEblanAppWidgetProviderInfos
                .differenceByIdentity(newEblanAppWidgetProviderInfos) { currentEblanAppWidgetProviderInfo ->
                    currentEblanAppWidgetProviderInfo.serialNumber to currentEblanAppWidgetProviderInfo.componentName
                }

        eblanAppWidgetProviderInfoRepository.deleteEblanAppWidgetProviderInfos(deleteEblanAppWidgetProviderInfos)

        eblanAppWidgetProviderInfoRepository.upsertEblanAppWidgetProviderInfos(newEblanAppWidgetProviderInfos)

        updateWidgetGridItems(
            eblanAppWidgetProviderInfos = eblanAppWidgetProviderInfoRepository.getEblanAppWidgetProviderInfos(),
            fileManager = fileManager,
            launcherAppsWrapper = launcherAppsWrapper,
            packageManagerWrapper = packageManagerWrapper,
            widgetGridItemRepository = widgetGridItemRepository,
            iconKeyGenerator = iconKeyGenerator,
        )
    }

    /** Synchronizes launcher shortcuts when shortcut-host permission is available. */
    private suspend fun updateEblanLauncherShortcutInfos() {
        if (!launcherAppsWrapper.hasShortcutHostPermission) return

        val launcherAppsShortcutInfos =
            launcherAppsWrapper.getShortcutsWithCacheIcons(null) ?: return

        val oldEblanShortcutInfos = eblanShortcutInfoRepository.getEblanShortcutInfos()

        val newEblanShortcutInfos = launcherAppsShortcutInfos.map { currentLauncherAppsShortcutInfo ->
            currentLauncherAppsShortcutInfo.toEblanShortcutInfo()
        }

        val deleteEblanShortcutInfos = oldEblanShortcutInfos
            .differenceByIdentity(newEblanShortcutInfos) { currentEblanShortcutInfo ->
                Triple(
                    currentEblanShortcutInfo.serialNumber,
                    currentEblanShortcutInfo.shortcutId,
                    currentEblanShortcutInfo.packageName,
                )
            }

        eblanShortcutInfoRepository.deleteEblanShortcutInfos(deleteEblanShortcutInfos)

        eblanShortcutInfoRepository.upsertEblanShortcutInfos(newEblanShortcutInfos)

        updateShortcutInfoGridItems(
            eblanShortcutInfos = eblanShortcutInfoRepository.getEblanShortcutInfos(),
            shortcutInfoGridItemRepository = shortcutInfoGridItemRepository,
            fileManager = fileManager,
            launcherAppsWrapper = launcherAppsWrapper,
            packageManagerWrapper = packageManagerWrapper,
            iconKeyGenerator = iconKeyGenerator,
        )
    }

    /** Reconciles shortcut-configuration records and the grid items that reference them. */
    private suspend fun updateEblanShortcutConfigs(
        newEblanShortcutConfigs: Set<EblanShortcutConfig>,
    ) {
        val oldEblanShortcutConfigs = eblanShortcutConfigRepository.getEblanShortcutConfigs()

        if (oldEblanShortcutConfigs.toSet() == newEblanShortcutConfigs) return

        val deleteEblanShortcutConfigs = oldEblanShortcutConfigs
            .differenceByIdentity(newEblanShortcutConfigs) { currentEblanShortcutConfig ->
                currentEblanShortcutConfig.serialNumber to currentEblanShortcutConfig.componentName
            }

        eblanShortcutConfigRepository.deleteEblanShortcutConfigs(deleteEblanShortcutConfigs)

        eblanShortcutConfigRepository.upsertEblanShortcutConfigs(newEblanShortcutConfigs.toList())

        updateShortcutConfigGridItems(
            eblanShortcutConfigs = eblanShortcutConfigRepository.getEblanShortcutConfigs(),
            shortcutConfigGridItemRepository = shortcutConfigGridItemRepository,
            fileManager = fileManager,
            launcherAppsWrapper = launcherAppsWrapper,
            packageManagerWrapper = packageManagerWrapper,
            iconKeyGenerator = iconKeyGenerator,
        )
    }

    /** Seeds the home grid and dock with system applications during the first launch only. */
    private suspend fun insertApplicationInfoGridItems(
        eblanApplicationInfos: List<EblanApplicationInfo>,
        experimentalSettings: ExperimentalSettings,
        columns: Int,
        dockColumns: Int,
        gridItemSettings: GridItemSettings,
        dockGridItemSettings: GridItemSettings,
    ) {
        if (!experimentalSettings.firstLaunch) return

        val gridItems = gridRepository.getGridItems().toGridItems()
            .filter { currentGridItem ->
                currentGridItem.isTopLevel() && currentGridItem.associate == Associate.Grid
            }

        if (gridItems.isNotEmpty()) {
            userDataRepository.updateExperimentalSettings(
                experimentalSettings.copy(firstLaunch = false),
            )

            return
        }

        val eblanApplicationInfosBySystem = eblanApplicationInfos.filter { currentEblanApplicationInfo ->
            currentCoroutineContext().ensureActive()

            packageManagerWrapper.isSystem(currentEblanApplicationInfo.flags)
        }

        val applicationInfoGridItems = mutableListOf<ApplicationInfoGridItem>()

        /** Creates a default grid record for one application at the specified grid position. */
        fun insertApplicationInfoGridItem(
            index: Int,
            eblanApplicationInfo: EblanApplicationInfo,
            columns: Int,
            associate: Associate,
        ) {
            val startColumn = index % columns

            val startRow = index / columns

            val eblanAction = EblanAction(
                eblanActionType = EblanActionType.None,
                serialNumber = 0L,
                componentName = "",
            )

            applicationInfoGridItems.add(
                ApplicationInfoGridItem(
                    id = Uuid.random().toHexString(),
                    page = 0,
                    startColumn = startColumn,
                    startRow = startRow,
                    columnSpan = 1,
                    rowSpan = 1,
                    associate = associate,
                    componentName = eblanApplicationInfo.componentName,
                    packageName = eblanApplicationInfo.packageName,
                    icon = eblanApplicationInfo.icon,
                    label = eblanApplicationInfo.label,
                    override = false,
                    serialNumber = eblanApplicationInfo.serialNumber,
                    customIcon = null,
                    customLabel = null,
                    gridItemSettings = when (associate) {
                        Associate.Dock -> dockGridItemSettings
                        Associate.Grid -> gridItemSettings
                    },
                    doubleTap = eblanAction,
                    swipeUp = eblanAction,
                    swipeDown = eblanAction,
                    index = -1,
                    folderId = null,
                ),
            )
        }

        eblanApplicationInfosBySystem.take(columns)
            .forEachIndexed { index, launcherAppsActivityInfo ->
                insertApplicationInfoGridItem(
                    index = index,
                    eblanApplicationInfo = launcherAppsActivityInfo,
                    columns = columns,
                    associate = Associate.Grid,
                )
            }

        eblanApplicationInfosBySystem.drop(columns)
            .take(dockColumns)
            .forEachIndexed { index, launcherAppsActivityInfo ->
                insertApplicationInfoGridItem(
                    index = index,
                    eblanApplicationInfo = launcherAppsActivityInfo,
                    columns = dockColumns,
                    associate = Associate.Dock,
                )
            }

        applicationInfoGridItemRepository.insertApplicationInfoGridItems(applicationInfoGridItems)

        userDataRepository.updateExperimentalSettings(
            experimentalSettings.copy(
                firstLaunch = false,
            ),
        )
    }
}
