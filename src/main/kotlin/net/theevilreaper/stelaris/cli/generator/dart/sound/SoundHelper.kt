package net.theevilreaper.stelaris.cli.generator.dart.sound

import net.kyori.adventure.key.Key
import net.minestom.server.sound.SoundEvent
import net.theevilreaper.stelaris.cli.util.StringHelper

/**
 * The [SoundHelper] object provides utility functions for handling sound events in the context of the cli.
 *
 * @version 1.0.0
 * @author theEvilReaper
 * @since 0.1.0
 */
internal object SoundHelper {

    /**
     * Maps a collection of [SoundEvent]s to a map where the keys are [SoundType]s and the values are lists of [SoundEvent]s that belong to that type.
     * @param soundEvents the collection of [SoundEvent]s to map
     * @return a map where the keys are [SoundType]s and the values are lists of [SoundEvent]s
     */
    fun mapSoundEvents(soundEvents: Collection<SoundEvent>): Map<SoundType, List<SoundEvent>> {
        return soundEvents.groupBy { soundTypeOf(it.key()) }
    }

    /**
     * Builds the Dart enum name of a sound event from every segment of its key below the [SoundType], e.g.
     * `entity.goat.screaming.ambient` becomes `goatScreamingAmbient`. Dropping a middle segment would let
     * different sounds collide on one name. Sounds of [SoundType.MISC] keep their first segment as well,
     * as it is not a type of its own, and so do names which would start with a digit (`music_disc.11` becomes
     * `musicDisc11`), as a Dart identifier can't.
     * @param soundKey the key of the sound event
     * @return the enum name in lower camel case
     */
    fun enumName(soundKey: Key): String = StringHelper.toLowerCamelCase(nameSegments(soundKey).joinToString("_"))

    /**
     * Returns the segments of the sound key which make up its name, see [enumName].
     * @param soundKey the key of the sound event
     * @return the name segments
     */
    fun nameSegments(soundKey: Key): List<String> {
        val parts = soundKey.value().split(".")
        val belowType = parts.drop(1)
        val startsWithDigit = belowType.firstOrNull()?.firstOrNull()?.isDigit() == true
        return if (soundTypeOf(soundKey) == SoundType.MISC || startsWithDigit) parts else belowType
    }

    private fun soundTypeOf(soundKey: Key): SoundType = SoundType.fromType(soundKey.value().substringBefore("."))
}
