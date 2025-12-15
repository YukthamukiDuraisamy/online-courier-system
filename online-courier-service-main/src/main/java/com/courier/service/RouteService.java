package com.courier.service;

import com.courier.util.Dijkstra;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * Enhanced Route Service for Indian courier network using Dijkstra's algorithm.
 * Provides comprehensive shortest path calculation between major Indian cities.
 */
@Service
public class RouteService {

    @Autowired
    private Dijkstra dijkstra;

    // Comprehensive Indian cities coordinates for map visualization (latitude, longitude)
    private static final Map<String, double[]> INDIAN_CITY_COORDINATES = new HashMap<>();
    
    // Major Indian cities list for the courier network
    private static final List<String> MAJOR_INDIAN_CITIES = Arrays.asList(
        // Tier 1 Metropolitan cities
        "Mumbai", "Delhi", "Bangalore", "Kolkata", "Chennai", "Hyderabad",
        // Major commercial centers
        "Pune", "Ahmedabad", "Surat", "Jaipur", "Lucknow", "Kanpur", 
        "Nagpur", "Indore", "Thane", "Bhopal", "Visakhapatnam", "Pimpri-Chinchwad",
        "Patna", "Vadodara", "Ghaziabad", "Ludhiana", "Agra", "Nashik",
        // Important regional hubs
        "Faridabad", "Meerut", "Rajkot", "Kalyan-Dombivali", "Vasai-Virar", "Varanasi",
        "Srinagar", "Aurangabad", "Dhanbad", "Amritsar", "Navi Mumbai", "Allahabad",
        "Ranchi", "Howrah", "Coimbatore", "Jabalpur", "Gwalior", "Vijayawada",
        "Jodhpur", "Madurai", "Raipur", "Kota", "Guwahati", "Chandigarh",
        // Additional strategic locations
        "Solapur", "Hubli-Dharwad", "Tiruchirappalli", "Bareilly", "Mysore", 
        "Tirunelveli", "Salem", "Mira-Bhayandar", "Bhiwandi", "Saharanpur",
        "Gorakhpur", "Bikaner", "Amravati", "Noida", "Jamshedpur", "Bhilai",
        "Cuttack", "Firozabad", "Kochi", "Nellore", "Bhavnagar", "Dehradun",
        "Durgapur", "Asansol", "Rourkela", "Nanded", "Kolhapur", "Ajmer",
        "Akola", "Gulbarga", "Jamnagar", "Ujjain", "Loni", "Siliguri",
        "Jhansi", "Ulhasnagar", "Jammu", "Sangli-Miraj & Kupwad", "Mangalore", "Erode"
    );

