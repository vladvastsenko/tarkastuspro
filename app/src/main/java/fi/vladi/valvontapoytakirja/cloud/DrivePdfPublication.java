package fi.vladi.valvontapoytakirja.cloud;

/** Stages each PDF, verifies the bytes and never alters an existing Drive document. */
final class DrivePdfPublication {
    static final String PENDING_PREFIX = "tarkastus-pdf-upload-";

    interface Destination<T> {
        String digestIfPresent(String name);
        T createPending();
        void write(T pending);
        String digest(T pending);
        boolean publish(T pending, String name);
        void discard(T pending);
    }

    static <T> boolean publish(Destination<T> destination, String name, String expected) {
        String existing = destination.digestIfPresent(name);
        if (expected.equals(existing)) return false;
        if (existing != null && expected.equals(destination.digestIfPresent(revisionName(name, expected)))) {
            return false;
        }

        T pending = destination.createPending();
        boolean published = false;
        try {
            destination.write(pending);
            if (!expected.equals(destination.digest(pending))) {
                throw new IllegalStateException("Drive PDF checksum mismatch");
            }

            // Refresh after the write; another device may have published while we were staging.
            existing = destination.digestIfPresent(name);
            if (expected.equals(existing)) return false;
            String finalName = name;
            if (existing != null) {
                finalName = revisionName(name, expected);
                String revision = destination.digestIfPresent(finalName);
                if (expected.equals(revision)) return false;
                if (revision != null) throw new IllegalStateException("Drive PDF revision already exists");
            }
            if (!destination.publish(pending, finalName)) {
                throw new IllegalStateException("Drive PDF publication failed");
            }
            published = true;
            return true;
        } finally {
            if (!published) {
                try { destination.discard(pending); } catch (RuntimeException ignored) {
                    // A provider can be offline. Leave only the hidden temporary file in that case.
                }
            }
        }
    }

    private static String revisionName(String name, String digest) {
        return name.substring(0, name.length() - 4) + " - " + digest + ".pdf";
    }

    private DrivePdfPublication() {}
}
