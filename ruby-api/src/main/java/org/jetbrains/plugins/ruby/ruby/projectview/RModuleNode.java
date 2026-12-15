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

package org.jetbrains.plugins.ruby.ruby.projectview;

import consulo.annotation.access.RequiredReadAction;
import consulo.util.concurrent.coroutine.Coroutine;
import consulo.navigation.NavigationResult;
import consulo.navigation.NavigationRequest;
import consulo.navigation.NavigateOptions;
import org.jetbrains.plugins.ruby.ruby.lang.psi.RFile;

import org.jetbrains.plugins.ruby.ruby.lang.psi.controlStructures.modules.RModule;

import java.util.Collection;
import java.util.Collections;

import consulo.project.ui.view.tree.ProjectViewNode;
import consulo.project.ui.view.tree.ViewSettings;
import consulo.ui.ex.tree.PresentationData;
import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import org.jetbrains.plugins.ruby.rails.RailsIcons;
import org.jetbrains.plugins.ruby.rails.facet.RailsFacetUtil;
import org.jetbrains.plugins.ruby.rails.nameConventions.HelpersConventions;
import org.jetbrains.plugins.ruby.ruby.lang.psi.RStructuralElement;
import org.jetbrains.plugins.ruby.ruby.lang.psi.RVirtualPsiUtil;
import org.jetbrains.plugins.ruby.ruby.lang.psi.RubyPsiUtil;
import org.jetbrains.plugins.ruby.ruby.presentation.RModulePresentationUtil;
import org.jetbrains.plugins.ruby.ruby.presentation.RPresentationConstants;
import consulo.project.ui.view.tree.AbstractTreeNode;
import consulo.module.Module;
import consulo.project.Project;
import consulo.virtualFileSystem.VirtualFile;
import consulo.navigation.Navigatable;
import consulo.ui.image.Image;

/**
 * Created by IntelliJ IDEA.
 *
 * @author: oleg
 * @date: Oct 30, 2007
 */
public class RModuleNode extends ProjectViewNode<RModule>
{
	private final Image myIcon;
	private final VirtualFile myVirtualFile;

	public RModuleNode(@Nonnull final Project project, @Nullable final Module module, @Nonnull final RFile file, @Nonnull final RModule value, final ViewSettings viewSettings)
	{
		super(project, value, viewSettings);
		myVirtualFile = file.getVirtualFile();
		// Rails checks
		if(module != null && RailsFacetUtil.hasRailsSupport(module))
		{
			if(HelpersConventions.isHelperFile(file, module))
			{
				myIcon = RailsIcons.RAILS_HELPER_NODE;
				return;
			}
		}
		myIcon = RModulePresentationUtil.getIcon();
	}

	@Override
	@Nullable
	public VirtualFile getVirtualFile()
	{
		return myVirtualFile;
	}

	@Override
	public boolean contains(@Nonnull VirtualFile file)
	{
		return false;
	}

	@Override
	@Nonnull
	public Collection<AbstractTreeNode> getChildren()
	{
		return Collections.emptyList();
	}

	@Override
	protected void update(PresentationData data)
	{
		final RModule module = getValue();
		data.setIcon(myIcon);
		data.setLocationString(RModulePresentationUtil.getLocation(module));
		data.setPresentableText(RModulePresentationUtil.formatName(module, RPresentationConstants.SHOW_NAME));
	}

	@Override
	public Coroutine<NavigationRequest, NavigationResult> navigateAsync()
	{
		return Navigatable.navigationTo(request -> getPsiElement() instanceof Navigatable navigatable ? navigatable : null);
	}

	@Override
	@RequiredReadAction
	public NavigateOptions calcNavigateOptions()
	{
		return NavigateOptions.of(getPsiElement() instanceof Navigatable);
	}

	public RStructuralElement getPsiElement()
	{
		final RModule element = getValue();
		return RVirtualPsiUtil.findInPsi(myProject, element);
	}

	@Override
	public boolean canRepresent(Object element)
	{
		final RStructuralElement psiElement = getPsiElement();
		return psiElement != null && RubyPsiUtil.getRFile(psiElement) == element;
	}
}
