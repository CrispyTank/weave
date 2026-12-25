package weave.intercept;

import java.util.List;

/**
 * Static description of the call a handler is intercepting.
 *
 * <p>Model/contract record only. It identifies the target method and its
 * argument descriptors for the hook kind; actual argument values and locals
 * are not captured here because the model performs no interception.</p>
 *
 * @param targetInternalName JVM internal name of the declaring class
 * @param methodName         plain target method name
 * @param methodDescriptor   JVM descriptor of the target method
 * @param hookKind           hook position this context is for
 * @param argumentDescriptors ordered JVM descriptors of the formal arguments
 * @since 17
 */
public record InterceptionContext(String targetInternalName,
                                 String methodName,
                                 String methodDescriptor,
                                 HookKind hookKind,
                                 List<String> argumentDescriptors) {
}
