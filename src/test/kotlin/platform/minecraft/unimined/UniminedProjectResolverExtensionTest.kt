/*
 * Minecraft Development for IntelliJ
 *
 * https://mcdev.io/
 *
 * Copyright (C) 2026 minecraft-dev
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Lesser General Public License as published
 * by the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU Lesser General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */

package com.demonwav.mcdev.platform.minecraft.unimined

import com.demonwav.mcdev.platform.minecraft.MinecraftModuleSettings.AccessTransformerNamespace
import com.demonwav.mcdev.platform.minecraft.gradle.tooling.MappingsFormat
import com.demonwav.mcdev.platform.minecraft.gradle.tooling.unimined.UniminedModel
import com.demonwav.mcdev.platform.minecraft.srg.SrgType
import java.io.File
import java.nio.file.Files
import java.nio.file.Path
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir

class UniminedProjectResolverExtensionTest {

    @TempDir
    lateinit var tempDir: Path

    @Test
    fun `Outlands uses TSRG mappings and named access transformers`() {
        val mappingFile = tempDir.resolve("mcdev-named2srg.tsrg")
        Files.writeString(
            mappingFile,
            "net/minecraft/Test net/minecraft/Test\n\tnamedField field_1_value\n",
        )
        val entry = object : UniminedModel.SourceSetEntry {
            override fun getSourceSetName() = "main"
            override fun getMinecraftVersion() = "1.12.2"
            override fun isFabricLike() = false
            override fun getTinyMappingsFile(): File? = null
            override fun getSrgMappingFile() = mappingFile.toFile()
            override fun getMappingsType() = MappingsFormat.TSRG
            override fun getAccessTransformers() = emptyList<File>()
        }

        val state = UniminedProjectResolverExtension.createState(entry)

        assertEquals(SrgType.TSRG, state.srgType)
        assertEquals(AccessTransformerNamespace.NAMED, state.accessTransformerNamespace)
        assertEquals(mappingFile.toAbsolutePath().toString(), state.mappingFile)
    }
}
