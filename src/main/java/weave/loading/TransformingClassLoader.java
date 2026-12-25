package weave.loading;

import weave.core.TransformPipeline;
import weave.validity.ValidityGate;
import weave.validity.ValidityResult;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Arrays;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Loader hook: a class loader that runs the registered transform pipeline on
 * target bytes before definition, gates the transformed bytes, and records
 * {@link ReloadIdentity} for every class it defines.
 *
 * <p>Classes under the owned binary-name prefixes are defined by this loader;
 * all other classes resolve through the parent loader. Reload is reported
 * {@link ReloadSupport#UNSUPPORTED} in 1.0: there is no redefinition path, so
 * an already-loaded class is never re-transformed on the same loader.</p>
 *
 * <p>Concurrency: class loading for a given name runs under the standard
 * class-loading lock ({@link #getClassLoadingLock(String)}). The transformed
 * bytes are cached per internal name behind a {@link ConcurrentHashMap}, so a
 * second concurrent or duplicate load reuses the already-transformed snapshot
 * instead of re-running the chain; the cache stores a defensive clone, so no
 * caller can mutate the bytes the loader defines. {@link #transformRuns()}
 * counts how many times the pipeline actually executed for evidence that a
 * target is transformed once per load identity.</p>
 *
 * @since 17
 */
public final class TransformingClassLoader extends ClassLoader implements LoaderHook {

    private final TransformPipeline pipeline;
    private final ValidityGate gate;
    private final ClassBytesSource source;
    private final String[] ownedPrefixes;
    private final Map<String, ReloadIdentity> identities = new ConcurrentHashMap<>();
    private final Map<String, byte[]> transformedCache = new ConcurrentHashMap<>();
    private final AtomicInteger transformRuns = new AtomicInteger();
    private volatile ClassLoader externalHookTarget;

    /**
     * @param parent         parent class loader for delegation
     * @param pipeline       ordered transform pipeline
     * @param gate           validity gate run before definition
     * @param source         original class bytes source
     * @param ownedPrefixes  binary-name prefixes this loader defines itself
     *                       (e.g. {@code weave.synthetic.}); others delegate to parent
     */
    public TransformingClassLoader(ClassLoader parent, TransformPipeline pipeline,
                                   ValidityGate gate, ClassBytesSource source,
                                   String... ownedPrefixes) {
        super(parent);
        this.pipeline = pipeline;
        this.gate = gate;
        this.source = source;
        this.ownedPrefixes = ownedPrefixes.clone();
    }

    /**
     * {@link LoaderHook} seam: records an external loader the framework
     * adapter may bind to in a later integration workstream.
     *
     * @param classLoader external loader reference
     */
    @Override
    public void register(ClassLoader classLoader) {
        this.externalHookTarget = classLoader;
    }

    @Override
    protected Class<?> loadClass(String name, boolean resolve) throws ClassNotFoundException {
        synchronized (getClassLoadingLock(name)) {
            Class<?> loaded = findLoadedClass(name);
            if (loaded == null) {
                if (isOwned(name)) {
                    loaded = findClass(name);
                } else {
                    loaded = super.loadClass(name, resolve);
                }
            }
            if (resolve) {
                resolveClass(loaded);
            }
            return loaded;
        }
    }

    @Override
    protected Class<?> findClass(String name) throws ClassNotFoundException {
        String internalName = name.replace('.', '/');
        synchronized (getClassLoadingLock(name)) {
            byte[] definition = transformedCache.get(internalName);
            if (definition == null) {
                byte[] original = source.read(internalName);
                byte[] transformed = pipeline.apply(internalName, original, this);

                ValidityResult gateResult = gate.validate(transformed);
                if (!gateResult.passed()) {
                    throw new ClassFormatError("validity gate failed for " + name + ": "
                            + gateResult.reasons());
                }

                definition = transformed.clone();
                transformedCache.put(internalName, definition);
                transformRuns.incrementAndGet();
            }

            Class<?> defined = findLoadedClass(name);
            if (defined == null) {
                defined = defineClass(name, definition, 0, definition.length);
                String token = identityToken(name, definition);
                identities.put(internalName, new ReloadIdentity(this, internalName, token,
                        ReloadSupport.UNSUPPORTED));
            }
            return defined;
        }
    }

    /**
     * Returns the recorded reload identity for a defined target, or
     * {@code null} when this loader has not defined it.
     *
     * @param internalName JVM internal name
     * @return recorded identity, or {@code null}
     */
    public ReloadIdentity identityOf(String internalName) {
        return identities.get(internalName);
    }

    /**
     * Number of times the pipeline actually executed a transform for a cached
     * target. Under concurrent loading of one target this equals the number
     * of distinct transformed targets, not the number of load attempts.
     *
     * @return pipeline execution count
     */
    public int transformRuns() {
        return transformRuns.get();
    }

    /**
     * Number of distinct target snapshots held in the transform cache.
     *
     * @return cached target count
     */
    public int cachedTargetCount() {
        return transformedCache.size();
    }

    /**
     * Returns the external loader reference recorded via {@link #register(ClassLoader)},
     * if any.
     *
     * @return external hook target, or {@code null}
     */
    public ClassLoader externalHookTarget() {
        return externalHookTarget;
    }

    private boolean isOwned(String binaryName) {
        for (String prefix : ownedPrefixes) {
            if (binaryName.startsWith(prefix)) {
                return true;
            }
        }
        return false;
    }

    private static String identityToken(String name, byte[] definition) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(definition);
            StringBuilder hex = new StringBuilder();
            for (int i = 0; i < 8; i++) {
                hex.append(String.format("%02x", hash[i]));
            }
            return name + ":" + hex;
        } catch (NoSuchAlgorithmException e) {
            return name + ":" + Arrays.hashCode(definition);
        }
    }
}
