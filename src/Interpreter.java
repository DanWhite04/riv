import java.util.List;
import java.util.Map;


class Interpreter implements Ast.Visitor<Void> {
    private final Environment environment = new Environment();
    private boolean multiDaySimulation = true;
    private int simulationDays = 10;

    void interpret(List<Ast> statements) {
        try {
           
            for (Ast statement : statements) {
                statement.accept(this);
            }
            
            if (multiDaySimulation) {
                runMultiDaySimulation();
            } else {
                environment.propagateFlows();
                printSingleDayResults();
            }
            
        } catch (RuntimeError error) {
            Main.error(error.token.line, error.getMessage());
        }
    }

    @Override
    public Void visitRiverAst(Ast.River ast) {
        double flowRate = (Double) ast.flow.literal;
        double rainfallAmount = (Double) ast.rainfall.literal;
        environment.defineRiver(ast.name.lexeme, flowRate, rainfallAmount);
        return null;
    }

    @Override
    public Void visitDamAst(Ast.Dam ast) {
        environment.defineDam(ast.name.lexeme);
        return null;
    }

    @Override
    public Void visitCombineAst(Ast.Combine ast) {
        java.util.List<String> sourceNames = new java.util.ArrayList<>();
        for (Token source : ast.sources) {
            sourceNames.add(source.lexeme);
        }
        environment.defineCombinedRiver(ast.name.lexeme, sourceNames);
        return null;
    }

    @Override
    public Void visitOutputAst(Ast.Output ast) {
        environment.setOutput(ast.name.lexeme);
        return null;
    }

    @Override
    public Void visitConnectionAst(Ast.Connection ast) {
        environment.addConnection(ast.from.lexeme, ast.to.lexeme);
        return null;
    }
    
    private void runMultiDaySimulation() {
        System.out.println("\n===============================================================");
        System.out.println("      Multi-Day Water Flow Simulation (10 Days)");
        System.out.println("===============================================================");
        System.out.println("\nRainfall Event: " + environment.getRainfall() + "mm on Day 1");
        System.out.println("Water works through system over 10-day period\n");
        
        Map<String, Environment.WaterEntity> entities = environment.getAllEntities();
        
        for (int day = 1; day <= simulationDays; day++) {
            environment.simulateDay(day);
            printDayResults(day, entities);
        }
        
        printSummary(entities);
    }
    
    private void printDayResults(int day, Map<String, Environment.WaterEntity> entities) {
        System.out.println("---------------------------------------------------------------");
        System.out.println("DAY " + day);
        System.out.println("---------------------------------------------------------------");
        
        // Print rivers
        boolean hasRivers = false;
        for (Environment.WaterEntity entity : entities.values()) {
            if (entity.type == Environment.EntityType.RIVER) {
                if (!hasRivers) {
                    System.out.println("\nRiver Flows:");
                    hasRivers = true;
                }
                System.out.printf("  %-25s %10.2f L/s%n", 
                    entity.name, entity.currentFlow);
            }
        }
        
        boolean hasDams = false;
        for (Environment.WaterEntity entity : entities.values()) {
            if (entity.type == Environment.EntityType.DAM) {
                if (!hasDams) {
                    System.out.println("\nDam Status:");
                    hasDams = true;
                }
                System.out.printf("  %s:%n", entity.name);
                System.out.printf("    Inflow today:    %10.2f L/s%n", entity.inflowToday);
                System.out.printf("    Current outflow: %10.2f L/s%n", entity.currentFlow);
                System.out.printf("    Storage level:   %10.2f L%n", entity.stored);
                System.out.printf("    Capacity:        %10.2f L%n", entity.capacity);
                System.out.printf("    Release rate:    %10.1f%%%n", entity.releaseRate * 100);
            }
        }
        
        // Print combined rivers
        for (Environment.WaterEntity entity : entities.values()) {
            if (entity.type == Environment.EntityType.COMBINED_RIVER) {
                System.out.println("\nCombined Flow:");
                System.out.printf("  %-25s %10.2f L/s%n", 
                    entity.name, entity.currentFlow);
            }
        }
        
        // Print output
        String outputName = environment.getOutputRiver();
        if (outputName != null) {
            Environment.WaterEntity output = environment.getEntity(outputName);
            if (output != null) {
                System.out.println("\nSystem Output:");
                System.out.printf("  %-25s %10.2f L/s%n", 
                    outputName, output.currentFlow);
            }
        }
        
        System.out.println();
    }
    
    private void printSingleDayResults() {
        System.out.println("\n===============================================================");
        System.out.println("           Water Flow Simulation Results");
        System.out.println("===============================================================");
        System.out.println("\nRainfall: " + environment.getRainfall() + "mm");
        System.out.println();
        
        Map<String, Environment.WaterEntity> entities = environment.getAllEntities();
        
        System.out.println("Rivers:");
        for (Environment.WaterEntity entity : entities.values()) {
            if (entity.type == Environment.EntityType.RIVER || 
                entity.type == Environment.EntityType.COMBINED_RIVER) {
                System.out.printf("  %-25s %10.2f L/s%n", 
                    entity.name, entity.currentFlow);
            }
        }
        
        boolean hasDams = false;
        for (Environment.WaterEntity entity : entities.values()) {
            if (entity.type == Environment.EntityType.DAM) {
                if (!hasDams) {
                    System.out.println("\nDams:");
                    hasDams = true;
                }
                System.out.printf("  %s:%n", entity.name);
                System.out.printf("    Flow:    %8.2f L/s%n", entity.currentFlow);
                System.out.printf("    Stored:  %8.2f L%n", entity.stored);
            }
        }
        
        String outputName = environment.getOutputRiver();
        if (outputName != null) {
            Environment.WaterEntity output = environment.getEntity(outputName);
            if (output != null) {
                System.out.println("\nSystem Output:");
                System.out.printf("  %-25s %10.2f L/s%n", 
                    outputName, output.currentFlow);
            }
        }
        
        System.out.println();
    }
    
    private void printSummary(Map<String, Environment.WaterEntity> entities) {
        System.out.println("===============================================================");
        System.out.println("SIMULATION SUMMARY");
        System.out.println("===============================================================");
        
        String outputName = environment.getOutputRiver();
        if (outputName != null) {
            Environment.WaterEntity output = environment.getEntity(outputName);
            if (output != null) {
                System.out.println("\nFinal System Output: " + outputName);
                System.out.printf("  Final flow rate: %.2f L/s%n", output.currentFlow);
                
                if (!output.flowHistory.isEmpty()) {
                    double totalFlow = output.flowHistory.stream()
                        .mapToDouble(Double::doubleValue).sum();
                    System.out.printf("  Total water through system: %.2f L%n", 
                        totalFlow * 86400); // Convert L/s to L/day
                }
            }
        }
        
        // Dam summary
        for (Environment.WaterEntity entity : entities.values()) {
            if (entity.type == Environment.EntityType.DAM && entity.stored > 0) {
                System.out.println("\nDam " + entity.name + ":");
                System.out.printf("  Water stored: %.2f L%n", entity.stored);
                System.out.printf("  Capacity used: %.1f%%%n", 
                    (entity.stored / entity.capacity) * 100);
            }
        }
        
        System.out.println("\n");
    }

    static class RuntimeError extends RuntimeException {
        final Token token;

        RuntimeError(Token token, String message) {
            super(message);
            this.token = token;
        }
    }
}