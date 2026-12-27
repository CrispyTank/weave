package weave.synthetic;

import weave.accessor.AccessorDescriptor;
import weave.accessor.AccessorRole;
import weave.core.GeneratedMemberNames;
import weave.core.TransformPipeline;
import weave.core.WeaveFramework;
import weave.descriptor.MemberLocation;
import weave.intercept.HookKind;
import weave.intercept.InterceptionInvocation;
import weave.intercept.InterceptionObservation;
import weave.intercept.InterceptionOutcome;
import weave.intercept.InterceptorDispatcher;
import weave.invoker.InvokerDescriptor;
import weave.loading.ClassBytesSource;
import weave.loading.ReloadIdentity;
import weave.loading.ReloadSupport;
import weave.loading.TransformingClassLoader;
import weave.registration.MixinPhase;
import weave.registration.TargetMatcher;
import weave.validity.ValidityResult;

import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

/**
 * Reusable probe for the W-1.0 pipeline: loads the transformed
 * {@link SyntheticModItem} in an isolated loader and observes accessor,
 * invoker, HEAD, RETURN_MODIFY, and CANCEL behavior against expected values,
 * then runs a concurrent registration/load/use probe.
 *
 * <p>The validity gate runs before any behavior assertion. Every observation
 * is reported as expected vs observed; the process exits non-zero on any
 * mismatch. This runner exercises the sandbox synthetic target only; it does
 * not touch Minecraft or any mod loader.</p>
 */
public final class SyntheticVerificationRunner {

    private static final String TARGET_INTERNAL = "weave/synthetic/SyntheticModItem";
    private static final String TARGET_BINARY = "weave.synthetic.SyntheticModItem";
    private static final int CONCURRENCY_THREADS = 8;

    private static final String GET_INST = GeneratedMemberNames.accessor(
            "instanceDurability", MemberLocation.INSTANCE, AccessorRole.GETTER);
    private static final String SET_INST = GeneratedMemberNames.accessor(
            "instanceDurability", MemberLocation.INSTANCE, AccessorRole.SETTER);
    private static final String GET_STAT = GeneratedMemberNames.accessor(
            "staticUses", MemberLocation.STATIC, AccessorRole.GETTER);
    private static final String SET_STAT = GeneratedMemberNames.accessor(
            "staticUses", MemberLocation.STATIC, AccessorRole.SETTER);
    private static final String INV_INST = GeneratedMemberNames.invoker("multiplyBy",
            MemberLocation.INSTANCE);
    private static final String INV_STAT = GeneratedMemberNames.invoker("staticPrefix",
            MemberLocation.STATIC);

    private final List<String> failures = new ArrayList<>();
    private int checks = 0;

    /**
     * Entry point.
     *
     * @param args unused
     */
    public static void main(String[] args) {
        InterceptorDispatcher.reset();
        new SyntheticVerificationRunner().run();
    }

    private void run() {
        WeaveFramework framework = new WeaveFramework();
        AtomicBoolean cancelNext = new AtomicBoolean(false);
        AtomicReference<String> headTarget = new AtomicReference<>();
        AtomicReference<Object> headReceiver = new AtomicReference<>();
        AtomicReference<Object[]> headArgs = new AtomicReference<>();
        AtomicReference<Object> retReceiver = new AtomicReference<>();
        AtomicReference<Object[]> retArgs = new AtomicReference<>();
        TargetMatcher matcher = type -> TARGET_INTERNAL.equals(type.internalName());
        registerStandardBindings(framework, matcher, cancelNext, headTarget,
                headReceiver, headArgs, retReceiver, retArgs);

        byte[] original = readOriginal();
        TransformPipeline pipeline = framework.pipeline();
        byte[] transformed = pipeline.apply(TARGET_INTERNAL, original, null);

        // Gate must run before any behavior assertion for this target.
        ValidityResult gateResult = framework.validityGate().validate(transformed);
        check("validity gate passes before behavior", Boolean.TRUE, gateResult.passed());

        if (gateResult.passed()) {
            runSingleThreadObservations(framework, cancelNext, headTarget,
                    headReceiver, headArgs, retReceiver, retArgs);
        }

        try {
            runConcurrencyProbe();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            failures.add("concurrency probe interrupted");
        }

        report();
    }

