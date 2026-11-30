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
package com.github.AlexIllinois2.neohome.data.repository

import com.github.AlexIllinois2.neohome.data.repository.impl.DefaultApplicationInfoGridItemRepository
import com.github.AlexIllinois2.neohome.data.repository.impl.DefaultEblanAppWidgetProviderInfoRepository
import com.github.AlexIllinois2.neohome.data.repository.impl.DefaultEblanApplicationInfoRepository
import com.github.AlexIllinois2.neohome.data.repository.impl.DefaultEblanApplicationInfoTagCrossRefRepository
import com.github.AlexIllinois2.neohome.data.repository.impl.DefaultEblanApplicationInfoTagRepository
import com.github.AlexIllinois2.neohome.data.repository.impl.DefaultEblanIconPackInfoRepository
import com.github.AlexIllinois2.neohome.data.repository.impl.DefaultEblanShortcutConfigRepository
import com.github.AlexIllinois2.neohome.data.repository.impl.DefaultEblanShortcutInfoRepository
import com.github.AlexIllinois2.neohome.data.repository.impl.DefaultFileReferenceRepository
import com.github.AlexIllinois2.neohome.data.repository.impl.DefaultFolderEblanApplicationInfoRepository
import com.github.AlexIllinois2.neohome.data.repository.impl.DefaultFolderGridItemRepository
import com.github.AlexIllinois2.neohome.data.repository.impl.DefaultFolderGridItemTransaction
import com.github.AlexIllinois2.neohome.data.repository.impl.DefaultGridRepository
import com.github.AlexIllinois2.neohome.data.repository.impl.DefaultLayoutBackupRepository
import com.github.AlexIllinois2.neohome.data.repository.impl.DefaultShortcutConfigGridItemRepository
import com.github.AlexIllinois2.neohome.data.repository.impl.DefaultShortcutInfoGridItemRepository
import com.github.AlexIllinois2.neohome.data.repository.impl.DefaultUserDataRepository
import com.github.AlexIllinois2.neohome.data.repository.impl.DefaultWidgetGridItemRepository
import com.github.AlexIllinois2.neohome.domain.repository.ApplicationInfoGridItemRepository
import com.github.AlexIllinois2.neohome.domain.repository.EblanAppWidgetProviderInfoRepository
import com.github.AlexIllinois2.neohome.domain.repository.EblanApplicationInfoRepository
import com.github.AlexIllinois2.neohome.domain.repository.EblanApplicationInfoTagCrossRefRepository
import com.github.AlexIllinois2.neohome.domain.repository.EblanApplicationInfoTagRepository
import com.github.AlexIllinois2.neohome.domain.repository.EblanIconPackInfoRepository
import com.github.AlexIllinois2.neohome.domain.repository.EblanShortcutConfigRepository
import com.github.AlexIllinois2.neohome.domain.repository.EblanShortcutInfoRepository
import com.github.AlexIllinois2.neohome.domain.repository.FileReferenceRepository
import com.github.AlexIllinois2.neohome.domain.repository.FolderEblanApplicationInfoRepository
import com.github.AlexIllinois2.neohome.domain.repository.FolderGridItemRepository
import com.github.AlexIllinois2.neohome.domain.repository.FolderGridItemTransaction
import com.github.AlexIllinois2.neohome.domain.repository.GridRepository
import com.github.AlexIllinois2.neohome.domain.repository.LayoutBackupRepository
import com.github.AlexIllinois2.neohome.domain.repository.ShortcutConfigGridItemRepository
import com.github.AlexIllinois2.neohome.domain.repository.ShortcutInfoGridItemRepository
import com.github.AlexIllinois2.neohome.domain.repository.UserDataRepository
import com.github.AlexIllinois2.neohome.domain.repository.WidgetGridItemRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal interface RepositoryModule {
    @Binds
    @Singleton
    fun userDataRepository(impl: DefaultUserDataRepository): UserDataRepository

    @Binds
    @Singleton
    fun eblanApplicationInfoRepository(impl: DefaultEblanApplicationInfoRepository): EblanApplicationInfoRepository

    @Binds
    @Singleton
    fun eblanAppWidgetProviderInfoRepository(impl: DefaultEblanAppWidgetProviderInfoRepository): EblanAppWidgetProviderInfoRepository

    @Binds
    @Singleton
    fun eblanShortcutInfoRepository(impl: DefaultEblanShortcutInfoRepository): EblanShortcutInfoRepository

    @Binds
    @Singleton
    fun applicationInfoGridItemRepository(impl: DefaultApplicationInfoGridItemRepository): ApplicationInfoGridItemRepository

    @Binds
    @Singleton
    fun widgetGridItemRepository(impl: DefaultWidgetGridItemRepository): WidgetGridItemRepository

    @Binds
    @Singleton
    fun shortcutInfoGridItemRepository(impl: DefaultShortcutInfoGridItemRepository): ShortcutInfoGridItemRepository

    @Binds
    @Singleton
    fun folderGridItemRepository(impl: DefaultFolderGridItemRepository): FolderGridItemRepository

    @Binds
    @Singleton
    fun iconPackRepository(impl: DefaultEblanIconPackInfoRepository): EblanIconPackInfoRepository

    @Binds
    @Singleton
    fun eblanShortcutConfigRepository(impl: DefaultEblanShortcutConfigRepository): EblanShortcutConfigRepository

    @Binds
    @Singleton
    fun shortcutConfigGridItemRepository(impl: DefaultShortcutConfigGridItemRepository): ShortcutConfigGridItemRepository

    @Binds
    @Singleton
    fun gridRepository(impl: DefaultGridRepository): GridRepository

    @Binds
    @Singleton
    fun eblanApplicationInfoTagCrossRefRepository(impl: DefaultEblanApplicationInfoTagCrossRefRepository): EblanApplicationInfoTagCrossRefRepository

    @Binds
    @Singleton
    fun eblanApplicationInfoTagRepository(impl: DefaultEblanApplicationInfoTagRepository): EblanApplicationInfoTagRepository

    @Binds
    @Singleton
    fun folderEblanApplicationInfoRepository(impl: DefaultFolderEblanApplicationInfoRepository): FolderEblanApplicationInfoRepository

    @Binds
    @Singleton
    fun folderGridItemTransaction(impl: DefaultFolderGridItemTransaction): FolderGridItemTransaction

    @Binds
    @Singleton
    fun fileReferenceRepository(impl: DefaultFileReferenceRepository): FileReferenceRepository

    @Binds
    @Singleton
    fun layoutBackupRepository(impl: DefaultLayoutBackupRepository): LayoutBackupRepository
}
