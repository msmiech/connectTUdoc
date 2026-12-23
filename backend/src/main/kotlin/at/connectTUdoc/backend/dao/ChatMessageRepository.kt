package at.connectTUdoc.backend.dao

import at.connectTUdoc.backend.model.ChatMessage
import at.connectTUdoc.backend.model.ChatThread
import jakarta.transaction.Transactional
import org.springframework.data.jpa.repository.JpaRepository

interface ChatMessageRepository : JpaRepository<ChatMessage, Long> {

    @Transactional
    fun findAllByChatThreadOrderByCreateDateTimeAsc(chatThread: ChatThread): List<ChatMessage>
}
