package weave.synthetic;

/**
 * Interface whose implementation is invoked through an interface-typed reference.
 * Used to verify that a MODIFY_ARG binding against an {@code INVOKEINTERFACE}
 * call is declined gracefully rather than failing during stub generation.
 */
public interface Extender {

    /**
     * @param input raw input
     * @return transformed output
     */
    String transform(String input);
}
