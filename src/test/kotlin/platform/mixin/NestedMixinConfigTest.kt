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
 * GNU Lesser General Public License for more details.
 *
 * You should have received a copy of the GNU Lesser General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */

package com.demonwav.mcdev.platform.mixin

import com.demonwav.mcdev.framework.EdtInterceptor
import com.demonwav.mcdev.platform.mixin.insight.MixinImplicitUsageProvider
import com.intellij.json.psi.JsonArray
import com.intellij.json.psi.JsonFile
import com.intellij.json.psi.JsonObject
import com.intellij.json.psi.JsonStringLiteral
import com.intellij.psi.JavaPsiFacade
import com.intellij.psi.PsiClass
import com.intellij.psi.search.GlobalSearchScope
import com.intellij.psi.search.searches.ReferencesSearch
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith

@ExtendWith(EdtInterceptor::class)
@DisplayName("Nested Mixin Config Tests")
class NestedMixinConfigTest : BaseMixinTest() {

    private lateinit var jsonFile: JsonFile

    @BeforeEach
    fun setupProject() {
        buildProject {
            dir("test") {
                java(
                    "NestedMixin.java",
                    """
                    package test;

                    import org.spongepowered.asm.mixin.Mixin;

                    @Mixin
                    public class NestedMixin {

                        @Mixin
                        private static class InnerMixin {
                        }
                    }
                    """,
                )
            }
            jsonFile = json(
                "test.mixins.json",
                """
                {
                    "required": true,
                    "package": "test",
                    "mixins": [
                        "NestedMixin",
                        "NestedMixin${'$'}InnerMixin"
                    ]
                }
                """,
            ).toPsiFile()
        }
    }

    private val outerMixin: PsiClass
        get() = JavaPsiFacade.getInstance(project)
            .findClass("test.NestedMixin", GlobalSearchScope.allScope(project))!!

    private val innerMixin: PsiClass
        get() = outerMixin.innerClasses.single { it.name == "InnerMixin" }

    private fun mixinListLiteral(index: Int): JsonStringLiteral {
        val root = jsonFile.topLevelValue as JsonObject
        val mixins = root.findProperty("mixins")!!.value as JsonArray
        return mixins.valueList[index] as JsonStringLiteral
    }

    @Test
    @DisplayName("Mixin config entry with dollar sign resolves to nested class")
    fun nestedMixinConfigReferenceResolves() {
        val literal = mixinListLiteral(1)
        val targets = literal.references.mapNotNull { it.resolve() }
        assertTrue(innerMixin in targets) {
            "Expected ${literal.value} to resolve to $innerMixin, but resolved to $targets"
        }
    }

    @Test
    @DisplayName("Nested mixin is found by reference search")
    fun nestedMixinFoundByReferenceSearch() {
        val references = ReferencesSearch.search(innerMixin).findAll()
        assertTrue(references.any { it.element.containingFile == jsonFile }) {
            "Expected to find a reference to $innerMixin in $jsonFile, but found $references"
        }
    }

    @Test
    @DisplayName("Nested mixin class is an implicit usage")
    fun nestedMixinIsImplicitUsage() {
        assertTrue(MixinImplicitUsageProvider().isImplicitUsage(innerMixin)) {
            "Expected $innerMixin to be an implicit usage"
        }
    }
}
