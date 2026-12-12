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
package org.jetbrains.plugins.ruby.ruby.gotoByName;

import consulo.annotation.component.ExtensionImpl;
import consulo.content.scope.SearchScope;
import consulo.ide.navigation.GotoClassOrTypeContributor;
import consulo.language.psi.scope.GlobalSearchScope;
import consulo.language.psi.search.FindSymbolParameters;
import consulo.language.psi.stub.IdFilter;
import consulo.language.psi.stub.StubIndex;
import consulo.navigation.NavigationItem;
import consulo.project.Project;
import consulo.project.content.scope.ProjectAwareSearchScope;
import org.jetbrains.plugins.ruby.ruby.lang.psi.RPsiElement;
import org.jetbrains.plugins.ruby.ruby.lang.psi.stubs.index.RubyClassNameIndex;
import org.jetbrains.plugins.ruby.ruby.lang.psi.stubs.index.RubyModuleNameIndex;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Predicate;

/**
 * @author Roman Chernyatchik
 * @author oleg
 * @since 2006-10-29
 */
@ExtensionImpl
public class RubyClassAndModuleContributor extends RubyBaseContributor implements GotoClassOrTypeContributor {
    @Override
    public void processNames(Predicate<String> processor, SearchScope searchScope, IdFilter idFilter) {
        ProjectAwareSearchScope projectScope = (ProjectAwareSearchScope) searchScope;
        StubIndex.getInstance().processAllKeys(RubyClassNameIndex.KEY, processor, projectScope, idFilter);
        StubIndex.getInstance().processAllKeys(RubyModuleNameIndex.KEY, processor, projectScope, idFilter);
    }

    @Override
    public void processElementsWithName(String name, Predicate<NavigationItem> processor, FindSymbolParameters findSymbolParameters) {
        NavigationItem[] itemsByName = getItemsByName(
            name,
            findSymbolParameters.getCompletePattern(),
            findSymbolParameters.getProject(),
            findSymbolParameters.isSearchInLibraries()
        );

        for (NavigationItem navigationItem : itemsByName) {
            if (!processor.test(navigationItem)) {
                break;
            }
        }
    }

    @Override
    public String[] getNames(Project project, boolean includeNonProjectItems) {
        Set<String> names = new LinkedHashSet<>();
        names.addAll(RubyClassNameIndex.allKeys(project));
        names.addAll(RubyModuleNameIndex.allKeys(project));
        return names.toArray(String[]::new);
    }

    @Override
    public NavigationItem[] getItemsByName(String name, String pattern, Project project, boolean includeNonProjectItems) {
        GlobalSearchScope scope = includeNonProjectItems ? GlobalSearchScope.allScope(project) : GlobalSearchScope.projectScope(project);
        List<RPsiElement> elements = new ArrayList<>();
        elements.addAll(RubyClassNameIndex.find(name, project, scope));
        elements.addAll(RubyModuleNameIndex.find(name, project, scope));
        return getItems(elements, project).toArray(NavigationItem[]::new);
    }
}
