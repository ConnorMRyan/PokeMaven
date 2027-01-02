package Utils;

import java.util.Scanner;

public class Input {
    /** Reads a whole number, asking again after anything else. */
    public static int readNumber(Scanner in) {
        while (!in.hasNextInt()) {
            System.out.println("Sorry, \"" + in.next() + "\" isn't a number. Please type a number.");
        }
        return in.nextInt();
    }
}
