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
package com.github.AlexIllinois2.neohome.data.datastore

import androidx.datastore.core.DataStore
import com.github.AlexIllinois2.neohome.data.datastore.proto.UserDataProto
import com.github.AlexIllinois2.neohome.data.datastore.proto.copy
import com.github.AlexIllinois2.neohome.domain.model.userdata.AppDrawerSettings
import com.github.AlexIllinois2.neohome.domain.model.userdata.ExperimentalSettings
import com.github.AlexIllinois2.neohome.domain.model.userdata.FolderSettings
import com.github.AlexIllinois2.neohome.domain.model.userdata.GeneralSettings
import com.github.AlexIllinois2.neohome.domain.model.userdata.GestureSettings
import com.github.AlexIllinois2.neohome.domain.model.userdata.HomeSettings
import com.github.AlexIllinois2.neohome.domain.model.userdata.UserData
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class UserDataStore @Inject constructor(private val dataStore: DataStore<UserDataProto>) {
    val userDataFlow = dataStore.data.map { currentUserDataProto ->
        UserData(
            homeSettings = currentUserDataProto.homeSettingsProto.toHomeSettings(),
            appDrawerSettings = currentUserDataProto.appDrawerSettingsProto.toAppDrawerSettings(),
            gestureSettings = currentUserDataProto.gestureSettingsProto.toGestureSettings(),
            generalSettings = currentUserDataProto.generalSettingsProto.toGeneralSettings(),
            experimentalSettings = currentUserDataProto.experimentalSettingsProto.toExperimentalSettings(),
            folderSettings = currentUserDataProto.folderSettingsProto.toFolderSettings(),
        )
    }

    suspend fun updateGeneralSettings(generalSettings: GeneralSettings) {
        dataStore.updateData { currentUserDataProto ->
            currentUserDataProto.copy {
                generalSettingsProto = generalSettings.toGeneralSettingsProto()
            }
        }
    }

    suspend fun updateHomeSettings(homeSettings: HomeSettings) {
        dataStore.updateData { currentUserDataProto ->
            currentUserDataProto.copy {
                homeSettingsProto = homeSettings.toHomeSettingsProto()
            }
        }
    }

    suspend fun updateAppDrawerSettings(appDrawerSettings: AppDrawerSettings) {
        dataStore.updateData { currentUserDataProto ->
            currentUserDataProto.copy {
                appDrawerSettingsProto = appDrawerSettings.toAppDrawerSettingsProto()
            }
        }
    }

    suspend fun updateGestureSettings(gestureSettings: GestureSettings) {
        dataStore.updateData { currentUserDataProto ->
            currentUserDataProto.copy {
                gestureSettingsProto = gestureSettings.toGestureSettingsProto()
            }
        }
    }

    suspend fun updateExperimentalSettings(experimentalSettings: ExperimentalSettings) {
        dataStore.updateData { currentUserDataProto ->
            currentUserDataProto.copy {
                experimentalSettingsProto = experimentalSettings.toExperimentalSettingsProto()
            }
        }
    }

    suspend fun updateFolderSettings(folderSettings: FolderSettings) {
        dataStore.updateData { currentUserDataProto ->
            currentUserDataProto.copy {
                folderSettingsProto = folderSettings.toFolderSettingsProto()
            }
        }
    }

    /** 导出全部配置（不含实验性功能）为 proto 字节，用于桌面布局备份。 */
    suspend fun exportUserData(): ByteArray = dataStore.data.first().toByteArray()

    /** 从备份字节导入配置，仅恢复桌面、抽屉、手势、常规和文件夹设置，不动实验性功能。 */
    suspend fun importUserData(byteArray: ByteArray) {
        val importedUserDataProto = UserDataProto.parseFrom(byteArray)

        dataStore.updateData { currentUserDataProto ->
            currentUserDataProto.copy {
                homeSettingsProto = importedUserDataProto.homeSettingsProto.toHomeSettings().toHomeSettingsProto()
                appDrawerSettingsProto = importedUserDataProto.appDrawerSettingsProto.toAppDrawerSettings().toAppDrawerSettingsProto()
                generalSettingsProto = importedUserDataProto.generalSettingsProto.toGeneralSettings().toGeneralSettingsProto()
                gestureSettingsProto = importedUserDataProto.gestureSettingsProto.toGestureSettings().toGestureSettingsProto()
                folderSettingsProto = importedUserDataProto.folderSettingsProto.toFolderSettings().toFolderSettingsProto()
            }
        }
    }
}
