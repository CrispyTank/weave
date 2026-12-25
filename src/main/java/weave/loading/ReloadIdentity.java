package weave.loading;

/**
 * Identity and reload capability of an already-loaded target class.
 *
 * <p>Model/contract record only. The identity token lets a later pipeline
 * confirm that a reload resolves to the same class identity; the support
 * marker records whether reload is available or must be reported as the
 * documented unsupported limitation. No reload is performed by this type.</p>
 *
 * @param classLoader          loader that defined the target
 * @param targetInternalName   JVM internal name of the target class
 * @param identityToken        opaque token identifying the loaded class
 * @param reloadSupport        whether reload is supported for this target
 * @since 17
 */
public record ReloadIdentity(ClassLoader classLoader,
                             String targetInternalName,
                             String identityToken,
                             ReloadSupport reloadSupport) {
}
