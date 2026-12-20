package com.cosmoloj.format.shx;

import com.cosmoloj.util.io.EntryStreamReader;
import com.cosmoloj.format.shp.ShpHeader;
import com.cosmoloj.format.shp.ShpHeaderReader;
import java.io.IOException;
import java.lang.foreign.Arena;
import java.lang.foreign.MemorySegment;
import java.lang.invoke.MethodHandles;
import java.nio.channels.FileChannel;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 *
 * @author Samuel Andrés
 */
public class ShxReader implements EntryStreamReader<ShxRecord> {

    private static final Logger LOG = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());

    private final ShpHeader header;
    private final FileChannel channel;
    private long position;
    private final int length;

    public ShxReader(final FileChannel channel) throws IOException {
        this.channel = channel;
        this.header = new ShpHeaderReader(channel).read();
        this.length = header.length() * 2;
        this.position = ShpHeader.Layouts.HEADER_LAYOUT.byteSize();
        this.channel.position(position);
    }

    public ShpHeader getHeader() {
        return header;
    }

    @Override
    public boolean hasNext() {
        return position < length;
    }

    @Override
    public ShxRecord readEntry() throws IOException {

        try (Arena arena = Arena.ofConfined()) {

            final MemorySegment memorySegment = channel.map(
                    FileChannel.MapMode.READ_ONLY,
                    position,
                    ShxRecord.Layouts.ENTRY_LAYOUT.byteSize(),
                    arena);

            LOG.debug("reading index position {}", position);

            position += ShxRecord.Layouts.ENTRY_LAYOUT.byteSize();
            return new ShxRecord(
                    (int) ShxRecord.VarHandles.OFFSET_VH.get(memorySegment, 0L),
                    (int) ShxRecord.VarHandles.CONTENT_LENGTH_VH.get(memorySegment, 0L));
        }
    }
}
