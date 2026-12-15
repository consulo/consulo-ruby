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

package org.jetbrains.plugins.ruby.rails.actions.navigation;

import consulo.navigation.NavigationRunner;
import consulo.codeEditor.Editor;
import consulo.codeEditor.action.EditorAction;
import consulo.codeEditor.action.EditorActionHandler;
import consulo.dataContext.DataContext;
import consulo.language.editor.CommonDataKeys;
import consulo.language.psi.PsiFile;
import consulo.module.Module;
import consulo.navigation.Navigatable;
import consulo.ui.ex.RelativePoint;
import consulo.ui.ex.action.Presentation;
import consulo.ui.ex.awt.Messages;
import consulo.ui.ex.popup.JBPopupFactory;
import consulo.virtualFileSystem.VirtualFile;
import org.jetbrains.plugins.ruby.RBundle;
import org.jetbrains.plugins.ruby.rails.RailsIcons;
import org.jetbrains.plugins.ruby.rails.facet.RailsFacetUtil;
import org.jetbrains.plugins.ruby.rails.nameConventions.ControllersConventions;
import org.jetbrains.plugins.ruby.rails.nameConventions.ViewsConventions;
import org.jetbrains.plugins.ruby.ruby.lang.psi.controlStructures.methods.RMethod;

/**
 * Created by IntelliJ IDEA.
 *
 * @author: Roman Chernyatchik
 * @date: Sep 4, 2007
 */
public class SwitchToAction extends EditorAction
{
	private static final String CANT_NAVIGATE = RBundle.message("codeInsight.rails.switch.to.action.cant.navigate");
	private static final String SWITCH_TO_ACTION_TITLE = RBundle.message("codeInsight.rails.switch.to.action.title");

	public SwitchToAction()
	{
		super(new Handler());

		final Presentation presentation = getTemplatePresentation();
		presentation.setText(RBundle.message("codeInsight.rails.switch.to.action.title"));
		presentation.setDescription(RBundle.message("codeInsight.rails.switch.to.action.description"));
		presentation.setIcon(RailsIcons.RAILS_VIEW_TO_ACTION_MARKER);
	}

	protected static class Handler extends EditorActionHandler
	{
		@Override
		public void execute(Editor editor, DataContext dataContext)
		{

			// must be in rails module
			final Module module = dataContext.getData(CommonDataKeys.MODULE);
			if(module == null || !RailsFacetUtil.hasRailsSupport(module))
			{
				cantNavigate();
				return;
			}

			PsiFile psiFile = dataContext.getData(CommonDataKeys.PSI_FILE);
			if(psiFile == null)
			{
				cantNavigate();
				return;
			}

			// must be in view file
			final VirtualFile file = psiFile.getVirtualFile();
			if(file == null || !ViewsConventions.isValidViewFileName(file.getName()) || file.getParent() == null)
			{
				cantNavigate();
				return;
			}

			final RMethod rMethod = ControllersConventions.getActionByViewFile(psiFile, module);
			if(rMethod == null)
			{
				cantNavigate();
				return;
			}

			if(!isSwitchToActionEnabled(psiFile, module))
			{
				cantNavigate();
				return;
			}

			final RelativePoint relativePoint = JBPopupFactory.getInstance().guessBestPopupLocation(dataContext);
			if(relativePoint == null)
			{
				cantNavigate();
				return;
			}

			switchToAction(module, psiFile);
		}

		private void cantNavigate()
		{
			Messages.showInfoMessage(CANT_NAVIGATE, SWITCH_TO_ACTION_TITLE);
		}

	}

	@SuppressWarnings({"BooleanMethodIsAlwaysInverted"})
	public static boolean isSwitchToActionEnabled(final PsiFile file, final Module module)
	{
		return ControllersConventions.getActionByViewFile(file, module) != null;
	}

	public static void switchToAction(final Module module, final PsiFile file)
	{
		final RMethod rMethod = ControllersConventions.getActionByViewFile(file, module);
		assert rMethod != null;

		if(rMethod instanceof Navigatable)
		{
			NavigationRunner.navigate(module.getProject(), (Navigatable) rMethod, true);
		}
		else
		{
			assert false;
		}
	}
}

