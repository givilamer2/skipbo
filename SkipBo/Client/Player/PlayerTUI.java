package SkipBo.Client.Player;

import SkipBo.Client.ClientController;
import SkipBo.Common.ClientToServer.PlayerMove;
import SkipBo.Common.ClientToServer.PlayerMoveType;
import SkipBo.Common.Player;
import SkipBo.Common.ServerToClient.GameEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class PlayerTUI {

    private final PlayerView playerView;
    private final ClientController clientController;
    private final Player playerYou;

    public PlayerTUI(PlayerView playerView, ClientController clientController, boolean skipName) {
        this.playerView = playerView;
        this.clientController = clientController;

        if (skipName) {
            this.playerYou = new Player();
        }
        else {
            this.playerYou = getPlayerInformation();
        }

    }


    public void startPlayerInputLoop(){
        while (true) {
            PlayerMove playerMove = getSyntaxValidPlayerMove();
            PlayerMoveType playerMoveType = playerMove.playerMoveType();

            if (playerMoveType.isLocalOnly()) {
                switch (playerMoveType) {
                    case PRINT_MENU -> {
                        playerView.printMoveMenu();
                    }
                    case PRINT_GAME -> {
                        playerView.printGameState();
                        playerView.printMoveMenu();
                    }
                }
                playerView.printUserPrompt();
                continue;
            }
            clientController.handlePlayerMove(playerMove);
        }

    }

    public Player getPlayer() {
        return playerYou;
    }

    private Player getPlayerInformation() {
        Scanner sc = new Scanner(System.in);
        playerView.print("Enter Player name: ");
        String playerName =  sc.nextLine();
        if (playerName.isBlank()) {
            return new Player();
        }
        return new Player(playerName);
    }


    public PlayerMove getSyntaxValidPlayerMove() {
        Scanner scanner = new Scanner(System.in);
        InputValidationLoop:
        while (true) {
//            clientView.promptUserForMove();
            var input = scanner.nextLine();
            if (input.isBlank()) {
                playerView.println("Input is blank");
                continue InputValidationLoop;
            }
            List<String> input_args =  new ArrayList<>(List.of(input.split(" ")));
            String command = input_args.remove(0).toLowerCase();
            PlayerMoveType playerMoveType;
            try {
                playerMoveType = PlayerMoveType.toMove(command);
            }
            catch (IllegalArgumentException e) {
                playerView.println("%s is not a valid move".formatted(command));
                continue InputValidationLoop;
            }


            //validate arg size
            int noOfRemainingArgs = input_args.size(); //command has been removed
            if (noOfRemainingArgs != playerMoveType.noOfArgs) {
                playerView.println("No of args (%d) do not match required ones (%d) for %s".formatted(noOfRemainingArgs, playerMoveType.noOfArgs, playerMoveType));
                continue InputValidationLoop;
            }

            List<Integer> argsInt = new ArrayList<>();
            for (String inputArg : input_args) {
                try {
                    Integer argInt = Integer.valueOf(inputArg);
                    argsInt.add(argInt);
                }
                catch (NumberFormatException e) {
                    playerView.println("All arguments must be an integer, %s is not.".formatted(inputArg));
                    continue InputValidationLoop;
                }
            }

            return new PlayerMove(playerYou.playerID, playerMoveType, argsInt);

        }

    }



    public void handleServerMessage(String message) {
        playerView.println("\nServer: "+message+"\n");
    }

    public void handleNewState(GameEvent gameEvent) {
        if (gameEvent.getEventType() != GameEvent.Type.GAME_STATE_UPDATED){
            throw new RuntimeException("Invalid event type passed");
        }
        playerView.printNewState(gameEvent);

    }
    public void handleInvalidMove(GameEvent gameEvent) {
        if (gameEvent.getEventType() != GameEvent.Type.INVALID_MOVE){
            throw new RuntimeException("Invalid event type passed");
        }
        playerView.printInvalidMove(gameEvent);
    }


    public void handleServerBroadcast(GameEvent gameEvent) {
        if (gameEvent.getEventType() != GameEvent.Type.SERVER_BROADCAST){
            throw new RuntimeException("Invalid event type passed");
        }
        playerView.printServerBroadcast(gameEvent);
    }

    public void handleNetworkError(GameEvent gameEvent) {
        if (gameEvent.getEventType() != GameEvent.Type.GAME_ENDING_ERROR){
            throw new RuntimeException("Invalid event type passed");
        }
        playerView.printNetworkError(gameEvent);


    }
}
