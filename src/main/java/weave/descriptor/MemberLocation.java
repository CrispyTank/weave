package weave.descriptor;

/**
 * Whether a described member belongs to an instance or to the declaring class
 * itself (static).
 *
 * <p>Model/contract type only: this enum records where a field or method
 * resolves; it performs no access or invocation. See {@code package-info.java}
 * in this package for the model-only disclaimer.</p>
 *
 * @since 17
 */
public enum MemberLocation {

    /** Member resolves per instance; an instance is required to touch it. */
    INSTANCE,

    /** Member resolves on the declaring class; no instance is required. */
    STATIC
}
