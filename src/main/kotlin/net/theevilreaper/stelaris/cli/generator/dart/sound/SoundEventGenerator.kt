package net.theevilreaper.stelaris.cli.generator.dart.sound

import com.google.auto.service.AutoService
import net.kyori.adventure.key.Key
import net.minestom.server.sound.SoundEvent
import net.theevilreaper.dartpoet.DartFile
import net.theevilreaper.dartpoet.DartFileBuilder
import net.theevilreaper.dartpoet.DartModifier
import net.theevilreaper.dartpoet.clazz.ClassSpec
import net.theevilreaper.dartpoet.constructor.ConstructorSpec
import net.theevilreaper.dartpoet.enum.EnumEntrySpec
import net.theevilreaper.dartpoet.enum.parameter.EnumParameterSpec
import net.theevilreaper.dartpoet.parameter.ParameterSpec
import net.theevilreaper.dartpoet.property.PropertySpec
import net.theevilreaper.stelaris.cli.generator.BaseGenerator
import net.theevilreaper.stelaris.cli.generator.CodeGenerator
import net.theevilreaper.stelaris.cli.generator.Generator
import net.theevilreaper.stelaris.cli.generator.dart.util.OVERRIDE
import net.theevilreaper.stelaris.cli.generator.dart.util.keyed
import net.theevilreaper.stelaris.cli.generator.dart.util.keyedLookup
import net.theevilreaper.stelaris.cli.generator.dart.util.writeGenerated
import net.theevilreaper.stelaris.cli.util.StringHelper
import java.nio.file.Path

@AutoService(Generator::class)
@CodeGenerator(name = "SoundEventGenerator")
class SoundEventGenerator : BaseGenerator(
    className = "SoundEvent",
    packageName = "sound",
) {

    override fun generate(outputPath: Path) {
        val folder = checkPackageFolder(outputPath, packageName)
        val soundEntries = SoundEvent.values()
        val mappedEntries = SoundHelper.mapSoundEvents(soundEntries)

        val enumFiles = mutableListOf<DartFileBuilder>()
        mappedEntries.forEach { (key, value) ->
            val className = "${StringHelper.toLowerCamelCase(key.type).replaceFirstChar { it.uppercase() }}Sound"
            val fileName = "${key.type}_sound"

            val sortedSounds = value.sortedBy { it.key().asString() }
            val duplicates = sortedSounds.groupBy { SoundHelper.enumName(it.key()) }.filterValues { it.size > 1 }
            check(duplicates.isEmpty()) {
                "Sound events share an enum name in $className: " +
                    duplicates.entries.joinToString { (name, sounds) -> "$name <- ${sounds.map { it.key().asString() }}" }
            }
            val enumEntries = sortedSounds.map { buildEnumEntry(it.key()) }

            val enumClass = ClassSpec.enumClass(className)
                .keyed(className)
                .apply {
                    enumEntries.forEach { enumProperty(it) }
                }
                .property(
                    PropertySpec.builder("displayName", String::class).modifier(DartModifier.FINAL).annotation(OVERRIDE).build()
                )
                .property(
                    PropertySpec.builder("key", String::class).modifier(DartModifier.FINAL).annotation(OVERRIDE).build()
                )
                .constructor(
                    ConstructorSpec.builder(className)
                        .modifier(DartModifier.CONST)
                        .parameter(ParameterSpec.positional("displayName").build())
                        .parameter(ParameterSpec.positional("key").build())
                        .build()
                )
                .build()
            val file = DartFile.builder(fileName)
                .keyedLookup(className)
                .type(enumClass)
            enumFiles.add(file)
        }


        // Write all enum files to the folder
        enumFiles.forEach { it.writeGenerated(folder, baseDir = outputPath.parent) }
    }

    private fun buildEnumEntry(soundKey: Key): EnumEntrySpec {
        val nameParts = SoundHelper.nameSegments(soundKey)
        val displayName = StringHelper.mapDisplayName(
            listOf(nameParts.first(), nameParts.drop(1).joinToString("_")).filter { it.isNotEmpty() }.joinToString(" ")
        )

        return EnumEntrySpec.builder(SoundHelper.enumName(soundKey))
            .parameter(EnumParameterSpec.positional("%C", displayName))
            .parameter(EnumParameterSpec.positional("%C", soundKey.asString()))
            .build()
    }
}
