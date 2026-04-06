package org.ming.mwiter.domain.user.entity

import jakarta.persistence.*
import org.ming.mwiter.domain.board.entity.BoardEntity

@Entity
@Table(name="user_like_tb")
class UserLikeEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val logNo:Long,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "userNo")
    val userEntity: UserEntity,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "boardNo")
    val boardEntity: BoardEntity
) {
}