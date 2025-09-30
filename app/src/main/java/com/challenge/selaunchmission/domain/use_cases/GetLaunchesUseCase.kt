package com.challenge.selaunchmission.domain.use_cases

import com.challenge.selaunchmission.common.domain.DataError
import com.challenge.selaunchmission.common.domain.Result
import com.challenge.selaunchmission.domain.models.LaunchResult
import com.challenge.selaunchmission.domain.repository.LaunchRepository
import javax.inject.Inject

interface GetLaunchesUseCase {
    suspend fun execute(pageSize: Int, after: String?): Result<LaunchResult, DataError>
}

class GetLaunchesUseCaseImpl @Inject constructor(
    private val launchRepository: LaunchRepository,
) : GetLaunchesUseCase {

    override suspend fun execute(pageSize: Int, after: String?): Result<LaunchResult, DataError> =
        launchRepository.getLaunches(pageSize, after)
}