    /**
     * Registers the standard accessor/invoker/interceptor bindings against a
     * framework, descriptor-driven and independent of the concrete target
     * class beyond the matcher.
     *
     * @param framework framework to register on
     * @param matcher   target type matcher
     * @param cancelNext flag the CANCEL callback reads to decide cancellation
     * @param headTarget holder the HEAD callback records the attached target name into
     */
    private static void registerStandardBindings(WeaveFramework framework, TargetMatcher matcher,
                                                 AtomicBoolean cancelNext,
                                                 AtomicReference<String> headTarget,
                                                 AtomicReference<Object> headReceiver,
                                                 AtomicReference<Object[]> headArgs,
                                                 AtomicReference<Object> retReceiver,
                                                 AtomicReference<Object[]> retArgs) {
        framework.registerAccessor("acc-instance-get", matcher, MixinPhase.BEFORE_TARGET, 0,
                new AccessorDescriptor("instanceDurability", MemberLocation.INSTANCE,
                        AccessorRole.GETTER),
                GET_INST);
        framework.registerAccessor("acc-instance-set", matcher, MixinPhase.BEFORE_TARGET, 1,
                new AccessorDescriptor("instanceDurability", MemberLocation.INSTANCE,
                        AccessorRole.SETTER),
                SET_INST);
        framework.registerAccessor("acc-static-get", matcher, MixinPhase.BEFORE_TARGET, 2,
                new AccessorDescriptor("staticUses", MemberLocation.STATIC, AccessorRole.GETTER),
                GET_STAT);
        framework.registerAccessor("acc-static-set", matcher, MixinPhase.BEFORE_TARGET, 3,
                new AccessorDescriptor("staticUses", MemberLocation.STATIC, AccessorRole.SETTER),
                SET_STAT);

        framework.registerInvoker("inv-instance", matcher, MixinPhase.BEFORE_TARGET, 4,
                new InvokerDescriptor("multiplyBy", MemberLocation.INSTANCE, "(I)I", "I",
                        List.of("I"), true),
                INV_INST);
        framework.registerInvoker("inv-static", matcher, MixinPhase.BEFORE_TARGET, 5,
                new InvokerDescriptor("staticPrefix", MemberLocation.STATIC,
                        "(Ljava/lang/String;)Ljava/lang/String;", "Ljava/lang/String;",
                        List.of("Ljava/lang/String;"), true),
                INV_STAT);

        framework.registerInterceptor("head-useOn", matcher, MixinPhase.BEFORE_TARGET, 6,
                "useOn", "(I)I", HookKind.HEAD,
                invocation -> {
                    headTarget.set(invocation.context().targetInternalName());
                    headReceiver.set(invocation.receiver());
                    headArgs.set(invocation.arguments());
                    return InterceptionOutcome.passThrough();
                });
        framework.registerInterceptor("retmod-describe", matcher, MixinPhase.BEFORE_TARGET, 7,
                "describe", "()Ljava/lang/String;", HookKind.RETURN_MODIFY,
                invocation -> {
                    retReceiver.set(invocation.receiver());
                    retArgs.set(invocation.arguments());
                    return InterceptionOutcome.modifyReturn("modified-by-hook");
                });
        framework.registerInterceptor("cancel-useOn", matcher, MixinPhase.BEFORE_TARGET, 8,
                "useOn", "(I)I", HookKind.CANCEL,
                invocation -> cancelNext.get() ? InterceptionOutcome.cancel()
                        : InterceptionOutcome.passThrough());
        framework.registerInterceptor("throw-observe", matcher, MixinPhase.BEFORE_TARGET, 9,
                "riskyDivide", "(I)I", HookKind.THROW,
                invocation -> InterceptionOutcome.passThrough());
        framework.registerInterceptor("throw-swallow", matcher, MixinPhase.BEFORE_TARGET, 10,
                "riskyText", "()Ljava/lang/String;", HookKind.THROW,
                invocation -> InterceptionOutcome.modifyReturn("recovered"));

        String self = TARGET_INTERNAL;
        framework.registerCallInterceptor("redirect-multiply", matcher, MixinPhase.BEFORE_TARGET,
                11, "scaled", "(I)I", HookKind.REDIRECT, self, "multiplyBy", "(I)I", -1,
                invocation -> InterceptionOutcome.modifyReturn(42));
        framework.registerCallInterceptor("modify-prefix", matcher, MixinPhase.BEFORE_TARGET, 12,
                "composed", "(Ljava/lang/String;)Ljava/lang/String;", HookKind.MODIFY_ARG,
                self, "staticPrefix", "(Ljava/lang/String;)Ljava/lang/String;", 0,
                invocation -> InterceptionOutcome.modifyReturn("ADJ"));

        framework.registerInterceptor("head-constructor", matcher, MixinPhase.BEFORE_TARGET, 13,
                "<init>", "()V", HookKind.HEAD,
                invocation -> InterceptionOutcome.passThrough());

        String helper = "weave/synthetic/ExternalHelper";
        framework.registerCallInterceptor("redirect-external", matcher, MixinPhase.BEFORE_TARGET,
                14, "callExternalScale", "(I)I", HookKind.REDIRECT, helper, "scale", "(I)I", -1,
                invocation -> InterceptionOutcome.modifyReturn(42));
        framework.registerCallInterceptor("modify-external-prefix", matcher, MixinPhase.BEFORE_TARGET,
                15, "callExternalPrefix", "(Ljava/lang/String;)Ljava/lang/String;",
                HookKind.MODIFY_ARG, helper, "prefix", "(Ljava/lang/String;)Ljava/lang/String;", 0,
                invocation -> InterceptionOutcome.modifyReturn("ADJ"));
        framework.registerCallInterceptor("interface-decline", matcher, MixinPhase.BEFORE_TARGET,
                16, "callExtender", "(Ljava/lang/String;)Ljava/lang/String;",
                HookKind.MODIFY_ARG, "weave/synthetic/Extender", "transform",
                "(Ljava/lang/String;)Ljava/lang/String;", 0,
                invocation -> InterceptionOutcome.modifyReturn("WON'T APPLY"));

        framework.registerInterceptor("head-order-A", matcher, MixinPhase.BEFORE_TARGET, 20,
                "twoHeads", "()Ljava/lang/String;", HookKind.HEAD,
                invocation -> InterceptionOutcome.passThrough());
        framework.registerInterceptor("head-order-B", matcher, MixinPhase.BEFORE_TARGET, 21,
                "twoHeads", "()Ljava/lang/String;", HookKind.HEAD,
                invocation -> InterceptionOutcome.passThrough());
        // Same phase and order: registration order is reversed, the id tie-break
        // must still resolve to a deterministic a-tie before b-tie order.
        framework.registerInterceptor("b-tie", matcher, MixinPhase.BEFORE_TARGET, 22,
                "twoHeads", "()Ljava/lang/String;", HookKind.HEAD,
                invocation -> InterceptionOutcome.passThrough());
        framework.registerInterceptor("a-tie", matcher, MixinPhase.BEFORE_TARGET, 22,
                "twoHeads", "()Ljava/lang/String;", HookKind.HEAD,
                invocation -> InterceptionOutcome.passThrough());
    }

