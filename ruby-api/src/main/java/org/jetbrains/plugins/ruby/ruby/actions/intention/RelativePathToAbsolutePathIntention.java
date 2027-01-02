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

package org.jetbrains.plugins.ruby.ruby.actions.intention;

import consulo.annotation.access.RequiredReadAction;
import consulo.annotation.component.ExtensionImpl;
import consulo.codeEditor.Editor;
import consulo.language.Language;
import consulo.language.editor.intention.IntentionContext;
import consulo.language.editor.intention.IntentionExample;
import consulo.language.psi.PsiElement;
import consulo.language.psi.PsiFile;
import consulo.localize.LocalizeValue;
import consulo.project.Project;
import consulo.ruby.api.localize.RubyApiLocalize;
import jakarta.annotation.Nonnull;
import org.jetbrains.plugins.ruby.RBundle;
import org.jetbrains.plugins.ruby.ruby.lang.RubyFileType;
import org.jetbrains.plugins.ruby.ruby.lang.RubyLanguage;
import org.jetbrains.plugins.ruby.ruby.lang.psi.RPsiElement;
import org.jetbrains.plugins.ruby.ruby.lang.psi.RubyPsiUtil;
import org.jetbrains.plugins.ruby.ruby.lang.psi.expressions.RListOfExpressions;
import org.jetbrains.plugins.ruby.ruby.lang.psi.impl.expressions.RListOfExpressionsNavigator;
import org.jetbrains.plugins.ruby.ruby.lang.psi.impl.holders.utils.RFileUtil;
import org.jspecify.annotations.Nullable;

import java.util.List;

/**
 * Created by IntelliJ IDEA.
 *
 * @author: Roman Chernyatchik
 * @date: 04.05.2007
 */
@ExtensionImpl
public class RelativePathToAbsolutePathIntention extends RequirePathIntention
{
	private static final LocalizeValue TEXT = LocalizeValue.localizeTODO(RBundle.message("ruby.intentions.relative.path.to.absolute"));

	@Override
	public String getId()
	{
		return "ruby.RelativePathToAbsolutePathIntention";
	}

	@Override
	public Language getLanguage()
	{
		return RubyLanguage.INSTANCE;
	}

	@Override
	public LocalizeValue[] getGroupPath()
	{
		return new LocalizeValue[0];
	}

	@Override
	public LocalizeValue getDescription()
	{
		return RubyApiLocalize.intentionRelativePathToAbsolutePathDescription();
	}

	@Override
	public List<IntentionExample> getExamples()
	{
		return List.of(new IntentionExample(
			RubyFileType.INSTANCE,
			RubyApiLocalize.intentionRelativePathToAbsolutePathBefore(),
			RubyApiLocalize.intentionRelativePathToAbsolutePathAfter()
		));
	}

	@Override
	@Nonnull
	public LocalizeValue getName()
	{
		return TEXT;
	}

	@Override
	@RequiredReadAction
	protected @Nullable LocalizeValue getFixName(IntentionContext context)
	{
		Editor editor = context.editor();
		PsiFile psiFile = context.file();
		if(!RubyIntentionUtil.isAvailable(editor, psiFile))
		{
			return null;
		}
		final PsiElement psiElement = getElementAt(psiFile, editor);
		if(psiElement != null)
		{
			final PsiElement requireExpr = findRequireRoot(psiElement);
			if(requireExpr != null)
			{
				return !requireExpr.getText().startsWith(RFileUtil.FILE_EXPAND_PATH + "(") ? getName() : null;
			}
		}
		return null;
	}


	@Override
	protected void applyFix(IntentionContext context)
	{
		Project project = context.project();
		Editor editor = context.editor();
		PsiFile psiFile = context.file();
		final PsiElement element = findRequireRoot(getElementAt(psiFile, editor));
		if(element == null)
		{
			return;
		}

		StringBuilder buff = new StringBuilder(RFileUtil.FILE_EXPAND_PATH);
		buff.append("(");
		buff.append(element.getText()).append(")");
		final RPsiElement newElement = RubyPsiUtil.getTopLevelElements(project, buff.toString()).get(0);

		RubyPsiUtil.replaceInParent(element, newElement);
	}

	protected PsiElement findRequireRoot(@Nonnull final PsiElement psiElement)
	{
		RListOfExpressions exprList;

		PsiElement element = psiElement;
		while(element != null)
		{
			exprList = null;
			// searches next exprList in PsiTree for current element
			while(exprList == null && element != null)
			{
				exprList = RListOfExpressionsNavigator.getByPsiElement(element);
				element = element.getParent();
			}
			if(element == null)
			{
				return null;
			}

			// Check if element is first argument in require call
			if(exprList.getElements().size() == 1 && isRequireExprList(exprList))
			{
				return exprList.getElements().get(0);
			}

			element = element.getParent();
		}
		return null;
	}
}
