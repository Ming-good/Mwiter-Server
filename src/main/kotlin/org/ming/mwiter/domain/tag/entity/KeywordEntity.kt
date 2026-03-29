package org.ming.mwiter.domain.tag.entity

import com.pgvector.PGvector
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Index
import jakarta.persistence.JoinColumn
import jakarta.persistence.ManyToOne
import jakarta.persistence.SequenceGenerator
import jakarta.persistence.Table
import org.hibernate.annotations.ColumnTransformer

@Entity
@Table(name="keyword_tb")
@SequenceGenerator(name = "keyword_tb_seq", sequenceName = "keyword_tb_seq")
class KeywordEntity(
    val keyword:String?=null,
    @Column(columnDefinition = "vector(768)")
    @ColumnTransformer(write = "?::vector")
    var keywordVector: PGvector?=null,

    val regDt:String?=null,
    val updDt:String?=null,

    @ManyToOne
    @JoinColumn(name = "tagNo")
    val tagEntity: TagEntity?=null
) {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "keyword_tb_seq")
    var keyNo:Long?=null
}