package com.cosmoloj.format.shx;

import java.lang.foreign.MemoryLayout;
import java.lang.foreign.ValueLayout;
import java.lang.invoke.VarHandle;
import java.nio.ByteOrder;

/**
 *
 * @author Samuel Andrés
 */
public record ShxRecord(int offset, int contentLength) {


    public static final class Layouts {
        public static final MemoryLayout ENTRY_LAYOUT = MemoryLayout.structLayout(
            ValueLayout.JAVA_INT_UNALIGNED.withOrder(ByteOrder.BIG_ENDIAN).withName("offset"),
            ValueLayout.JAVA_INT_UNALIGNED.withOrder(ByteOrder.BIG_ENDIAN).withName("contentLength")
        ).withName("record");
    }

    public static final class VarHandles {
        public static final VarHandle OFFSET_VH = Layouts.ENTRY_LAYOUT
                .varHandle(MemoryLayout.PathElement.groupElement("offset"))
                .withInvokeExactBehavior();
        public static final VarHandle CONTENT_LENGTH_VH = Layouts.ENTRY_LAYOUT
                .varHandle(MemoryLayout.PathElement.groupElement("contentLength"))
                .withInvokeExactBehavior();
    }
}
