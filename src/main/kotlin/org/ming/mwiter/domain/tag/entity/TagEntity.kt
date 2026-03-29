package org.ming.mwiter.domain.tag.entity

import jakarta.persistence.*

@Entity
@Table(name = "tag_tb")
@SequenceGenerator(name = "tag_tb_seq", sequenceName = "tag_tb_seq")
class TagEntity (
    var tagType:String,
    var tagNm:String,
    val regDt:String?=null,
    val updDt:String?=null
){
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "tag_tb_seq")
    val tagNo:Long? = null
}