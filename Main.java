import java.util.ArrayList;

public class Main{
    public static void main(String args[]){
        ArrayList<String> attributes= new ArrayList<>();
        attributes.add("StudentID");
        attributes.add("StudentName");
        attributes.add("CourseID");
        attributes.add("TeacherName");

       ArrayList<String> primaryKey = new ArrayList<>();
        primaryKey.add("StudentID");
        primaryKey.add("CourseID");

        // FD 1: StudentID -> StudentName
        ArrayList<String> det1 = new ArrayList<>();
        det1.add("StudentID");
        ArrayList<String> dep1 = new ArrayList<>();
        dep1.add("StudentName");
        Functionaldep fd1 = new Functionaldep(det1, dep1);

        // FD 2: CourseID -> TeacherName
        ArrayList<String> det2 = new ArrayList<>();
        det2.add("CourseID");
        ArrayList<String> dep2 = new ArrayList<>();
        dep2.add("TeacherName");
        Functionaldep fd2 = new Functionaldep(det2, dep2);

        ArrayList<Functionaldep> fds = new ArrayList<>();
        fds.add(fd1);
        fds.add(fd2);

        Relation r = new Relation("Student", attributes, primaryKey, fds);

        // ── Run the engine ──
        NormalizationEngine engine = new NormalizationEngine();

        System.out.println("=== Normalization Analysis ===");
        System.out.println("Relation  : " + r.relationName);
        System.out.println("Attributes: " + r.getAttributesAsString());
        System.out.println("Primary Key: " + r.getPrimaryKeyAsString());
        System.out.println("Detected Normal Form: " + engine.detectNormalForm(r));

        System.out.println("\n=== Decomposed Relations ===");
        ArrayList<Relation> decomposed = engine.decomposeTo3NF(r);
        for (Relation rel : decomposed) {
            System.out.println("  " + rel.relationName
                + " | Attrs: " + rel.getAttributesAsString()
                + " | PK: "   + rel.getPrimaryKeyAsString());
        }



        
    }
}


