package org.ming.mwiter.domain.user.service

import com.pgvector.PGvector
import jakarta.transaction.Transactional
import org.ming.mwiter.api.common.util.log
import org.ming.mwiter.domain.tag.service.KeywordService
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
        var userEntity = userRepository.findByIdOrNull(2)

        if (userEntity == null) {
            userEntity = UserEntity(
                name="이민규",
                userId="read1516"
            )

            userRepository.save(userEntity)
        }


        val dailyKeywordVector = keywordService.selectDailyKeywordVector(createUserTagDto.tagNoList)
        userEntity.preferenceVector = dailyKeywordVector.let(::PGvector)
    }

    fun selectUserInfo(userNo:Long): UserEntity? = userRepository.findByIdOrNull(userNo)
}