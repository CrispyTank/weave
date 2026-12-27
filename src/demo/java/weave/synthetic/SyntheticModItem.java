package weave.synthetic;

/**
 * Synthetic MC-mod-like target for the W-1.0 pipeline verification.
 *
 * <p>Plain POJO mirroring a mod item / use handler: a private instance field,
 * a private static field, a private instance method, a private static method,
 * and a public observable/cancelable use handler with an ordered side-effect
 * log. This class contains no framework code; Weave transforms it in an
 * isolated loader during the verification runner.</p>
 *
 * <p>This target stands in for a Minecraft item/use handler only for sandbox
 * verification. It is not a Minecraft class, and no Minecraft or mod-loader
 * runtime is involved.</p>
 */
public class SyntheticModItem {

    private int instanceDurability = 100;
    private static int staticUses = 0;
    private final StringBuilder history = new StringBuilder();
    private final ExternalHelper helper = new ExternalHelper();
    private final Extender extender = new ExtenderImpl();

    /**
     * Explicit no-arg constructor retained so a HEAD hook can be injected into
     * the synthetic target's {@code <init>}.
     */
    public SyntheticModItem() {
    }

    private int multiplyBy(int factor) {
        return instanceDurability * factor;
    }

    private static String staticPrefix(String label) {
        return "static:" + label;
    }

    /**
     * Public use handler, analogous to a mod item's use method. Records an
     * ordered side effect and increments the static use counter before
     * returning the remaining durability.
     *
     * @param charge amount consumed on use
     * @return remaining durability after the use
     */
    public int useOn(int charge) {
        history.append("use:").append(charge).append(';');
        staticUses++;
        return instanceDurability - charge;
    }

    /**
     * @return a plain description string subject to return-modify interception
     */
    public String describe() {
        return "synthetic";
    }

    /**
     * @return ordered side-effect log recorded by {@link #useOn(int)}
     */
    public String history() {
        return history.toString();
    }

    /**
     * @return number of recorded static uses
     */
    public static int staticUseCount() {
        return staticUses;
    }

    /**
     * Divides durability by the divisor; throws on a zero divisor so a THROW
     * hook has an escaping exception to observe.
     *
     * @param divisor divisor supplied by the caller
     * @return durability divided by the divisor
     */
    public int riskyDivide(int divisor) {
        if (divisor == 0) {
            throw new IllegalStateException("zero divisor");
        }
        return instanceDurability / divisor;
    }

    /**
     * @return never returns; always throws, for the swallowing THROW probe
     */
    public String riskyText() {
        throw new IllegalStateException("boom-text");
    }

    /**
     * Internal virtual call to {@link #multiplyBy(int)}; the matched call is a
     * REDIRECT probe target.
     *
     * @param factor factor supplied to the internal call
     * @return the internal call's result
     */
    public int scaled(int factor) {
        return multiplyBy(factor);
    }

    /**
     * Internal static call to {@link #staticPrefix(String)}; the matched call
     * is a MODIFY_ARG probe target.
     *
     * @param label label passed to the internal call
     * @return the internal call's result
     */
    public String composed(String label) {
        return staticPrefix(label);
    }

    /**
     * Instance call on an external {@link ExternalHelper} receiver; a REDIRECT
     * / MODIFY_ARG probe for the external-receiver (non-{@code this}) case.
     *
     * @param value input value passed to the helper
     * @return the helper's result
     */
    public int callExternalScale(int value) {
        return helper.scale(value);
    }

    /**
     * Static call on the {@link ExternalHelper} class; a MODIFY_ARG probe for an
     * external-owner static call.
     *
     * @param label input label passed to the helper
     * @return the helper's result
     */
    public String callExternalPrefix(String label) {
        return ExternalHelper.prefix(label);
    }

    /**
     * Interface-typed call; a MODIFY_ARG binding against it is declined gracefully.
     *
     * @param input raw input
     * @return the extender's original result
     */
    public String callExtender(String input) {
        return extender.transform(input);
    }

    /**
     * Target for two HEAD hooks registered together, verifying their runtime
     * callback order matches the declared order.
     *
     * @return a constant marker
     */
    public String twoHeads() {
        return "ok";
    }
}
