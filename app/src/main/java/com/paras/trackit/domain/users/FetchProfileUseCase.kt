package com.paras.trackit.domain.users

import com.paras.trackit.core.network.Resource
import com.paras.trackit.domain.models.UserDomainModel
import com.paras.trackit.domain.repositories.UserRepository
import javax.inject.Inject

class FetchProfileUseCase @Inject constructor(
    private val userRepository: UserRepository
) {

    suspend operator fun invoke(): Resource<UserDomainModel> {
        return userRepository.getProfile()
    }
}