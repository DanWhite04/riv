enum TokenType {
    // Single-character tokens
    LEFT_PAREN, RIGHT_PAREN, COMMA, DOT, SEMICOLON, MINUS,
    
    // Two character tokens
    ARROW, // ->
    
    // Literals
    IDENTIFIER, STRING, NUMBER,
    
    // Water Flow Keywords
    RIVER, DAM, FLOW, AFTER, MM, LITERS_PER_SEC,
    COMBINE, FROM, OUTPUT,
    
    // End of file
    EOF
}