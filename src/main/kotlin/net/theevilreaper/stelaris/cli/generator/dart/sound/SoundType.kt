package net.theevilreaper.stelaris.cli.generator.dart.sound

/**
 * The [SoundType] enum is a group representing different categories of sounds in the game.
 * A sound event belongs to the type named by the first segment of its key, e.g. `block.stone.break` to [BLOCK].
 * Sound events whose first segment has no type of its own are collected in [MISC], so no sound is lost.
 *
 * **This enum doesn't reflect the actual sound categories from the game with 100% accuracy.**
 *
 * @property type The string representation of the sound type.
 * @author theEvilReaper
 * @version 1.0.0
 * @since 1.0.0
 */
enum class SoundType(val type: String) {

    BLOCK("block"),
    ENTITY("entity"),
    MUSIC("music"),
    MUSIC_DISC("music_disc"),
    ITEM("item"),
    AMBIENT("ambient"),
    UI("ui"),
    EVENT("event"),
    WEATHER("weather"),
    MISC("misc")
    ;

    companion object {

        /**
         * Finds the [SoundType] for the first segment of a sound key.
         * @param type the first segment of the sound key
         * @return the [SoundType] corresponding to the type string, or [MISC] if no other type matches
         */
        @JvmStatic
        fun fromType(type: String): SoundType {
            return entries.find { it != MISC && it.type == type } ?: MISC
        }
    }
}
