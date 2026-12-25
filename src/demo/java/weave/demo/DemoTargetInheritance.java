package weave.demo;

/**
 * Demo target: superclass/subclass pair used to characterize virtual dispatch, inherited
 * member access, and mixin application across the type hierarchy.
 *
 * SCAFFOLD TARGET — compiled and runtime-smoke-tested in W-002 (off-PATH JDK 17); no Weave
 * transform has been applied. Plain POJO; no framework code here.
 */
public class DemoTargetInheritance {

    public String name() {
        return "base";
    }

    public int baseValue() {
        return 1;
    }

    public static class Child extends DemoTargetInheritance {

        @Override
        public String name() {
            return "child";
        }

        public int childValue() {
            return 2;
        }
    }
}
