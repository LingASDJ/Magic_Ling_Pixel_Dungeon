package com.shatteredpixel.shatteredpixeldungeon.custom.utils;

public abstract class Choice {

    public String text;

    public abstract void react();

    /** Convenience factory: a choice with the given label and action. */
    public static Choice of( String text, Runnable action ) {
        Choice c = new Choice() {
            @Override
            public void react() {
                if (action != null) action.run();
            }
        };
        c.text = text;
        return c;
    }
}
