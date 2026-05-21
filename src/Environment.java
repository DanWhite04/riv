import java.util.HashMap;
import java.util.Map;
import java.util.List;
import java.util.ArrayList;


class Environment {
    private final Map<String, WaterEntity> entities = new HashMap<>();
    private final Map<String, List<String>> topology = new HashMap<>();
    private String outputRiverId = null;
    private double rainfall = 1.0;
    
    static class WaterEntity {
        final String name;
        final EntityType type;
        double currentFlow;
        
        // Dam-specific
        double capacity;
        double stored;
        double releaseRate;
        double inflowToday;
        
        // River-specific
        double baseFlow;
        double rainfallThreshold;
        
        // History for multi-day tracking
        List<Double> flowHistory = new ArrayList<>();
        List<Double> storageHistory = new ArrayList<>();
        
        WaterEntity(String name, EntityType type) {
            this.name = name;
            this.type = type;
            this.currentFlow = 0.0;
            this.stored = 0.0;
            this.releaseRate = 0.4;  // Default 40% daily release rate
            this.capacity = 500000.0; // Default 500,000 L capacity
            this.inflowToday = 0.0;
        }
        
        void recordDay() {
            flowHistory.add(currentFlow);
            storageHistory.add(stored);
        }
    }
    
    enum EntityType {
        RIVER, DAM, COMBINED_RIVER
    }
    
    void defineRiver(String name, double flow, double rainfallAmount) {
        WaterEntity river = new WaterEntity(name, EntityType.RIVER);
        river.baseFlow = flow;
        river.rainfallThreshold = rainfallAmount;
        river.currentFlow = calculateRiverFlow(flow, rainfallAmount);
        entities.put(name, river);
    }
    
    void defineDam(String name) {
        WaterEntity dam = new WaterEntity(name, EntityType.DAM);
        // Realistic dam parameters
        dam.capacity = 500000.0;    // 500,000 L storage
        dam.releaseRate = 0.4;      // Release 40% per day
        dam.stored = 0.0;           // Start empty
        entities.put(name, dam);
    }
    
    void defineDamWithControls(String name, double capacity, double releaseRate) {
        WaterEntity dam = new WaterEntity(name, EntityType.DAM);
        dam.capacity = capacity;
        dam.releaseRate = releaseRate;
        dam.stored = 0.0;
        entities.put(name, dam);
    }
    
    void defineCombinedRiver(String name, List<String> sources) {
        WaterEntity combined = new WaterEntity(name, EntityType.COMBINED_RIVER);
        double totalFlow = 0.0;
        
        for (String sourceName : sources) {
            WaterEntity source = entities.get(sourceName);
            if (source != null) {
                totalFlow += source.currentFlow;
            }
        }
        
        combined.currentFlow = totalFlow;
        entities.put(name, combined);
    }
    
    void addConnection(String fromName, String toName) {
        topology.putIfAbsent(fromName, new ArrayList<>());
        topology.get(fromName).add(toName);
    }
    
    void propagateFlows() {
        // Process all connections
        for (Map.Entry<String, List<String>> entry : topology.entrySet()) {
            String fromName = entry.getKey();
            WaterEntity from = entities.get(fromName);
            
            if (from != null) {
                for (String toName : entry.getValue()) {
                    WaterEntity to = entities.get(toName);
                    if (to != null) {
                        if (to.type == EntityType.DAM) {
                            to.inflowToday = from.currentFlow;
                            processDamFlow(to, from.currentFlow);
                        } else {
                            to.currentFlow = from.currentFlow;
                        }
                    }
                }
            }
        }
    }
    
    void simulateDay(int day) {
        // For day 1, rainfall contributes to river flow
        // For days 2-10, water works through the system
        
        if (day == 1) {
            // Initial flows already set
        } else {
            // Gradually reduce flows as water works through
            double decayFactor = Math.exp(-0.3 * (day - 1));
            
            for (WaterEntity entity : entities.values()) {
                if (entity.type == EntityType.RIVER) {
                    entity.currentFlow = entity.baseFlow * (rainfall / entity.rainfallThreshold) * decayFactor;
                }
            }
            
            // Recombine flows
            for (WaterEntity entity : entities.values()) {
                if (entity.type == EntityType.COMBINED_RIVER) {
                    //recalculated in propagation
                }
            }
        }
        
        propagateFlows();
        
        // Record history
        for (WaterEntity entity : entities.values()) {
            entity.recordDay();
        }
    }
    
    private double calculateRiverFlow(double baseFlow, double threshold) {
        return baseFlow * (rainfall / threshold);
    }
    

    private void processDamFlow(WaterEntity dam, double inflow) {
        // Store inflow for display
        dam.inflowToday = inflow;
        
        // Convert L/s to daily volume (L/s * 86400 seconds/day)
        double dailyInflowVolume = inflow * 86400;
        
        // 1. Add inflow to storage (water accumulates in the dam)
        dam.stored += dailyInflowVolume;
        
        // 2. Check capacity and handle overflow
        double overflow = 0;
        if (dam.stored > dam.capacity) {
            overflow = dam.stored - dam.capacity;
            dam.stored = dam.capacity;
        }
        
        // Calculate controlled release based on dam level
        double fillPercentage = dam.stored / dam.capacity;
        double dynamicReleaseRate = dam.releaseRate * (0.3 + 0.7 * fillPercentage);
        
        // Calculate release volume (portion of stored water)
        double releaseVolume = dam.stored * dynamicReleaseRate;
        
        // Limit release to what's actually stored
        releaseVolume = Math.min(releaseVolume, dam.stored);
        
        // 4. Update storage after release
        dam.stored -= releaseVolume;
        
        // 5. Convert back to L/s for output flow rate
        // Total outflow = controlled release + any overflow
        double totalOutflowVolume = releaseVolume + overflow;
        dam.currentFlow = totalOutflowVolume / 86400;  // Convert back to L/s
        
        // Update display release rate (actual percentage released this day)
        if (dailyInflowVolume + dam.stored > 0) {
            dam.releaseRate = totalOutflowVolume / (dailyInflowVolume + releaseVolume);
        }
    }
    
    void setOutput(String name) {
        this.outputRiverId = name;
    }
    
    void setRainfall(double rainfall) {
        this.rainfall = rainfall;
        for (WaterEntity entity : entities.values()) {
            if (entity.type == EntityType.RIVER) {
                entity.currentFlow = calculateRiverFlow(entity.baseFlow, entity.rainfallThreshold);
            }
        }
    }
    
    WaterEntity getEntity(String name) {
        return entities.get(name);
    }
    
    Map<String, WaterEntity> getAllEntities() {
        return entities;
    }
    
    String getOutputRiver() {
        return outputRiverId;
    }
    
    double getRainfall() {
        return rainfall;
    }
}