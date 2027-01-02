package consulo.jruby.impl.intention;

import consulo.annotation.component.ExtensionImpl;
import consulo.language.Language;
import consulo.language.editor.intention.IntentionExample;
import consulo.localize.LocalizeValue;
import consulo.ruby.api.localize.RubyApiLocalize;
import jakarta.annotation.Nonnull;
import org.jetbrains.plugins.ruby.ruby.lang.RubyFileType;
import org.jetbrains.plugins.ruby.ruby.lang.RubyLanguage;

import java.util.List;

/**
 * {@code java.util.List} to {@code List} plus {@code include_class 'java.util.List'}.
 */
@ExtensionImpl
public class QualifiedNameToIncludeClassIntention extends QualifiedNameToJavaImportIntentionBase {
    @Override
    public String getId() {
        return "jruby.QualifiedNameToIncludeClassIntention";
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
        return RubyApiLocalize.intentionQualifiedNameToIncludeClassDescription();
    }

    @Override
    public List<IntentionExample> getExamples() {
        return List.of(new IntentionExample(
            RubyFileType.INSTANCE,
            RubyApiLocalize.intentionQualifiedNameToIncludeClassBefore(),
            RubyApiLocalize.intentionQualifiedNameToIncludeClassAfter()
        ));
    }

    @Nonnull
    @Override
    public LocalizeValue getName() {
        return RubyApiLocalize.rubyIntentionsQualifiedNameToInclude_class();
    }

    @Nonnull
    @Override
    protected String createImportStatement(@Nonnull String qualifiedName) {
        return "include_class '" + qualifiedName + "'";
    }
}
