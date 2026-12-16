package com.example.mediconnect;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;

class FileTypesTest {
    @Test
    void detectsPdf() {
        assertEquals("application/pdf", FileTypes.detect("%PDF-1.7 test".getBytes()));
    }

    @Test
    void detectsPng() {
        byte[] png = {(byte) 0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A};
        assertEquals("image/png", FileTypes.detect(png));
    }

    @Test
    void detectsJpeg() {
        byte[] jpg = {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, (byte) 0xE0};
        assertEquals("image/jpeg", FileTypes.detect(jpg));
    }

    @Test
    void rejectsProgramsAndEmptyFiles() {
        assertNull(FileTypes.detect(new byte[] {'M', 'Z', 0, 0, 0}));
        assertNull(FileTypes.detect(new byte[0]));
        assertNull(FileTypes.detect(null));
    }

    @Test
    void cleansDangerousFileNames() {
        assertEquals("evil_name", FileTypes.safeBaseName("..\\..\\evil name.exe"));
        assertEquals("file", FileTypes.safeBaseName(""));
    }

    @Test
    void appointmentStatusFlow() {
        assertEquals(2, Views.nextActions("PENDING").size());
        assertEquals("COMPLETED", Views.nextActions("APPROVED").get(0));
        assertEquals(0, Views.nextActions("COMPLETED").size());
    }
}