    static {
        // Initialize comprehensive Indian city coordinates
        INDIAN_CITY_COORDINATES.put("Mumbai", new double[]{19.0760, 72.8777});
        INDIAN_CITY_COORDINATES.put("Delhi", new double[]{28.7041, 77.1025});
        INDIAN_CITY_COORDINATES.put("Bangalore", new double[]{12.9716, 77.5946});
        INDIAN_CITY_COORDINATES.put("Kolkata", new double[]{22.5726, 88.3639});
        INDIAN_CITY_COORDINATES.put("Chennai", new double[]{13.0827, 80.2707});
        INDIAN_CITY_COORDINATES.put("Hyderabad", new double[]{17.3850, 78.4867});
        INDIAN_CITY_COORDINATES.put("Pune", new double[]{18.5204, 73.8567});
        INDIAN_CITY_COORDINATES.put("Ahmedabad", new double[]{23.0225, 72.5714});
        INDIAN_CITY_COORDINATES.put("Surat", new double[]{21.1702, 72.8311});
        INDIAN_CITY_COORDINATES.put("Jaipur", new double[]{26.9124, 75.7873});
        INDIAN_CITY_COORDINATES.put("Lucknow", new double[]{26.8467, 80.9462});
        INDIAN_CITY_COORDINATES.put("Kanpur", new double[]{26.4499, 80.3319});
        INDIAN_CITY_COORDINATES.put("Nagpur", new double[]{21.1458, 79.0882});
        INDIAN_CITY_COORDINATES.put("Indore", new double[]{22.7196, 75.8577});
        INDIAN_CITY_COORDINATES.put("Thane", new double[]{19.2183, 72.9781});
        INDIAN_CITY_COORDINATES.put("Bhopal", new double[]{23.2599, 77.4126});
        INDIAN_CITY_COORDINATES.put("Visakhapatnam", new double[]{17.6868, 83.2185});
        INDIAN_CITY_COORDINATES.put("Pimpri-Chinchwad", new double[]{18.6298, 73.7997});
        INDIAN_CITY_COORDINATES.put("Patna", new double[]{25.5941, 85.1376});
        INDIAN_CITY_COORDINATES.put("Vadodara", new double[]{22.3072, 73.1812});
        INDIAN_CITY_COORDINATES.put("Ghaziabad", new double[]{28.6692, 77.4538});
        INDIAN_CITY_COORDINATES.put("Ludhiana", new double[]{30.9010, 75.8573});
        INDIAN_CITY_COORDINATES.put("Agra", new double[]{27.1767, 78.0081});
        INDIAN_CITY_COORDINATES.put("Nashik", new double[]{19.9975, 73.7898});
        INDIAN_CITY_COORDINATES.put("Faridabad", new double[]{28.4089, 77.3178});
        INDIAN_CITY_COORDINATES.put("Meerut", new double[]{28.9845, 77.7064});
        INDIAN_CITY_COORDINATES.put("Rajkot", new double[]{22.3039, 70.8022});
        INDIAN_CITY_COORDINATES.put("Kalyan-Dombivali", new double[]{19.2403, 73.1305});
        INDIAN_CITY_COORDINATES.put("Vasai-Virar", new double[]{19.4910, 72.8054});
        INDIAN_CITY_COORDINATES.put("Varanasi", new double[]{25.3176, 82.9739});
        INDIAN_CITY_COORDINATES.put("Srinagar", new double[]{34.0837, 74.7973});
        INDIAN_CITY_COORDINATES.put("Aurangabad", new double[]{19.8762, 75.3433});
        INDIAN_CITY_COORDINATES.put("Dhanbad", new double[]{23.7957, 86.4304});
        INDIAN_CITY_COORDINATES.put("Amritsar", new double[]{31.6340, 74.8723});
        INDIAN_CITY_COORDINATES.put("Navi Mumbai", new double[]{19.0330, 73.0297});
        INDIAN_CITY_COORDINATES.put("Allahabad", new double[]{25.4358, 81.8463});
        INDIAN_CITY_COORDINATES.put("Ranchi", new double[]{23.3441, 85.3096});
        INDIAN_CITY_COORDINATES.put("Howrah", new double[]{22.5958, 88.2636});
        INDIAN_CITY_COORDINATES.put("Coimbatore", new double[]{11.0168, 76.9558});
        INDIAN_CITY_COORDINATES.put("Jabalpur", new double[]{23.1815, 79.9864});
        INDIAN_CITY_COORDINATES.put("Gwalior", new double[]{26.2183, 78.1828});
        INDIAN_CITY_COORDINATES.put("Vijayawada", new double[]{16.5062, 80.6480});
        INDIAN_CITY_COORDINATES.put("Jodhpur", new double[]{26.2389, 73.0243});
        INDIAN_CITY_COORDINATES.put("Madurai", new double[]{9.9252, 78.1198});
        INDIAN_CITY_COORDINATES.put("Raipur", new double[]{21.2514, 81.6296});
        INDIAN_CITY_COORDINATES.put("Kota", new double[]{25.2138, 75.8648});
        INDIAN_CITY_COORDINATES.put("Guwahati", new double[]{26.1445, 91.7362});
        INDIAN_CITY_COORDINATES.put("Chandigarh", new double[]{30.7333, 76.7794});
        INDIAN_CITY_COORDINATES.put("Solapur", new double[]{17.6599, 75.9064});
        INDIAN_CITY_COORDINATES.put("Hubli-Dharwad", new double[]{15.3647, 75.1240});
        INDIAN_CITY_COORDINATES.put("Tiruchirappalli", new double[]{10.7905, 78.7047});
        INDIAN_CITY_COORDINATES.put("Bareilly", new double[]{28.3670, 79.4304});
        INDIAN_CITY_COORDINATES.put("Mysore", new double[]{12.2958, 76.6394});
        INDIAN_CITY_COORDINATES.put("Tirunelveli", new double[]{8.7139, 77.7567});
        INDIAN_CITY_COORDINATES.put("Salem", new double[]{11.6643, 78.1460});
        INDIAN_CITY_COORDINATES.put("Mira-Bhayandar", new double[]{19.2952, 72.8544});
        INDIAN_CITY_COORDINATES.put("Bhiwandi", new double[]{19.3002, 73.0502});
        INDIAN_CITY_COORDINATES.put("Saharanpur", new double[]{29.9680, 77.5552});
        INDIAN_CITY_COORDINATES.put("Gorakhpur", new double[]{26.7606, 83.3732});
        INDIAN_CITY_COORDINATES.put("Bikaner", new double[]{28.0229, 73.3119});
        INDIAN_CITY_COORDINATES.put("Amravati", new double[]{20.9374, 77.7796});
        INDIAN_CITY_COORDINATES.put("Noida", new double[]{28.5355, 77.3910});
        INDIAN_CITY_COORDINATES.put("Jamshedpur", new double[]{22.8046, 86.2029});
        INDIAN_CITY_COORDINATES.put("Bhilai", new double[]{21.1938, 81.3509});
        INDIAN_CITY_COORDINATES.put("Cuttack", new double[]{20.4625, 85.8828});
        INDIAN_CITY_COORDINATES.put("Firozabad", new double[]{27.1592, 78.3957});
        INDIAN_CITY_COORDINATES.put("Kochi", new double[]{9.9312, 76.2673});
        INDIAN_CITY_COORDINATES.put("Nellore", new double[]{14.4426, 79.9865});
        INDIAN_CITY_COORDINATES.put("Bhavnagar", new double[]{21.7645, 72.1519});
        INDIAN_CITY_COORDINATES.put("Dehradun", new double[]{30.3165, 78.0322});
        INDIAN_CITY_COORDINATES.put("Durgapur", new double[]{23.4820, 87.3119});
        INDIAN_CITY_COORDINATES.put("Asansol", new double[]{23.6739, 86.9524});
        INDIAN_CITY_COORDINATES.put("Rourkela", new double[]{22.2604, 84.8536});
        INDIAN_CITY_COORDINATES.put("Nanded", new double[]{19.1383, 77.2975});
        INDIAN_CITY_COORDINATES.put("Kolhapur", new double[]{16.7050, 74.2433});
        INDIAN_CITY_COORDINATES.put("Ajmer", new double[]{26.4499, 74.6399});
        INDIAN_CITY_COORDINATES.put("Akola", new double[]{20.7002, 77.0082});
        INDIAN_CITY_COORDINATES.put("Gulbarga", new double[]{17.3297, 76.8343});
        INDIAN_CITY_COORDINATES.put("Jamnagar", new double[]{22.4697, 70.0522});
        INDIAN_CITY_COORDINATES.put("Ujjain", new double[]{23.1765, 75.7885});
        INDIAN_CITY_COORDINATES.put("Loni", new double[]{28.7333, 77.2833});
        INDIAN_CITY_COORDINATES.put("Siliguri", new double[]{26.7271, 88.3953});
        INDIAN_CITY_COORDINATES.put("Jhansi", new double[]{25.4484, 78.5685});
        INDIAN_CITY_COORDINATES.put("Ulhasnagar", new double[]{19.2215, 73.1645});
        INDIAN_CITY_COORDINATES.put("Jammu", new double[]{32.7266, 74.8570});
        INDIAN_CITY_COORDINATES.put("Sangli-Miraj & Kupwad", new double[]{16.8524, 74.5815});
        INDIAN_CITY_COORDINATES.put("Mangalore", new double[]{12.9141, 74.8560});
        INDIAN_CITY_COORDINATES.put("Erode", new double[]{11.3410, 77.7172});
    }

