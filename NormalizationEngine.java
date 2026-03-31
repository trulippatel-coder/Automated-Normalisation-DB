import java.util.ArrayList;

public class NormalizationEngine {

    // ─────────────────────────────────────────
    // CHECK 1NF
    // Rule: No attribute name should contain
    // special chars like "/" or "," suggesting
    // multiple values stored in one column
    // ─────────────────────────────────────────
    public boolean isIn1NF(Relation r) {
        for (String attr : r.attributes) {
            // If any attribute has a slash or comma = multi-valued = violates 1NF
            if (attr.contains("/") || attr.contains(";")) {
                return false;
            }
        }
        return true; // passes 1NF
    }


    // ─────────────────────────────────────────
    // CHECK 2NF
    // Rule: No partial dependency
    // A partial dependency means: a non-key
    // attribute depends on PART of the primary
    // key, not the whole key.
    // Only relevant when PK has 2+ attributes.
    // ─────────────────────────────────────────
    public boolean isIn2NF(Relation r) {
        // If primary key is single attribute, 2NF is automatically satisfied
        if (r.primaryKey.size() <= 1) return true;

        for (Functionaldep fd : r.fds) {
            // Is the determinant a PROPER SUBSET of the primary key?
            // i.e., it's part of PK but not the full PK
            boolean determinantIsPartOfPK =
                r.primaryKey.containsAll(fd.determinant)   // all determinant attrs are in PK
                && !fd.determinant.containsAll(r.primaryKey); // but determinant != full PK

            if (determinantIsPartOfPK) {
                // Check if the dependent side has non-key attributes
                for (String dep : fd.dependent) {
                    if (!r.primaryKey.contains(dep)) {
                        // Non-key attribute depends on part of PK = partial dependency!
                        return false;
                    }
                }
            }
        }
        return true;
    }


    // ─────────────────────────────────────────
    // CHECK 3NF
    // Rule: No transitive dependency
    // A transitive dependency means:
    // non-key attribute A determines
    // another non-key attribute B
    // i.e., PK -> A -> B  (B depends on A, not PK directly)
    // ─────────────────────────────────────────
    public boolean isIn3NF(Relation r) {
        for (Functionaldep fd : r.fds) {
            // Is the determinant a non-key attribute?
            boolean determinantIsNonKey = !r.primaryKey.containsAll(fd.determinant);

            if (determinantIsNonKey) {
                // Does it determine another non-key attribute?
                for (String dep : fd.dependent) {
                    if (!r.primaryKey.contains(dep)) {
                        // Non-key -> Non-key = transitive dependency!
                        return false;
                    }
                }
            }
        }
        return true;
    }

    // ─────────────────────────────────────────
// CHECK BCNF
// Rule: For every FD A → B,
// A must be a superkey of the relation.
// Simpler than 3NF — no prime attribute exception.
// ─────────────────────────────────────────
public boolean isInBCNF(Relation r) {
    for (Functionaldep fd : r.fds) {
        // Check if determinant is a superkey
        // A superkey must contain all primary key attributes
        boolean isSuperKey = fd.determinant.containsAll(r.primaryKey)
                          || r.primaryKey.containsAll(fd.determinant)
                             && fd.determinant.size() == r.primaryKey.size();

        if (!isSuperKey) {
            return false; // Found a FD where determinant is not a superkey
        }
    }
    return true;
}


    // ─────────────────────────────────────────
    // DETECT which normal form the relation is in
    // ─────────────────────────────────────────
    public String detectNormalForm(Relation r) {
        if (!isIn1NF(r)) return "Not in 1NF";
        if (!isIn2NF(r)) return "1NF (violates 2NF)";
        if (!isIn3NF(r)) return "2NF (violates 3NF)";
        if (!isInBCNF(r)) return "3NF (violates BCNF)";
    return "BCNF";
    }


    // ─────────────────────────────────────────
    // DECOMPOSE to 3NF
    // For each violating FD, split into two
    // separate relations
    // ─────────────────────────────────────────
    public ArrayList<Relation> decomposeTo3NF(Relation r) {
    ArrayList<Relation> result = new ArrayList<>();
    ArrayList<String> remainingAttrs = new ArrayList<>(r.primaryKey);
    ArrayList<Functionaldep> remainingFDs = new ArrayList<>();

    for (Functionaldep fd : r.fds) {
        boolean determinantIsNonKey = !r.primaryKey.containsAll(fd.determinant);
        boolean isPartialDep = r.primaryKey.containsAll(fd.determinant)
                            && !fd.determinant.containsAll(r.primaryKey);

        if (determinantIsNonKey || isPartialDep) {
            // Create a new decomposed relation for this FD
            ArrayList<String> newAttrs = new ArrayList<>();
            for (String d : fd.determinant) {
                if (!newAttrs.contains(d)) newAttrs.add(d);
            }
            for (String d : fd.dependent) {
                if (!newAttrs.contains(d)) newAttrs.add(d);
            }

            ArrayList<Functionaldep> newFDs = new ArrayList<>();
            newFDs.add(fd);

            result.add(new Relation(
                r.relationName + "_" + fd.determinant.get(0),
                newAttrs,
                fd.determinant,
                newFDs
            ));
        } else {
            // This FD stays in the main relation
            remainingFDs.add(fd);
            for (String dep : fd.dependent) {
                if (!remainingAttrs.contains(dep)) remainingAttrs.add(dep);
            }
        }
    }

    // Add the remaining main relation only if it has more than just the PK
    if (result.size() > 0) {
        result.add(new Relation(
            r.relationName + "_main",
            remainingAttrs,
            r.primaryKey,
            remainingFDs
        ));
    }

    return result;
}
    }
