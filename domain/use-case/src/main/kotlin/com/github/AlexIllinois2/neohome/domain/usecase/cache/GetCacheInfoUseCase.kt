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
package com.github.AlexIllinois2.neohome.domain.usecase.cache

import com.github.AlexIllinois2.neohome.domain.common.Dispatcher
import com.github.AlexIllinois2.neohome.domain.common.EblanDispatchers
import com.github.AlexIllinois2.neohome.domain.model.cache.CacheInfo
import com.github.AlexIllinois2.neohome.domain.platform.FileManager
import com.github.AlexIllinois2.neohome.domain.platform.IconKeyGenerator
import com.github.AlexIllinois2.neohome.domain.repository.EblanApplicationInfoRepository
import com.github.AlexIllinois2.neohome.domain.repository.EblanIconPackInfoRepository
import com.github.AlexIllinois2.neohome.domain.repository.FileReferenceRepository
import com.github.AlexIllinois2.neohome.domain.repository.UserDataRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import javax.inject.Inject

/** Measures the cached files and how much of them is no longer referenced. */
class GetCacheInfoUseCase @Inject constructor(
    private val fileManager: FileManager,
    private val fileReferenceRepository: FileReferenceRepository,
    private val eblanIconPackInfoRepository: EblanIconPackInfoRepository,
    private val eblanApplicationInfoRepository: EblanApplicationInfoRepository,
    private val userDataRepository: UserDataRepository,
    private val iconKeyGenerator: IconKeyGenerator,
    @param:Dispatcher(EblanDispatchers.IO) private val ioDispatcher: CoroutineDispatcher,
) {
    /** Returns the total cache size and the size that [CleanUpCacheUseCase] would free. */
    suspend operator fun invoke(): CacheInfo = withContext(ioDispatcher) {
        val cacheSnapshot = getCacheSnapshot(
            fileManager = fileManager,
            fileReferenceRepository = fileReferenceRepository,
            eblanIconPackInfoRepository = eblanIconPackInfoRepository,
            eblanApplicationInfoRepository = eblanApplicationInfoRepository,
            userDataRepository = userDataRepository,
            iconKeyGenerator = iconKeyGenerator,
        )

        CacheInfo(
            totalSize = cacheSnapshot.totalSize,
            reclaimableSize = cacheSnapshot.reclaimableSize,
        )
    }
}
