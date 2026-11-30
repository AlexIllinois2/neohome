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
package com.github.AlexIllinois2.neohome.data.repository.impl

import android.util.Base64
import com.github.AlexIllinois2.neohome.data.datastore.UserDataStore
import com.github.AlexIllinois2.neohome.data.repository.mapper.asGridItem
import com.github.AlexIllinois2.neohome.domain.common.Dispatcher
import com.github.AlexIllinois2.neohome.domain.common.EblanDispatchers
import com.github.AlexIllinois2.neohome.domain.model.grid.GridItem
import com.github.AlexIllinois2.neohome.domain.model.grid.GridItemData
import com.github.AlexIllinois2.neohome.domain.model.grid.GridItems
import com.github.AlexIllinois2.neohome.domain.repository.GridRepository
import com.github.AlexIllinois2.neohome.domain.repository.LayoutBackupRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.io.InputStream
import java.io.OutputStream
import javax.inject.Inject

/** 桌面布局备份文件格式：版本号 + 配置 proto（Base64）+ 全部网格项。 */
@Serializable
private data class LayoutBackup(
    val version: Int,
    val userData: String,
    val gridItems: List<GridItem>,
)

internal class DefaultLayoutBackupRepository @Inject constructor(
    private val userDataStore: UserDataStore,
    private val gridRepository: GridRepository,
    @param:Dispatcher(EblanDispatchers.IO) private val ioDispatcher: CoroutineDispatcher,
) : LayoutBackupRepository {
    override suspend fun exportLayout(outputStream: OutputStream): Boolean = withContext(ioDispatcher) {
        try {
            val backup = LayoutBackup(
                version = LayoutBackupVersion,
                userData = Base64.encodeToString(
                    userDataStore.exportUserData(),
                    Base64.NO_WRAP,
                ),
                gridItems = gridRepository.getGridItems().asBackupGridItems(),
            )

            outputStream.use { currentOutputStream ->
                currentOutputStream.write(
                    Json.encodeToString(LayoutBackup.serializer(), backup).encodeToByteArray(),
                )
            }

            true
        } catch (e: Exception) {
            false
        }
    }

    override suspend fun importLayout(inputStream: InputStream): Boolean = withContext(ioDispatcher) {
        try {
            val backup = Json.decodeFromString(
                LayoutBackup.serializer(),
                inputStream.use { currentInputStream ->
                    currentInputStream.readBytes().decodeToString()
                },
            )

            userDataStore.importUserData(Base64.decode(backup.userData, Base64.NO_WRAP))

            // 小组件的 appWidgetId 与设备绑定，无法通过备份恢复，导入时跳过。
            val gridItems = backup.gridItems.filterNot { gridItem ->
                gridItem.data is GridItemData.Widget
            }

            gridRepository.withTransaction {
                gridRepository.deleteGridItems(
                    gridRepository.getGridItems().asBackupGridItems(),
                )

                gridRepository.upsertGridItems(gridItems)
            }

            true
        } catch (e: Exception) {
            false
        }
    }

    private fun GridItems.asBackupGridItems(): List<GridItem> = buildList {
        addAll(applicationInfoGridItems.map { it.asGridItem() })
        addAll(widgetGridItems.map { it.asGridItem() })
        addAll(shortcutInfoGridItems.map { it.asGridItem() })
        addAll(shortcutConfigGridItems.map { it.asGridItem() })
        addAll(folderGridItems.map { it.asGridItem() })
    }

    private companion object {
        const val LayoutBackupVersion = 1
    }
}
