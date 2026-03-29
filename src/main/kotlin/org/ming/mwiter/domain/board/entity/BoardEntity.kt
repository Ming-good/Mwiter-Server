package org.ming.mwiter.domain.board.entity

import com.pgvector.PGvector
import jakarta.persistence.*
import org.hibernate.annotations.ColumnTransformer
import org.jsoup.Jsoup
import org.ming.mwiter.domain.tag.entity.TagEntity

@Entity
@Table(name = "board_tb")
@SequenceGenerator(name = "board_tb_seq", sequenceName = "board_tb_seq")
class BoardEntity(
    title: String,
    description: String,
    @Column(length = 2048)
    val originallink: String,

    @Column(length = 2048)
    val thumbnaillink: String? = null,

    @Column(columnDefinition = "vector(768)")
    @ColumnTransformer(write = "?::vector")
    var boardVector: PGvector? = null,

    @Column(columnDefinition = "vector(768)")
    @ColumnTransformer(write = "?::vector")
    var hashTagVector: PGvector? = null,
    val hashTags:String?=null,
    val regDt:String?=null,
    val updDt:String?=null,

    @ManyToOne
    @JoinColumn(name = "tagNo")
    val tagEntity: TagEntity?=null
) {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "board_tb_seq")
    val boardNo: Long? = null

    var title:String = cleanText(title)
        set(value) {
            field = cleanText(value)
        }
    @Column(columnDefinition = "TEXT")
    var description:String = cleanText(description)
        set(value) {
            field = cleanText(value)
        }

    private fun cleanText(text:String):String = Jsoup.parse(text).text()
}