    /**
     * Initialize the comprehensive Indian route network with realistic distances.
     */
    public void initializeIndianRouteNetwork() {
        dijkstra.initializeWithCities(MAJOR_INDIAN_CITIES);
        
        // Major highway connections between Indian cities (distances in kilometers)
        
        // Mumbai connections (Western India hub)
        addRoute("Mumbai", "Pune", 149);
        addRoute("Mumbai", "Nashik", 165);
        addRoute("Mumbai", "Surat", 284);
        addRoute("Mumbai", "Ahmedabad", 524);
        addRoute("Mumbai", "Thane", 25);
        addRoute("Mumbai", "Navi Mumbai", 35);
        addRoute("Mumbai", "Aurangabad", 334);
        addRoute("Mumbai", "Indore", 588);
        addRoute("Mumbai", "Delhi", 1154);
        addRoute("Mumbai", "Bangalore", 984);
        addRoute("Mumbai", "Chennai", 1338);
        
        // Delhi connections (Northern India hub)
        addRoute("Delhi", "Ghaziabad", 19);
        addRoute("Delhi", "Faridabad", 29);
        addRoute("Delhi", "Noida", 25);
        addRoute("Delhi", "Gurgaon", 32);
        addRoute("Delhi", "Jaipur", 280);
        addRoute("Delhi", "Agra", 233);
        addRoute("Delhi", "Lucknow", 556);
        addRoute("Delhi", "Chandigarh", 248);
        addRoute("Delhi", "Amritsar", 452);
        addRoute("Delhi", "Kanpur", 441);
        addRoute("Delhi", "Meerut", 72);
        addRoute("Delhi", "Kolkata", 1472);
        addRoute("Delhi", "Bangalore", 2077);
        addRoute("Delhi", "Hyderabad", 1570);
        
        // Bangalore connections (Southern India tech hub)
        addRoute("Bangalore", "Chennai", 346);
        addRoute("Bangalore", "Hyderabad", 569);
        addRoute("Bangalore", "Mysore", 144);
        addRoute("Bangalore", "Coimbatore", 361);
        addRoute("Bangalore", "Kochi", 457);
        addRoute("Bangalore", "Mangalore", 352);
        addRoute("Bangalore", "Hubli-Dharwad", 426);
        
        // Chennai connections (Southern India hub)
        addRoute("Chennai", "Coimbatore", 507);
        addRoute("Chennai", "Madurai", 462);
        addRoute("Chennai", "Salem", 340);
        addRoute("Chennai", "Tiruchirappalli", 322);
        addRoute("Chennai", "Tirunelveli", 627);
        addRoute("Chennai", "Erode", 398);
        addRoute("Chennai", "Vijayawada", 429);
        addRoute("Chennai", "Hyderabad", 625);
        
        // Kolkata connections (Eastern India hub)
        addRoute("Kolkata", "Howrah", 8);
        addRoute("Kolkata", "Asansol", 213);
        addRoute("Kolkata", "Durgapur", 166);
        addRoute("Kolkata", "Siliguri", 561);
        addRoute("Kolkata", "Cuttack", 451);
        addRoute("Kolkata", "Dhanbad", 259);
        addRoute("Kolkata", "Ranchi", 423);
        addRoute("Kolkata", "Jamshedpur", 271);
        addRoute("Kolkata", "Guwahati", 1031);
        addRoute("Kolkata", "Bhubaneswar", 441);
        
        // Hyderabad connections (South-Central hub)
        addRoute("Hyderabad", "Vijayawada", 274);
        addRoute("Hyderabad", "Visakhapatnam", 612);
        addRoute("Hyderabad", "Nagpur", 500);
        addRoute("Hyderabad", "Pune", 559);
        addRoute("Hyderabad", "Aurangabad", 447);
        
        // Pune connections (Maharashtra commercial center)
        addRoute("Pune", "Pimpri-Chinchwad", 15);
        addRoute("Pune", "Nashik", 210);
        addRoute("Pune", "Aurangabad", 239);
        addRoute("Pune", "Solapur", 252);
        addRoute("Pune", "Kolhapur", 238);
        addRoute("Pune", "Satara", 109);
        
        // Ahmedabad connections (Gujarat hub)
        addRoute("Ahmedabad", "Surat", 263);
        addRoute("Ahmedabad", "Vadodara", 99);
        addRoute("Ahmedabad", "Rajkot", 216);
        addRoute("Ahmedabad", "Jamnagar", 337);
        addRoute("Ahmedabad", "Bhavnagar", 179);
        addRoute("Ahmedabad", "Gandhinagar", 23);
        
        // Jaipur connections (Rajasthan hub)
        addRoute("Jaipur", "Jodhpur", 342);
        addRoute("Jaipur", "Ajmer", 135);
        addRoute("Jaipur", "Bikaner", 333);
        addRoute("Jaipur", "Kota", 240);
        addRoute("Jaipur", "Udaipur", 393);
        
        // Central India connections
        addRoute("Indore", "Bhopal", 196);
        addRoute("Indore", "Ujjain", 56);
        addRoute("Indore", "Jabalpur", 335);
        addRoute("Indore", "Raipur", 493);
        addRoute("Nagpur", "Jabalpur", 267);
        addRoute("Nagpur", "Raipur", 262);
        addRoute("Nagpur", "Amravati", 156);
        addRoute("Nagpur", "Akola", 250);
        
        // Uttar Pradesh network
        addRoute("Lucknow", "Kanpur", 74);
        addRoute("Lucknow", "Allahabad", 200);
        addRoute("Lucknow", "Varanasi", 286);
        addRoute("Lucknow", "Bareilly", 252);
        addRoute("Lucknow", "Gorakhpur", 273);
        addRoute("Kanpur", "Agra", 209);
        addRoute("Kanpur", "Allahabad", 126);
        addRoute("Agra", "Gwalior", 119);
        addRoute("Agra", "Jhansi", 228);
        
        // Bihar and Eastern connections
        addRoute("Patna", "Ranchi", 331);
        addRoute("Patna", "Dhanbad", 286);
        addRoute("Patna", "Gaya", 100);
        addRoute("Patna", "Muzaffarpur", 77);
        
        // Punjab and Northern connections
        addRoute("Ludhiana", "Amritsar", 143);
        addRoute("Ludhiana", "Jalandhar", 49);
        addRoute("Ludhiana", "Patiala", 64);
        addRoute("Chandigarh", "Ludhiana", 106);
        addRoute("Chandigarh", "Amritsar", 232);
        addRoute("Chandigarh", "Shimla", 113);
        
        // Jammu & Kashmir
        addRoute("Jammu", "Srinagar", 293);
        addRoute("Jammu", "Chandigarh", 213);
        
        // Northeast connections
        addRoute("Guwahati", "Shillong", 103);
        addRoute("Guwahati", "Silchar", 343);
        
        // Additional strategic long-distance connections for better connectivity
        addRoute("Mumbai", "Hyderabad", 711);
        addRoute("Mumbai", "Kolkata", 1968);
        addRoute("Delhi", "Chennai", 2180);
        addRoute("Bangalore", "Kolkata", 1561);
        addRoute("Pune", "Bangalore", 835);
        addRoute("Ahmedabad", "Delhi", 938);
        addRoute("Jaipur", "Mumbai", 1177);
        addRoute("Lucknow", "Mumbai", 1057);
        addRoute("Nagpur", "Delhi", 813);
        addRoute("Indore", "Delhi", 734);
        addRoute("Bhopal", "Delhi", 707);
        addRoute("Visakhapatnam", "Chennai", 792);
        addRoute("Coimbatore", "Mumbai", 924);
    }

