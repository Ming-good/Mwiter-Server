package org.ming.mwiter.domain.user.service

import com.pgvector.PGvector
import jakarta.transaction.Transactional
import org.ming.mwiter.api.common.util.log
import org.ming.mwiter.domain.tag.service.KeywordService
import org.ming.mwiter.domain.user.dto.UserDto
import org.ming.mwiter.domain.user.dto.UserReq
import org.ming.mwiter.domain.user.entity.UserEntity
import org.ming.mwiter.domain.user.repository.UserRepository
import org.springframework.data.repository.findByIdOrNull
import org.springframework.stereotype.Service

@Service
class UserService(
    private val userRepository: UserRepository,
    private val keywordService: KeywordService
) {
    private val log = log()

    @Transactional
    fun createUserTag(createUserTagDto: UserReq.CreateUserTags) {
        var userEntity = userRepository.findByIdOrNull(createUserTagDto.userNo)

        val dailyKeywordVector = keywordService.selectDailyKeywordVector(createUserTagDto.tagNoList)
        userEntity?.preferenceVector = dailyKeywordVector.let(::PGvector)
    }

    fun selectUserInfoByUserNo(userNo:Long): UserEntity? = userRepository.findByIdOrNull(userNo)
    fun selectUserInfoByUserId(userId:String): UserEntity? = userRepository.findByUserId(userId)

    @Transactional
    fun userOAuthJoin(userId:String, name:String, email:String): UserDto {
        val user = userRepository.findByUserId(userId)
            ?.apply {
                this.updateUserInfo(email, name)
            }
            ?:userRepository.save(UserEntity(userId=userId,name=name, email=email))

        return UserDto(userId=user.userId, name=name, email=email);
    }

}