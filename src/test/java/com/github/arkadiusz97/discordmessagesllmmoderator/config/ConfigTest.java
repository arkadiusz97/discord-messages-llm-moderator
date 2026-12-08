package com.github.arkadiusz97.discordmessagesllmmoderator.config;

import com.fasterxml.jackson.databind.exc.ValueInstantiationException;
import discord4j.common.JacksonResources;
import discord4j.discordjson.json.ChannelData;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class ConfigTest {

    private static final String CHANNEL_WITH_NULL_IDS =
            "{\"id\":\"1\",\"type\":0,\"name\":\"general\",\"owner_id\":null,\"guild_id\":null}";

    @Test
    public void shouldDeserializeChannelWithNullNonOptionalIds() {
        var mapper = new Config().discordJacksonResources().getObjectMapper();

        var channel = assertDoesNotThrow(() -> mapper.readValue(CHANNEL_WITH_NULL_IDS, ChannelData.class));

        assertEquals("general", channel.name().get());
        assertTrue(channel.ownerId().isAbsent());
        assertTrue(channel.guildId().isAbsent());
    }

    @Test
    public void defaultJacksonResourcesShouldFailOnChannelWithNullNonOptionalIds() {
        var mapper = JacksonResources.create().getObjectMapper();

        assertThrows(ValueInstantiationException.class,
                () -> mapper.readValue(CHANNEL_WITH_NULL_IDS, ChannelData.class));
    }

}
