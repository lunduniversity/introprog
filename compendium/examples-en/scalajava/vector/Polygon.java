package week10.vector;

import se.lth.cs.pt.window.SimpleWindow;

public class Polygon {
	private Point[] vertices; // vector with vertices
	private int n; // number of vertices

	/** Creates a polygon */
	public Polygon() {
		vertices = new Point[1];
		n = 0;
	}
	
	private void extend(){
		Point[] oldVertices = vertices;
		vertices = new Point[2 * vertices.length]; // create double space
		for (int i = 0; i < oldVertices.length; i++) {  // copy
			vertices[i] = oldVertices[i];
		}		
	}

	/** Defines a new point with coordinates x,y */
	public void addVertex(int x, int y) {
		if (n == vertices.length) extend();
		vertices[n] = new Point(x, y);
		n++;
	}

	/*Moves the polygon by dx units in the x-direction, dy units in the y-direction
	 */
	public void move(int dx, int dy) {
		for (int i = 0; i < n; i++) {
			vertices[i].move(dx, dy);
		}
	}

	/** Draws the polygon in window w */
	public void draw(SimpleWindow w) {
		if (n == 0) {
			return;
		}
		Point start = vertices[0];
		w.moveTo(start.getX(), start.getY());
		for (int i = 1; i < n; i++) {
			w.lineTo(vertices[i].getX(), vertices[i].getY());
		}
		w.lineTo(start.getX(), start.getY());
	}

	/*Adds a new point with coordinates x,y at position pos. Subsequent elements are moved
	 */
	public void insertVertex(int pos, int x, int y) {
		if (n == vertices.length) extend();
		for (int i = n; i > pos; i--) {
			vertices[i] = vertices[i - 1];
		}
		vertices[pos] = new Point(x, y);
		n++;
	}

	/**
	 * Removes the point at position pos. Subsequent elements are shifted
	 */
	public void removeVertex(int pos) {
		for (int i = pos; i < n - 1; i++) {
			vertices[i] = vertices[i + 1];
		}
		vertices[n - 1] = null;
		n--;
	}
}
