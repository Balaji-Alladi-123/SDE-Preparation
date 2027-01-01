package Trees.leetCode;

import java.util.HashMap;

public class PathSumIII {
    public static void main(String[] args) {
        TreeNode root = new TreeNode(10);
        root.left = new TreeNode(5);
        root.right = new TreeNode(-3);
        root.left.left = new TreeNode(3);
        root.left.right = new TreeNode(2);
        root.right.right = new TreeNode(11);
        root.left.left.left = new TreeNode(3);
        root.left.left.right = new TreeNode(-2);
        root.left.right.right = new TreeNode(1);

        pathSum(root,8);
    }

    public static int pathSum(TreeNode root, int targetSum) {
        HashMap<Long, Integer> prefix = new HashMap<>();
        prefix.put(0L, 1);
        return dfs(root, 0L, targetSum, prefix);
    }

    public static int dfs(TreeNode root, long currentSum, int target, HashMap<Long, Integer> map) {
        if (root == null) {
            return 0;
        }
        currentSum += root.val;

        long required = currentSum - target;
        int count = map.getOrDefault(required, 0);
        map.put(currentSum, map.getOrDefault(currentSum, 0) + 1);
        count += dfs(root.left, currentSum, target, map);
        count += dfs(root.right, currentSum, target, map);
        map.put(currentSum, map.get(currentSum)-1);
        return count;
    }
}
