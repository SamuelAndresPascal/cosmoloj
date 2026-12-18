package com.cosmoloj.format.shp;

import java.io.IOException;
import java.lang.foreign.Arena;
import java.lang.foreign.MemoryLayout;
import java.lang.foreign.MemorySegment;
import java.lang.foreign.ValueLayout;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.VarHandle;
import java.nio.ByteOrder;
import java.nio.channels.FileChannel;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 *
 * @author Samuel Andrés
 */
public class ShpHeaderReader {

    private static final Logger LOG = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());

    private static final int MAGIC_CODE = 9994;
    private static final int FILE_VERSION = 1000;

    private static final MemoryLayout HEADER_LAYOUT = MemoryLayout.structLayout(
        ValueLayout.JAVA_INT.withOrder(ByteOrder.BIG_ENDIAN).withName("code"),
        ValueLayout.JAVA_INT.withOrder(ByteOrder.BIG_ENDIAN).withName("unused0"),
        ValueLayout.JAVA_INT.withOrder(ByteOrder.BIG_ENDIAN).withName("unused1"),
        ValueLayout.JAVA_INT.withOrder(ByteOrder.BIG_ENDIAN).withName("unused2"),
        ValueLayout.JAVA_INT.withOrder(ByteOrder.BIG_ENDIAN).withName("unused3"),
        ValueLayout.JAVA_INT.withOrder(ByteOrder.BIG_ENDIAN).withName("unused4"),
        ValueLayout.JAVA_INT.withOrder(ByteOrder.BIG_ENDIAN).withName("length"),
        ValueLayout.JAVA_INT.withName("fileNumber"),
        ValueLayout.JAVA_INT.withName("shape"),
        //MemoryLayout.paddingLayout(Integer.BYTES),
        ValueLayout.JAVA_DOUBLE_UNALIGNED.withName("xMin"),
        ValueLayout.JAVA_DOUBLE_UNALIGNED.withName("yMin"),
        ValueLayout.JAVA_DOUBLE_UNALIGNED.withName("xMax"),
        ValueLayout.JAVA_DOUBLE_UNALIGNED.withName("yMax"),
        ValueLayout.JAVA_DOUBLE_UNALIGNED.withName("zMin"),
        ValueLayout.JAVA_DOUBLE_UNALIGNED.withName("zMax"),
        ValueLayout.JAVA_DOUBLE_UNALIGNED.withName("mMin"),
        ValueLayout.JAVA_DOUBLE_UNALIGNED.withName("mMax")
    ).withName("header");

    private static final VarHandle CODE_VH = HEADER_LAYOUT.varHandle(MemoryLayout.PathElement.groupElement("code"))
            .withInvokeExactBehavior();
    private static final VarHandle[] UNUSED_VH = new VarHandle[]{
        HEADER_LAYOUT.varHandle(MemoryLayout.PathElement.groupElement("unused0")).withInvokeExactBehavior(),
        HEADER_LAYOUT.varHandle(MemoryLayout.PathElement.groupElement("unused1")).withInvokeExactBehavior(),
        HEADER_LAYOUT.varHandle(MemoryLayout.PathElement.groupElement("unused2")).withInvokeExactBehavior(),
        HEADER_LAYOUT.varHandle(MemoryLayout.PathElement.groupElement("unused3")).withInvokeExactBehavior(),
        HEADER_LAYOUT.varHandle(MemoryLayout.PathElement.groupElement("unused4")).withInvokeExactBehavior()
    };
    private static final VarHandle LENGTH_VH = HEADER_LAYOUT.varHandle(MemoryLayout.PathElement.groupElement("length"))
            .withInvokeExactBehavior();
    private static final VarHandle FILE_VERSION_VH = HEADER_LAYOUT
            .varHandle(MemoryLayout.PathElement.groupElement("fileNumber"))
            .withInvokeExactBehavior();
    private static final VarHandle SHAPE_VH = HEADER_LAYOUT.varHandle(MemoryLayout.PathElement.groupElement("shape"))
            .withInvokeExactBehavior();
    private static final VarHandle X_MIN_VH = HEADER_LAYOUT.varHandle(MemoryLayout.PathElement.groupElement("xMin"))
            .withInvokeExactBehavior();
    private static final VarHandle Y_MIN_VH = HEADER_LAYOUT.varHandle(MemoryLayout.PathElement.groupElement("yMin"))
            .withInvokeExactBehavior();
    private static final VarHandle X_MAX_VH = HEADER_LAYOUT.varHandle(MemoryLayout.PathElement.groupElement("xMax"))
            .withInvokeExactBehavior();
    private static final VarHandle Y_MAX_VH = HEADER_LAYOUT.varHandle(MemoryLayout.PathElement.groupElement("yMax"))
            .withInvokeExactBehavior();
    private static final VarHandle Z_MIN_VH = HEADER_LAYOUT.varHandle(MemoryLayout.PathElement.groupElement("zMin"))
            .withInvokeExactBehavior();
    private static final VarHandle Z_MAX_VH = HEADER_LAYOUT.varHandle(MemoryLayout.PathElement.groupElement("zMax"))
            .withInvokeExactBehavior();
    private static final VarHandle M_MIN_VH = HEADER_LAYOUT.varHandle(MemoryLayout.PathElement.groupElement("mMin"))
            .withInvokeExactBehavior();
    private static final VarHandle M_MAX_VH = HEADER_LAYOUT.varHandle(MemoryLayout.PathElement.groupElement("mMax"))
            .withInvokeExactBehavior();

    private final FileChannel channel;

    public ShpHeaderReader(final FileChannel channel) {
        this.channel = channel;
    }

    public ShpHeader read() throws IOException {

        LOG.debug("header reading");
        channel.position(0);

        try (Arena arena = Arena.ofConfined()) {

            final MemorySegment memorySegment = channel.map(
                    FileChannel.MapMode.READ_ONLY,
                    0L,
                    HEADER_LAYOUT.byteSize(), arena);

            // 1- lecture du code
            //==========================================================================================================
            if ((int) CODE_VH.get(memorySegment, 0L) != MAGIC_CODE) {
                throw new IllegalStateException("file code must be " + MAGIC_CODE);
            }

            // 2- viennent ensuite 5 entiers inutilisés (valeur 0)
            //==========================================================================================================
            for (final VarHandle vh : UNUSED_VH) {
                if (((int) vh.get(memorySegment, 0L)) != 0) {
                    throw new IllegalStateException("bytes from 5 to 20 must not be used");
                }
            }

            // 3- taille du fichier (en nombre de mots de 16 bits)
            //==========================================================================================================
            final int length = (int) LENGTH_VH.get(memorySegment, 0L);
            if (length * 2 != channel.size()) {
                LOG.debug("read file size {} (16-bits) does not match channel's one {} (8-bits)",
                        length, channel.size());
            }

            // 4- version
            //==========================================================================================================

            if ((int) FILE_VERSION_VH.get(memorySegment, 0L) != FILE_VERSION) {
                throw new IllegalStateException("file version must be 1000");
            }

            channel.position(Integer.BYTES * 9 + Double.BYTES * 8);
            return new ShpHeader(length,
                    (int) SHAPE_VH.get(memorySegment, 0L),
                    (double) X_MIN_VH.get(memorySegment, 0L),
                    (double) Y_MIN_VH.get(memorySegment, 0L),
                    (double) X_MAX_VH.get(memorySegment, 0L),
                    (double) Y_MAX_VH.get(memorySegment, 0L),
                    (double) Z_MIN_VH.get(memorySegment, 0L),
                    (double) Z_MAX_VH.get(memorySegment, 0L),
                    (double) M_MIN_VH.get(memorySegment, 0L),
                    (double) M_MAX_VH.get(memorySegment, 0L));
        }
    }
}
