package weave.accessor;

import weave.descriptor.MemberLocation;

/**
 * Descriptor of the field an accessor mixin targets, and its get/set role.
 *
 * <p>Model/contract record only. The field name, instance/static location, and
 * role are declarative metadata; no reflective or direct field access happens
 * here.</p>
 *
 * @param fieldName plain (non-internal) field name on the target class
 * @param location  instance or static member
 * @param role      getter or setter role
 * @since 17
 */
public record AccessorDescriptor(String fieldName,
                                 MemberLocation location,
                                 AccessorRole role) {
}
