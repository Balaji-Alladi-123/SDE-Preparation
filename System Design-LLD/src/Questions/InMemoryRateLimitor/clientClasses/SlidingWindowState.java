package Questions.InMemoryRateLimitor.clientClasses;

import java.util.ArrayDeque;
import java.util.Deque;

public class SlidingWindowState {

    public Deque<Long> timestamps = new ArrayDeque<>();
   public  long lastAccessTime;
}
