package org.ming.mwiter.api.common.util

import com.pgvector.PGvector
import jakarta.persistence.AttributeConverter
import jakarta.persistence.Converter

@Converter(autoApply = true)
class PGvectorConverter : AttributeConverter<PGvector, String> {
    override fun convertToDatabaseColumn(attribute: PGvector?): String? {
        return attribute?.toString()
    }

    override fun convertToEntityAttribute(dbData: String?): PGvector? {
        return dbData?.let { PGvector(it) }
    }
}