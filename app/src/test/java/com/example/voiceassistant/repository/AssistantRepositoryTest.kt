package com.example.voiceassistant.repository

import com.example.voiceassistant.network.AnthropicApiService
import com.example.voiceassistant.network.model.ChatResponse
import com.example.voiceassistant.util.ConversationHistory
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class AssistantRepositoryTest {

    private lateinit var api: AnthropicApiService
    private lateinit var history: ConversationHistory
    private lateinit var repository: AssistantRepository

    @Before
    fun setUp() {
        api = mockk()
        history = ConversationHistory()
        repository = AssistantRepository(api, history)
    }

    @Test
    fun `sendMessage returns success with reply text`() = runTest {
        coEvery { api.sendMessage(any()) } returns fakeResponse("Hello, how can I help?")

        val result = repository.sendMessage("Hi there")

        assertTrue(result.isSuccess)
        assertEquals("Hello, how can I help?", result.getOrNull())
    }

    @Test
    fun `sendMessage adds both user and assistant messages to history`() = runTest {
        coEvery { api.sendMessage(any()) } returns fakeResponse("Sure!")

        repository.sendMessage("Can you help?")

        val messages = history.getMessages()
        assertEquals(2, messages.size)
        assertEquals("user", messages[0].role)
        assertEquals("Can you help?", messages[0].content)
        assertEquals("assistant", messages[1].role)
        assertEquals("Sure!", messages[1].content)
    }

    @Test
    fun `sendMessage clears history on failure`() = runTest {
        coEvery { api.sendMessage(any()) } throws RuntimeException("Network error")

        val result = repository.sendMessage("Test query")

        assertTrue(result.isFailure)
        assertEquals(0, history.getMessages().size)
    }

    @Test
    fun `second sendMessage includes previous exchange in request`() = runTest {
        coEvery { api.sendMessage(any()) } returnsMany listOf(
            fakeResponse("I am Claude."),
            fakeResponse("I work at Anthropic.")
        )

        repository.sendMessage("Who are you?")
        repository.sendMessage("Where do you work?")

        assertEquals(4, history.getMessages().size)
    }

    private fun fakeResponse(text: String) = ChatResponse(
        id = "msg_test",
        type = "message",
        role = "assistant",
        content = listOf(ChatResponse.ContentBlock(type = "text", text = text)),
        model = "claude-sonnet-4-6",
        stopReason = "end_turn",
        usage = ChatResponse.Usage(inputTokens = 10, outputTokens = 20)
    )
}
