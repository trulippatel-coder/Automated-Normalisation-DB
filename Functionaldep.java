import java.util.ArrayList;
public class Functionaldep {
    



    ArrayList<String> determinant;  // left side:  StudentID
    ArrayList<String> dependent;    // right side: StudentName

     public Functionaldep(ArrayList<String> determinant, ArrayList<String> dependent) {
        this.determinant = determinant;
        this.dependent   = dependent;
    }

    // Nice readable format like "StudentID -> StudentName"
    public String toString() {
        return determinant + " -> " + dependent;
    }
}
    

