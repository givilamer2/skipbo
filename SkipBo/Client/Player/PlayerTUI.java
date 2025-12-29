package SkipBo.Client.Player;

import SkipBo.Client.ClientController;
import SkipBo.Client.SkipBoPlayer;
import SkipBo.Common.ClientToServer.PlayerMove;
import SkipBo.Common.ClientToServer.PlayerMoveType;
import SkipBo.Common.Player;
import SkipBo.Common.ServerToClient.GameEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class PlayerTUI  implements SkipBoPlayer {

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


    public void startPlayer() {
        while (true) {
            PlayerMove playerMove = getSyntaxValidPlayerMove();
            PlayerMoveType playerMoveType = playerMove.playerMoveType();

            if (playerMoveType.isLocalOnly()) {
                switch (playerMoveType) {
                    case PRINT_MENU -> {
                        playerView.printMenu();
                    }
                    case PRINT_GAME -> {
                        playerView.printGameStateNoMenu();
                        playerView.printMenu();
                    }
                }
                playerView.printUserPrompt();
                continue;
            }
            clientController.handlePlayerMove(playerMove);
        }

    }

    @Override
    public void handleNewGameEvent(GameEvent gameEvent) {
        playerView.printNewGameEvent(gameEvent);
    }

    @Override
    public Player getPlayer() {
        return playerYou;
    }

    private Player getPlayerInformation() {
        Scanner sc = new Scanner(System.in);
        playerView.printInputMessage("Enter Player name: ");
        String playerName = sc.nextLine();
        if (playerName.isBlank()) {
            return new Player();
        }
        return new Player(playerName);
    }


    private PlayerMove getSyntaxValidPlayerMove() {
        Scanner scanner = new Scanner(System.in);
        InputValidationLoop:
        while (true) {
//            clientView.promptUserForMove();
            var input = scanner.nextLine();
            if (input.isBlank()) {
                playerView.printErrorMessage("Input is blank");
                continue InputValidationLoop;
            }
            List<String> input_args = new ArrayList<>(List.of(input.split(" ")));
            String command = input_args.remove(0).toLowerCase();
            PlayerMoveType playerMoveType;
            try {
                playerMoveType = PlayerMoveType.toMove(command);
            }
            catch (IllegalArgumentException e) {
                playerView.printErrorMessage("%s is not a valid move".formatted(command));
                continue InputValidationLoop;
            }


            //validate arg size
            int noOfRemainingArgs = input_args.size(); //command has been removed
            if (noOfRemainingArgs != playerMoveType.noOfArgs) {
                playerView.printErrorMessage("No of args (%d) do not match required ones (%d) for %s".formatted(noOfRemainingArgs, playerMoveType.noOfArgs, playerMoveType));
                continue InputValidationLoop;
            }

            List<Integer> argsInt = new ArrayList<>();
            for (String inputArg : input_args) {
                try {
                    Integer argInt = Integer.valueOf(inputArg);
                    argsInt.add(argInt);
                }
                catch (NumberFormatException e) {
                    playerView.printErrorMessage("All arguments must be an integer, %s is not.".formatted(inputArg));
                    continue InputValidationLoop;
                }
            }

            return new PlayerMove(playerYou.playerID, playerMoveType, argsInt);

        }

    }

    public void handleMessage(String message) {
        playerView.printServerMessage("\nServer: " + message + "\n");
    }

    public void handleNetworkError(GameEvent gameEvent) {
        playerView.printNetworkError(gameEvent);


    }
}
