package blacksmith;

import java.awt.*;
import java.awt.image.BufferedImage;

public class Scanner {

    private static final Color RED_ARROW_COLOR = new Color(255, 0, 0);
    private static final Color GREEN_ARROW_COLOR = new Color(0, 255, 6);
    private static final int COLOR_TOLERANCE = 25;

    private final Robot robot;
    private final Rectangle rectangle;
    private int redRow = 0;
    private int greenRow = 0;

    public Scanner(Robot robot, Rectangle rectangle) {
        this.robot = robot;
        this.rectangle = rectangle;
    }

    private boolean isColorClose(Color a, Color b) {
        return Math.abs(a.getRed() - b.getRed()) <= Scanner.COLOR_TOLERANCE
                && Math.abs(a.getGreen() - b.getGreen()) <= Scanner.COLOR_TOLERANCE
                && Math.abs(a.getBlue() - b.getBlue()) <= Scanner.COLOR_TOLERANCE;
    }

    /** Returns the x of the first pixel in row y close to the color, or -1. */
    private int getFirstX(BufferedImage image, int y, Color color) {
        for (int x = 0; x < image.getWidth(); x++) {
            if (isColorClose(new Color(image.getRGB(x, y)), color)) {
                return x;
            }
        }
        return -1;
    }

    public int ScanDistance() {
        BufferedImage progress = robot.createScreenCapture(rectangle);

        // Red: bottom to top
        int myRedPoint = -1;
        for (int y = redRow == 0 ? progress.getHeight() - 1 : redRow; y >= 0; y--) {
            myRedPoint = getFirstX(progress, y, RED_ARROW_COLOR);
            if (myRedPoint != -1) {
                redRow = y;
                break;
            }
        }

        // Green: top to bottom
        int myGreenPoint = -1;
        for (int y = greenRow; y < progress.getHeight(); y++) {
            myGreenPoint = getFirstX(progress, y, GREEN_ARROW_COLOR);
            if (myGreenPoint != -1) {
                greenRow = y;
                break;
            }
        }

        if (myRedPoint == -1 || myGreenPoint == -1) {
            System.err.println("Red or green point not found");
            return -1;
        }

        // Width of the red run
        int redSize = 2;
        for (int x = myRedPoint + 1; x < progress.getWidth(); x++) {
            if (!isColorClose(new Color(progress.getRGB(x, redRow)), RED_ARROW_COLOR)) {
                redSize = x - myRedPoint;
                break;
            }
        }
        return (myRedPoint - myGreenPoint) / redSize;
    }

    public int ScanGreenPosition() {
        BufferedImage progress = robot.createScreenCapture(rectangle);

        for (int y = greenRow; y < progress.getHeight() - 1; y++) {
            for (int x = 0; x < progress.getWidth(); x++) {
                Color tmpColor = new Color(progress.getRGB(x, y));
                if (isColorClose(tmpColor, GREEN_ARROW_COLOR)) {
                    return x;
                }
            }
        }
        return -1;
    }

    public int getRedRow() {
        return redRow;
    }

    public int getGreenRow() {
        return greenRow;
    }
}
