package weave.synthetic;

/**
 * Plain collaborator held by {@link SyntheticModItem}. Its calls are made on a
 * receiver that is <em>not</em> the target class instance, which exercises the
 * call-site interceptor's handling of an external receiver rather than {@code this}.
 *
 * <p>This class contains no framework code; Weave transforms only the target.</p>
 */
public class ExternalHelper {

    /**
     * Instance call made on this collaborator from the target.
     *
     * @param value input value
     * @return scaled value
     */
    public int scale(int value) {
        return 100 * value;
    }

    /**
     * Static call made on this collaborator's class from the target.
     *
     * @param label input label
     * @return prefixed label
     */
    public static String prefix(String label) {
        return "ext:" + label;
    }
}
