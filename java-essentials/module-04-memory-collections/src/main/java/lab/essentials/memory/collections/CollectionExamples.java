package lab.essentials.memory.collections;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;

public class CollectionExamples {
    public static List<String> activeNames() {
        List<String> names = new ArrayList<>(List.of("Ada", "Grace", "Alan"));
        names.add("Barbara");
        names.removeIf(name -> name.startsWith("A"));
        return names;
    }

    public static List<String> linkedNames() {
        return new LinkedList<>(List.of("Ada", "Grace", "Alan"));
    }

    public static void main(String[] args) {
        List<String> names = new ArrayList<>(List.of("Ada", "Grace", "Alan"));
        names.add("Barbara");
        names.remove("Alan");
        names.removeIf(name -> name.startsWith("A"));

        System.out.println("ArrayList: " + names);
        System.out.println("Grace is present: " + names.contains("Grace"));
        System.out.println("Grace index: " + names.indexOf("Grace"));

        LinkedList<String> queue = new LinkedList<>(List.of("first", "second"));
        queue.addFirst("urgent");
        System.out.println("LinkedList as a deque: " + queue);
        System.out.println("removed from front: " + queue.removeFirst());
        System.out.println("remaining: " + queue);
        System.out.println("filtered names: " + activeNames());
    }
}
