package com.example.voiceassistant.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ConversationHistoryTest {

    @Test
    fun `messages are added in order`() {
        val history = ConversationHistory()
        history.addUserMessage("Hello")
        history.addAssistantMessage("Hi there")

        val messages = history.getMessages()
        assertEquals(2, messages.size)
        assertEquals("user", messages[0].role)
        assertEquals("assistant", messages[1].role)
    }

    @Test
    fun `trim drops oldest messages when maxTurns exceeded`() {
        val history = ConversationHistory(maxTurns = 2)
        repeat(3) { i ->
            history.addUserMessage("User $i")
            history.addAssistantMessage("Assistant $i")
        }

        val messages = history.getMessages()
        assertEquals(4, messages.size)
        assertEquals("User 1", messages[0].content)
    }

    @Test
    fun `clear removes all messages`() {
        val history = ConversationHistory()
        history.addUserMessage("test")
        history.clear()

        assertTrue(history.getMessages().isEmpty())
    }

    @Test
    fun `getMessages returns a defensive copy`() {
        val history = ConversationHistory()
        history.addUserMessage("first")

        val snapshot = history.getMessages()
        history.addUserMessage("second")

        assertEquals(1, snapshot.size)
    }
}
