/**
 * Transform pipeline model: transformer contract, ordered context, and the
 * decline/unchanged result.
 *
 * <p>Model/contract types only. These describe the per-load transformer chain
 * and its input/output contract; they do not rewrite class bytes, do not load
 * classes, and no transformer in this package has been executed against a real
 * target. The working pipeline lands in W-004.</p>
 *
 * @since 17
 */
package weave.transform;
