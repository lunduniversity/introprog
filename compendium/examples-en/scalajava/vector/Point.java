package week10.vector;

public class Point {
	int x;
	int y;
	
	/** Creates a point with coordinates x, y */
	Point(int x, int y){
		this.x = x;
		this.y = y;
	}; 

	/** Find out the x-coordinate */
	int getX(){
		return x;
	};

	/** Find the y-coordinate */
	int getY(){
		return y;
	};

	/*Moves the point a distance dx in the x-direction, dy in the y-direction */
	void move(int dx, int dy){
		x += dx;
		y += dy;
	};
	
	public double getDistanceTo(Point p) {
		int xDist = getX() - p.getX();
		int yDist = getY() - p.getY();
		return Math.sqrt(xDist * xDist + yDist * yDist);
	}
	
	public String toString() {
		return "Point [x=" + x + ", y=" + y + "]";
	}
}
