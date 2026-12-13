package io.github.markdechamps.arbiter.domain;

/** The arbiter's explicit acceptance of an illegal pairing, with the reason for it. */
public record Acknowledgement(boolean acknowledged, String reason) {
    /** An illegal pairing may be applied only when it is acknowledged with a reason that says something. */
    public boolean permitsOverride() {
        return acknowledged && reason != null && !reason.isBlank();
    }
}
