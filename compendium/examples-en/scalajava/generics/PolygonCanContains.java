import java.util.ArrayList;

public class PolygonCanContains {
    protected ArrayList<PointCanEquals> vertices; // list of vertices
    
    /** Creates a polygon */
    public PolygonCanContains() {
        vertices = new ArrayList<PointCanEquals>();
    }
    
    /** Defines a new point with coordinates x,y */
    public void addVertex(int x, int y) {  
        vertices.add(new PointCanEquals(x, y));
    }
    
    /** Moves the polygon dx units in the x-direction, dy units in the y-direction */
    public void move(int dx, int dy) {
        for (int i = 0; i < vertices.size(); i++) {
        	vertices.get(i).move(dx, dy);
        }
    }
    
    /** Adds a new point with coordinates x,y at position pos. Subsequent elements are shifted */
    public void insertVertex(int pos, int x, int y) {
    	vertices.add(pos, new PointCanEquals(x, y));
    }
    
    /** Removes the point at position pos. Subsequent elements are shifted. */
    public void removeVertex(int pos) {
    	vertices.remove(pos);
    }
    
    public PointCanEquals getVertex(int pos) {
    	return vertices.get(pos);
    }
    
    public int size() {
    	return vertices.size();
    }
    
    public boolean hasVertex(int x, int y){  // DOES NOT WORK!!!
        return vertices.contains(new Point(x, y)); // Point has no equals...
    }
    
    public boolean contains(int x, int y){  
        return vertices.contains(new PointCanEquals(x, y)); 
    }
}
