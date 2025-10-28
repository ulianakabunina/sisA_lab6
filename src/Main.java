import java.nio.file.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executors;

public class Main {

    public static void copyFileSync(String from, String to) throws Exception {
        Path source = Paths.get(from);
        Path target = Paths.get(to);

        Files.createDirectories(target.getParent());

        Files.copy(source, target, StandardCopyOption.REPLACE_EXISTING);
        System.out.println("Скопирован: " + from + " → " + to);
    }

    public static CompletableFuture<Void> copyFileAsync(String from, String to) {
        return CompletableFuture.runAsync(() -> {
            try {
                copyFileSync(from, to);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }, Executors.newSingleThreadExecutor());
    }

    public static void main(String[] args) throws Exception {
        Files.writeString(Paths.get("test.txt"), "Привет, это тестовый файл!");

        System.out.println("=== СИНХРОННОЕ КОПИРОВАНИЕ ===");
        long start = System.currentTimeMillis();
        copyFileSync("test.txt", "backup/sync_copy.txt");
        long time = System.currentTimeMillis() - start;
        System.out.println("Завершено за: " + time + "мс\n");

        System.out.println("=== АСИНХРОННОЕ КОПИРОВАНИЕ ===");
        start = System.currentTimeMillis();

        CompletableFuture<Void> copy1 = copyFileAsync("test.txt", "backup/async1.txt");
        CompletableFuture<Void> copy2 = copyFileAsync("test.txt", "backup/async2.txt");
        CompletableFuture<Void> copy3 = copyFileAsync("test.txt", "backup/async3.txt");

        CompletableFuture.allOf(copy1, copy2, copy3).join();

        time = System.currentTimeMillis() - start;
        System.out.println("Все асинхронные копии завершены за: " + time + "мс");
    }
}