    /**
     * Add a route between two cities (updated for Indian network).
     */
    private void addRoute(String city1, String city2, int distance) {
        dijkstra.addEdgeByCityName(city1, city2, distance);
    }

    /**
     * Initialize the Indian route network if not already initialized.
     */
    private void ensureNetworkInitialized() {
        if (dijkstra.getV() == 0) {
            initializeIndianRouteNetwork();
        }
    }

    /**
     * Find the shortest path between two Indian cities with full route reconstruction.
     */
    public RouteResult findShortestRoute(String origin, String destination) {
        // Initialize the Indian network if not already done
        ensureNetworkInitialized();

        if (!INDIAN_CITY_COORDINATES.containsKey(origin)) {
            throw new IllegalArgumentException("Origin city not found in Indian network: " + origin);
        }
        if (!INDIAN_CITY_COORDINATES.containsKey(destination)) {
            throw new IllegalArgumentException("Destination city not found in Indian network: " + destination);
        }

        // Use enhanced Dijkstra with path reconstruction
        Dijkstra.PathResult pathResult = dijkstra.findShortestPathBetweenCities(origin, destination);

        // Create route result with full path information
        RouteResult result = new RouteResult();
        result.setOrigin(origin);
        result.setDestination(destination);
        result.setDistance(pathResult.getDistance());
        result.setOriginCoordinates(INDIAN_CITY_COORDINATES.get(origin));
        result.setDestinationCoordinates(INDIAN_CITY_COORDINATES.get(destination));

        // Set the actual shortest path
        result.setPath(pathResult.getPath());
        result.setIntermediateCities(pathResult.getPath().size() - 2); // Exclude origin and destination

        // Calculate path coordinates for map visualization
        List<double[]> pathCoordinates = calculateActualPathCoordinates(pathResult.getPath());
        result.setPathCoordinates(pathCoordinates);
        
        // Set reachability status
        result.setReachable(pathResult.isReachable());

        return result;
    }

