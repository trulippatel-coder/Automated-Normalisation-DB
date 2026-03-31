import java.util.ArrayList;
public class InputParser {
    public ArrayList<String> parseAttributes(String input) {
        ArrayList<String> result = new ArrayList<>();
        String[] parts = input.split(",");
        for (String part : parts) {
            String trimmed = part.trim(); // remove extra spaces
            if (!trimmed.isEmpty()) {
                result.add(trimmed);
            }
        }
        return result;
    }

    // Parses "StudentID->StudentName; CourseID->TeacherName"
    // into a list of FunctionalDependency objects
    public ArrayList<Functionaldep> parseFDs(String input) {
        ArrayList<Functionaldep> result = new ArrayList<>();

        // Each FD is separated by ";"
        String[] fdParts = input.split(";");

        for (String fdStr : fdParts) {
            fdStr = fdStr.trim();
            if (fdStr.isEmpty()) continue;

            // Split on "->" to get left and right sides
            String[] sides = fdStr.split("->");
            if (sides.length != 2) continue; // skip malformed input

            // Parse left side: could be "StudentID" or "A,B"
            ArrayList<String> determinant = new ArrayList<>();
            for (String d : sides[0].split(",")) {
                determinant.add(d.trim());
            }

            // Parse right side: could be "StudentName" or "B,C"
            ArrayList<String> dependent = new ArrayList<>();
            for (String d : sides[1].split(",")) {
                dependent.add(d.trim());
            }

            result.add(new Functionaldep(determinant, dependent));
        }

        return result;
}
}
