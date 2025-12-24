package SkipBo.Client;

import SkipBo.Common.InGame.PlayerMove;
import SkipBo.Common.InGame.PlayerMoveType;
import SkipBo.Common.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class ClientTUI extends Thread{

    private final ClientView clientView;
    private ClientController clientController;

    public ClientTUI(ClientView clientView) {
        this.clientView = clientView;
    }


    @Override
    public void run() {
        startTUI();
    }


    public void startTUI(){
        //game started loop
        while (true) {
            PlayerMove playerMove = getSyntaxValidPlayerMove();
            PlayerMoveType playerMoveType = playerMove.playerMoveType();

            if (playerMoveType.isLocalOnly()) {
                switch (playerMoveType) {
                    case PRINT_MENU -> {
                        clientView.printMoveMenu();
                    }
                    case PRINT_GAME -> {
                        clientView.printGameState();
                        clientView.printMoveMenu();
                    }

                }
                clientView.printUserPrompt();
                continue;
            }


            clientController.sendMoveToServer(playerMove);
        }

    }

    public static void main(String[] args) {

    }





    public Player getPlayer() {
        Scanner sc = new Scanner(System.in);
        clientView.print("Enter targetedPlayer name: ");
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
                clientView.println("Input is blank");
                continue InputValidationLoop;
            }
            List<String> input_args =  new ArrayList<>(List.of(input.split(" ")));
            String command = input_args.remove(0).toLowerCase();
            PlayerMoveType playerMoveType;
            try {
                playerMoveType = PlayerMoveType.toMove(command);
            }
            catch (IllegalArgumentException e) {
                clientView.println("%s is not a valid move".formatted(command));
                continue InputValidationLoop;
            }


            //validate arg size
            int noOfRemainingArgs = input_args.size(); //command has been removed
            if (noOfRemainingArgs != playerMoveType.noOfArgs) {
                clientView.println("No of args (%d) do not match required ones (%d) for %s".formatted(noOfRemainingArgs, playerMoveType.noOfArgs, playerMoveType));
                continue InputValidationLoop;
            }

            List<Integer> argsInt = new ArrayList<>();
            for (String inputArg : input_args) {
                try {
                    Integer argInt = Integer.valueOf(inputArg);
                    argsInt.add(argInt);
                }
                catch (NumberFormatException e) {
                    clientView.println("All arguments must be an integer, %s is not.".formatted(inputArg));
                    continue InputValidationLoop;
                }
            }

            return new PlayerMove(clientController.getPlayerID(), playerMoveType, argsInt);

        }

    }

    public void setClientController(ClientController clientController) {
        this.clientController = clientController;
    }


}
