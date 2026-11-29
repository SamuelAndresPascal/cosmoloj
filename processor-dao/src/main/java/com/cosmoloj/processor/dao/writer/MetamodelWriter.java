package com.cosmoloj.processor.dao.writer;

import com.cosmoloj.processor.common.writer.TypeElementWriter;
import com.cosmoloj.util.sql.Col;
import javax.annotation.processing.ProcessingEnvironment;
import javax.lang.model.element.Modifier;
import javax.lang.model.element.TypeElement;
import javax.lang.model.element.VariableElement;
import javax.lang.model.util.ElementFilter;

/**
 *
 * @author Samuel Andrés
 */
public class MetamodelWriter extends TypeElementWriter {

    public MetamodelWriter(final ProcessingEnvironment env, final TypeElement element) {
        super(env, element, "_");
    }

    @Override
    protected void printTypeElement() {

        ln();
        indentln("public final class " + targetTypeName() + " {");
        ln();
        incrIndent();
        indentln("private " + targetTypeName() + "() {");
        indentln("}");
        ln();

        ElementFilter.fieldsIn(getType().getEnclosedElements()).forEach(member -> {
            if (!member.getModifiers().contains(Modifier.STATIC)) {
                indentln("public static final String " + fieldName(member) + " = \"" + fieldValue(member) + "\";");
            }
        });

        decrIndent();
        indentln("}");
    }

    private static String camelToSnake(final String camel, final boolean upper) {
        final StringBuilder stringBuilder = new StringBuilder();
        for (final char c : camel.toCharArray()) {
            char nc = upper ? Character.toUpperCase(c) : Character.toLowerCase(c);
            if (Character.isUpperCase(c)) {
                stringBuilder.append('_').append(nc);
            } else {
                stringBuilder.append(nc);
            }
        }
        return stringBuilder.toString();
    }

    private static String fieldName(final VariableElement member) {
        return camelToSnake(member.getSimpleName().toString(), true);
    }

    private static String fieldValue(final VariableElement member) {

        final Col col = member.getAnnotation(Col.class);
        return col != null && !col.value().isEmpty() ? col.value() : member.getSimpleName().toString();
    }
}
