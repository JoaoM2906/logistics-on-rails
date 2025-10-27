package Src.warehouse.routing;

/** Thrown when inputs to the pick path planner are invalid or incomplete. */
public class PickPathException extends RuntimeException {
    public PickPathException(String message) {
        super(message); }
}
