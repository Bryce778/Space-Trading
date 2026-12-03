# Space-Trading
You fly between different planets in the solar system by buying them while they're priced low and sell them when the user thinks they can maximize profit. 

## Group Members:
1.  Carter Randolph 
2. Bryce McBride

## Major features:

-Player starts on earth after becoming an astronaut and has just bought a ship and a license to buy other planets and sell them. Players are given a year to stack up their investments / money, playing the game in monthly intervals totaling up to 12 rounds in a game unless the player cannot pay back the fees for the ship and license which will then trigger the end of the game. 

-Players can go back to earth to buy various cargo items, as well as finding them on certain planets that have already experienced life which is dictated by a randomizer. Players can also sell cargo items found if they can't afford ship rent / license fees which will make it harder in the upcoming months. 

-Players are capped to a certain number of visits/actions per round; player is given a choice between 5 planets each round capped to either 2 or 3 trips in which the player can either invest or decide to leave the planet with an option of one rechoose. 

-Players will make payments anywhere in the solar system at the end of each month. Any excess money can be used for cargo, next month's rent, etc. all stored in a balance class. 

-Each planet has a different temperature and difficulty level, with the higher end planets having a higher percentage for better cargo loot as well as value in respect to the lower end planets, although this doesn't always dictate how much profit a planet will make. 

-Investments players make to their planet have a percentage randomizer in whether the investment turns out good or bad, with a counter that tells user what they bought the planet for, how much it is worth and giving them the option to sell. Certain planets are capped on the max of what they're worth but could always drop down to lowest value possible (1$) 

-At the end of the game (12 round span) a player is forced to go back to earth in which their balance along with the worth of cargo items will be totaled and categorize the player into ranks based on how much money they make which will end the game. In terms of each round, after the limit of visits/actions is reached, the only option player will have is to end the round. 

## Concepts used:
-Classes and objects: Used to get all the different planets you can choose from, as well as the ships stats(fuel and capacity), balance and a bunch more.

-Exception handling: Used to catch something that isn't a number, the number is not in bounds, or your ship/inventory is full.

-Inheritance: The different types of items you can get all extend from the the over all item class named cargo.

-Array List: Used to store Planet resources you can get and ones on the ship.

-Abstract Class: Used to be the parent class/blueprint for the item classes.


## How to Compile and Run
1. Click the green **Code** button, choose **Download ZIP**, and unzip it.
2. Open a terminal in the folder that contains the .java files.
3. Compile: `javac *.java`
4. Run: `java SpaceTrader`

## Setup Requirements and Dependencies
- Java version needed: JDK 24
- Any extra files or libraries: None
