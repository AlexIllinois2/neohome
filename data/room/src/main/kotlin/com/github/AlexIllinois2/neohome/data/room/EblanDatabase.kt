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
package com.github.AlexIllinois2.neohome.data.room

import androidx.room.AutoMigration
import androidx.room.Database
import androidx.room.RoomDatabase
import com.github.AlexIllinois2.neohome.data.room.dao.ApplicationInfoGridItemDao
import com.github.AlexIllinois2.neohome.data.room.dao.EblanAppWidgetProviderInfoDao
import com.github.AlexIllinois2.neohome.data.room.dao.EblanApplicationInfoDao
import com.github.AlexIllinois2.neohome.data.room.dao.EblanApplicationInfoTagCrossRefDao
import com.github.AlexIllinois2.neohome.data.room.dao.EblanApplicationInfoTagDao
import com.github.AlexIllinois2.neohome.data.room.dao.EblanIconPackInfoDao
import com.github.AlexIllinois2.neohome.data.room.dao.EblanShortcutConfigDao
import com.github.AlexIllinois2.neohome.data.room.dao.EblanShortcutInfoDao
import com.github.AlexIllinois2.neohome.data.room.dao.FileReferenceDao
import com.github.AlexIllinois2.neohome.data.room.dao.FolderEblanApplicationInfoDao
import com.github.AlexIllinois2.neohome.data.room.dao.FolderGridItemDao
import com.github.AlexIllinois2.neohome.data.room.dao.ShortcutConfigGridItemDao
import com.github.AlexIllinois2.neohome.data.room.dao.ShortcutInfoGridItemDao
import com.github.AlexIllinois2.neohome.data.room.dao.WidgetGridItemDao
import com.github.AlexIllinois2.neohome.data.room.entity.ApplicationInfoGridItemEntity
import com.github.AlexIllinois2.neohome.data.room.entity.EblanAppWidgetProviderInfoEntity
import com.github.AlexIllinois2.neohome.data.room.entity.EblanApplicationInfoEntity
import com.github.AlexIllinois2.neohome.data.room.entity.EblanApplicationInfoTagCrossRefEntity
import com.github.AlexIllinois2.neohome.data.room.entity.EblanApplicationInfoTagEntity
import com.github.AlexIllinois2.neohome.data.room.entity.EblanIconPackInfoEntity
import com.github.AlexIllinois2.neohome.data.room.entity.EblanShortcutConfigEntity
import com.github.AlexIllinois2.neohome.data.room.entity.EblanShortcutInfoEntity
import com.github.AlexIllinois2.neohome.data.room.entity.FolderEblanApplicationInfoEntity
import com.github.AlexIllinois2.neohome.data.room.entity.FolderGridItemEntity
import com.github.AlexIllinois2.neohome.data.room.entity.ShortcutConfigGridItemEntity
import com.github.AlexIllinois2.neohome.data.room.entity.ShortcutInfoGridItemEntity
import com.github.AlexIllinois2.neohome.data.room.entity.WidgetGridItemEntity
import com.github.AlexIllinois2.neohome.data.room.migration.AutoMigration5To6
import com.github.AlexIllinois2.neohome.data.room.migration.AutoMigration8To9
import com.github.AlexIllinois2.neohome.data.room.migration.AutoMigration9To10

@Database(
    entities = [
        EblanApplicationInfoEntity::class,
        EblanAppWidgetProviderInfoEntity::class,
        EblanShortcutInfoEntity::class,
        ApplicationInfoGridItemEntity::class,
        WidgetGridItemEntity::class,
        ShortcutInfoGridItemEntity::class,
        FolderGridItemEntity::class,
        EblanIconPackInfoEntity::class,
        EblanShortcutConfigEntity::class,
        ShortcutConfigGridItemEntity::class,
        EblanApplicationInfoTagCrossRefEntity::class,
        EblanApplicationInfoTagEntity::class,
        FolderEblanApplicationInfoEntity::class,
    ],
    version = 25,
    exportSchema = true,
    autoMigrations = [
        AutoMigration(
            from = 4,
            to = 5,
        ),
        AutoMigration(
            from = 5,
            to = 6,
            spec = AutoMigration5To6::class,
        ),
        AutoMigration(
            from = 6,
            to = 7,
        ),
        AutoMigration(
            from = 8,
            to = 9,
            spec = AutoMigration8To9::class,
        ),
        AutoMigration(
            from = 9,
            to = 10,
            spec = AutoMigration9To10::class,
        ),
        AutoMigration(
            from = 10,
            to = 11,
        ),
    ],
)
internal abstract class EblanDatabase : RoomDatabase() {
    abstract fun applicationInfoGridItemDao(): ApplicationInfoGridItemDao

    abstract fun widgetGridItemDao(): WidgetGridItemDao

    abstract fun shortcutInfoGridItemDao(): ShortcutInfoGridItemDao

    abstract fun eblanApplicationInfoDao(): EblanApplicationInfoDao

    abstract fun eblanAppWidgetProviderInfoDao(): EblanAppWidgetProviderInfoDao

    abstract fun eblanShortcutInfoDao(): EblanShortcutInfoDao

    abstract fun folderGridItemDao(): FolderGridItemDao

    abstract fun eblanIconPackInfoDao(): EblanIconPackInfoDao

    abstract fun eblanShortcutConfigDao(): EblanShortcutConfigDao

    abstract fun shortcutConfigGridItemDao(): ShortcutConfigGridItemDao

    abstract fun eblanApplicationInfoTagCrossRefDao(): EblanApplicationInfoTagCrossRefDao

    abstract fun eblanApplicationInfoTagDao(): EblanApplicationInfoTagDao

    abstract fun folderEblanApplicationInfoDao(): FolderEblanApplicationInfoDao

    abstract fun fileReferenceDao(): FileReferenceDao

    companion object {
        const val DATABASE_NAME = "Eblan.db"
    }
}
