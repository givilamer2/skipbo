package SkipBo.Common.Exceptions;


public class InvalidSyntaxException extends Exception{

    public InvalidSyntaxException(SyntaxValidationError syntaxValidationError) {
        super(syntaxValidationError.errorMessage);
    }
}
