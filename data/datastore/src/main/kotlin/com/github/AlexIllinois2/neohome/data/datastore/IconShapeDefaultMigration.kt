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

import androidx.datastore.core.DataMigration
import com.github.AlexIllinois2.neohome.data.datastore.proto.UserDataProto
import com.github.AlexIllinois2.neohome.data.datastore.proto.general.IconShapeProto

/**
 * 把从未设置过图标形状的旧数据迁移为默认圆形图标。
 *
 * proto3 的 `optional IconShapeProto` 在从未写入时字段不存在，读取得到的是 NONE
 * 而不是序列化器手写的默认值，因此改默认值对旧安装不生效，只能靠这里迁移。
 * 字段一旦显式写入过（包括用户显式选择的 NONE，optional 字段连默认值也会序列化），
 * `hasIconShapeProto()` 为 true，不会再被迁移覆盖。
 */
internal class IconShapeDefaultMigration : DataMigration<UserDataProto> {
    override suspend fun shouldMigrate(currentData: UserDataProto): Boolean =
        !currentData.generalSettingsProto.hasIconShapeProto()

    override suspend fun migrate(currentData: UserDataProto): UserDataProto {
        val generalSettings = currentData.generalSettingsProto.toBuilder()
            .setIconShapeProto(IconShapeProto.IconShapeCircle)
            .build()

        return currentData.toBuilder()
            .setGeneralSettingsProto(generalSettings)
            .build()
    }

    override suspend fun cleanUp() = Unit
}
