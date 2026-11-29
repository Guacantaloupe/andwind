package android.animation;

public class AnimatorSet extends Animator {
    @Override public long getDuration() { return 0; }
    @Override public Animator setDuration(long duration) { return this; }
    @Override public boolean isRunning() { return false; }
    public void playTogether(Animator... items) {}
    public void playSequentially(Animator... items) {}
    public Builder play(Animator anim) { return new Builder(); }
    public static class Builder {
        public Builder with(Animator anim) { return this; }
        public Builder before(Animator anim) { return this; }
        public Builder after(Animator anim) { return this; }
        public Builder after(long delay) { return this; }
    }
}
