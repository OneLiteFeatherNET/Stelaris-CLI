package net.theevilreaper.stelaris.cli.generator.dart.enchantment

import com.google.auto.service.AutoService
import net.minestom.server.MinecraftServer
import net.minestom.server.item.Material
import net.minestom.server.item.enchant.Enchantment
import net.minestom.server.registry.HolderSet
import net.minestom.server.registry.Registry
import net.theevilreaper.stelaris.cli.generator.BaseGenerator
import net.theevilreaper.stelaris.cli.generator.CodeGenerator
import net.theevilreaper.stelaris.cli.generator.Generator
import net.theevilreaper.stelaris.cli.generator.dart.util.DartSource
import net.theevilreaper.stelaris.cli.generator.dart.util.writeGenerated
import java.nio.file.Path

/**
 * Generates the data of every enchantment: which items support it and which enchantments it excludes.
 *
 * The [EnchantmentData] class itself lives in `lib/src/api/enchantment_data.dart` of the data repository,
 * only the table is generated.
 *
 * With this table the UI can offer exactly the enchantments that fit a material and reject incompatible
 * combinations, without maintaining its own lists.
 * @since 1.0.0
 */
@AutoService(Generator::class)
@CodeGenerator(name = "EnchantmentDataGenerator")
class EnchantmentDataGenerator : BaseGenerator(
    className = "EnchantmentData",
    packageName = "enchantment",
) {

    override fun generate(outputPath: Path) {
        val folder = checkPackageFolder(outputPath, packageName)
        val registry = MinecraftServer.getEnchantmentRegistry()
        val enchantments = registry.keys()
            .map { it.key().asString() to requireNotNull(registry.get(it)) }
            .sortedBy { it.first }
        writeGenerated(folder, "enchantment_data", source(enchantments))
    }

    private fun source(enchantments: List<Pair<String, Enchantment>>): String = buildString {
        appendLine("import '../../api/enchantment_data.dart';")
        appendLine()
        appendLine("/// The data of every enchantment, keyed by the enchantment key.")
        appendLine("const Map<String, $className> enchantmentData = {")
        enchantments.forEach { (key, enchantment) -> appendLine("  ${DartSource.string(key)}: ${data(key, enchantment)},") }
        appendLine("};")
    }

    private fun data(key: String, enchantment: Enchantment): String {
        val supportedItems = enchantment.supportedItems().keys(Material.staticRegistry()).sorted()
        val exclusiveWith = enchantment.exclusiveSet().keys(MinecraftServer.getEnchantmentRegistry())
            .filter { it != key }
            .sorted()
        val slots = enchantment.slots().map { it.nbtName() }
        return "$className(${DartSource.string(key)}, " +
            "maxLevel: ${enchantment.maxLevel()}, " +
            "supportedItems: {${supportedItems.joinToString(", ", transform = DartSource::string)}}, " +
            "exclusiveWith: {${exclusiveWith.joinToString(", ", transform = DartSource::string)}}, " +
            "slots: [${slots.joinToString(", ", transform = DartSource::string)}])"
    }

    /**
     * Resolves the [HolderSet] in the given [registry] and returns the keys of its members.
     * Direct values without a registry key are skipped.
     */
    private fun <T : Any> HolderSet<T>.keys(registry: Registry<T>): List<String> =
        resolve(registry)?.mapNotNull { it.asKey()?.key()?.asString() } ?: emptyList()
}
