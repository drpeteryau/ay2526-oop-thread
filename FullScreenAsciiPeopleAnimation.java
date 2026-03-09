/******************************************************************************
 *  Author: Dr Peter Yau
 *  Email: PeterCY.Yau@glasgow.ac.uk
 *  Module Code: CSC1109
 *  Module Title: Object-Oriented Programming
 *  Institution: University of Glasgow (Singapore Campus)
 *
 *  Purpose:
 *  This program is provided as an instructional example for students
 *  enrolled in CSC1109 Object-Oriented Programming. The code illustrates
 *  fundamental Java programming and object-oriented design concepts.
 *
 *  Usage:
 *  Students may modify and experiment with this code as part of learning
 *  exercises and laboratory work.
 *
 *  Disclaimer:
 *  This code is intended for educational purposes only and may not be
 *  suitable for production use.
 *
 *  Created: 2026
 ******************************************************************************/

import java.io.BufferedReader;
import java.io.InputStreamReader;

public class FullScreenAsciiPeopleAnimation {

    // Canvas width and height for a full screen style terminal animation
    static final int WIDTH = 140;
    static final int HEIGHT = 40;

    // Shared lock for safe screen updates across threads
    static final Object LOCK = new Object();

    // Shared animation state
    // single, class-level variable guarantees visibility of its value across all threads
    static volatile int eatFrame = 0;
    static volatile int drinkFrame = 0;
    static volatile int runFrame = 0;
    static volatile int runnerX = 4;

    // pause flags for each animation
    static volatile boolean eatPaused = false;
    static volatile boolean drinkPaused = false;
    static volatile boolean runPaused = false;

    public static void main(String[] args) {
        // Clear terminal once at startup
        // https://en.wikipedia.org/wiki/ANSI_escape_code
        System.out.print("\033[2J");
        // force the output stream to immediately write any buffered data to its destination
        System.out.flush();

        // Thread for eating animation
        Thread eatingThread = new Thread(() -> {
            while (true) {
                if (!eatPaused) { // update only if not paused
                    synchronized (LOCK) {
                        // Toggle between frames to simulate eating motion
                        eatFrame = (eatFrame + 1) % 2;
                    }
                }
                sleep(500);
            }
        });

        // Thread for drinking animation
        Thread drinkingThread = new Thread(() -> {
            while (true) {
                if (!drinkPaused) {
                    synchronized (LOCK) {
                        // Toggle between frames to simulate drinking motion
                        drinkFrame = (drinkFrame + 1) % 2;
                    }
                }
                sleep(550);
            }
        });

        // Thread for running animation
        Thread runningThread = new Thread(() -> {
            while (true) {
                if (!runPaused) {
                    synchronized (LOCK) {
                        // Advance running pose
                        runFrame = (runFrame + 1) % 4;

                        // Move runner horizontally
                        runnerX += 2;

                        // Wrap around to left once reaching the right side
                        if (runnerX > WIDTH - 30) {
                            runnerX = 4;
                        }
                    }
                }
                sleep(160);
            }
        });

        // user input thread
        Thread inputThread = new Thread(() -> {

            BufferedReader reader =
                    new BufferedReader(new InputStreamReader(System.in));

            try {
                while (true) {

                    String input = reader.readLine();

                    if (input == null)
                        continue;

                    if (input.equals("1"))
                        eatPaused = !eatPaused;

                    if (input.equals("2"))
                        drinkPaused = !drinkPaused;

                    if (input.equals("3"))
                        runPaused = !runPaused;
                }

            } catch (Exception e) {
            }
        });

        eatingThread.start();
        drinkingThread.start();
        runningThread.start();
        inputThread.start();

        // Main render loop
        while (true) {
            char[][] screen = createBlankScreen();

            synchronized (LOCK) {
                drawBorder(screen);
                drawTitle(screen);

                // Draw left scene for eating
                drawEatingScene(screen, 4, 5, eatFrame);

                // Draw middle scene for drinking
                drawDrinkingScene(screen, 48, 5, drinkFrame);

                // Draw lower running track
                drawRunningScene(screen, runnerX, 24, runFrame);
            }

            render(screen);
            sleep(80);
        }
    }

