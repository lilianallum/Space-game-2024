package sample;

import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

import java.io.FileInputStream;
import java.io.InputStream;

public class AstronautClass extends Sprite{
    double width, height;
    ImageView astronautView;

    public AstronautClass(String fileName , double Xpos, double Ypos) {
        // creates a new character with image and positions
        height = 600;
        width = 600;
        try {
            InputStream stream = new FileInputStream(fileName);
            Image image = new Image(stream);
            astronautView = new ImageView(image);
            astronautView.setFitHeight(100);
            astronautView.setFitWidth(100);
            Xpos = astronautView.getX();
            Ypos = astronautView.getY();
        } catch (Exception FileNotFound) {
            System.out.println("Astronaut file not found");
        }
    }

    void moveAstronautBy(int dx, int dy) {
        // calculates character movement so that it can move diagonally
        if (dx == 0 && dy == 0) return;

        final double cx = astronautView.getBoundsInLocal().getWidth() / 2;
        final double cy = astronautView.getBoundsInLocal().getHeight() / 2;

        double x = cx + astronautView.getLayoutX() + dx;
        double y = cy + astronautView.getLayoutY() + dy;

        Xpos = x;
        Ypos = y;

        moveAstronautTo(x, y);
    }

    void moveAstronautTo(double x, double y) {
        //moves character to specific location
        final double cx = astronautView.getBoundsInLocal().getWidth() / 2;
        final double cy = astronautView.getBoundsInLocal().getHeight() / 2;

        if (x - cx >= 0 &&
                x + cx <= width
                && y - cy >= 0 &&
                y + cy <= height) {
            astronautView.relocate(x - cx, y - cx);
            Xpos = x - cx;
            Ypos = y - cy;
        }

    }
}
