package io.github.markdechamps.arbiter.domain;

/** The arbiter's explicit acceptance of an illegal pairing, with the reason for it. */
public record Acknowledgement(boolean acknowledged, String reason) {}
