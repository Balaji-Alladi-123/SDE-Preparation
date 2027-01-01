package Questions.InMemoryRateLimitor.clientClasses;

public class FixedWindowState {
   public long windowStart;
    public int requestCount;
    public long lastAccessTime;

    public FixedWindowState(long currentTime) {
        this.windowStart = currentTime;
        this.requestCount = 0;
        this.lastAccessTime = currentTime;
    }
}
