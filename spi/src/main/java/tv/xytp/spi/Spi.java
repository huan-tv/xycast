package tv.xytp.spi;

/** Version of the contract in this module. Bumped when an interface changes incompatibly. */
public final class Spi {

    /**
     * 1 = first frozen revision.
     *
     * <p>Promise: within 1.x, existing methods keep their signature and behaviour. New
     * capabilities arrive as new interfaces, never as changes to these ones.
     */
    public static final int VERSION = 1;

    private Spi() {
    }
}
