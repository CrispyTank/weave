package weave.demo;

/**
 * Demo target: static field and static method, used to characterize static accessors and
 * static invokers that do not require an instance.
 *
 * SCAFFOLD TARGET — compiled and runtime-smoke-tested in W-002 (off-PATH JDK 17); no Weave
 * transform has been applied. Plain POJO; no framework code here.
 */
public class DemoTargetStatic {

    private static int staticCounter = 0;

    private static String staticLabel() {
        return "static";
    }

    public static int bump() {
        return ++staticCounter;
    }

    public static int staticCount() {
        return staticCounter;
    }
}