    private void runSingleThreadObservations(WeaveFramework framework, AtomicBoolean cancelNext,
                                             AtomicReference<String> headTarget,
                                             AtomicReference<Object> headReceiver,
                                             AtomicReference<Object[]> headArgs,
                                             AtomicReference<Object> retReceiver,
                                             AtomicReference<Object[]> retArgs) {
        ClassBytesSource source = internalName -> readOriginal();
        TransformingClassLoader loader = framework.createLoader(
                SyntheticVerificationRunner.class.getClassLoader(), source, TARGET_BINARY);

        Class<?> target;
        try {
            target = loader.loadClass(TARGET_BINARY);
        } catch (Exception e) {
            failures.add("target class did not load: " + e.getMessage());
            return;
        }

        Object instance;
        try {
            instance = target.getDeclaredConstructor().newInstance();
        } catch (ReflectiveOperationException e) {
            failures.add("target instantiation failed: " + e.getMessage());
            return;
        }

        // Constructor HEAD: the <init> entry hook fired during instantiation.
        InterceptionObservation ctorObs = InterceptorDispatcher.last("head-constructor");
        check("constructor HEAD hook fired on <init>", true,
                ctorObs != null && "HEAD".equals(ctorObs.phase()));

        // Accessor: instance getter reads the private field.
        int durability = (int) invoke(target, instance, GET_INST);
        check("accessor instance getter reads private field", 100, durability);

        // Invoker: instance method call preserves argument and return.
        int product = (int) invoke(target, instance, INV_INST, 3);
        check("invoker instance multiplyBy(3)", 300, product);

        // Accessor: instance setter writes and persists on the instance.
        invoke(target, instance, SET_INST, 77);
        int afterSet = (int) invoke(target, instance, GET_INST);
        check("accessor instance setter+getter", 77, afterSet);

        // Accessor: static getter/setter without an instance.
        int staticBefore = (int) invokeStatic(target, GET_STAT);
        check("accessor static getter initial value", 0, staticBefore);
        invokeStatic(target, SET_STAT, 5);
        int staticAfter = (int) invokeStatic(target, GET_STAT);
        check("accessor static setter+getter", 5, staticAfter);

        // Invoker: static method call without an instance.
        String prefix = (String) invokeStatic(target, INV_STAT, "x");
        check("invoker static staticPrefix(\"x\")", "static:x", prefix);

        // HEAD observes the entry arguments before the body runs.
        int useResult = (int) invoke(target, instance, "useOn", 10);
        check("useOn(10) body return", 67, useResult);
        InterceptionObservation head = InterceptorDispatcher.last("head-useOn");
        Object headArg = head == null ? "<no observation>" : head.arguments().get(1);
        check("HEAD captured entry argument", 10, headArg);
        check("HEAD context attached matched target name", TARGET_INTERNAL, headTarget.get());
        check("HEAD captured target instance this", instance, headReceiver.get());
        check("HEAD captured formal argument array", 10,
                headArgs.get() == null ? null : headArgs.get()[0]);

        // RETURN_MODIFY replaces the returned value.
        String described = (String) invoke(target, instance, "describe");
        check("RETURN_MODIFY describe()", "modified-by-hook", described);
        check("RETURN captured target instance this", instance, retReceiver.get());
        check("RETURN captured empty formal argument array", 0,
                retArgs.get() == null ? -1 : retArgs.get().length);

        // CANCEL suppresses the body side effect and returns the default value.
        String historyBefore = (String) invoke(target, instance, "history");
        int staticBeforeCancel = (int) invokeStatic(target, "staticUseCount");
        cancelNext.set(true);
        int canceled = (int) invoke(target, instance, "useOn", 99);
        check("CANCEL useOn(99) default return", 0, canceled);
        String historyAfter = (String) invoke(target, instance, "history");
        check("CANCEL suppressed history side effect", historyBefore, historyAfter);
        int staticAfterCancel = (int) invokeStatic(target, "staticUseCount");
        check("CANCEL suppressed static increment", staticBeforeCancel, staticAfterCancel);

        // THROW: observer records the escaping exception and leaves it to rethrow.
        Throwable thrown;
        try {
            invoke(target, instance, "riskyDivide", 0);
            thrown = null;
        } catch (Throwable t) {
            thrown = t;
        }
        check("THROW default rethrows the original exception", true,
                thrown instanceof IllegalStateException);
        InterceptionObservation throwObs = InterceptorDispatcher.last("throw-observe");
        check("THROW observation captured the throwable", true,
                throwObs != null && throwObs.capturedReturn() instanceof IllegalStateException);
        Throwable cap = throwObs == null ? null
                : (throwObs.capturedReturn() instanceof Throwable t ? t : null);
        check("THROW captured exception message", "zero divisor",
                cap instanceof IllegalStateException ? cap.getMessage() : null);

        // THROW: callback swallows the exception and supplies a replacement return.
        String recovered = (String) invoke(target, instance, "riskyText");
        check("THROW swallowed with replacement return", "recovered", recovered);

        // REDIRECT: internal virtual call is skipped and the callback supplies the result.
        int redirected = (int) invoke(target, instance, "scaled", 5);
        check("REDIRECT returns callback replacement", 42, redirected);
        InterceptionObservation redirectObs = InterceptorDispatcher.last("redirect-multiply");
        check("REDIRECT captured receiver and argument", true,
                redirectObs != null && redirectObs.arguments().size() == 2);

        // MODIFY_ARG: internal static call proceeds with the callback-adjusted argument.
        String composed = (String) invoke(target, instance, "composed", "x");
        check("MODIFY_ARG proceeds with adjusted argument", "static:ADJ", composed);
        InterceptionObservation modifyObs = InterceptorDispatcher.last("modify-prefix");
        check("MODIFY_ARG captured original argument", "x",
                modifyObs == null ? null : modifyObs.capturedReturn());

        // REDIRECT on an external-object receiver: the receiver is not this target.
        int extRedirected = (int) invoke(target, instance, "callExternalScale", 5);
        check("REDIRECT external receiver returns callback replacement", 42, extRedirected);
        InterceptionObservation extRedirectObs = InterceptorDispatcher.last("redirect-external");
        check("REDIRECT external receiver captured receiver and argument", true,
                extRedirectObs != null && extRedirectObs.arguments().size() == 2);

        // MODIFY_ARG on an external-owner static call proceeds with the adjusted argument.
        String extPrefix = (String) invoke(target, instance, "callExternalPrefix", "x");
        check("MODIFY_ARG external static call uses adjusted argument", "ext:ADJ", extPrefix);

        // MODIFY_ARG against an interface call is declined gracefully: original body runs.
        String extenderOriginal = (String) invoke(target, instance, "callExtender", "x");
        check("MODIFY_ARG interface call declined, original result preserved", "impl:x",
                extenderOriginal);

        // Two HEAD hooks on the same method fire in declared (A then B) order.
        invoke(target, instance, "twoHeads");
        List<InterceptionObservation> all = InterceptorDispatcher.observations();
        int idxA = indexOfObservation(all, "head-order-A");
        int idxB = indexOfObservation(all, "head-order-B");
        check("HEAD A fires before HEAD B", true, idxA >= 0 && idxB > idxA);
        int idATie = indexOfObservation(all, "a-tie");
        int idBTie = indexOfObservation(all, "b-tie");
        check("same-order HEAD bindings resolve by id tie-break", true,
                idATie >= 0 && idBTie > idATie);

        // Bounded observation log: shrink retention and confirm oldest entries evict.
        int savedCapacity = InterceptorDispatcher.capacity();
        InterceptorDispatcher.setCapacity(3);
        for (int i = 0; i < 8; i++) {
            invoke(target, instance, "useOn", i);
        }
        check("bounded log retains no more than capacity", 3,
                InterceptorDispatcher.observations().size());
        InterceptorDispatcher.setCapacity(savedCapacity);

        // Reload identity recorded; 1.0 reports reload UNSUPPORTED.
        ReloadIdentity identity = loader.identityOf(TARGET_INTERNAL);
        check("reload identity recorded", Boolean.TRUE, identity != null);
        check("reload reported UNSUPPORTED", ReloadSupport.UNSUPPORTED,
                identity == null ? null : identity.reloadSupport());
    }

