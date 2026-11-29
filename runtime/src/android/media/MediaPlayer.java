package android.media;

public class MediaPlayer {
    public MediaPlayer() {}
    public void setDataSource(String path) {}
    public void setDataSource(android.content.Context context, android.net.Uri uri) {}
    public void prepare() {}
    public void prepareAsync() {}
    public void start() {}
    public void pause() {}
    public void stop() {}
    public void reset() {}
    public void release() {}
    public boolean isPlaying() { return false; }
    public void seekTo(int msec) {}
    public int getCurrentPosition() { return 0; }
    public int getDuration() { return 0; }
    public void setVolume(float leftVolume, float rightVolume) {}
    public void setLooping(boolean looping) {}
    public void setOnPreparedListener(OnPreparedListener listener) {}
    public void setOnCompletionListener(OnCompletionListener listener) {}
    public void setOnErrorListener(OnErrorListener listener) {}
    public interface OnPreparedListener { void onPrepared(MediaPlayer mp); }
    public interface OnCompletionListener { void onCompletion(MediaPlayer mp); }
    public interface OnErrorListener { boolean onError(MediaPlayer mp, int what, int extra); }
}
