package weave.demo;

/**
 * Demo target: stateful object with a mutable counter and an ordered side-effect log.
 * Used to characterize interception order, cancellation, argument/locals capture, and
 * state mutation after a transform.
 *
 * SCAFFOLD TARGET — compiled and runtime-smoke-tested in W-002 (off-PATH JDK 17); no Weave
 * transform has been applied. Plain POJO; no framework code here.
 */
public class DemoTargetStateful {

    private int counter = 0;
    private StringBuilder log = new StringBuilder();

    public synchronized int increment() {
        counter++;
        log.append("inc:").append(counter).append(';');
        return counter;
    }

    public synchronized int current() {
        return counter;
    }

    public String history() {
        return log.toString();
    }

    public void reset() {
        counter = 0;
        log.setLength(0);
    }
}
