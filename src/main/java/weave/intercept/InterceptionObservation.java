package weave.intercept;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * An immutable snapshot of one intercepted call observed by the host-side
 * dispatcher.
 *
 * <p>For {@code HEAD} observations the captured entry arguments are recorded in
 * {@link #arguments()}; for {@code RETURN} observations the value the target
 * returned (before any replacement) is recorded in {@link #capturedReturn()}.
 * The list is an immutable copy of the argument snapshot.</p>
 *
 * @param seq             monotonic observation sequence
 * @param bindingId      stable registration identity of the binding observed
 * @param phase           "HEAD", "ENTER", or "RETURN"
 * @param arguments      captured entry arguments; empty when not a HEAD observation
 * @param capturedReturn value captured at return; {@code null} when not a RETURN observation
 * @since 17
 */
public record InterceptionObservation(long seq,
                                      String bindingId,
                                      String phase,
                                      List<Object> arguments,
                                      Object capturedReturn) {

    /**
     * Compact constructor: copies the argument list defensively.
     *
     * @param seq             observation sequence
     * @param bindingId       binding identity
     * @param phase           observation phase
     * @param arguments       captured arguments
     * @param capturedReturn  captured return value
     */
    public InterceptionObservation {
        // Unmodifiable wrapper around an ArrayList copy: unlike List.copyOf it
        // tolerates a null receiver element (static / constructor bindings).
        arguments = Collections.unmodifiableList(new ArrayList<>(arguments));
    }
}
