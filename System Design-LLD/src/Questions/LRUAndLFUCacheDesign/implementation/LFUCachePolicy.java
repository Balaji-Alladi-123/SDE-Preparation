package Questions.LRUAndLFUCacheDesign.implementation;

import Questions.LRUAndLFUCacheDesign.EvictionPolicy;

import java.util.LinkedHashSet;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class LFUCachePolicy<K> implements EvictionPolicy<K> {
//            1. frequencyMap → How many times has each key been accessed?
//            2. frequencyBuckets → Which keys have the same access frequency?
//            3. minFrequency → What is the minimum frequency currently present in the cache?
    private final Map<K, Integer> frequencyMap = new ConcurrentHashMap<>();
    private final Map<Integer, LinkedHashSet<K>> frequencyBucket = new ConcurrentHashMap<>();

    private int minFrequency = 0;

    public void onInsert(K key) {
        frequencyMap.put(key,1);
        frequencyBucket.computeIfAbsent(1, f ->new LinkedHashSet<>()).add(key);
        minFrequency = 1;
    }

   public void onAccess(K key) {
        Integer oldFrequency = frequencyMap.get(key);
       if (oldFrequency == null) {
           return;
       }
       LinkedHashSet<K> oldBucket = frequencyBucket.get(oldFrequency);
       oldBucket.remove(key);
       if(oldBucket.isEmpty()) {
           frequencyBucket.remove(oldFrequency);
           if(minFrequency == oldFrequency){
               minFrequency++;
           }
       }
       int newFrequency = minFrequency+1;
       frequencyMap.put(key, newFrequency);
       frequencyBucket.computeIfAbsent(newFrequency, f -> new LinkedHashSet<>()).add(key);
    }

   public void onRemove(K key) {
       Integer frequency = frequencyMap.remove(key);
       if (frequency == null) {
           return;
       }
       LinkedHashSet<K> bucket =
               frequencyBucket.get(frequency);
       bucket.remove(key);
       if (bucket.isEmpty()) {
           frequencyBucket.remove(frequency);
           if (minFrequency == frequency) {
               updateMinFrequency();
           }
       }
    }

    public K evictKey() {
        if(frequencyBucket.isEmpty()) {
            return null;
        }
        LinkedHashSet<K> bucket = frequencyBucket.get(minFrequency);

        K key = bucket.iterator().next();
        bucket.remove(key);
        frequencyMap.remove(key);

        if(bucket.isEmpty()) {
            frequencyBucket.remove(minFrequency);
            updateMinFrequency();
        }
        return key;
    }

    private void updateMinFrequency() {
        minFrequency = Integer.MAX_VALUE;
        for(Integer value : frequencyBucket.keySet()) {
            minFrequency = Math.min(minFrequency,value);
        }
        if (frequencyBucket.isEmpty()) {
            minFrequency = 0;
        }
    }

}
