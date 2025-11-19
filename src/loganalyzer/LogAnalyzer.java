package loganalyzer;

import java.io.IOException;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class LogAnalyzer {

    public static void main(String[] args) throws InterruptedException {

        Path logDir = Paths.get("logexercice", "logs");

        List<Path> files;
        try (Stream<Path> paths = Files.list(logDir)) {
            files = paths.filter(Files::isRegularFile).collect(Collectors.toList());
        } catch (IOException e) {
            System.err.println("Erreur accès dossier logs : " + e.getMessage());
            return;
        }

        
        
        
        System.out.println("Traitement avec Threads simples...");
        List<LogEntry> allEntriesThread = Collections.synchronizedList(new ArrayList<>());
        List<Thread> threads = new ArrayList<>();

        for (Path file : files) {
            Thread t = new Thread(new LogFileThread(file, allEntriesThread));
            t.start();
            threads.add(t);
        }

        for (Thread t : threads) {
            t.join();
        }

        afficherStatistiques(allEntriesThread);

        
        
        
        System.out.println("\nTraitement avec ExecutorService...");
        List<LogEntry> allEntriesExecutor = Collections.synchronizedList(new ArrayList<>());
        ExecutorService executor = Executors.newFixedThreadPool(Runtime.getRuntime().availableProcessors());

        for (Path file : files) {
            executor.submit(new LogFileThread(file, allEntriesExecutor));
        }

        executor.shutdown();
        executor.awaitTermination(1, TimeUnit.HOURS);

        afficherStatistiques(allEntriesExecutor);
    }

    private static void afficherStatistiques(List<LogEntry> entries) {
        System.out.println("Nombre total d’entrées : " + entries.size());

        Map<String, Long> niveauCount = entries.stream()
                .collect(Collectors.groupingBy(LogEntry::getLevel, Collectors.counting()));

        niveauCount.forEach((level, count) -> System.out.println("Niveau " + level + " : " + count));

        Map<String, Long> loggerCount = entries.stream()
                .collect(Collectors.groupingBy(LogEntry::getLogger, Collectors.counting()));

        Optional<Map.Entry<String, Long>> loggerMax = loggerCount.entrySet().stream()
                .max(Map.Entry.comparingByValue());

        loggerMax.ifPresent(entry -> System.out.println("Logger le plus actif : " +
                entry.getKey() + " avec " + entry.getValue() + " logs"));

        long errorCount = entries.stream()
                .filter(e -> e.getLevel().equals("ERROR"))
                .count();
        System.out.println("Nombre de logs ERROR : " + errorCount);
    }
}

