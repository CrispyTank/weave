package weave.invoker;

import weave.descriptor.MemberLocation;

import java.util.List;

/**
 * Descriptor of the method an invoker mixin targets, including its signature
 * and exception-propagation marker.
 *
 * <p>Model/contract record only. Names and descriptors are declarative
 * metadata; no method is invoked here. The {@code descriptor} is the JVM
 * method descriptor (e.g. {@code "(ILjava/lang/String;)V"}); the return and
 * argument descriptors are kept explicitly alongside it for readability.</p>
 *
 * @param methodName          plain method name on the target class
 * @param location            instance or static member
 * @param descriptor          JVM method descriptor
 * @param returnDescriptor    JVM descriptor of the return type
 * @param argumentDescriptors ordered JVM descriptors of the formal arguments
 * @param propagateExceptions {@code true} if the wrapped call should propagate
 *                            target exceptions to the caller as a direct call
 *                            would
 * @since 17
 */
public record InvokerDescriptor(String methodName,
                               MemberLocation location,
                               String descriptor,
                               String returnDescriptor,
                               List<String> argumentDescriptors,
                               boolean propagateExceptions) {
}
