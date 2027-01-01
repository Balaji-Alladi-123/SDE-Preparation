package RecursionProblems.BackTracking;

import java.util.ArrayList;
import java.util.Collections;


public class SubSetSum {
    static ArrayList<Integer> subsetSums(int[] arr) {
        ArrayList<Integer> result = new ArrayList<>();
        backtrackSum(arr, 0, 0, result); // start with sum = 0
        Collections.sort(result); // sort if required
        return result;
    }

    static void backtrackSum(int[] nums, int index, int currSum, ArrayList<Integer> result) {
        if (index == nums.length) {
            result.add(currSum); // add final sum when all elements processed
            return;
        }

        // Choice 1: Exclude current element
        backtrackSum(nums, index + 1, currSum, result);

        // Choice 2: Include current element
        backtrackSum(nums, index + 1, currSum + nums[index], result);
    }

    static boolean isSubsetSum(int arr[], int sum) {
        // code here
        int n = arr.length;
        return recursion(arr,sum,n-1);
    }

    static boolean recursion(int[] arr, int sum, int idx) {
        if(idx== 0) {
            return arr[idx] == sum;
        }

        if(sum==0) {
            return true;
        }

        boolean pick = recursion(arr, sum-arr[idx],idx-1);
        boolean nonPick = recursion(arr, sum, idx-1);

        return pick || nonPick;
    }

    static boolean memorization(int[] arr, int sum, int idx, Boolean[] dp) {
        if(idx== 0) {
            return arr[idx] == sum;
        }

        if(dp[idx]!=false) {
            return dp[idx];
        }

        if(sum==0) {
            return dp[idx] = true;
        }

        boolean pick = recursion(arr, sum-arr[idx],idx-1);
        boolean nonPick = recursion(arr, sum, idx-1);
        dp[idx] = pick || nonPick;

        return dp[idx];
    }


    public static void main(String[] args) {
        int[] nums = {3, 34, 4, 12, 5, 2};
       // subsetSums(nums);
        Boolean[] dp = new Boolean[nums.length+1];
        memorization(nums,9,nums.length-1,dp);
        //isSubsetSum(nums, 9);
     }
}
