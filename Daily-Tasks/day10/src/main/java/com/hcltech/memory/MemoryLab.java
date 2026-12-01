package com.hcltech.memory;

import java.util.ArrayList;
import java.util.List;

public class MemoryLab {

    private static int recursionDepth = 0;

    public static void main(String[] args) {
        if (args.length == 0) {
            System.out.println("Usage: java [JVM_FLAGS] -jar memory-lab-1.0-SNAPSHOT.jar <1|2|3|4|5>");
            return;
        }

        switch (args[0]) {
            case "1" -> runStackOverflowExperiment();
            case "2" -> runOutOfMemoryExperiment();
            case "3" -> runStringConcatExperiment();
            case "4" -> runGarbageCollectionLogExperiment();
            case "5" -> runIntegerCacheExperiment();
            default -> System.out.println("Invalid experiment number. Choose 1 to 5.");
        }
    }

    // Experiment 1: StackOverflowError depth under different -Xss settings
    private static void runStackOverflowExperiment() {
        try {
            recurse(1);
        } catch (StackOverflowError e) {
            System.out.println("StackOverflowError caught at recursion depth: " + recursionDepth);
        }
    }

    private static void recurse(int depth) {
        recursionDepth = depth;
        long localVar1 = depth * 2L;
        long localVar2 = depth * 3L;
        recurse(depth + 1);
    }

    // Experiment 2: OutOfMemoryError on Heap with -Xmx64m
    private static void runOutOfMemoryExperiment() {
        List<byte[]> leakList = new ArrayList<>();
        int allocatedMb = 0;
        try {
            while (true) {
                leakList.add(new byte[1024 * 1024]); // Allocate 1 MB chunk on Heap
                allocatedMb++;
            }
        } catch (OutOfMemoryError e) {
            System.out.println("OutOfMemoryError caught after allocating ~" + allocatedMb + " MB");
        }
    }

    // Experiment 3: String += in a loop vs StringBuilder
    private static void runStringConcatExperiment() {
        int iterations = 50_000;

        long startConcat = System.nanoTime();
        String s = "";
        for (int i = 0; i < iterations; i++) {
            s += "a"; // Creates a new String object on every iteration
        }
        long concatMs = (System.nanoTime() - startConcat) / 1_000_000;

        long startBuilder = System.nanoTime();
        StringBuilder sb = new StringBuilder(iterations);
        for (int i = 0; i < iterations; i++) {
            sb.append("a"); // Mutates internal resizable byte[] buffer
        }
        String result = sb.toString();
        long builderMs = (System.nanoTime() - startBuilder) / 1_000_000;

        System.out.println("Iterations: " + iterations + " (final length: " + result.length() + ")");
        System.out.println("String += time     : " + concatMs + " ms");
        System.out.println("StringBuilder time : " + builderMs + " ms");
    }

    // Experiment 4: Triggering Young/Old Gen GC to observe -Xlog:gc
    private static void runGarbageCollectionLogExperiment() {
        System.out.println("Allocating short-lived objects to trigger Minor GC...");
        for (int i = 0; i < 500; i++) {
            byte[] shortLived = new byte[512 * 1024]; // 512 KB immediately unreachable next loop
            if (i % 100 == 0) {
                System.out.println("Completed batch " + i);
            }
        }
        System.out.println("Allocation complete.");
    }

    // Experiment 5: Integer Cache (-128 to 127) == vs .equals() pitfall
    private static void runIntegerCacheExperiment() {
        Integer a = 127;
        Integer b = 127;
        Integer x = 128;
        Integer y = 128;

        System.out.println("127 == 127       : " + (a == b) + " (Same cached reference in IntegerCache)");
        System.out.println("128 == 128       : " + (x == y) + " (Two distinct Heap objects outside cache range)");
        System.out.println("128.equals(128)  : " + x.equals(y) + " (Value equality works across all ranges)");
    }
}