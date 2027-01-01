package Trees.leetCode;


public class MAXSUMBST {
    static int maxSum =0;
    public static void main(String[] args) {
        TreeNode root = new TreeNode(1);

        root.left = new TreeNode(4);
        root.right = new TreeNode(3);

        root.left.left = new TreeNode(2);
        root.left.right = new TreeNode(4);

        root.right.left = new TreeNode(2);
        root.right.right = new TreeNode(5);

        root.right.right.left = new TreeNode(4);
        root.right.right.right = new TreeNode(6);

        findMax(root);
        System.out.println(maxSum);
    }

    public static Node findMax(TreeNode root) {
        if(root == null) {
            return new Node(true, Integer.MAX_VALUE, Integer.MIN_VALUE,0);
        }

        Node left = findMax(root.left);
        Node right = findMax(root.right);

        if(left.isBST && right.isBST && left.max < root.val && right.min >  root.val) {
            int sum = left.max + root.val + right.min;

            maxSum = Math.max(maxSum,sum);

            return new Node(true, Math.min(root.val,left.min),
                    Math.max(root.val,right.max),sum);
        }

        return new Node(false, 0,0,0);
    }
}


class Node {
    boolean isBST;
    int min;
    int max;
    int sum;

    Node(boolean isBST, int min, int max, int sum) {
        this.isBST = isBST;
        this.min = min;
        this.max = max;
        this.sum = sum;
    }
}
