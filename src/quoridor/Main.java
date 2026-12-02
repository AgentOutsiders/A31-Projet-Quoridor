package quoridor;

import quoridor.controller.GameController;
import quoridor.view.QuoridorWindow;

public class Main {
    /* The window needs the controller to send the clicks, then the controller gets the window to change the page */
    public static void main(String[] args) {
        GameController controller = new GameController();
        QuoridorWindow quoridorWindow = new QuoridorWindow(controller);
        controller.setWindow(quoridorWindow);
    }
}