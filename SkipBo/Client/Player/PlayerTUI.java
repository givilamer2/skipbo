package SkipBo.Client.Player;

import SkipBo.Client.ClientController;
import SkipBo.Client.ClientModel;
import SkipBo.Client.Interfaces.ClientModelObserver;
import SkipBo.Client.Interfaces.SkipBoPlayer;
import SkipBo.Common.ClientToServer.PlayerMove;
import SkipBo.Common.Enums.PlayerMoveType;
import SkipBo.Common.Exceptions.InvalidSyntaxException;
import SkipBo.Common.Enums.SyntaxValidationError;
import SkipBo.Common.Player;
import SkipBo.Common.Enums.GameEvent;
import SkipBo.Common.Utils;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class PlayerTUI  implements SkipBoPlayer, ClientModelObserver {

    private final PlayerView playerView;
    private final ClientController clientController;
    private final Player playerInfoYou;
    private final BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(System.in));



    /**
     * Create a PlayerTUI bound to the provided controller.
     * @param clientController controller to use for sending moves
     * @param skipName whether to skip interactive name entry
     * @requires clientController != null
     */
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

    /**
     * Start the textual user interface input loop.
     */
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

    /**
     * Prompt the user to enter a player name; blocks until a valid name is provided.
     * @return player name entered
     * @requires System.in is available
     * @ensures \result != null && !\result.isBlank()
     */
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


    /**
     * Parse and validate a player move from the provided reader.
     * @param reader reader to read input from
     * @return parsed PlayerMove
     * @throws InvalidSyntaxException if syntax is invalid
     * @throws IOException on IO errors
     * @requires reader != null
     * @ensures \result != null
     */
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

    /**
     * Display a server message to the user.
     * @param message message text
     * @requires message != null
     */
    public void handleServerMessage(String message) {
        playerView.printServerMessage("\nServer: " + message + "\n");
    }

    /**
     * Handle shutdown event by printing and exiting.
     * @param gameEvent shutdown cause
     * @requires gameEvent != null
     */
    public void handleShutDown(GameEvent gameEvent) {
        playerView.printNetworkError(gameEvent);
        System.exit(0);
    }


}
