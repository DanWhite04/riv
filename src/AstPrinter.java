class AstPrinter implements Ast.Visitor<String> {
    String print(Ast ast) {
        return ast.accept(this);
    }

    @Override
    public String visitRiverAst(Ast.River ast) {
        return "River " + ast.name.lexeme + 
               " flows " + ast.flow.literal + " L/s " +
               "after " + ast.rainfall.literal + "mm rainfall";
    }

    @Override
    public String visitDamAst(Ast.Dam ast) {
        return "Dam " + ast.name.lexeme;
    }

    @Override
    public String visitCombineAst(Ast.Combine ast) {
        StringBuilder sources = new StringBuilder();
        for (int i = 0; i < ast.sources.size(); i++) {
            sources.append(ast.sources.get(i).lexeme);
            if (i < ast.sources.size() - 1) {
                sources.append(", ");
            }
        }
        return "Combine " + ast.name.lexeme + " from: " + sources.toString();
    }

    @Override
    public String visitOutputAst(Ast.Output ast) {
        return "Output river: " + ast.name.lexeme;
    }

    @Override
    public String visitConnectionAst(Ast.Connection ast) {
        return ast.from.lexeme + " drains to " + ast.to.lexeme;
    }
}