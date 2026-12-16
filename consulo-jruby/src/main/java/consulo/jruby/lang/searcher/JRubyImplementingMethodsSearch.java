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
package consulo.jruby.lang.searcher;

import com.intellij.java.language.psi.PsiMethod;
import consulo.application.ReadAction;
import consulo.application.util.query.QueryExecutor;
import consulo.language.psi.PsiElement;
import consulo.language.psi.scope.GlobalSearchScope;
import consulo.language.psi.search.PsiSearchHelper;
import consulo.language.psi.search.UsageSearchContext;

import java.util.function.Predicate;

/**
 * @author oleg
 * @since 2008-03-17
 */
public class JRubyImplementingMethodsSearch implements QueryExecutor<PsiElement, PsiElement> {
    @Override
    public boolean execute(PsiElement sourceElement, Predicate<? super PsiElement> consumer) {
        if (sourceElement instanceof PsiMethod method) {
            String name = ReadAction.compute(method::getName);

            JRubyImplementingMethodsProcessor processor = new JRubyImplementingMethodsProcessor(method, name, consumer);
            GlobalSearchScope scope = GlobalSearchScope.allScope(sourceElement.getProject());
            return PsiSearchHelper.SERVICE.getInstance(method.getProject())
                .processElementsWithWord(processor, scope, name, UsageSearchContext.IN_CODE, true);
        }
        return true;
    }
}