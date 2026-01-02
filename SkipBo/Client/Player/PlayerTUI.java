package SkipBo.Client.Player;

import SkipBo.Client.ClientController;
import SkipBo.Client.ClientModel;
import SkipBo.Client.ClientModelObserver;
import SkipBo.Client.SkipBoPlayer;
import SkipBo.Common.ClientToServer.PlayerMove;
import SkipBo.Common.ClientToServer.PlayerMoveType;
import SkipBo.Common.Exceptions.InvalidSyntaxException;
import SkipBo.Common.Exceptions.SyntaxValidationError;
import SkipBo.Common.Player;
import SkipBo.Common.GameEvent;
import SkipBo.Common.Utils;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class PlayerTUI  implements SkipBoPlayer, ClientModelObserver {

    private final PlayerView playerView;
    private final ClientController clientController;
    private final Player playerInfoYou;
    private final BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(System.in));



    public PlayerTUI(ClientController clientController, boolean skipName) {
        this.clientController = clientController;
        this.playerView = new PlayerView(clientController);
        if (skipName) {
            this.playerInfoYou = new Player();
        }
        else {
            this.playerInfoYou = new Player(getPlayerName());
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

            if (playerMoveType.isClientSide()) {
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
        return playerInfoYou;
    }

    private String getPlayerName() {
        while (true) {
            playerView.printInputMessage("Enter Player name: ");
            try {
                String playerName = bufferedReader.readLine();
                if (playerName.contains(Utils.delimiter)) {
                    playerView.printInputMessage("Name cannot contain this character:[%s]".formatted(Utils.delimiter));
                }
                else {
                    return playerName;
                }
            }
            catch (IOException e) {
                throw new RuntimeException(e);
            }

        }

    }


    private PlayerMove getSyntaxValidPlayerMove(BufferedReader reader) throws InvalidSyntaxException, IOException {
        var input = reader.readLine();
        if (input.isBlank()) {
            throw new InvalidSyntaxException(SyntaxValidationError.BLANK_INPUT);
        }
        List<String> input_args = new ArrayList<>(List.of(input.split(Utils.delimiter)));
        String command = input_args.removeFirst().toLowerCase();

        //validate command
        PlayerMoveType playerMoveType;
        try {
            playerMoveType = PlayerMoveType.toMove(command);
        }
        catch (IllegalArgumentException e) {
            throw new InvalidSyntaxException(SyntaxValidationError.INVALID_COMMAND);
        }


        //validate scope
        if (!playerMoveType.isValidInThisScope(clientController.getCurrentScope())){
            throw new InvalidSyntaxException(SyntaxValidationError.INVALID_SCOPE);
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

        return new PlayerMove(playerInfoYou.playerID, playerMoveType, argsList);





    }

    public void handleServerMessage(String message) {
        playerView.printServerMessage("\nServer: " + message + "\n");
    }

    public void handleShutDown(GameEvent gameEvent) {
        playerView.printNetworkError(gameEvent);
        System.exit(0);
    }



}
