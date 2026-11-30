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
package com.github.AlexIllinois2.neohome.data.room.migration

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

/** 旧版本的图标名称默认单行截断，这里把已有网格项迁移为多行显示完整名称。 */
class Migration24To25 : Migration(24, 25) {
    override fun migrate(db: SupportSQLiteDatabase) {
        listOf(
            "ApplicationInfoGridItemEntity",
            "WidgetGridItemEntity",
            "ShortcutInfoGridItemEntity",
            "ShortcutConfigGridItemEntity",
            "FolderGridItemEntity",
        ).forEach { table ->
            db.execSQL("UPDATE `$table` SET `singleLineLabel` = 0")
        }
    }
}
