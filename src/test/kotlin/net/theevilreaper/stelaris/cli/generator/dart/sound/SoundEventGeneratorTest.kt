package net.theevilreaper.stelaris.cli.generator.dart.sound

import net.minestom.server.sound.SoundEvent
import net.theevilreaper.stelaris.cli.generator.GenerationTestBase
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class SoundEventGeneratorTest : GenerationTestBase() {

    @Test
    fun `every sound event is generated`() {
        SoundEventGenerator().generate(generationPath)

        val generated = generationPath.resolve("sound").toFile().listFiles()!!.joinToString("\n") { it.readText() }
        val missing = SoundEvent.values()
            .map { it.key().asString() }
            .filterNot { generated.contains("'$it'") }

        assertEquals(emptyList<String>(), missing, "Sound events missing from the generated code")
    }

    @Test
    fun `sound types with an underscore get a camel case class name`() {
        SoundEventGenerator().generate(generationPath)

        val musicDisc = generationPath.resolve("sound").resolve("music_disc_sound.dart").toFile()
        assertTrue(musicDisc.exists(), "Expected music_disc_sound.dart to be generated")
        assertTrue(musicDisc.readText().contains("enum MusicDiscSound implements Keyed"))
    }
}
