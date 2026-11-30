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

import com.github.AlexIllinois2.neohome.data.room.dao.EblanApplicationInfoTagCrossRefDao
import com.github.AlexIllinois2.neohome.data.room.entity.EblanApplicationInfoTagCrossRefEntity
import com.github.AlexIllinois2.neohome.domain.model.application.EblanApplicationInfoTagCrossRef
import com.github.AlexIllinois2.neohome.domain.repository.EblanApplicationInfoTagCrossRefRepository
import javax.inject.Inject

internal class DefaultEblanApplicationInfoTagCrossRefRepository @Inject constructor(private val eblanApplicationInfoTagCrossRefDao: EblanApplicationInfoTagCrossRefDao) : EblanApplicationInfoTagCrossRefRepository {
    override suspend fun insertEblanApplicationInfoTagCrossRef(eblanApplicationInfoTagCrossRef: EblanApplicationInfoTagCrossRef) {
        eblanApplicationInfoTagCrossRefDao.insertEblanApplicationInfoTagCrossRefEntity(
            eblanApplicationInfoTagCrossRef.asEntity(),
        )
    }

    override suspend fun deleteEblanApplicationInfoTagCrossRef(
        componentName: String,
        serialNumber: Long,
        tagId: Long,
    ) {
        eblanApplicationInfoTagCrossRefDao.deleteEblanApplicationInfoTagCrossRefEntity(
            componentName = componentName,
            serialNumber = serialNumber,
            tagId = tagId,
        )
    }

    private fun EblanApplicationInfoTagCrossRef.asEntity(): EblanApplicationInfoTagCrossRefEntity = EblanApplicationInfoTagCrossRefEntity(
        componentName = componentName,
        serialNumber = serialNumber,
        id = id,
    )
}
