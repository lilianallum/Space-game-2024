package sample;

public class Star {
    private int size;
    private String colour;
    private int points;

    public Star(int size , String colour, int points) {
        this.size = size ;
        this.colour = colour;
        this.points = points;
    }

    public int getSize(){
        return size;
    }
    public String getColour(){
        return colour;
    }
    public int getPoints(){
        return points;
    }
}