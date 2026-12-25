/**
 * Shared descriptor vocabulary for the Weave core model.
 *
 * <p>The types in this package (and the rest of {@code weave.*} core) are
 * <strong>model/contract types only</strong>: they describe the API surface and
 * semantics the later transform pipeline will map onto. They carry no bytecode
 * rewriting, no working access/invocation, and no executed behavior. Actual
 * class transformation is deferred to a later workstream (W-004).</p>
 *
 * @since 17
 */
package weave.descriptor;
