import java.util.ArrayList;

public class Relation {

    String relationName;
    ArrayList<String> attributes;
    ArrayList<String> primaryKey;
    ArrayList<Functionaldep> fds;

    public Relation(String name, ArrayList<String> attributes,
                    ArrayList<String> primaryKey, ArrayList<Functionaldep> fds) {
        this.relationName = name;
        this.attributes   = attributes;
        this.primaryKey   = primaryKey;
        this.fds          = fds;
    }

    // Returns attributes as a readable string like "StudentID, Name, Course"
    public String getAttributesAsString() {
        return String.join(", ", attributes);
    }

    public String getPrimaryKeyAsString() {
        return String.join(", ", primaryKey);
    }
}
