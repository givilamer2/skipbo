package SkipBo.Client.Player;

import SkipBo.Client.ClientController;
import SkipBo.Client.ClientModel;
import SkipBo.Client.ClientModelObserver;
import SkipBo.Client.SkipBoPlayer;
import SkipBo.Common.ClientToServer.PlayerMove;
import SkipBo.Common.ClientToServer.PlayerMoveType;
import SkipBo.Common.Player;
import SkipBo.Common.GameEvent;

import java.io.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class PlayerTUI  implements SkipBoPlayer, ClientModelObserver {

    private final PlayerView playerView = new PlayerView();
    private final ClientController clientController;
    private final Player playerYou;
    private final BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(System.in));

    public PlayerTUI(ClientController clientController, boolean skipName) {
        this.clientController = clientController;
        if (skipName) {
            this.playerYou = new Player();
        }
        else {
            this.playerYou = getPlayerInformation();
        }
    }

    @Override
    public void onStateChanged(ClientModel clientModel) {
        playerView.onStateChanged(clientModel);
    }

    public void startPlayer() {
        startTUI();
    }

    private void startTUI() {
        while (true) {
            PlayerMove playerMove = null;
            try {
                playerMove = getSyntaxValidPlayerMove(bufferedReader);
            }
            catch (InvalidSyntaxException e) {
                playerView.printErrorMessage(e.getMessage());
                playerView.printUserPrompt();
                continue;
            }
            catch (IOException e) {
                Thread.currentThread().interrupt();
                return;
            }
            PlayerMoveType playerMoveType = playerMove.playerMoveType();

            if (playerMoveType.isLocalOnly()) {
                switch (playerMoveType) {
                    case PRINT_MENU -> {
                        playerView.printMenu();
                    }
                    case PRINT_GAME -> {
                        playerView.printGameStateNoMenu();
                    }
                }
                playerView.printUserPrompt();
                continue;
            }
            clientController.sendPlayerMove(playerMove);
        }
    }

    @Override
    public void handleNonEndingGameEvent(GameEvent gameEvent) {
        playerView.printNewGameEvent(gameEvent);
    }

    @Override
    public void handleChatFromOthers(String message) {
        playerView.displayChatMessage(message);
    }

    @Override
    public void handleChatFromYou(String message) {
        playerView.displayChatMessage(message);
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


    private PlayerMove getSyntaxValidPlayerMove(BufferedReader reader) throws InvalidSyntaxException, IOException {
        var input = reader.readLine();
        if (input.isBlank()) {
            throw new InvalidSyntaxException(SyntaxValidationError.BLANK_INPUT);
        }
        List<String> input_args = new ArrayList<>(List.of(input.split(" ")));
        String command = input_args.remove(0).toLowerCase();
        PlayerMoveType playerMoveType;
        try {
            playerMoveType = PlayerMoveType.toMove(command);
        }
        catch (IllegalArgumentException e) {
            throw new InvalidSyntaxException(SyntaxValidationError.INVALID_COMMAND);
        }


        //validate arg size


        if (playerMoveType.noOfArgs >= 0) {
            int noOfRemainingArgs = input_args.size(); //command has been popped
            if (noOfRemainingArgs != playerMoveType.noOfArgs) {
                throw new InvalidSyntaxException(SyntaxValidationError.INVALID_ARGS_SIZE);
            }
        }

        List argsList = new ArrayList<>();
        //validate arg type
        for (String inputArg : input_args) {
            try {
                if (playerMoveType.argumentType == String.class) {
                    argsList.add(inputArg);
                }
                else if (playerMoveType.argumentType == Integer.class) {
                    Integer argInt = Integer.valueOf(inputArg);
                    argsList.add(argInt);
                }
                else {
                    throw new RuntimeException("Forgot to add a class check branch");
                }
            }
            catch (NumberFormatException e) {
                throw new InvalidSyntaxException(SyntaxValidationError.INVALID_ARGS_TYPE);
            }
        }

        return new PlayerMove(playerYou.playerID, playerMoveType, argsList);





    }

    public void handleServerMessage(String message) {
        playerView.printServerMessage("\nServer: " + message + "\n");
    }

    public void shutDown(GameEvent gameEvent) {
        playerView.printNetworkError(gameEvent);
        System.exit(0);
    }


}
