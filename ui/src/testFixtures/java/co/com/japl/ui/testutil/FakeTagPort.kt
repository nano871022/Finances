package co.com.japl.ui.testutil

import co.com.japl.finances.iports.dtos.TagDTO
import co.com.japl.finances.iports.inbounds.creditcard.ITagPort
import java.time.LocalDate

class FakeTagPort(
    private val store: MutableList<TagDTO> = mutableListOf()
) : ITagPort {

    override fun getAll(): List<TagDTO> = store.toList()

    override fun get(codeBought: Int): TagDTO? = store.firstOrNull { it.id == codeBought }

    override fun create(dto: TagDTO): Int {
        val id = if (dto.id > 0) dto.id else (store.maxOfOrNull { it.id } ?: 0) + 1
        store.add(dto.copy(id = id))
        return id
    }

    override fun delete(codeTag: Int): Boolean = store.removeIf { it.id == codeTag }

    override fun createOrUpdate(codeTag: Int, codeBought: Int): Int {
        val index = store.indexOfFirst { it.id == codeTag }
        if (index >= 0) {
            val existing = store[index]
            store[index] = existing.copy(active = true)
            return codeTag
        }
        val dto = TagDTO(
            id = codeTag,
            create = LocalDate.now(),
            name = "tag-$codeTag",
            active = true
        )
        store.add(dto)
        return codeTag
    }
}
