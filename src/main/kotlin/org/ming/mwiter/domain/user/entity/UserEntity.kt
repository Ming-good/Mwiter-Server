package org.ming.mwiter.domain.user.entity

import com.pgvector.PGvector
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import org.hibernate.annotations.ColumnTransformer

@Entity
@Table(name = "user_tb")
class UserEntity (
    val userId:String,
    val name:String,
    val password:String?=null,
    val jwtVer:Int?=null,
    val regDt:String?=null,
    val updDt:String?=null,

    @Column(columnDefinition = "vector(768)")
    @ColumnTransformer(write = "?::vector")
    var preferenceVector: PGvector? = null
) {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val userNo:Long? = null


}