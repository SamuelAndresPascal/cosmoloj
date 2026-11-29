package com.cosmoloj.processor.dao;

import com.cosmoloj.processor.dao.writer.MetamodelWriter;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.lang.invoke.MethodHandles;
import java.util.Set;
import javax.annotation.processing.AbstractProcessor;
import javax.annotation.processing.RoundEnvironment;
import javax.annotation.processing.SupportedAnnotationTypes;
import javax.annotation.processing.SupportedSourceVersion;
import javax.lang.model.SourceVersion;
import javax.lang.model.element.ElementKind;
import javax.lang.model.element.TypeElement;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 *
 * @author Samuel Andrés
 */
@SupportedAnnotationTypes("com.cosmoloj.processor.dao.annotation.Dao")
@SupportedSourceVersion(SourceVersion.RELEASE_26)
public class DaoAnnotationProcessor extends AbstractProcessor {

    private static final Logger LOG = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());

    @Override
    public boolean process(final Set<? extends TypeElement> annotations, final RoundEnvironment roundEnv) {

        annotations.forEach(annotation ->
            roundEnv.getElementsAnnotatedWith(annotation).forEach(element ->
                element.getAnnotationMirrors().forEach(mirror -> {
                    if (ElementKind.CLASS.equals(element.getKind())
                            || ElementKind.RECORD.equals(element.getKind())) {
                        try {
                            new MetamodelWriter(processingEnv, (TypeElement) element).writeFile();
                        } catch (final IOException ex) {
                            throw new UncheckedIOException(ex);
                        }
                    }
                })
            )
        );

        return true;
    }
}
