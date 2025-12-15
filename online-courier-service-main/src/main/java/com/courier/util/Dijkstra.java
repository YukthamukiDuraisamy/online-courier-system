package com.courier.util;

import org.springframework.stereotype.Component;

import java.util.*;

/**
 * Enhanced Dijkstra's algorithm implementation for finding shortest paths with path reconstruction.
 * Optimized for Indian courier service network with major cities.
 */
@Component
public class Dijkstra {

    /**
     * Represents a node in the graph with enhanced properties.
     */
    static class Node implements Comparable<Node> {
        public int node;
        public int cost;
        public String cityName;

        public Node() {
        }

        public Node(int node, int cost) {
            this.node = node;
            this.cost = cost;
        }

        public Node(int node, int cost, String cityName) {
            this.node = node;
            this.cost = cost;
            this.cityName = cityName;
        }

        @Override
        public int compareTo(Node other) {
            return Integer.compare(this.cost, other.cost);
        }
    }

    /**
     * Result class to hold shortest path information.
     */
    public static class PathResult {
        private final int distance;
        private final List<String> path;
        private final List<Integer> nodeIndices;

        public PathResult(int distance, List<String> path, List<Integer> nodeIndices) {
            this.distance = distance;
            this.path = new ArrayList<>(path);
            this.nodeIndices = new ArrayList<>(nodeIndices);
        }

        public int getDistance() { return distance; }
        public List<String> getPath() { return new ArrayList<>(path); }
        public List<Integer> getNodeIndices() { return new ArrayList<>(nodeIndices); }
        public int getPathLength() { return path.size(); }
        public boolean isReachable() { return distance != Integer.MAX_VALUE; }
    }

    private List<List<Node>> adj;
    private int V; // Number of vertices
    private Map<Integer, String> indexToCity;
    private Map<String, Integer> cityToIndex;

    /**
     * Enhanced constructor for Spring component with city mapping support.
     */
    public Dijkstra() {
        this.V = 0;
        this.adj = new ArrayList<>();
        this.indexToCity = new HashMap<>();
        this.cityToIndex = new HashMap<>();
    }

    /**
     * Initialize the graph with city names and vertices.
     * @param cities list of city names
     */
    public void initializeWithCities(List<String> cities) {
        this.V = cities.size();
        this.adj = new ArrayList<>();
        this.indexToCity.clear();
        this.cityToIndex.clear();
        
        for (int i = 0; i < V; i++) {
            adj.add(new ArrayList<>());
            indexToCity.put(i, cities.get(i));
            cityToIndex.put(cities.get(i), i);
        }
    }

    /**
     * Initialize the graph with a specified number of vertices (legacy method).
     * @param V number of vertices
     */
    public void initialize(int V) {
        this.V = V;
        this.adj = new ArrayList<>();
        for (int i = 0; i < V; i++) {
            adj.add(new ArrayList<>());
        }
    }

    /**
     * Add an edge between cities by name.
     * @param cityA first city name
     * @param cityB second city name
     * @param weight edge weight (distance in km)
     */
    public void addEdgeByCityName(String cityA, String cityB, int weight) {
        Integer indexA = cityToIndex.get(cityA);
        Integer indexB = cityToIndex.get(cityB);
        
        if (indexA != null && indexB != null) {
            addEdge(indexA, indexB, weight);
        }
    }

    /**
     * Add an edge to the graph.
     * @param u source vertex
     * @param v destination vertex
     * @param weight edge weight (distance/cost)
     */
    public void addEdge(int u, int v, int weight) {
        if (u < V && v < V) {
            adj.get(u).add(new Node(v, weight));
            adj.get(v).add(new Node(u, weight)); // For an undirected graph
        }
    }

    /**
     * Find shortest path with full path reconstruction between cities.
     * @param sourceCity source city name
     * @param targetCity target city name
     * @return PathResult containing distance and path
     */
    public PathResult findShortestPathBetweenCities(String sourceCity, String targetCity) {
        Integer srcIndex = cityToIndex.get(sourceCity);
        Integer targetIndex = cityToIndex.get(targetCity);
        
        if (srcIndex == null || targetIndex == null) {
            return new PathResult(Integer.MAX_VALUE, new ArrayList<>(), new ArrayList<>());
        }
        
        return findShortestPathWithReconstruction(srcIndex, targetIndex);
    }

