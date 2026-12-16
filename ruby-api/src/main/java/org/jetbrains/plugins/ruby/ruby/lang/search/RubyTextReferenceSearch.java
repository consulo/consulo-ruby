/*
 * Copyright 2000-2008 JetBrains s.r.o.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package org.jetbrains.plugins.ruby.ruby.lang.search;

import consulo.annotation.component.ExtensionImpl;
import consulo.application.ReadAction;
import consulo.language.psi.PsiElement;
import consulo.language.psi.PsiNamedElement;
import consulo.language.psi.PsiReference;
import consulo.language.psi.search.PsiSearchHelper;
import consulo.language.psi.search.ReferencesSearch;
import consulo.language.psi.search.ReferencesSearchQueryExecutor;
import consulo.language.psi.search.UsageSearchContext;
import jakarta.annotation.Nonnull;
import org.jetbrains.plugins.ruby.ruby.lang.psi.RPsiElement;
import org.jetbrains.plugins.ruby.ruby.lang.psi.variables.RIdentifier;

import java.util.function.Predicate;

/**
 * @author oleg
 * @since 2007-12-03
 */
@ExtensionImpl
public class RubyTextReferenceSearch implements ReferencesSearchQueryExecutor {
    @Override
    public boolean execute(@Nonnull ReferencesSearch.SearchParameters params, @Nonnull Predicate<? super PsiReference> consumer) {
        PsiElement element2Search = params.getElementToSearch();
        if (element2Search instanceof PsiNamedElement namedElem && namedElem instanceof RPsiElement) {
            String name = ReadAction.compute(namedElem::getName);
            // we don`t search elements with null name
            if (name == null) {
                return false;
            }
            // we don`t search local variables
            if (element2Search instanceof RIdentifier rIdentifier) {
                if (rIdentifier.isParameter() || rIdentifier.isLocalVariable()) {
                    return true;
                }
            }
            RubyOccurenceProcessor processor = new RubyOccurenceProcessor(element2Search, name, consumer);
            short searchContext = UsageSearchContext.IN_CODE;
            return PsiSearchHelper.SERVICE.getInstance(element2Search.getProject())
                .processElementsWithWord(processor, params.getEffectiveSearchScope(), name, searchContext, true);
        }
        return true;
    }
}
