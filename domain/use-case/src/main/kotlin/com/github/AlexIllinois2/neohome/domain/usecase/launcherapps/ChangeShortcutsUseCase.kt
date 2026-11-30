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
import com.github.AlexIllinois2.neohome.domain.platform.FileManager
import com.github.AlexIllinois2.neohome.domain.platform.IconKeyGenerator
import com.github.AlexIllinois2.neohome.domain.platform.LauncherAppsWrapper
import com.github.AlexIllinois2.neohome.domain.platform.PackageManagerWrapper
import com.github.AlexIllinois2.neohome.domain.repository.EblanShortcutInfoRepository
import com.github.AlexIllinois2.neohome.domain.repository.ShortcutInfoGridItemRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import javax.inject.Inject

/** Refreshes shortcut metadata and cached shortcut grid items for one package. */
class ChangeShortcutsUseCase @Inject constructor(
    private val eblanShortcutInfoRepository: EblanShortcutInfoRepository,
    private val launcherAppsWrapper: LauncherAppsWrapper,
    private val shortcutInfoGridItemRepository: ShortcutInfoGridItemRepository,
    private val fileManager: FileManager,
    private val packageManagerWrapper: PackageManagerWrapper,
    private val iconKeyGenerator: IconKeyGenerator,
    @param:Dispatcher(EblanDispatchers.IO) private val ioDispatcher: CoroutineDispatcher,
) {
    /**
     * Re-queries, stores, and reconciles shortcuts when shortcut-host permission is granted.
     *
     * @param serialNumber The user profile that owns the shortcuts.
     * @param packageName The package whose shortcuts changed.
     */
    suspend operator fun invoke(
        serialNumber: Long,
        packageName: String,
    ) {
        if (!launcherAppsWrapper.hasShortcutHostPermission) {
            return
        }

        withContext(ioDispatcher) {
            val launcherAppsShortcutInfos = launcherAppsWrapper.getShortcutsByPackageNameWithCacheIcons(
                serialNumber = serialNumber,
                packageName = packageName,
            ) ?: return@withContext

            val oldEblanShortcutInfos = eblanShortcutInfoRepository.getEblanShortcutInfosByPackageName(
                serialNumber = serialNumber,
                packageName = packageName,
            )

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

            eblanShortcutInfoRepository.upsertEblanShortcutInfos(newEblanShortcutInfos)

            eblanShortcutInfoRepository.deleteEblanShortcutInfos(deleteEblanShortcutInfos)

            updateShortcutInfoGridItems(
                eblanShortcutInfos = eblanShortcutInfoRepository.getEblanShortcutInfos(),
                shortcutInfoGridItemRepository = shortcutInfoGridItemRepository,
                fileManager = fileManager,
                launcherAppsWrapper = launcherAppsWrapper,
                packageManagerWrapper = packageManagerWrapper,
                iconKeyGenerator = iconKeyGenerator,
            )
        }
    }
}
