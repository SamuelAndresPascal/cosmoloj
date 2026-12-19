package com.cosmoloj.format.shp;

import java.io.IOException;
import java.lang.foreign.Arena;
import java.lang.foreign.MemorySegment;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.VarHandle;
import java.nio.channels.FileChannel;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 *
 * @author Samuel Andrés
 */
public class ShpHeaderReader {

    private static final Logger LOG = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());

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
                    ShpHeader.HEADER_LAYOUT.byteSize(), arena);

            // 1- lecture du code
            //==========================================================================================================
            if ((int) ShpHeader.CODE_VH.get(memorySegment, 0L) != ShpHeader.MAGIC_CODE) {
                throw new IllegalStateException("file code must be " + ShpHeader.MAGIC_CODE);
            }

            // 2- viennent ensuite 5 entiers inutilisés (valeur 0)
            //==========================================================================================================
            for (final VarHandle vh : ShpHeader.UNUSED_VH) {
                if (((int) vh.get(memorySegment, 0L)) != 0) {
                    throw new IllegalStateException("bytes from 5 to 20 must not be used");
                }
            }

            // 3- taille du fichier (en nombre de mots de 16 bits)
            //==========================================================================================================
            final int length = (int) ShpHeader.LENGTH_VH.get(memorySegment, 0L);
            if (length * 2 != channel.size()) {
                LOG.debug("read file size {} (16-bits) does not match channel's one {} (8-bits)",
                        length, channel.size());
            }

            // 4- version
            //==========================================================================================================

            if ((int) ShpHeader.FILE_VERSION_VH.get(memorySegment, 0L) != ShpHeader.FILE_VERSION) {
                throw new IllegalStateException("file version must be 1000");
            }

            channel.position(Integer.BYTES * 9 + Double.BYTES * 8);
            return new ShpHeader(length,
                    (int) ShpHeader.SHAPE_VH.get(memorySegment, 0L),
                    (double) ShpHeader.X_MIN_VH.get(memorySegment, 0L),
                    (double) ShpHeader.Y_MIN_VH.get(memorySegment, 0L),
                    (double) ShpHeader.X_MAX_VH.get(memorySegment, 0L),
                    (double) ShpHeader.Y_MAX_VH.get(memorySegment, 0L),
                    (double) ShpHeader.Z_MIN_VH.get(memorySegment, 0L),
                    (double) ShpHeader.Z_MAX_VH.get(memorySegment, 0L),
                    (double) ShpHeader.M_MIN_VH.get(memorySegment, 0L),
                    (double) ShpHeader.M_MAX_VH.get(memorySegment, 0L));
        }
    }
}
