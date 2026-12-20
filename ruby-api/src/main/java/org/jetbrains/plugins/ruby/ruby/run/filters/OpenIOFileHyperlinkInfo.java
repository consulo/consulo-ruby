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
package org.jetbrains.plugins.ruby.ruby.run.filters;

import consulo.execution.ui.console.FileHyperlinkInfo;
import consulo.fileEditor.FileEditorManager;
import consulo.navigation.OpenFileDescriptor;
import consulo.navigation.OpenFileDescriptorFactory;
import consulo.project.Project;
import consulo.ui.annotation.RequiredUIAccess;
import consulo.util.lang.ref.SimpleReference;
import consulo.virtualFileSystem.LocalFileSystem;
import consulo.virtualFileSystem.VirtualFile;
import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import org.jetbrains.plugins.ruby.support.utils.IdeaInternalUtil;

import java.io.File;

/**
 * @author Roman Chernyatchik
 * @since 2008-01-16
 */
public class OpenIOFileHyperlinkInfo implements FileHyperlinkInfo {
    private final Project myProject;
    private final File myFile;
    private final int myLine;
    private final int myColumn;

    private OpenFileDescriptor myDescriptor;
    private boolean isLazyInitialized;

    public OpenIOFileHyperlinkInfo(Project project, @Nonnull File file, int line, int column) {
        myProject = project;
        myFile = file;
        myLine = line;
        myColumn = column;
    }

    public OpenIOFileHyperlinkInfo(Project project, @Nonnull File file, int line) {
        this(project, file, line, 0);
    }

    @Override
    @Nullable
    public OpenFileDescriptor getDescriptor() {
        if (!isLazyInitialized) {
            SimpleReference<VirtualFile> virtualFileRef = new SimpleReference<>(null);
            IdeaInternalUtil.runInsideWriteAction(() -> virtualFileRef.set(LocalFileSystem.getInstance()
                .refreshAndFindFileByIoFile(myFile)));
            VirtualFile virtualFile = virtualFileRef.get();
            myDescriptor = virtualFile == null ? null : OpenFileDescriptorFactory.getInstance(myProject)
                .newBuilder(virtualFile)
                .line(myLine)
                .column(myColumn)
                .build();

            isLazyInitialized = true;
        }
        return myDescriptor;
    }

    public File getFile() {
        return myFile;
    }

    public int getLine() {
        return myLine;
    }

    public int getColumn() {
        return myColumn;
    }

    @Override
    @RequiredUIAccess
    public void navigate(Project project) {
        project.getApplication().runReadAction(() -> {
            OpenFileDescriptor fileDesc = getDescriptor();
            if (fileDesc == null) {
                return;
            }
            if (fileDesc.getFile().isValid()) {
                FileEditorManager.getInstance(project).openTextEditorAsync(fileDesc, true);
            }
        });
    }
}