    /**
     * Calculate actual path coordinates based on the real shortest path.
     */
    private List<double[]> calculateActualPathCoordinates(List<String> cityPath) {
        List<double[]> coordinates = new ArrayList<>();
        
        for (String city : cityPath) {
            double[] cityCoords = INDIAN_CITY_COORDINATES.get(city);
            if (cityCoords != null) {
                coordinates.add(cityCoords.clone());
            }
        }
        
        return coordinates;
    }

    /**
     * Get all available Indian cities.
     */
    public Set<String> getAllCities() {
        return new HashSet<>(INDIAN_CITY_COORDINATES.keySet());
    }

    /**
     * Get all major Indian cities list.
     */
    public List<String> getMajorIndianCities() {
        return new ArrayList<>(MAJOR_INDIAN_CITIES);
    }

    /**
     * Get Indian city coordinates.
     */
    public Map<String, double[]> getCityCoordinates() {
        return new HashMap<>(INDIAN_CITY_COORDINATES);
    }

    /**
     * Get distances from a specific city to all other cities.
     */
    public Map<String, Integer> getDistancesFromCity(String sourceCity) {
        ensureNetworkInitialized();
        
        if (!INDIAN_CITY_COORDINATES.containsKey(sourceCity)) {
            throw new IllegalArgumentException("Source city not found: " + sourceCity);
        }
        
        return dijkstra.getAllDistancesFromCity(sourceCity);
    }