    /**
     * Concurrent probe: N threads register against a fresh framework, then a
     * separate set of N threads loads and uses the target through one isolated
     * loader. Asserts no thread error, every observed value matches, and the
     * pipeline transformed the target exactly once.
     *
     * @throws InterruptedException if the probe waits on a latch and is interrupted
     */
    private void runConcurrencyProbe() throws InterruptedException {
        int threads = CONCURRENCY_THREADS;
        System.out.println("--- concurrency probe: " + threads + " threads ---");

        // Phase A: concurrent registration on a fresh framework.
        WeaveFramework regFramework = new WeaveFramework();
        TargetMatcher regMatcher = type -> TARGET_INTERNAL.equals(type.internalName());
        CountDownLatch startReg = new CountDownLatch(1);
        CountDownLatch doneReg = new CountDownLatch(threads);
        for (int i = 0; i < threads; i++) {
            final int index = i;
            Thread t = new Thread(() -> {
                try {
                    startReg.await();
                    regFramework.registerAccessor("acc-concurrent-" + index, regMatcher,
                            MixinPhase.BEFORE_TARGET, index,
                            new AccessorDescriptor("instanceDurability", MemberLocation.INSTANCE,
                                    AccessorRole.GETTER),
                            GET_INST);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    doneReg.countDown();
                }
            });
            t.start();
        }
        startReg.countDown();
        doneReg.await();
        check("concurrent registration: all " + threads + " bindings recorded", threads,
                regFramework.registrationCount());

        byte[] original = readOriginal();
        byte[] first = regFramework.pipeline().apply(TARGET_INTERNAL, original, null);
        byte[] second = regFramework.pipeline().apply(TARGET_INTERNAL, original, null);
        check("concurrent registration: snapshot transform deterministic", true,
                Arrays.equals(first, second));

        // Phase B: concurrent load + use on a fresh isolated loader.
        WeaveFramework useFramework = new WeaveFramework();
        registerStandardBindings(useFramework, regMatcher, new AtomicBoolean(false),
                new AtomicReference<>(), new AtomicReference<>(), new AtomicReference<>(),
                new AtomicReference<>(), new AtomicReference<>());
        ClassBytesSource source = internalName -> readOriginal();
        TransformingClassLoader loader = useFramework.createLoader(
                SyntheticVerificationRunner.class.getClassLoader(), source, TARGET_BINARY);

        List<Integer> durability = Collections.synchronizedList(new ArrayList<>());
        List<Integer> products = Collections.synchronizedList(new ArrayList<>());
        List<String> prefixes = Collections.synchronizedList(new ArrayList<>());
        AtomicReference<Throwable> firstError = new AtomicReference<>();
        CountDownLatch startUse = new CountDownLatch(1);
        CountDownLatch doneUse = new CountDownLatch(threads);
        for (int i = 0; i < threads; i++) {
            Thread t = new Thread(() -> {
                try {
                    startUse.await();
                    Class<?> target = loader.loadClass(TARGET_BINARY);
                    Object instance = target.getDeclaredConstructor().newInstance();
                    durability.add((int) invoke(target, instance, GET_INST));
                    products.add((int) invoke(target, instance, INV_INST, 3));
                    prefixes.add((String) invokeStatic(target, INV_STAT, "x"));
                } catch (Throwable throwable) {
                    firstError.compareAndSet(null, throwable);
                } finally {
                    doneUse.countDown();
                }
            });
            t.start();
        }
        startUse.countDown();
        doneUse.await();

        check("concurrent load: no thread threw", null,
                firstError.get() == null ? null : firstError.get().toString());
        check("concurrent load: " + threads + " durability observations", threads,
                durability.size());
        check("concurrent load: all durability = 100", true,
                durability.stream().allMatch(value -> value == 100));
        check("concurrent load: " + threads + " invoker observations", threads, products.size());
        check("concurrent load: all invoker products = 300", true,
                products.stream().allMatch(value -> value == 300));
        check("concurrent load: " + threads + " static invoker observations", threads,
                prefixes.size());
        check("concurrent load: all static prefixes = static:x", true,
                prefixes.stream().allMatch("static:x"::equals));
        check("concurrent load: pipeline transformed target once", 1, loader.transformRuns());
        check("concurrent load: one cached target snapshot", 1, loader.cachedTargetCount());
    }

