
import java.util.*;

class Solution {

    public int[] sortItems(int n, int m, int[] group,
                           List<List<Integer>> beforeItems) {

        // Step 1: Assign a unique group to ungrouped items
        int groupCount = m;

        for (int i = 0; i < n; i++) {
            if (group[i] == -1) {
                group[i] = groupCount++;
            }
        }

        // Step 2: Create two graphs
        List<Integer>[] itemGraph = new ArrayList[n];
        List<Integer>[] groupGraph = new ArrayList[groupCount];

        for (int i = 0; i < n; i++) {
            itemGraph[i] = new ArrayList<>();
        }

        for (int i = 0; i < groupCount; i++) {
            groupGraph[i] = new ArrayList<>();
        }

        int[] itemIndegree = new int[n];
        int[] groupIndegree = new int[groupCount];

        // Step 3: Build graphs using dependencies
        for (int i = 0; i < n; i++) {

            for (int prev : beforeItems.get(i)) {

                // Dependency: prev must come before i
                itemGraph[prev].add(i);
                itemIndegree[i]++;

                // Add group dependency only if groups differ
                if (group[prev] != group[i]) {
                    groupGraph[group[prev]].add(group[i]);
                    groupIndegree[group[i]]++;
                }
            }
        }

        // Step 4: Topological sort of groups
        List<Integer> groupOrder =
            topoSort(groupGraph, groupIndegree);

        if (groupOrder == null) {
            return new int[0];
        }

        // Step 5: Topological sort of items
        List<Integer> itemOrder =
            topoSort(itemGraph, itemIndegree);

        if (itemOrder == null) {
            return new int[0];
        }

        // Step 6: Put items into their respective groups
        List<Integer>[] groupedItems = new ArrayList[groupCount];

        for (int i = 0; i < groupCount; i++) {
            groupedItems[i] = new ArrayList<>();
        }

        for (int item : itemOrder) {
            groupedItems[group[item]].add(item);
        }

        // Step 7: Combine groups in topological order
        int[] result = new int[n];
        int index = 0;

        for (int g : groupOrder) {
            for (int item : groupedItems[g]) {
                result[index++] = item;
            }
        }

        return result;
    }

    // Kahn's Algorithm (BFS Topological Sort)
    private List<Integer> topoSort(
        List<Integer>[] graph, int[] indegree) {

        Queue<Integer> queue = new LinkedList<>();

        // Add nodes with indegree 0
        for (int i = 0; i < indegree.length; i++) {
            if (indegree[i] == 0) {
                queue.offer(i);
            }
        }

        List<Integer> order = new ArrayList<>();

        while (!queue.isEmpty()) {

            int node = queue.poll();
            order.add(node);

            for (int neighbor : graph[node]) {

                indegree[neighbor]--;

                if (indegree[neighbor] == 0) {
                    queue.offer(neighbor);
                }
            }
        }

        // Cycle detection
        if (order.size() != graph.length) {
            return null;
        }

        return order;
    }
}
