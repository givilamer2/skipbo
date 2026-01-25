package SkipBo.Common.Exceptions;

public class HandshakeFailed extends Exception{
    public HandshakeFailed(String message){
        super(message);
    }

    public HandshakeFailed(){
        super();
    }
}
