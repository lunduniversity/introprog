//class MutablePoint3D(var x: Int, var y: Int, var z: Int = 0)

public class JMutablePoint3D {
  private int x;  // Attributes are usually private even in inheritable classes
  private int y;  //   classes because of uniform access and syntax for
  private int z;  //   assignment without a setter does not exist in Java.

  public JMutablePoint3D(int x, int y, int z){
    this.x = x;          // Statements must end with ;
    this.y = y;          // this is needed for shading.
    this.z = z;
  }

  public JMutablePoint3D(int x, int y){  // Corresponds to a default argument.
    this(x, y, 0);      // Call the constructor in the constructor.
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

  public void setX(int x){ // In Java, one usually has set in the name of setters.
    this.x = x;
  }

  public void setY(int y){ // The keyword void resembles Unit in Scala, but
    this.y = y;            //   there is no actual empty value like ()
  }

  public void setZ(int zz){ // If name does not collide, then this is not needed, but
    z = zz;                 // man usually has the same parameter name as
  }                         // attribute name in setters despite shadowing so
}                           // that one doesn't have to come up with new names.
