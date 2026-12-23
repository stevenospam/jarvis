package com.jarvis.assistant

import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/**
 * A "chat only" model is a server-side agent (for example Hermes Agent's OpenAI-compatible API server): it runs its
 * own tools on its own host and answers in prose. Jarvis must then send plain chat, never its phone-control tool loop
 * or a screen dump, and treat the prose as the final answer.
 */
@RunWith(RobolectricTestRunner::class)
class ChatOnlyProfileTest {

    private fun saved(chatOnly: Boolean? = null) = JSONObject()
        .put("id", "h").put("name", "Hermes").put("provider", "custom")
        .put("base", "https://example.ts.net:8642/v1").put("key", "k")
        .put("model", "Hermes Agent").put("effort", "medium")
        .also { if (chatOnly != null) it.put("chatOnly", chatOnly) }

    @Test
    fun aChatOnlyModelKeepsItsFlagThroughSaveAndLoad() {
        val profile = ModelProfile.fromJson(saved(chatOnly = true))
        assertTrue(profile.chatOnly)
        assertTrue(profile.toConfig().chatOnly)
        assertTrue(ModelProfile.fromJson(profile.toJson()).chatOnly)
    }

    @Test
    fun aModelSavedBeforeTheFlagExistedIsNotChatOnly() {
        assertFalse(ModelProfile.fromJson(saved()).chatOnly)
        assertFalse(ModelProfile.fromJson(saved(chatOnly = false)).toConfig().chatOnly)
    }

    @Test
    fun aProfileCarriesNoSessionHeaderUntilTheServiceAssignsOne() {
        // The header is per conversation, never persisted with the profile.
        assertNull(ModelProfile.fromJson(saved(chatOnly = true)).toConfig().sessionHeader)
    }
}
