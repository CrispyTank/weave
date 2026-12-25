package weave.accessor;

/**
 * Role a generated accessor plays for its target field.
 *
 * <p>Model/contract enum only; it does not read or write any field.</p>
 *
 * @since 17
 */
public enum AccessorRole {

    /** Reads the field. */
    GETTER,

    /** Writes the field. */
    SETTER
}
