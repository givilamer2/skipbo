package SkipBo.Common.Enums;

public enum SyntaxValidationError {
    BLANK_INPUT ("Input is blank"),
    INVALID_COMMAND ("That is not a valid command"),
    INVALID_ARGS_SIZE ("Number of arguments given does not match required ones"),
    INVALID_ARGS_TYPE ("Invalid argument type"),
    INVALID_SCOPE("Command is not supported at the moment"),
    INVALID_NAME("Player name must be alphanumeric with only underscores and dashes"),;

    SyntaxValidationError(String errorMessage) {
        this.errorMessage = errorMessage;
    }

    SyntaxValidationError() {
        this("Invalid Input");
    }

    public final String errorMessage;
}