    // Create a screen buffer filled with spaces
    static char[][] createBlankScreen() {
        char[][] screen = new char[HEIGHT][WIDTH];
        for (int r = 0; r < HEIGHT; r++) {
            for (int c = 0; c < WIDTH; c++) {
                screen[r][c] = ' ';
            }
        }
        return screen;
    }

    // Draw an outer border so the animation looks full screen and framed
    static void drawBorder(char[][] screen) {
        for (int c = 0; c < WIDTH; c++) {
            screen[0][c] = '#';
            screen[HEIGHT - 1][c] = '#';
        }
        for (int r = 0; r < HEIGHT; r++) {
            screen[r][0] = '#';
            screen[r][WIDTH - 1] = '#';
        }
    }

    // Draw a banner title
    static void drawTitle(char[][] screen) {
        drawText(screen, 42, 2, "FULL SCREEN ASCII ART THE SIMS ANIMATION");
        drawText(screen, 38, 3, "Eating scene    Drinking scene    Running scene");
    }

    // Draw eating scene using larger ASCII art
    static void drawEatingScene(char[][] screen, int x, int y, int frame) {
        drawText(screen, x + 8, y, "EATING");

        String[] personFrame1 = {
            "        _____________        ",
            "       |             |       ",
            "       |   PETER     |       ",
            "       |_____________|       ",
            "            |||||            ",
            "         ___|||||___         ",
            "        /           \\        ",
            "       /   (o   o)   \\       ",
            "      |       ^       |      ",
            "      |     \\___/     |      ",
            "       \\_____________/       ",
            "            /|||\\            ",
            "           / ||| >           ",
            "          /  |||             ",
            "             / \\             ",
            "            /   \\            ",
            "         ___/   \\___         ",
            "        plate    food        "
        };

        String[] personFrame2 = {
            "        _____________        ",
            "       |             |       ",
            "       |   PETER     |       ",
            "       |_____________|       ",
            "            |||||            ",
            "         ___|||||___         ",
            "        /           \\        ",
            "       /   (o   o)   \\       ",
            "      |       ^       |      ",
            "      |     \\___/     |      ",
            "       \\_____________/       ",
            "            /|||\\            ",
            "           < ||| \\           ",
            "             |||  \\          ",
            "             / \\             ",
            "            /   \\            ",
            "         ___/   \\___         ",
            "        plate    food        "
        };

        drawAscii(screen, x, y + 2, frame == 0 ? personFrame1 : personFrame2);

        // Draw table
        drawText(screen, x + 2, y + 17, "=================================");
        drawText(screen, x + 4, y + 18, " [ bowl ]   [ spoon ]   [ cup ] ");
    }

    // Draw drinking scene using larger ASCII art
    static void drawDrinkingScene(char[][] screen, int x, int y, int frame) {
        drawText(screen, x + 8, y, "DRINKING");

        String[] personFrame1 = {
            "        __________________     ",
            "       |                  |    ",
            "       |   PAUL           |    ",
            "       |__________________|    ",
            "               ||              ",
            "            ___||___           ",
            "           /        \\          ",
            "          /  (o  o)  \\         ",
            "         |      ^     |        ",
            "         |    \\___/   |        ",
            "          \\__________/         ",
            "             /|||\\             ",
            "            / ||| ]            ",
            "           /  |||              ",
            "              / \\              ",
            "             /   \\             ",
            "          ___/   \\___          ",
            "             mug               "
        };

        String[] personFrame2 = {
            "        __________________     ",
            "       |                  |    ",
            "       |   PAUL           |    ",
            "       |__________________|    ",
            "               ||              ",
            "            ___||___           ",
            "           /        \\          ",
            "          /  (o  o)  \\         ",
            "         |      ^     |        ",
            "         |    \\___/   |        ",
            "          \\__________/         ",
            "             /|||\\             ",
            "            [|||\\              ",
            "              ||| \\            ",
            "              / \\              ",
            "             /   \\             ",
            "          ___/   \\___          ",
            "             mug               "
        };

        drawAscii(screen, x, y + 2, frame == 0 ? personFrame1 : personFrame2);

        // Draw counter
        drawText(screen, x + 1, y + 17, "====================================");
        drawText(screen, x + 4, y + 18, "[ kettle ]   [ mug ]   [ cookies ]");
    }

