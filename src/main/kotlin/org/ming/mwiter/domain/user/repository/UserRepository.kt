package org.ming.mwiter.domain.user.repository

import org.ming.mwiter.domain.user.entity.UserEntity
import org.springframework.data.jpa.repository.JpaRepository

interface UserRepository: JpaRepository<UserEntity, Long> {
    fun findByUserId(userId: String): UserEntity?
}