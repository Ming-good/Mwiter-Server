package org.ming.mwiter.domain.tag.service

import kotlinx.coroutines.coroutineScope
import org.ming.mwiter.domain.tag.entity.TagEntity
import org.ming.mwiter.domain.tag.repository.TagRepository
import org.springframework.stereotype.Service

@Service
class TagService (
    val tagRepository: TagRepository
){

    fun selectTagList():List<TagEntity> = tagRepository.findAll();

 suspend fun saveInitTagList():Long = coroutineScope {
        val tagNames = listOf("TECH", "ECONOMY", "POLITICS", "SOCIETY", "LIFESTYLE", "CAREER", "CULTURE", "SPORTS")

        val defferedList = tagNames.map { name ->
            TagEntity(
                tagType = "M",
                tagNm = name,
            )
        }
        tagRepository.saveAll(defferedList)
        defferedList.size.toLong()
    }
}