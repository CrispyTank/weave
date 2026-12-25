package weave.demo;

/**
 * Demo target: a plain POJO exercising field access, private method invocation, public
 * method return, and an overridable method.
 *
 * SCAFFOLD TARGET — compiled and runtime-smoke-tested in W-002 (off-PATH JDK 17); no Weave
 * transform has been applied. Plain POJO; no framework code here.
 *
 * Planned surface coverage:
 *  - private field accessor (get/set)
 *  - private method invoker
 *  - public method interception / return value capture
 *  - overridable method overwrite / dispatch
 */
public class DemoTargetPlain {

    private String message = "hello";
    private int privateScore = 10;

    public String getMessage() {
        return message;
    }

    private int privateScore() {
        return privateScore;
    }

    public int compute() {
        return privateScore + 5;
    }

    public String describe() {
        return "plain";
    }
}
