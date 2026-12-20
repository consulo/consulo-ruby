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
package org.jetbrains.plugins.ruby.support.utils;

import consulo.application.AccessRule;
import consulo.application.Application;
import consulo.application.WriteAction;
import consulo.logging.Logger;
import consulo.ui.ModalityState;
import consulo.ui.annotation.RequiredUIAccess;
import consulo.util.lang.function.ThrowingRunnable;
import jakarta.annotation.Nonnull;

import javax.swing.*;

/**
 * Created by IntelliJ IDEA.
 *
 * @author Roman Chernyatchik
 * @since 2007-12-01
 */
public class IdeaInternalUtil
{
	private static final Logger LOG = Logger.getInstance(IdeaInternalUtil.class);

	public static void runInsideWriteAction(@Nonnull ThrowingRunnable<Exception> runnable)
	{
		try
		{
			WriteAction.run(runnable);
		}
		catch(Exception e)
		{
			e.printStackTrace();
			throw new RuntimeException(e);
		}
	}

	public static void runWriteAction(@Nonnull Runnable runnable)
	{
		Application.get().runWriteAction(runnable);
	}

	@RequiredUIAccess
	public static void runInEventDispatchThread(Runnable runnable, ModalityState state)
	{
		if(SwingUtilities.isEventDispatchThread())
		{
			runnable.run();
		}
		else
		{
			Application.get().invokeAndWait(runnable, state);
		}
	}


	@RequiredUIAccess
	public static void runInEDThreadInWriteAction(@Nonnull ThrowingRunnable<Exception> runnable, ModalityState state)
	{
		runInEventDispatchThread(() -> runInsideWriteAction(runnable), state);
	}

	public static void runInsideReadAction(@Nonnull ThrowingRunnable<Exception> runnable)
	{
		Application application = Application.get();
		if(application.isUnitTestMode())
		{
			application.runReadAction(runnable);
		}
		else
		{
			try
			{
				AccessRule.read(runnable);
			}
			catch(Exception e)
			{
				LOG.warn(e);
			}
		}
	}
}
