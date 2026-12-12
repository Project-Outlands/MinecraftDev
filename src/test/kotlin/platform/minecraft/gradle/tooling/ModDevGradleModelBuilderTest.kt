/*
 * Minecraft Development for IntelliJ
 *
 * https://mcdev.io/
 *
 * Copyright (C) 2026 minecraft-dev
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Lesser General Public License as published
 * by the Free Software Foundation, version 3.0 only.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU Lesser General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */

package com.demonwav.mcdev.platform.minecraft.gradle.tooling

import com.demonwav.mcdev.platform.minecraft.gradle.tooling.moddevlegacy.ModDevLegacyModelBuilderImpl
import com.demonwav.mcdev.platform.minecraft.gradle.tooling.neomoddev.NeoModDevGradleModelBuilderImpl
import java.util.ServiceLoader
import org.jetbrains.plugins.gradle.tooling.ModelBuilderService
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Test

class ModDevGradleModelBuilderTest {

    @Test
    fun `each ModDevGradle model is served by its own registered builder`() {
        val builders = ServiceLoader.load(ModelBuilderService::class.java, javaClass.classLoader).stream()
            .filter { it.type().name.startsWith("com.demonwav.mcdev.") }
            .map { it.get() }
            .toList()

        val nmd = builders.single { it.canBuild(MinecraftModelNMD::class.java.name) }
        val mdg = builders.single { it.canBuild(MinecraftModelMDG::class.java.name) }

        assertEquals(NeoModDevGradleModelBuilderImpl::class.java, nmd.javaClass)
        assertEquals(ModDevLegacyModelBuilderImpl::class.java, mdg.javaClass)
        assertFalse(nmd.canBuild(MinecraftModelMDG::class.java.name))
        assertFalse(mdg.canBuild(MinecraftModelNMD::class.java.name))
    }
}