    private static byte[] readOriginal() {
        try (InputStream in = SyntheticVerificationRunner.class.getResourceAsStream(
                "/" + TARGET_INTERNAL + ".class")) {
            if (in == null) {
                throw new IllegalStateException("missing resource: " + TARGET_INTERNAL);
            }
            return in.readAllBytes();
        } catch (IOException e) {
            throw new IllegalStateException("cannot read " + TARGET_INTERNAL + ": "
                    + e.getMessage(), e);
        }
    }

    private static Object invoke(Class<?> target, Object instance, String name,
                                 Object... args) {
        try {
            Method method = findMethod(target, name, args.length);
            return method.invoke(instance, args);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("invocation failed: " + name, e);
        }
    }

    private static Object invokeStatic(Class<?> target, String name, Object... args) {
        return invoke(target, null, name, args);
    }

    private static Method findMethod(Class<?> target, String name, int argCount) {
        for (Method method : target.getMethods()) {
            if (method.getName().equals(name) && method.getParameterCount() == argCount) {
                return method;
            }
        }
        throw new NoSuchMethodError(name + " with " + argCount + " parameter(s)");
    }

    private static int indexOfObservation(List<InterceptionObservation> observations,
                                          String bindingId) {
        for (int i = 0; i < observations.size(); i++) {
            if (observations.get(i).bindingId().equals(bindingId)) {
                return i;
            }
        }
        return -1;
    }

    private void check(String label, Object expected, Object observed) {
        checks++;
        boolean ok = expected == null ? observed == null : expected.equals(observed);
        System.out.printf("[%s] %s: expected=%s observed=%s%n",
                ok ? "PASS" : "FAIL", label, expected, observed);
        if (!ok) {
            failures.add(label);
        }
    }

    private void report() {
        System.out.println("synthetic: " + (checks - failures.size()) + "/" + checks + " PASS");
        if (!failures.isEmpty()) {
            failures.forEach(failure -> System.out.println("FAILED: " + failure));
            System.exit(1);
        }
    }
}
