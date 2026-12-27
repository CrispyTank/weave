package weave.synthetic;

/**
 * Concrete implementation of {@link Extender}, resolved through the interface
 * type held by the target.
 */
public class ExtenderImpl implements Extender {

    @Override
    public String transform(String input) {
        return "impl:" + input;
    }
}
