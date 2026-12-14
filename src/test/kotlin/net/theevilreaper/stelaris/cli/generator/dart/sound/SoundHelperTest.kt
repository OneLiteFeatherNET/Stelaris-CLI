package net.theevilreaper.stelaris.cli.generator.dart.sound

import net.kyori.adventure.key.Key
import net.minestom.server.sound.SoundEvent
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource

class SoundHelperTest {

    @Test
    fun `every sound event is mapped to a sound type`() {
        val soundEvents = SoundEvent.values()
        val mapped = SoundHelper.mapSoundEvents(soundEvents)

        assertEquals(soundEvents.size, mapped.values.sumOf { it.size }, "No sound event may be dropped")
    }

    @ParameterizedTest
    @CsvSource(
        "block, BLOCK",
        "music_disc, MUSIC_DISC",
        "ui, UI",
        "event, EVENT",
        "weather, WEATHER",
        "enchant, MISC",
        "intentionally_empty, MISC",
    )
    fun `sound types are resolved from the key prefix`(prefix: String, expected: SoundType) {
        assertEquals(expected, SoundType.fromType(prefix))
    }

    @ParameterizedTest
    @CsvSource(
        "minecraft:entity.goat.ambient, goatAmbient",
        "minecraft:entity.goat.screaming.ambient, goatScreamingAmbient",
        "minecraft:entity.parrot.imitate.blaze, parrotImitateBlaze",
        "minecraft:ui.button.click, buttonClick",
        "minecraft:enchant.thorns.hit, enchantThornsHit",
        "minecraft:intentionally_empty, intentionallyEmpty",
        "minecraft:music_disc.11, musicDisc11",
        "minecraft:music_disc.blocks, blocks",
    )
    fun `enum names keep every segment of the key below the sound type`(key: String, expected: String) {
        assertEquals(expected, SoundHelper.enumName(Key.key(key)))
    }

    @Test
    fun `enum names are valid dart identifiers`() {
        val invalid = SoundEvent.values().map { SoundHelper.enumName(it.key()) }.filterNot { it.matches(Regex("[a-z][A-Za-z0-9]*")) }
        assertEquals(emptyList<String>(), invalid)
    }

    @Test
    fun `enum names are unique within each sound type`() {
        SoundHelper.mapSoundEvents(SoundEvent.values()).forEach { (type, sounds) ->
            val duplicates = sounds.groupBy<SoundEvent, String> { SoundHelper.enumName(it.key()) }.filterValues { it.size > 1 }
            assertEquals(emptyMap<String, List<SoundEvent>>(), duplicates, "Duplicate enum names in $type")
        }
    }
}
