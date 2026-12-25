package weave.registration;

/**
 * Minimal static description of a target type available to a matcher.
 *
 * <p>Model/contract type only. It carries the JVM internal class name
 * (slashes, e.g. {@code weave/demo/DemoTargetPlain}) and the internal name
 * of its superclass so a matcher can express hierarchy-aware rules. It does
 * not resolve methods, fields, or generic signatures.</p>
 *
 * @param internalName          JVM internal name of the target class
 * @param superclassInternalName JVM internal name of the direct superclass,
 *                              or {@code null} for {@code java.lang.Object}
 * @since 17
 */
public record TargetType(String internalName, String superclassInternalName) {
}
