package at.connectTUdoc.backend.chat.application

import at.connectTUdoc.backend.chat.domain.ChatMessage
import at.connectTUdoc.backend.chat.domain.ChatThread
import jakarta.transaction.Transactional
import org.springframework.data.jpa.repository.JpaRepository

interface ChatMessageRepository : JpaRepository<ChatMessage, Long> {

    @Transactional
    fun findAllByChatThreadOrderByCreateDateTimeAsc(chatThread: ChatThread): List<ChatMessage>
}
