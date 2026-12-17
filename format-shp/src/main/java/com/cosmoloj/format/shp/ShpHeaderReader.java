package com.cosmoloj.format.shp;

import com.cosmoloj.util.bin.BinaryUtil;
import java.io.IOException;
import java.lang.foreign.Arena;
import java.lang.foreign.MemoryLayout;
import java.lang.foreign.MemorySegment;
import java.lang.foreign.ValueLayout;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.VarHandle;
import java.nio.ByteBuffer;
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

    private static final MemoryLayout HEADER_LAYOUT = MemoryLayout.structLayout(
        ValueLayout.JAVA_INT.withOrder(ByteOrder.BIG_ENDIAN).withName("code"),
        ValueLayout.JAVA_INT.withOrder(ByteOrder.BIG_ENDIAN).withName("unused0"),
        ValueLayout.JAVA_INT.withOrder(ByteOrder.BIG_ENDIAN).withName("unused1"),
        ValueLayout.JAVA_INT.withOrder(ByteOrder.BIG_ENDIAN).withName("unused2"),
        ValueLayout.JAVA_INT.withOrder(ByteOrder.BIG_ENDIAN).withName("unused3"),
        ValueLayout.JAVA_INT.withOrder(ByteOrder.BIG_ENDIAN).withName("unused4"),
        ValueLayout.JAVA_INT.withOrder(ByteOrder.BIG_ENDIAN).withName("length")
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

    private final FileChannel channel;

    public ShpHeaderReader(final FileChannel channel) {
        this.channel = channel;
    }

    public ShpHeader read() throws IOException {

        LOG.debug("header reading");
        channel.position(0);

        final int length;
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
            length = (int) LENGTH_VH.get(memorySegment, 0L);
            if (length * 2 != channel.size()) {
                LOG.debug("read file size {} (16-bits) does not match channel's one {} (8-bits)",
                        length, channel.size());
            }
        }
//


        ByteBuffer buffer;

        channel.position(Integer.BYTES * 7);


        // 4- version
        //==============================================================================================================

        buffer = BinaryUtil.read(channel, Integer.BYTES * 2, ByteOrder.LITTLE_ENDIAN);

        if (buffer.getInt() != 1000) {
            throw new IllegalStateException("file version must be 1000");
        }


        // 5- type de forme
        //==============================================================================================================

        final int shapeType = buffer.getInt();


        // 6- BBox
        //==============================================================================================================

        buffer = BinaryUtil.read(channel, Double.BYTES * 8, ByteOrder.LITTLE_ENDIAN);

        final double xMin = buffer.getDouble();
        final double yMin = buffer.getDouble();
        final double xMax = buffer.getDouble();
        final double yMax = buffer.getDouble();
        final double zMin = buffer.getDouble();
        final double zMax = buffer.getDouble();
        final double mMin = buffer.getDouble();
        final double mMax = buffer.getDouble();

        // Structuration de l'en-tête
        //==============================================================================================================

        return new ShpHeader(length, shapeType, xMin, yMin, xMax, yMax, zMin, zMax, mMin, mMax);
    }
}
