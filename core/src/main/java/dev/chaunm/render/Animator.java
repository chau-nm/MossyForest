package dev.chaunm.render;

public class Animator {
    private AnimDef current;
    private float stateTime;

    public void update(float delta) {
        stateTime += delta;
    }

    public void play(AnimDef anim) {
        if (anim != current) {
            restart(anim);
        }
    }

    public void restart(AnimDef anim) {
        current = anim;
        stateTime = 0;
    }

    public int getFrameIndex() {
        int index = (int) (stateTime * current.fps());
        return current.loop() ? index % current.frames() : Math.min(index, current.frames() - 1);
    }

    public boolean isFinished() {
        return !current.loop() && stateTime >=  current.frames() / (float) current.fps();
    }
}
