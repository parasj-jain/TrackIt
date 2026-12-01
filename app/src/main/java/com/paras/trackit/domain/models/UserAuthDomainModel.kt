package com.paras.trackit.domain.models

data class UserAuthDomainModel(
    val id: String,
    val name: String,
    val email: String,
    val toastMessage: String
)