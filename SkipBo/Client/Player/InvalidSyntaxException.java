package SkipBo.Client.Player;


public class InvalidSyntaxException extends Exception{

    public InvalidSyntaxException(SyntaxValidationError syntaxValidationError) {
        super(syntaxValidationError.errorMessage);
    }
}
