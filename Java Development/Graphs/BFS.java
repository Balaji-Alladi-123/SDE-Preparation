package Graphs;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;

public class BFS {

    public static void main(String[] args) {
        ArrayList<ArrayList<Integer>> adj = new ArrayList<>(List.of(
                new ArrayList<>(List.of(2, 3, 1)),
                new ArrayList<>(List.of(0)),
                new ArrayList<>(List.of(0, 4)),
                new ArrayList<>(List.of(0)),
                new ArrayList<>(List.of(2))
        ));
       // bfs(adj);
       int[][] edges = {{0,1},{1,2},{2,0}};
        validPath(3,edges,0,2);
    }

    public static ArrayList<Integer> bfs(ArrayList<ArrayList<Integer>> adj) {
        // code here
        int n = adj.size();
        boolean[] visited = new boolean[n];
        ArrayList<Integer> res = new ArrayList<>();
        Queue<Integer> queue = new LinkedList<>();

        queue.add(0);
        visited[0] = true;

        while(!queue.isEmpty()) {
            Integer node = queue.poll();
            res.add(node);

            for(Integer val : adj.get(node)) {
                if(!visited[val]) {
                    queue.add(val);
                    visited[val] = true;
                }
            }
        }
        return res;
    }

    public static boolean validPath(int n, int[][] edges, int source, int destination) {
        int[] visited = new int[n];
        Queue<Integer> queue = new LinkedList<>();

        List<List<Integer>> adj = new ArrayList<>();

        for(int i=0;i<n;i++) {
            adj.add(new ArrayList<>());
        }

        for(int[] arr: edges) {
            int u = arr[0];
            int v = arr[1];

            adj.get(u).add(v);
            adj.get(v).add(u);
        }

        queue.offer(source);
        visited[source] = 1;

        while(!queue.isEmpty()) {
            Integer node = queue.poll();

            if(destination == node){
                return true;
            }

            for(int val : adj.get(node)) {
                if(visited[val]==0) {
                    visited[val] = 1;
                    queue.offer(val);
                }
            }
        }
        return false;
    }
}
