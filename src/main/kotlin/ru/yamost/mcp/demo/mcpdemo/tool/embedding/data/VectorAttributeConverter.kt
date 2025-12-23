package ru.yamost.mcp.demo.mcpdemo.tool.embedding.data

import com.pgvector.PGvector
import jakarta.persistence.AttributeConverter
import jakarta.persistence.Converter
import org.postgresql.util.PGobject

@Converter
class VectorAttributeConverter : AttributeConverter<PGvector, PGobject> {

    override fun convertToDatabaseColumn(attribute: PGvector): PGobject {
        val pgObject = PGobject()
        pgObject.type = "vector"
        pgObject.value = attribute.toString()
        return pgObject
    }

    override fun convertToEntityAttribute(dbData: PGobject): PGvector {
        return PGvector(dbData.value)
    }
}
