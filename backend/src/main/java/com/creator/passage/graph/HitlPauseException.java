package com.creator.passage.graph;

/**
 * Signals a human-in-the-loop checkpoint: graph execution should pause, not fail.
 */
public class HitlPauseException extends RuntimeException {

    private final String checkpoint;

    public HitlPauseException(String checkpoint) {
        super(checkpoint + " awaiting user input");
        this.checkpoint = checkpoint;
    }

    public String getCheckpoint() {
        return checkpoint;
    }
}
