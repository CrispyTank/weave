package weave.registration;

/**
 * Declared phase a registration applies in, relative to the target's own
 * behavior.
 *
 * <p>Model/contract enum only. Phase is a coarse ordering bucket; the finer
 * {@code order} within a phase is carried by {@link MixinRegistration}.</p>
 *
 * @since 17
 */
public enum MixinPhase {

    /** Registration applies before the target's own body/behavior. */
    BEFORE_TARGET,

    /** Registration applies after the target's own body/behavior. */
    AFTER_TARGET
}
