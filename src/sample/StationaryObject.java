package sample;

import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

import java.io.FileInputStream;
import java.io.InputStream;

public class StationaryObject extends Sprite {
    // this is the class for stationary objects (comet and purple planet)

    ImageView imageView;
    double minObjectXRange;
    double minObjectYRange;
    double maxObjectXRange;
    double maxObjectYRange;


    public StationaryObject(String fileName, double Xpos, double Ypos) {
        try {
            InputStream stream2 = new FileInputStream(fileName);
            Image objectImage = new Image(stream2);
            imageView = new ImageView(objectImage);
            imageView.setFitHeight(100);
            imageView.setFitWidth(100);
            imageView.setX(Xpos);
            imageView.setY(Ypos);
            setStationaryObjectCoordinates();
        } catch (Exception FileNotFound) {
            System.out.println("Stationary object file not found");
        }
    }

    void setStationaryObjectCoordinates() {
        /* works out its co ordinates and sets a range of values for the collision detection so that the
        player does not have to hit a specific centre spot*/
        double ObjectX = Xpos;
        double ObjectY = Ypos;
        imageView.setX(ObjectX);
        imageView.setY(ObjectY);
        minObjectXRange = ObjectX - 100;
        minObjectYRange = ObjectY - 60;
        maxObjectXRange = ObjectX + 30;
        maxObjectYRange = ObjectY + 30;
    }
}
