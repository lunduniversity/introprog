// class Point3D(val x: Int, val y: Int, val z: Int = 0)

public class JPoint3D {
  private int x;       // Attributes must be private because
  private int y;       //   val attribute does not exist in Java.
  private int z;       // The type is written before the name in declarations.

  public JPoint3D(int x, int y, int z){// Constructor is named after the class.
    this.x = x;                        // Statements must end with ;
    this.y = y;                        // this is needed for shading.
    this.z = z;
  }

  public JPoint3D(int x, int y){  // Instead of default argument.
    this(x, y, 0);                // Call the constructor in the constructor.
  }
  public int getX(){    // In Java, one typically includes get in the name of a getter.
    return x;           // Methods that are not procedures must have a return.
  }

  public int getY(){    // Methods must have parentheses, even getters.
    return y;
  }

  public int getZ(){   // Visibility of public must be explicitly stated.
    return z;
  }
}
