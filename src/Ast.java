import java.util.List;

abstract class Ast {
    interface Visitor<R> {
        R visitRiverAst(River ast);
        R visitDamAst(Dam ast);
        R visitCombineAst(Combine ast);
        R visitOutputAst(Output ast);
        R visitConnectionAst(Connection ast);
    }

    static class River extends Ast {
        River(Token name, Token flow, Token rainfall) {
            this.name = name;
            this.flow = flow;
            this.rainfall = rainfall;
        }

        @Override
        <R> R accept(Visitor<R> visitor) {
            return visitor.visitRiverAst(this);
        }

        final Token name;
        final Token flow;
        final Token rainfall;
    }

    static class Dam extends Ast {
        Dam(Token name) {
            this.name = name;
        }

        @Override
        <R> R accept(Visitor<R> visitor) {
            return visitor.visitDamAst(this);
        }

        final Token name;
    }

    static class Combine extends Ast {
        Combine(Token name, List<Token> sources) {
            this.name = name;
            this.sources = sources;
        }

        @Override
        <R> R accept(Visitor<R> visitor) {
            return visitor.visitCombineAst(this);
        }

        final Token name;
        final List<Token> sources;
    }

    static class Output extends Ast {
        Output(Token name) {
            this.name = name;
        }

        @Override
        <R> R accept(Visitor<R> visitor) {
            return visitor.visitOutputAst(this);
        }

        final Token name;
    }

    static class Connection extends Ast {
        Connection(Token from, Token to) {
            this.from = from;
            this.to = to;
        }

        @Override
        <R> R accept(Visitor<R> visitor) {
            return visitor.visitConnectionAst(this);
        }

        final Token from;
        final Token to;
    }

    abstract <R> R accept(Visitor<R> visitor);
}