public interface SkipBoServer {


    void messageAll(int gameSerial, String messageForAll);

    void messagePlayer(int gameSerial, Player player, String messageForPlayer);
    void messageAllExceptPlayer(int gameSerial,  Player excludedPlayer, String messageForAllExceptPlayer);


    void sendTurnInfoToPlayer(int gameSerial, Player player, PlayerTurnInfo playerTurnInfo);
    void sendTurnInfoToNonPlayers(int gameSerial, Player excludedPlayer, NonPlayerTurnInfo nonPlayerTurnInfo);

    void sendCodeToPlayer(int gameSerial, Player player, NetworkCode networkCode);
    void sendCodeToNonPlayers(int gameSerial, Player excludedPlayer, NetworkCode networkCode);
}