    /**
     * Enhanced Dijkstra with path reconstruction.
     * @param src source vertex index
     * @param target target vertex index  
     * @return PathResult with distance and complete path
     */
    public PathResult findShortestPathWithReconstruction(int src, int target) {
        PriorityQueue<Node> pq = new PriorityQueue<>();
        int[] dist = new int[V];
        int[] prev = new int[V];
        boolean[] visited = new boolean[V];
        
        Arrays.fill(dist, Integer.MAX_VALUE);
        Arrays.fill(prev, -1);
        
        pq.add(new Node(src, 0));
        dist[src] = 0;

        while (!pq.isEmpty()) {
            Node current = pq.poll();
            int u = current.node;
            
            if (visited[u]) continue;
            visited[u] = true;
            
            // Early termination if we reached target
            if (u == target) break;

            for (Node neighbor : adj.get(u)) {
                int v = neighbor.node;
                int weight = neighbor.cost;
                
                if (!visited[v] && dist[u] != Integer.MAX_VALUE) {
                    int newDist = dist[u] + weight;
                    if (newDist < dist[v]) {
                        dist[v] = newDist;
                        prev[v] = u;
                        pq.add(new Node(v, newDist));
                    }
                }
            }
        }
        
        // Reconstruct path
        List<String> path = new ArrayList<>();
        List<Integer> nodeIndices = new ArrayList<>();
        
        if (dist[target] == Integer.MAX_VALUE) {
            return new PathResult(Integer.MAX_VALUE, path, nodeIndices);
        }
        
        int current = target;
        while (current != -1) {
            nodeIndices.add(0, current);
            path.add(0, indexToCity.getOrDefault(current, "City" + current));
            current = prev[current];
        }
        
        return new PathResult(dist[target], path, nodeIndices);
    }

    /**
     * Legacy method - Find the shortest path from source to all other vertices.
     * @param src source vertex
     * @return array of shortest distances
     */
    public int[] findShortestPath(int src) {
        PriorityQueue<Node> pq = new PriorityQueue<>();
        int[] dist = new int[V];
        Arrays.fill(dist, Integer.MAX_VALUE);

        pq.add(new Node(src, 0));
        dist[src] = 0;

        while (!pq.isEmpty()) {
            Node current = pq.poll();
            int u = current.node;

            for (Node neighbor : adj.get(u)) {
                int newDist = dist[u] + neighbor.cost;
                if (newDist < dist[neighbor.node]) {
                    dist[neighbor.node] = newDist;
                    pq.add(new Node(neighbor.node, newDist));
                }
            }
        }

        return dist;
    }

    /**
     * Get all cities and their shortest distances from source city.
     * @param sourceCity source city name
     * @return map of city to distance
     */
    public Map<String, Integer> getAllDistancesFromCity(String sourceCity) {
        Map<String, Integer> distances = new HashMap<>();
        Integer srcIndex = cityToIndex.get(sourceCity);
        
        if (srcIndex == null) return distances;
        
        int[] dist = findShortestPath(srcIndex);
        for (int i = 0; i < V; i++) {
            String city = indexToCity.getOrDefault(i, "City" + i);
            distances.put(city, dist[i]);
        }
        
        return distances;
    }

    /**
     * Print the shortest paths from source to all vertices.
     * @param src source vertex
     */
    public void printShortestPaths(int src) {
        int[] dist = findShortestPath(src);
        System.out.println("Shortest paths from source " + src);
        for (int i = 0; i < V; i++) {
            System.out.println(src + " to " + i + " is " + 
                    (dist[i] == Integer.MAX_VALUE ? "unreachable" : dist[i]));
        }
    }

    /**
     * Print shortest path between two cities with full route details.
     * @param sourceCity source city name
     * @param targetCity target city name
     */
    public void printPathBetweenCities(String sourceCity, String targetCity) {
        PathResult result = findShortestPathBetweenCities(sourceCity, targetCity);
        
        if (!result.isReachable()) {
            System.out.println("No route found from " + sourceCity + " to " + targetCity);
            return;
        }
        
        System.out.println("Shortest route from " + sourceCity + " to " + targetCity + ":");
        System.out.println("Distance: " + result.getDistance() + " km");
        System.out.println("Path: " + String.join(" → ", result.getPath()));
        System.out.println("Stops: " + (result.getPathLength() - 2) + " intermediate cities");
    }

    /**
     * Get the number of vertices in the graph.
     * @return number of vertices
     */
    public int getV() {
        return V;
    }

    /**
     * Get city name by index.
     * @param index vertex index
     * @return city name
     */
    public String getCityByIndex(int index) {
        return indexToCity.getOrDefault(index, "Unknown");
    }

    /**
     * Get index by city name.
     * @param cityName city name
     * @return vertex index, or -1 if not found
     */
    public int getIndexByCity(String cityName) {
        return cityToIndex.getOrDefault(cityName, -1);
    }

    /**
     * Get all cities in the network.
     * @return list of all city names
     */
    public List<String> getAllCities() {
        return new ArrayList<>(cityToIndex.keySet());
    }

    /**
     * Check if a city exists in the network.
     * @param cityName city name to check
     * @return true if city exists
     */
    public boolean hasCity(String cityName) {
        return cityToIndex.containsKey(cityName);
    }
}
