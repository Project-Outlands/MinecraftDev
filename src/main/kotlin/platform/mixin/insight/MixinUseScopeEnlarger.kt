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

package com.demonwav.mcdev.platform.mixin.insight

import com.demonwav.mcdev.platform.mixin.config.MixinConfigFileType
import com.demonwav.mcdev.platform.mixin.util.isMixin
import com.intellij.openapi.application.ReadAction
import com.intellij.psi.PsiClass
import com.intellij.psi.PsiElement
import com.intellij.psi.search.FileTypeIndex
import com.intellij.psi.search.GlobalSearchScope
import com.intellij.psi.search.SearchScope
import com.intellij.psi.search.UseScopeEnlarger
import java.util.concurrent.Callable

// Nested Mixin classes are usually private, which limits their use scope to the containing
// class. References from Mixin config files would never be found for them, e.g. by Find Usages.
class MixinUseScopeEnlarger : UseScopeEnlarger() {

    override fun getAdditionalUseScope(element: PsiElement): SearchScope? {
        if (element !is PsiClass || !element.isMixin) {
            return null
        }

        val project = element.project
        return GlobalSearchScope.filesScope(project) {
            ReadAction.nonBlocking(
                Callable {
                    val projectScope = GlobalSearchScope.projectScope(project)
                    mixinConfigFileTypes.flatMap { FileTypeIndex.getFiles(it, projectScope) }
                }
            ).executeSynchronously()
        }
    }

    private companion object {
        val mixinConfigFileTypes = listOf(MixinConfigFileType.Json, MixinConfigFileType.Json5)
    }
}
