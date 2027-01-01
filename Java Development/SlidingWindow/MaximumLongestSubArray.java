package SlidingWindow;

import java.util.HashMap;

public class MaximumLongestSubArray {
    public static void main(String[] args) {
        int[]  nums = {10, 5, 2, 7, 1, -10};
        longestSubarray(nums, 15);
    }
    public static int longestSubarray(int[] A, int K) {
        // code here
        int highLength = 0, sum = 0, N = A.length;
        HashMap<Integer, Integer> map = new HashMap<>();
        for (int i = 0; i < N; i++) {
            sum += A[i];
            if (sum == K) {
                highLength = i + 1;
            }
            if (!map.containsKey(sum)) {
                map.put(sum, i);
            }
            if (map.containsKey(sum - K)) {
                highLength = Math.max(highLength, i - map.get(sum - K));
            }
        }
        return highLength;
    }
}
