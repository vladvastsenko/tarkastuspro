package fi.vladi.valvontapoytakirja.cloud;

import org.junit.Test;
import java.util.HashMap;
import java.util.Map;
import static org.junit.Assert.*;

public class DrivePdfPublicationTest {
    private static final String NAME = "site.pdf";
    private static final String OLD = "old";
    private static final String NEW = "new";

    private static class Fake implements DrivePdfPublication.Destination<String> {
        final Map<String, String> visible = new HashMap<>();
        boolean failWrite, corrupt, failPublish, race;
        int staged, cleaned;
        @Override public String digestIfPresent(String name) { return visible.get(name); }
        @Override public String createPending() { staged++; return "pending"; }
        @Override public void write(String pending) {
            assertEquals("pending", pending);
            if (race) visible.put(NAME, OLD);
            if (failWrite) throw new IllegalStateException("interrupted");
        }
        @Override public String digest(String pending) { return corrupt ? "partial" : NEW; }
        @Override public boolean publish(String pending, String name) {
            if (failPublish) return false;
            assertFalse(visible.containsKey(name));
            visible.put(name, NEW);
            return true;
        }
        @Override public void discard(String pending) {
            assertEquals("pending", pending);
            cleaned++;
        }
    }

    private Fake original() {
        Fake drive = new Fake();
        drive.visible.put(NAME, OLD);
        return drive;
    }

    @Test public void brokenWritePreservesOriginal() {
        Fake drive = original();
        drive.failWrite = true;
        assertFailurePreservesOriginal(drive);
    }

    @Test public void checksumMismatchPreservesOriginal() {
        Fake drive = original();
        drive.corrupt = true;
        assertFailurePreservesOriginal(drive);
    }

    @Test public void publicationFailurePreservesOriginal() {
        Fake drive = original();
        drive.failPublish = true;
        assertFailurePreservesOriginal(drive);
    }

    @Test public void differingNamesAreVersionedAndRepeatDoesNotDuplicate() {
        Fake drive = original();
        assertTrue(DrivePdfPublication.publish(drive, NAME, NEW));
        assertEquals(OLD, drive.visible.get(NAME));
        assertEquals(NEW, drive.visible.get("site - new.pdf"));
        assertFalse(DrivePdfPublication.publish(drive, NAME, NEW));
        assertEquals(2, drive.visible.size());
    }

    @Test public void newFileKeepsItsName() {
        Fake drive = new Fake();
        assertTrue(DrivePdfPublication.publish(drive, NAME, NEW));
        assertEquals(NEW, drive.visible.get(NAME));
    }

    @Test public void collisionDuringWritePreservesBoth() {
        Fake drive = new Fake();
        drive.race = true;
        assertTrue(DrivePdfPublication.publish(drive, NAME, NEW));
        assertEquals(OLD, drive.visible.get(NAME));
        assertEquals(NEW, drive.visible.get("site - new.pdf"));
    }

    @Test public void identicalCanonicalCopyDoesNotStage() {
        Fake drive = new Fake();
        drive.visible.put(NAME, NEW);
        assertFalse(DrivePdfPublication.publish(drive, NAME, NEW));
        assertEquals(0, drive.staged);
    }

    private void assertFailurePreservesOriginal(Fake drive) {
        try {
            DrivePdfPublication.publish(drive, NAME, NEW);
            fail("Expected transfer failure");
        } catch (IllegalStateException expected) {
            assertEquals(OLD, drive.visible.get(NAME));
            assertEquals(1, drive.visible.size());
            assertEquals(1, drive.cleaned);
        }
    }
}
