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

package com.demonwav.mcdev.platform.minecraft.gradle.tooling.unimined

import com.demonwav.mcdev.platform.minecraft.srg.SrgType
import com.demonwav.mcdev.util.MemberReference
import java.nio.file.Files
import java.nio.file.Path
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir

class UniminedModelBuilderTest {

    @TempDir
    lateinit var tempDir: Path

    @Test
    fun `Outlands TSRG mappings are normalized from srg to named direction`() {
        val source = tempDir.resolve("srg2mcp.tsrg")
        val target = tempDir.resolve("mcdev-named2srg.tsrg")
        Files.writeString(
            source,
            "net/minecraft/Test a/b/Test\n\tfield_1_value namedField\n\tfunc_1_a (I)V namedMethod\n",
        )

        UniminedModelBuilderImpl.writeSwappedTsrg(source, target)

        assertEquals(
            listOf(
                "a/b/Test net/minecraft/Test",
                "\tnamedField field_1_value",
                "\tnamedMethod (I)V func_1_a",
            ),
            Files.readAllLines(target),
        )
    }

    @Test
    fun `tsrg v1 header is passed through unswapped`() {
        val source = tempDir.resolve("srg2mcp.tsrg")
        val target = tempDir.resolve("mcdev-named2srg.tsrg")
        Files.writeString(
            source,
            "tsrg v1\nnet/minecraft/Test a/b/Test\n\tfield_1_value namedField\n",
        )

        UniminedModelBuilderImpl.writeSwappedTsrg(source, target)

        assertEquals(
            listOf(
                "tsrg v1",
                "a/b/Test net/minecraft/Test",
                "\tnamedField field_1_value",
            ),
            Files.readAllLines(target),
        )
    }

    @Test
    fun `swapped TSRG parses as named to srg mappings`() {
        val source = tempDir.resolve("srg2mcp.tsrg")
        val target = tempDir.resolve("mcdev-named2srg.tsrg")
        Files.writeString(
            source,
            "net/minecraft/Test a/b/Test\n\tfield_1_value namedField\n\tfunc_1_a (I)V namedMethod\n",
        )

        UniminedModelBuilderImpl.writeSwappedTsrg(source, target)

        val mappings = SrgType.TSRG.srgParser.parseSrg(target)
        assertEquals("net.minecraft.Test", mappings.getIntermediaryClass("a.b.Test"))
        assertEquals(
            MemberReference("field_1_value", null, "a.b.Test"),
            mappings.getIntermediaryField(MemberReference("namedField", null, "a.b.Test")),
        )
        assertEquals(
            MemberReference("func_1_a", "(I)V", "a.b.Test"),
            mappings.getIntermediaryMethod(MemberReference("namedMethod", "(I)V", "a.b.Test")),
        )
    }
}
