package lab.essentials.inheritance.finality;

import java.util.ArrayList;
import java.util.List;

public final class FinalExamples {
    private final List<String> notes;

    public FinalExamples(final String initialNote) {
        this.notes = new ArrayList<>();
        notes.add(initialNote);
    }

    public final void addNote(String note) {
        notes.add(note);
    }

    public List<String> notes() {
        return List.copyOf(notes);
    }

    public static void main(String[] args) {
        FinalExamples example = new FinalExamples("initial");
        example.addNote("added");
        System.out.println("Final reference, mutable list: " + example.notes());
    }
}
