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

package org.jetbrains.plugins.ruby.ruby.lang.findUsages;

import consulo.util.concurrent.coroutine.Coroutine;
import consulo.navigation.NavigationResult;
import consulo.navigation.NavigationRequest;
import consulo.navigation.NavigateOptions;
import consulo.navigation.Navigatable;
import consulo.virtualFileSystem.status.FileStatus;
import org.jetbrains.plugins.ruby.RBundle;
import consulo.usage.UsageGroup;
import consulo.usage.UsageView;
import consulo.ui.image.Image;

/**
 * Created by IntelliJ IDEA.
 *
 * @author: oleg
 * @date: Nov 2, 2007
 */
class RubyTextMatchedGroup implements UsageGroup
{
	@Override
	public Image getIcon()
	{
		return null;
	}

	@Override
	public String getText(UsageView view)
	{
		return RBundle.message("find.usages.text.matched.group");
	}

	@Override
	public FileStatus getFileStatus()
	{
		return null;
	}

	@Override
	public boolean isValid()
	{
		return true;
	}

	@Override
	public void update()
	{
	}

	@Override
	public int compareTo(UsageGroup usageGroup)
	{
		return getText(null).compareTo(usageGroup.getText(null));
	}

	@Override
	public Coroutine<NavigationRequest, NavigationResult> navigateAsync()
	{
		return Navigatable.noNavigation();
	}

	@Override
	public NavigateOptions calcNavigateOptions()
	{
		return NavigateOptions.NONE;
	}

}
