package SkipBo.Common.Exceptions;


import SkipBo.Common.Enums.SyntaxValidationError;

public class InvalidSyntaxException extends Exception{

    public InvalidSyntaxException(SyntaxValidationError syntaxValidationError) {
        super(syntaxValidationError.errorMessage);
    }
}