    /**
     * Find multiple shortest routes from one city to multiple destinations.
     */
    public List<RouteResult> findMultipleRoutes(String origin, List<String> destinations) {
        List<RouteResult> results = new ArrayList<>();
        
        for (String destination : destinations) {
            try {
                results.add(findShortestRoute(origin, destination));
            } catch (IllegalArgumentException e) {
                // Skip cities not found in network
                System.err.println("Skipping route to " + destination + ": " + e.getMessage());
            }
        }
        
        return results;
    }

    /**
     * Get nearest cities within a specified distance from a source city.
     */
    public List<String> getNearestCities(String sourceCity, int maxDistance) {
        Map<String, Integer> distances = getDistancesFromCity(sourceCity);
        
        return distances.entrySet().stream()
                .filter(entry -> !entry.getKey().equals(sourceCity)) // Exclude source city
                .filter(entry -> entry.getValue() <= maxDistance)
                .filter(entry -> entry.getValue() != Integer.MAX_VALUE) // Exclude unreachable cities
                .sorted(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .collect(ArrayList::new, ArrayList::add, ArrayList::addAll);
    }

    /**
     * Enhanced Route result class for Indian courier network API responses.
     */
    public static class RouteResult {
        private String origin;
        private String destination;
        private int distance;
        private double[] originCoordinates;
        private double[] destinationCoordinates;
        private List<String> path;
        private List<double[]> pathCoordinates;
        private int intermediateCities;
        private boolean reachable;
        private String routeSummary;

        public RouteResult() {
            this.path = new ArrayList<>();
            this.pathCoordinates = new ArrayList<>();
            this.reachable = true;
        }

        // Enhanced getters and setters
        public String getOrigin() { return origin; }
        public void setOrigin(String origin) { 
            this.origin = origin; 
            updateRouteSummary();
        }

        public String getDestination() { return destination; }
        public void setDestination(String destination) { 
            this.destination = destination; 
            updateRouteSummary();
        }

        public int getDistance() { return distance; }
        public void setDistance(int distance) { 
            this.distance = distance; 
            updateRouteSummary();
        }

        public double[] getOriginCoordinates() { return originCoordinates; }
        public void setOriginCoordinates(double[] originCoordinates) { this.originCoordinates = originCoordinates; }

        public double[] getDestinationCoordinates() { return destinationCoordinates; }
        public void setDestinationCoordinates(double[] destinationCoordinates) { this.destinationCoordinates = destinationCoordinates; }

        public List<String> getPath() { return new ArrayList<>(path); }
        public void setPath(List<String> path) { 
            this.path = new ArrayList<>(path); 
            updateRouteSummary();
        }

        public List<double[]> getPathCoordinates() { return new ArrayList<>(pathCoordinates); }
        public void setPathCoordinates(List<double[]> pathCoordinates) { this.pathCoordinates = new ArrayList<>(pathCoordinates); }

        public int getIntermediateCities() { return intermediateCities; }
        public void setIntermediateCities(int intermediateCities) { this.intermediateCities = intermediateCities; }

        public boolean isReachable() { return reachable; }
        public void setReachable(boolean reachable) { this.reachable = reachable; }

        public String getRouteSummary() { return routeSummary; }

        /**
         * Get formatted distance with units.
         */
        public String getFormattedDistance() {
            if (!reachable) return "Unreachable";
            return distance + " km";
        }

        /**
         * Get estimated travel time (assuming average speed of 60 km/h).
         */
        public String getEstimatedTravelTime() {
            if (!reachable) return "N/A";
            int hours = distance / 60;
            int minutes = (distance % 60);
            if (hours > 0) {
                return hours + "h " + minutes + "m";
            } else {
                return minutes + "m";
            }
        }

        /**
         * Get path as formatted string.
         */
        public String getPathAsString() {
            if (path.isEmpty()) return "No path available";
            return String.join(" → ", path);
        }

        private void updateRouteSummary() {
            if (origin != null && destination != null) {
                if (reachable) {
                    routeSummary = String.format("%s to %s: %d km via %d cities", 
                        origin, destination, distance, intermediateCities);
                } else {
                    routeSummary = String.format("%s to %s: No route available", origin, destination);
                }
            }
        }

        @Override
        public String toString() {
            return String.format("RouteResult{origin='%s', destination='%s', distance=%d, " +
                    "reachable=%s, intermediateCities=%d, path=%s}", 
                    origin, destination, distance, reachable, intermediateCities, 
                    path.size() > 0 ? getPathAsString() : "[]");
        }
    }
}