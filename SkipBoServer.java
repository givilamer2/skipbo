import java.util.Map;

//public class SkipBoServer {
//




//    void messageAll(int gameSerial, String messageForAll) {
//        Payload payload = new Payload(NetworkCode.SERVER_MESSAGE, messageForAll, null, null);
//        sendPayloadToAll(gameSerial, payload);
//    }
//
//    void messagePlayer(int gameSerial, Player player, String messageForPlayer) {
//        Payload payload = new Payload(NetworkCode.SERVER_MESSAGE, messageForPlayer, null, null);
//        sendPayloadToOne(gameSerial, player, payload);
//    }
//
//
//
//    void messageAllExceptPlayer(int gameSerial, Player excludedPlayer, String messageForAllExceptPlayer) {
//        Payload payload = new Payload(NetworkCode.SERVER_MESSAGE, messageForAllExceptPlayer, null, null);
//        sendPayloadToAllExceptOne(gameSerial, excludedPlayer, payload);
//    }
//
//
//    void sendTurnInfoToPlayer(int gameSerial, Player player, PlayerTurnInfo playerTurnInfo) {
//        Payload payload = new Payload(NetworkCode.YOUR_TURN, null, playerTurnInfo, null);
//        sendPayloadToOne(gameSerial, player, payload);
//    }
//
//    void sendTurnInfoToNonPlayers(int gameSerial, Player excludedPlayer, NonPlayerTurnInfo nonPlayerTurnInfo) {
//        Payload payload = new Payload(NetworkCode.YOUR_TURN, null, null, nonPlayerTurnInfo);
//        sendPayloadToAllExceptOne(gameSerial, excludedPlayer, payload);
//
//    }
//
//    void sendCodeToPlayer(int gameSerial, Player player, NetworkCode networkCode) {
//
//    }
//
//    void sendCodeToNonPlayers(int gameSerial, Player excludedPlayer, NetworkCode networkCode) {
//
//    }
//}
