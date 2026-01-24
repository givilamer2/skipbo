1. You should be able to play Skip Bo with 2-6 people over a network with a client & server application.
2. The client should be able to connect to a server, play a game and announce the winner in the end.


Answering 1 and 2: Players can connect to the server, which will place them in a lobby, one of them can then decide who they want to play with by viewing the connected players with the COMMAND:players and then use COMMAND:grab  to grab the playernames they want to start a game with, the server will validate if the min and max amount of players are breached 2-6. and the game will initialise accordingly with the number of players. Once they are in, the game state will be displayed and a menu of the moves they can use will be, the server will inform whos turn is it, and what moves they have made, and the players can make moves like a regular skip bo via text commands like play (play from hand), plays (play from top pile of stockpile), playd (play from discard pile), and discard (discard a card from hand) to end their turn. Once a player has emptied their stockpile, the server will announce the winner with the amount of points he has gotten, and the game ends once somebody dcs.

About the game itself: the game uses ints to represent all different cards, and skipbo is represented using 0. 
when playing card from hand, the game takes value of the card instead of index, otherwise every other reference is via index.

The application in one jar is able to host the server, be the client, or create bots that connect to the server. with usage as follows:
> server <port> [autostartPlayers]
> client <address> <port> [name? (true/false)]
> bot <address> <port> <numberOfBots> [mute move messages]

the autostartplayer int parameter is for disabling the lobby and just auto starting games whenever the autostartplayers threshold has been reached. the name? is just for custom player name, by default it is true, but if disabled a random name will be generated, mute move messages should be true/false, useful when there is a lot of bots x100.

the jar needs to be run with java -jar filename.jar along with the commands listed above.

game usage and how it plays out is explained above.



3. The server should be able to host at least one game, following the rules of Skip Bo, and determine the winner in the end.


The server can host infinite number of games (depending on the ram), as a new game can be started whenever there are enough players in the lobby and someone intitiates the creation of a game via COMMAND:grab. The rules of skipbo are followed precisely.

4. It is required to have a UI in the client in order to play the game. This may be a TUI, and it doesn’t matter what it looks like.

The game is played via a TUI, with ASCII formatting to make elements more distinguishable. The client itself is a TUI that validates syntax, and then converts it to proper move objects for the server to validate the logic, the server will then send back the response and the clientTUI will render it. There is also a simple server view for the server admin to see what is going on, and a simple view for the bots (both non-interactive).

5. Computer Player, You should have a computer player to play with. This player should at least only do valid actions

There is a computer bot client that can be started and then connected to the lobby, and players can choose to include that bot in the game by grabbing it. The bot simply discards, and has its own view so you can see the moves it makes. The bot client can host up infinitely many bots depending on the pcs' ram.



Test Git Submission