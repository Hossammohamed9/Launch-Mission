package com.challenge.selaunchmission.domain.use_cases

import com.challenge.selaunchmission.common.domain.DataError
import com.challenge.selaunchmission.common.domain.Result
import com.challenge.selaunchmission.domain.models.Launch
import com.challenge.selaunchmission.domain.repository.LaunchRepository
import javax.inject.Inject

interface GetLaunchInfoUseCase {
    suspend fun execute(launchId: String): Result<Launch, DataError>
}

class GetLaunchInfoUseCaseImpl @Inject constructor(
    private val launchRepository: LaunchRepository,
) : GetLaunchInfoUseCase {

    override suspend fun execute(launchId: String): Result<Launch, DataError> {
        return launchRepository.getLaunchInfo(launchId)
    }
}
