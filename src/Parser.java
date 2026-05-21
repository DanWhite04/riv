import java.util.ArrayList;
import java.util.List;

class Parser {
    private static class ParseError extends RuntimeException {}

    private final List<Token> tokens;
    private int current = 0;

    Parser(List<Token> tokens) {
        this.tokens = tokens;
    }

    List<Ast> parse() {
        List<Ast> statements = new ArrayList<>();
        while (!isAtEnd()) {
            statements.add(statement());
        }
        return statements;
    }

    private Ast statement() {
        try {
            if (match(TokenType.RIVER)) return riverStatement();
            if (match(TokenType.DAM)) return damStatement();
            if (match(TokenType.COMBINE)) return combineStatement();
            if (match(TokenType.OUTPUT)) return outputStatement();
            if (check(TokenType.IDENTIFIER) && peekNext().type == TokenType.ARROW) {
                return connectionStatement();
            }

            throw error(peek(), "Expected statement.");
        } catch (ParseError error) {
            synchronize();
            return null;
        }
    }

    private Ast riverStatement() {
        Token name = consume(TokenType.IDENTIFIER, "Expected river name.");
        
        consume(TokenType.FLOW, "Expected 'flow'.");
        Token flow = consume(TokenType.NUMBER, "Expected flow rate number.");
        consume(TokenType.LITERS_PER_SEC, "Expected 'L/s'.");
        
        consume(TokenType.AFTER, "Expected 'after'.");
        Token rainfall = consume(TokenType.NUMBER, "Expected rainfall amount.");
        consume(TokenType.MM, "Expected 'mm'.");
        
        consume(TokenType.SEMICOLON, "Expected ';' after river statement.");
        
        return new Ast.River(name, flow, rainfall);
    }

    private Ast damStatement() {
        Token name = consume(TokenType.IDENTIFIER, "Expected dam name.");
        consume(TokenType.SEMICOLON, "Expected ';' after dam statement.");
        return new Ast.Dam(name);
    }

    private Ast combineStatement() {
        Token name = consume(TokenType.IDENTIFIER, "Expected combined river name.");
        consume(TokenType.FROM, "Expected 'from'.");
        
        List<Token> sources = new ArrayList<>();
        sources.add(consume(TokenType.IDENTIFIER, "Expected source river name."));
        
        while (match(TokenType.COMMA)) {
            sources.add(consume(TokenType.IDENTIFIER, "Expected source river name."));
        }
        
        consume(TokenType.SEMICOLON, "Expected ';' after combine statement.");
        return new Ast.Combine(name, sources);
    }

    private Ast outputStatement() {
        Token name = consume(TokenType.IDENTIFIER, "Expected output river name.");
        consume(TokenType.SEMICOLON, "Expected ';' after output statement.");
        return new Ast.Output(name);
    }

    private Ast connectionStatement() {
        Token from = consume(TokenType.IDENTIFIER, "Expected source name.");
        consume(TokenType.ARROW, "Expected '->'.");
        Token to = consume(TokenType.IDENTIFIER, "Expected destination name.");
        consume(TokenType.SEMICOLON, "Expected ';' after connection.");
        return new Ast.Connection(from, to);
    }

    private boolean match(TokenType... types) {
        for (TokenType type : types) {
            if (check(type)) {
                advance();
                return true;
            }
        }
        return false;
    }

    private Token consume(TokenType type, String message) {
        if (check(type)) return advance();
        throw error(peek(), message);
    }

    private boolean check(TokenType type) {
        if (isAtEnd()) return false;
        return peek().type == type;
    }

    private Token advance() {
        if (!isAtEnd()) current++;
        return previous();
    }

    private boolean isAtEnd() {
        return peek().type == TokenType.EOF;
    }

    private Token peek() {
        return tokens.get(current);
    }

    private Token peekNext() {
        if (current + 1 >= tokens.size()) return tokens.get(tokens.size() - 1);
        return tokens.get(current + 1);
    }

    private Token previous() {
        return tokens.get(current - 1);
    }

    private ParseError error(Token token, String message) {
        Main.error(token, message);
        return new ParseError();
    }

    private void synchronize() {
        advance();

        while (!isAtEnd()) {
            if (previous().type == TokenType.SEMICOLON) return;

            switch (peek().type) {
                case RIVER:
                case DAM:
                case COMBINE:
                case OUTPUT:
                    return;
            }

            advance();
        }
    }
}