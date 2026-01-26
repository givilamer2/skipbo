package SkipBo.Common.protocol.common;

import java.util.Objects;

public enum Feature {
    CHAT('C'),
    LOBBY('L'),
    MASTER('M');

    private char letter;
    Feature(char letter){
        this.letter = letter;
    }




    public char getLetter(){
        return this.letter;
    }

    public static Feature lookup(String s) {
        char c = s.charAt(0);
        for (Feature f : values()) {
            if (Objects.equals(f.letter, c)) {
                return f;
            }
        }
        throw new RuntimeException("No feature found from " + c);
    }
}