    // Draw running scene with larger moving figure and ground
    static void drawRunningScene(char[][] screen, int x, int y, int frame) {
        drawText(screen, 58, 22, "RUNNING");

        // Ground and track lines
        for (int c = 2; c < WIDTH - 2; c++) {
            screen[y + 12][c] = '=';
            if (c % 6 < 3) {
                screen[y + 13][c] = '_';
            }
        }

        String[] run1 = {
            "        ___        ",
            "      _/   \\_      ",
            "     /  o o  \\     ",
            "    |    ^    |    ",
            "    |   ___   |    ",
            "     \\_______/     ",
            "        /|__       ",
            "      _/ |         ",
            "        / \\_       ",
            "      _/   \\       "
        };

        String[] run2 = {
            "        ___        ",
            "      _/   \\_      ",
            "     /  o o  \\     ",
            "    |    ^    |    ",
            "    |   ___   |    ",
            "     \\_______/     ",
            "       __|\\        ",
            "         | \\_      ",
            "       _/ \\        ",
            "        /   \\_     "
        };

        String[] run3 = {
            "        ___        ",
            "      _/   \\_      ",
            "     /  o o  \\     ",
            "    |    ^    |    ",
            "    |   ___   |    ",
            "     \\_______/     ",
            "        /|__       ",
            "      _/ |         ",
            "        /\\         ",
            "      _/  \\_       "
        };

        String[] run4 = {
            "        ___        ",
            "      _/   \\_      ",
            "     /  o o  \\     ",
            "    |    ^    |    ",
            "    |   ___   |    ",
            "     \\_______/     ",
            "       __|\\        ",
            "         | \\_      ",
            "        /\\         ",
            "      _/  \\_       "
        };

        String[][] frames = {run1, run2, run3, run4};
        drawAscii(screen, x, y + 2, frames[frame]);

        // Motion lines behind runner
        if (x > 8) {
            drawText(screen, x - 6, y + 6, "~~~");
            drawText(screen, x - 8, y + 7, "~~~~");
        }
    }

    // Draw a multi line ASCII image onto the screen buffer
    static void drawAscii(char[][] screen, int startX, int startY, String[] art) {
        for (int r = 0; r < art.length; r++) {
            for (int c = 0; c < art[r].length(); c++) {
                int x = startX + c;
                int y = startY + r;

                // Only draw visible characters inside the screen bounds
                if (y >= 0 && y < HEIGHT && x >= 0 && x < WIDTH) {
                    char ch = art[r].charAt(c);
                    if (ch != ' ') {
                        screen[y][x] = ch;
                    }
                }
            }
        }
    }

    // Draw plain text onto the screen buffer
    static void drawText(char[][] screen, int x, int y, String text) {
        for (int i = 0; i < text.length(); i++) {
            int px = x + i;
            if (y >= 0 && y < HEIGHT && px >= 0 && px < WIDTH) {
                screen[y][px] = text.charAt(i);
            }
        }
    }

    // Render the whole screen at once to reduce flicker
    static void render(char[][] screen) {
        StringBuilder sb = new StringBuilder();

        // Move cursor to home before drawing next frame
        sb.append("\033[H");

        for (int r = 0; r < HEIGHT; r++) {
            sb.append(screen[r]);
            sb.append('\n');
        }

        System.out.print(sb);
        System.out.flush();
    }

    // Small helper for sleeping without repeating try catch everywhere
    static void sleep(int ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
