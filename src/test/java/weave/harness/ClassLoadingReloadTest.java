package weave.harness;

/**
 * Planned characterization tests for class-loading and reload semantics: agent/transformer
 * registration, class redefinition, reload behavior, and class identity across reloads.
 *
 * STATUS: assertions NOT EXECUTED. Placeholder compiles (W-002, off-PATH JDK 17); no assertion has been loaded or run. Placeholder only; no Weave code.
 *
 * Planned assertions:
 *  - The transformer/agent registers against the target class loader before the target is
 *    first loaded.
 *  - Once transformed, the loaded class carries the expected members; repeated loads do not
 *    re-apply transforms to an already-loaded class.
 *  - Redefinition/reload of a target (where the framework supports it) keeps class identity
 *    consistent as documented; unsupported reload paths report the expected limitation.
 *
 * Demo target: {@link weave.demo.DemoTargetStateful} (load once, observe repeated access),
 * {@link weave.demo.DemoTargetPlain}.
 */
public class ClassLoadingReloadTest {

    // TODO(W-DEFER-001): implement planned assertions when JDK + Weave source are available.
}
