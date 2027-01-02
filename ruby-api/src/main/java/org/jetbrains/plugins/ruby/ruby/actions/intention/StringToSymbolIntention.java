package org.jetbrains.plugins.ruby.ruby.actions.intention;

import consulo.annotation.access.RequiredReadAction;
import consulo.annotation.component.ExtensionImpl;
import consulo.codeEditor.Editor;
import consulo.language.Language;
import consulo.language.editor.intention.IntentionContext;
import consulo.language.editor.intention.IntentionExample;
import consulo.language.editor.intention.SingleFixIntentionTool;
import consulo.language.psi.PsiFile;
import consulo.language.psi.util.PsiTreeUtil;
import consulo.localize.LocalizeValue;
import consulo.project.Project;
import consulo.ruby.api.localize.RubyApiLocalize;
import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import org.jetbrains.plugins.ruby.ruby.lang.RubyFileType;
import org.jetbrains.plugins.ruby.ruby.lang.RubyLanguage;
import org.jetbrains.plugins.ruby.ruby.lang.TextUtil;
import org.jetbrains.plugins.ruby.ruby.lang.psi.RPsiElement;
import org.jetbrains.plugins.ruby.ruby.lang.psi.RubyPsiUtil;
import org.jetbrains.plugins.ruby.ruby.lang.psi.basicTypes.stringLiterals.RBaseString;

import java.util.List;

/**
 * Converts a string literal holding an identifier into a symbol: {@code "name"} to {@code :name}.
 */
@ExtensionImpl
public class StringToSymbolIntention extends SingleFixIntentionTool {
    @Override
    public String getId() {
        return "ruby.StringToSymbolIntention";
    }

    @Override
    public Language getLanguage() {
        return RubyLanguage.INSTANCE;
    }

    @Override
    public LocalizeValue[] getGroupPath() {
        return new LocalizeValue[0];
    }

    @Override
    public LocalizeValue getDescription() {
        return RubyApiLocalize.intentionStringToSymbolDescription();
    }

    @Override
    public List<IntentionExample> getExamples() {
        return List.of(new IntentionExample(
            RubyFileType.INSTANCE,
            RubyApiLocalize.intentionStringToSymbolBefore(),
            RubyApiLocalize.intentionStringToSymbolAfter()
        ));
    }

    @Nonnull
    @Override
    public LocalizeValue getName() {
        return RubyApiLocalize.rubyIntentionsStringToSymbol();
    }

    @Override
    @RequiredReadAction
    protected @Nullable LocalizeValue getFixName(IntentionContext context) {
        Editor editor = context.editor();
        PsiFile file = context.file();
        if (editor == null || !RubyIntentionUtil.isAvailable(editor, file)) {
            return null;
        }
        RBaseString string = findString(editor, file);
        return string != null && !string.hasExpressionSubstitutions() && TextUtil.isCID(string.getContent()) ? getName() : null;
    }

    @Override
    protected void applyFix(IntentionContext context) {
        Project project = context.project();
        Editor editor = context.editor();
        PsiFile file = context.file();
        RBaseString string = findString(editor, file);
        if (string == null) {
            return;
        }
        List<RPsiElement> elements = RubyPsiUtil.getTopLevelElements(project, ":" + string.getContent());
        if (!elements.isEmpty()) {
            RubyPsiUtil.replaceInParent(string, elements.get(0));
        }
    }

    @Override
    public boolean startInWriteAction() {
        return true;
    }

    @Nullable
    private static RBaseString findString(@Nonnull Editor editor, @Nonnull PsiFile file) {
        return PsiTreeUtil.getParentOfType(file.findElementAt(editor.getCaretModel().getOffset()), RBaseString.class);
    }
}
