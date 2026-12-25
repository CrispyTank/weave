package weave.harness;

/**
 * Planned characterization tests for method injection / interception (head, return,
 * invoke-wrap; cancellation; argument and locals capture).
 *
 * STATUS: assertions NOT EXECUTED. Placeholder compiles (W-002, off-PATH JDK 17); no assertion has been loaded or run. Placeholder only; no Weave code.
 *
 * Planned assertions:
 *  - A head-injection hook observes the original arguments before target body executes.
 *  - A return/modify-return hook replaces the returned value and downstream caller sees it.
 *  - Cancellation prevents the original target body from running (no side effects).
 *  - Wrapped invoke observes/redirects a nested method call inside the target.
 *
 * Demo target: {@link weave.demo.DemoTargetStateful} (order/side effects),
 * {@link weave.demo.DemoTargetPlain} (return value).
 */
public class MethodInterceptionTest {

    // TODO(W-DEFER-001): implement planned assertions when JDK + Weave source are available.
}
