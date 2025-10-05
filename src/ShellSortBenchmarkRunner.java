package cli;
import algorithms.ShellSort;
import algorithms.ShellSort.GapSequence;
import metrics.PerformanceTracker;
import java.io.File;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.util.Arrays;
import java.util.Random;
public class ShellSortBenchmarkRunner {
    public static void main(String[] args) throws Exception {
        int[] sizes = {100, 1000, 10000, 100000};
        GapSequence[] sequences = {GapSequence.SHELL, GapSequence.KNUTH, GapSequence.SEDGEWICK};
        Random random = new Random(123456);
        File outDir = new File("docs/performance-plots");
        if (!outDir.exists()) outDir.mkdirs();
        File csv = new File(outDir, "shellsort_results.csv");
        try (PrintWriter pw = new PrintWriter(new FileWriter(csv))) {
            pw.println("sequence,size,comparisons,swaps,time_ms");
            System.out.println("===== Shell Sort Automatic Benchmark =====");
            for (GapSequence seq : sequences) {
                System.out.println("\n--- Gap Sequence: " + seq + " ---");
                for (int n : sizes) {
                    int[] base = generateRandomArray(n, random);
                    ShellSort warm = new ShellSort(seq);
                    warm.sort(Arrays.copyOf(base, base.length));
                    ShellSort shell = new ShellSort(seq);
                    PerformanceTracker tracker = shell.getTracker();
                    int[] arr = Arrays.copyOf(base, base.length);
                    tracker.start();
                    shell.sort(arr);
                    tracker.stop();
                    long timeMs = tracker.getExecutionTime();
                    long comps = tracker.getComparisons();
                    long swaps = tracker.getSwaps();
                    System.out.printf("Size: %-7d | Comparisons: %-10d | Swaps: %-10d | Time: %d ms%n",
                            n, comps, swaps, timeMs);
                    pw.printf("%s,%d,%d,%d,%d%n", seq.name(), n, comps, swaps, timeMs);
                    pw.flush();
                }
            }
            System.out.println("\nBenchmark finished. CSV saved to: " + csv.getPath());
        }
    }
    private static int[] generateRandomArray(int n, Random rnd) {
        int[] arr = new int[n];
        for (int i = 0; i < n; i++) arr[i] = rnd.nextInt(10000);
        return arr;
    }
}