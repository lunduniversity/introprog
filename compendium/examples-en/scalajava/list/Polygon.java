import java.util.ArrayList;
import cslib.window.SimpleWindow;

public class Polygon {
    protected ArrayList<Point> vertices; // list of vertices
    
    /** Creates a polygon */
    public Polygon() {
        vertices = new ArrayList<Point>();
    }
    
    /** Defines a new point with coordinates x,y */
    public void addVertex(int x, int y) {  
        vertices.add(new Point(x, y));
    }
    
    /** Moves the polygon dx units in the x-direction, dy units in the y-direction */
    public void move(int dx, int dy) {
        for (Point p: vertices){
        	p.move(dx, dy);
        }
    }
    
    /** Draws the polygon in window w */
    public void draw(SimpleWindow w) {
        if (vertices.size() == 0) {
            return;
        }
        Point start = vertices.get(0);
        w.moveTo(start.getX(), start.getY());
        for (Point p: vertices){
            w.lineTo(p.getX(), p.getY());
        }
        w.lineTo(start.getX(), start.getY());
    }

    /** Adds a new point with coordinates x,y at position pos. Subsequent elements are shifted */
    public void insertVertex(int pos, int x, int y) {
    	vertices.add(pos, new Point(x, y));
    }
    
    /** Removes the point at position pos. Subsequent elements are shifted. */
    public void removeVertex(int pos) {
    	vertices.remove(pos);
    }
    
    public Point getVertex(int pos) {
    	return vertices.get(pos);
    }
    
    public int size() {
    	return vertices.size();
    }
    
    public boolean hasVertex(int x, int y){
        for (Point p: vertices){
            if (p.getX() == x && p.getY() == y){
                return true;
            }
        }
        return false;
    }
}
