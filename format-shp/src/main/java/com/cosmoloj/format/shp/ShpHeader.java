package com.cosmoloj.format.shp;

import java.lang.foreign.MemoryLayout;
import java.lang.foreign.ValueLayout;
import java.lang.invoke.VarHandle;
import java.nio.ByteOrder;

/**
 * <div class="fr">
 * En-tête de fichier de forme ESRI (.shp).
 * </div>
 *
 * @author Samuel Andrés
 */
public record ShpHeader(

    /**
     * <div class="fr">Taille du fichier en nombre de mots de 16 bits (en-tête et enregistrements confondus).</div>
     *
     * @return <span class="fr">taille du fichier en nombre de mots de 16 bits</span>
     */
    int length,

    /**
     * <div class="fr">Type de forme.</div>
     *
     * @return <span class="fr">code du type de forme</span>
     * @see ShapeType
     * @see ShapeCode
     */
    int shapeType,

    // BBox : emprise spatiale

    /**
     * <div class="fr">Valeur minimale de l'emprise spatiale selon la dimension 1.</div>
     *
     * @return <span class="fr">valeur minimale de l'emprise spatiale selon la dimension 1</span>
     */
    double xMin,

    /**
     * <div class="fr">Valeur minimale de l'emprise spatiale selon la dimension 2.</div>
     *
     * @return <span class="fr">valeur minimale de l'emprise spatiale selon la dimension 2</span>
     */
    double yMin,

    /**
     * <div class="fr">Valeur maximale de l'emprise spatiale selon la dimension 1.</div>
     *
     * @return <span class="fr">valeur maximale de l'emprise spatiale selon la dimension 1</span>
     */
    double xMax,

    /**
     * <div class="fr">Valeur maximale de l'emprise spatiale selon la dimension 2.</div>
     *
     * @return <span class="fr">valeur maximale de l'emprise spatiale selon la dimension 2</span>
     */
    double yMax,

    /**
     * <div class="fr">Valeur minimale de l'emprise spatiale selon la dimension 3. Vaut {@literal 0.} lorsque
     * le type de forme est de dimension 2.</div>
     *
     * @return <span class="fr">valeur minimale de l'emprise spatiale selon la dimension 3</span>
     */
    double zMin,

    /**
     * <div class="fr">Valeur maximale de l'emprise spatiale selon la dimension 3. Vaut {@literal 0.} lorsque
     * le type de forme est de dimension 2.</div>
     *
     * @return <span class="fr">valeur maximale de l'emprise spatiale selon la dimension 3</span>
     */
    double zMax,

    /**
     * <div class="fr">Valeur minimale de l'emprise spatiale selon la dimension 4 (mesure). Vaut {@literal 0.} lorsque
     * le type de forme ne porte pas de mesure.</div>
     *
     * @return <span class="fr">valeur minimale de l'emprise spatiale selon la dimension 4</span>
     */
    double mMin,

    /**
     * <div class="fr">Valeur maximale de l'emprise spatiale selon la dimension 4 (mesure). Vaut {@literal 0.} lorsque
     * le type de forme ne porte pas de mesure.</div>
     *
     * @return <span class="fr">valeur maximale de l'emprise spatiale selon la dimension 4</span>
     */
    double mMax) {

    public double[][] toBbox() {
        return new double[][] {
            {xMin, yMin, zMin, mMin},
            {xMax, yMax, zMax, mMax}};
    }

    public static final int MAGIC_CODE = 9994;
    public static final int FILE_VERSION = 1000;


    public static final class Layouts {
        public static final MemoryLayout HEADER_LAYOUT = MemoryLayout.structLayout(
            ValueLayout.JAVA_INT.withOrder(ByteOrder.BIG_ENDIAN).withName("code"),
            ValueLayout.JAVA_INT.withOrder(ByteOrder.BIG_ENDIAN).withName("unused0"),
            ValueLayout.JAVA_INT.withOrder(ByteOrder.BIG_ENDIAN).withName("unused1"),
            ValueLayout.JAVA_INT.withOrder(ByteOrder.BIG_ENDIAN).withName("unused2"),
            ValueLayout.JAVA_INT.withOrder(ByteOrder.BIG_ENDIAN).withName("unused3"),
            ValueLayout.JAVA_INT.withOrder(ByteOrder.BIG_ENDIAN).withName("unused4"),
            ValueLayout.JAVA_INT.withOrder(ByteOrder.BIG_ENDIAN).withName("length"),
            ValueLayout.JAVA_INT.withOrder(ByteOrder.LITTLE_ENDIAN).withName("fileNumber"),
            ValueLayout.JAVA_INT.withOrder(ByteOrder.LITTLE_ENDIAN).withName("shape"),
            //MemoryLayout.paddingLayout(Integer.BYTES),
            ValueLayout.JAVA_DOUBLE_UNALIGNED.withOrder(ByteOrder.LITTLE_ENDIAN).withName("xMin"),
            ValueLayout.JAVA_DOUBLE_UNALIGNED.withOrder(ByteOrder.LITTLE_ENDIAN).withName("yMin"),
            ValueLayout.JAVA_DOUBLE_UNALIGNED.withOrder(ByteOrder.LITTLE_ENDIAN).withName("xMax"),
            ValueLayout.JAVA_DOUBLE_UNALIGNED.withOrder(ByteOrder.LITTLE_ENDIAN).withName("yMax"),
            ValueLayout.JAVA_DOUBLE_UNALIGNED.withOrder(ByteOrder.LITTLE_ENDIAN).withName("zMin"),
            ValueLayout.JAVA_DOUBLE_UNALIGNED.withOrder(ByteOrder.LITTLE_ENDIAN).withName("zMax"),
            ValueLayout.JAVA_DOUBLE_UNALIGNED.withOrder(ByteOrder.LITTLE_ENDIAN).withName("mMin"),
            ValueLayout.JAVA_DOUBLE_UNALIGNED.withOrder(ByteOrder.LITTLE_ENDIAN).withName("mMax")
        ).withName("header");

        public static final MemoryLayout RECORD_LAYOUT = MemoryLayout.structLayout(
            ValueLayout.JAVA_INT_UNALIGNED.withOrder(ByteOrder.BIG_ENDIAN).withName("number"),
            ValueLayout.JAVA_INT_UNALIGNED.withOrder(ByteOrder.BIG_ENDIAN).withName("length"),
            ValueLayout.JAVA_INT_UNALIGNED.withOrder(ByteOrder.LITTLE_ENDIAN).withName("shapeType")
        ).withName("record");
    }

    public static final class VarHandles {

        public static final VarHandle CODE_VH = Layouts.HEADER_LAYOUT
                .varHandle(MemoryLayout.PathElement.groupElement("code"))
                .withInvokeExactBehavior();

        public static final VarHandle[] UNUSED_VH = new VarHandle[]{
            Layouts.HEADER_LAYOUT.varHandle(MemoryLayout.PathElement.groupElement("unused0")).withInvokeExactBehavior(),
            Layouts.HEADER_LAYOUT.varHandle(MemoryLayout.PathElement.groupElement("unused1")).withInvokeExactBehavior(),
            Layouts.HEADER_LAYOUT.varHandle(MemoryLayout.PathElement.groupElement("unused2")).withInvokeExactBehavior(),
            Layouts.HEADER_LAYOUT.varHandle(MemoryLayout.PathElement.groupElement("unused3")).withInvokeExactBehavior(),
            Layouts.HEADER_LAYOUT.varHandle(MemoryLayout.PathElement.groupElement("unused4")).withInvokeExactBehavior()
        };

        public static final VarHandle HEADER_LENGTH_VH = Layouts.HEADER_LAYOUT
                .varHandle(MemoryLayout.PathElement.groupElement("length"))
                .withInvokeExactBehavior();

        public static final VarHandle FILE_VERSION_VH = Layouts.HEADER_LAYOUT
                .varHandle(MemoryLayout.PathElement.groupElement("fileNumber"))
                .withInvokeExactBehavior();

        public static final VarHandle SHAPE_VH = Layouts.HEADER_LAYOUT
                .varHandle(MemoryLayout.PathElement.groupElement("shape"))
                .withInvokeExactBehavior();

        public static final VarHandle X_MIN_VH = Layouts.HEADER_LAYOUT
                .varHandle(MemoryLayout.PathElement.groupElement("xMin"))
                .withInvokeExactBehavior();

        public static final VarHandle Y_MIN_VH = Layouts.HEADER_LAYOUT
                .varHandle(MemoryLayout.PathElement.groupElement("yMin"))
                .withInvokeExactBehavior();

        public static final VarHandle X_MAX_VH = Layouts.HEADER_LAYOUT
                .varHandle(MemoryLayout.PathElement.groupElement("xMax"))
                .withInvokeExactBehavior();

        public static final VarHandle Y_MAX_VH = Layouts.HEADER_LAYOUT
                .varHandle(MemoryLayout.PathElement.groupElement("yMax"))
                .withInvokeExactBehavior();

        public static final VarHandle Z_MIN_VH = Layouts.HEADER_LAYOUT
                .varHandle(MemoryLayout.PathElement.groupElement("zMin"))
                .withInvokeExactBehavior();

        public static final VarHandle Z_MAX_VH = Layouts.HEADER_LAYOUT
                .varHandle(MemoryLayout.PathElement.groupElement("zMax"))
                .withInvokeExactBehavior();

        public static final VarHandle M_MIN_VH = Layouts.HEADER_LAYOUT
                .varHandle(MemoryLayout.PathElement.groupElement("mMin"))
                .withInvokeExactBehavior();

        public static final VarHandle M_MAX_VH = Layouts.HEADER_LAYOUT
                .varHandle(MemoryLayout.PathElement.groupElement("mMax"))
                .withInvokeExactBehavior();


        public static final VarHandle NUMBER_VH = Layouts.RECORD_LAYOUT
                .varHandle(MemoryLayout.PathElement.groupElement("number"))
                .withInvokeExactBehavior();
        public static final VarHandle RECORD_LENGTH_VH = Layouts.RECORD_LAYOUT
                .varHandle(MemoryLayout.PathElement.groupElement("length"))
                .withInvokeExactBehavior();
        public static final VarHandle SHAPE_TYPE_VH = Layouts.RECORD_LAYOUT
                .varHandle(MemoryLayout.PathElement.groupElement("shapeType"))
                .withInvokeExactBehavior();
    }
}
