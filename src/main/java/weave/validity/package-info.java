/**
 * Bytecode validity-gate model: pass/fail result with reasons, and the gate
 * contract that behavior assertions run only after the gate passes.
 *
 * <p>Model/contract types only. These describe the validity check and its
 * result; no bytes are verified, loaded, or checked against the JVM verifier
 * here. A working validity gate lands in W-004.</p>
 *
 * @since 17
 */
package weave.validity;
