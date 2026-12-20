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

package com.demonwav.mcdev.platform.mixin.config.reference

import com.demonwav.mcdev.platform.mixin.config.MixinConfigFileType
import com.demonwav.mcdev.util.fullQualifiedName
import com.intellij.openapi.application.QueryExecutorBase
import com.intellij.psi.PsiClass
import com.intellij.psi.PsiElement
import com.intellij.psi.PsiReference
import com.intellij.psi.search.FileTypeIndex
import com.intellij.psi.search.GlobalSearchScope
import com.intellij.psi.search.RequestResultProcessor
import com.intellij.psi.search.UsageSearchContext
import com.intellij.psi.search.searches.ReferencesSearch
import com.intellij.util.Processor

// Nested Mixin classes are listed in Mixin configs with a dollar sign, e.g. "Outer$Inner".
// The words index treats the dollar sign as an identifier character, so "Outer$Inner" is
// indexed as a single word and searching for the class name "Inner" never matches.
// Search for the dollar-joined name explicitly so nested Mixin classes are found.
class MixinConfigReferenceSearcher : QueryExecutorBase<PsiReference, ReferencesSearch.SearchParameters>(true) {

    override fun processQuery(
        params: ReferencesSearch.SearchParameters,
        consumer: Processor<in PsiReference>,
    ) {
        val target = params.elementToSearch as? PsiClass ?: return
        if (target.containingClass == null) {
            return
        }
        val searchWord = target.fullQualifiedName?.substringAfterLast('.') ?: return
        if ('$' !in searchWord) {
            return
        }

        val project = params.project
        val projectScope = GlobalSearchScope.projectScope(project)
        val configFiles = mixinConfigFileTypes.flatMap { FileTypeIndex.getFiles(it, projectScope) }
        if (configFiles.isEmpty()) {
            return
        }

        val scope = params.effectiveSearchScope.intersectWith(GlobalSearchScope.filesScope(project, configFiles))
        params.optimizer.searchWord(
            searchWord,
            scope,
            UsageSearchContext.ANY,
            true,
            target,
            object : RequestResultProcessor() {
                override fun processTextOccurrence(
                    element: PsiElement,
                    offsetInElement: Int,
                    consumer: Processor<in PsiReference>,
                ): Boolean {
                    val reference = element.findReferenceAt(offsetInElement) ?: return true
                    if (!reference.isReferenceTo(target)) {
                        return true
                    }
                    return consumer.process(reference)
                }
            },
        )
    }

    private companion object {
        val mixinConfigFileTypes = listOf(MixinConfigFileType.Json, MixinConfigFileType.Json5)
    }
}
