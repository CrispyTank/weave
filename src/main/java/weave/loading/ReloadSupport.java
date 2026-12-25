package weave.loading;

/**
 * Whether a target supports redefinition/reload after first load.
 *
 * <p>Model/contract enum only. It marks the documented limitation on reload
 * paths that the framework cannot re-transform or redefine.</p>
 *
 * @since 17
 */
public enum ReloadSupport {

    /** Redefinition/reload of this target is supported by the framework. */
    SUPPORTED,

    /** Reload is not supported; the path reports the documented limitation. */
    UNSUPPORTED
}
