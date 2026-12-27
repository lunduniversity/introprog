public class JComplex { // one cannot declare class parameters in Java
    private double re;  // initialized in the constructor below 
    private double im;  // initialized in the constructor below
    public static char imSymbol = 'i'; // public mutable attribute (unusual in Java) 
    
    public JComplex(double real, double imag){ // constructor, runs when new
        re = real;
        im = imag;
    }
    
// a "getter" that returns the attribute value, prevents changing of re
    public double getRe(){  
        return re;
    }

// no useful formatting in Java, so methods will be at least 3 lines
    public double getIm(){ return im; }  

    public double getR(){
        return Math.hypot(re, im);       // Math with a capital M in Java
    }

    public double getFi(){ 
        return Math.atan2(re, im);
    }
    
// Java method names may not contain operator symbols such as +, hence the name add     
    public JComplex add(JComplex other){ 
        return new JComplex(re + other.getRe(), im + other.getIm());
    }

    @Override public String toString(){
        return re + " + " + im + imSymbol;
    } 
}
