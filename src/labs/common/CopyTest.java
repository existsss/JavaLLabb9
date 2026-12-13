package labs.common;

import java.io.*;
import java.nio.file.*;
import java.util.concurrent.*;

public class CopyTest {
    public interface Copier {
        void copy(Path source, Path target) throws Exception;
    }

    private static void create(Path file) throws IOException {
        try (BufferedWriter writer = Files.newBufferedWriter(file)) {
            for (int i = 1; i <= 200000; i++) {
                writer.write(file.getFileName() + " — строка " + i);
                writer.newLine();
            }
        }
    }

    public static void run(String lab, Copier sequential, Copier parallel) throws Exception {
        Path dir = Files.createDirectories(Path.of("results", lab));
        Path a = dir.resolve("a.txt"), b = dir.resolve("b.txt");
        create(a);
        create(b);
        Path a1 = dir.resolve("a-sync.txt"), b1 = dir.resolve("b-sync.txt");
        Path a2 = dir.resolve("a-par.txt"), b2 = dir.resolve("b-par.txt");
        long start = System.nanoTime();
        sequential.copy(a, a1);
        sequential.copy(b, b1);
        long first = System.nanoTime() - start;

        ExecutorService pool = Executors.newFixedThreadPool(2);
        start = System.nanoTime();
        try {
            Future<?> one = pool.submit(() -> { parallel.copy(a, a2); return null; });
            Future<?> two = pool.submit(() -> { parallel.copy(b, b2); return null; });
            one.get();
            two.get();
        } finally {
            pool.shutdown();
        }
        long second = System.nanoTime() - start;
        if (Files.mismatch(a, a1) != -1 || Files.mismatch(b, b1) != -1 ||
            Files.mismatch(a, a2) != -1 || Files.mismatch(b, b2) != -1)
            throw new IOException("Содержимое копии отличается");
        System.out.println("Проверены все 4 копии в " + dir);
        System.out.printf("Последовательно: %d мкс%nПараллельно: %d мкс%n", first/1000, second/1000);
        System.out.println(first == second ? "Время одинаковое" :
                first < second ? "Последовательное копирование быстрее" : "Параллельное копирование быстрее");
    }
}
