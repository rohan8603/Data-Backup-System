import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.zip.*;
import java.text.SimpleDateFormat;
import java.util.concurrent.*;

/* ===================== BACKUP DATA ===================== */
class BackupData implements Serializable {
    private static final long serialVersionUID = 1L;
    private String backupId;
    private Date backupTime;
    private Map<String, Object> data;
    private String description;

    public BackupData(String description, Map<String, Object> data) {
        this.backupId = UUID.randomUUID().toString();
        this.backupTime = new Date();
        this.description = description;
        this.data = new HashMap<>(data);
    }

    /* ---------- Binary Serialization ---------- */
    public void saveToBinaryFile(String filePath) throws IOException {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(filePath))) {
            oos.writeObject(this);
        }
    }

    public static BackupData loadFromBinary(String filePath) throws IOException, ClassNotFoundException {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(filePath))) {
            return (BackupData) ois.readObject();
        }
    }

    /* ---------- Compressed Serialization ---------- */
    public void saveToCompressedFile(String filePath) throws IOException {
        try (ObjectOutputStream oos = new ObjectOutputStream(
                new GZIPOutputStream(new FileOutputStream(filePath)))) {
            oos.writeObject(this);
        }
    }

    public static BackupData loadFromCompressed(String filePath) throws IOException, ClassNotFoundException {
        try (ObjectInputStream ois = new ObjectInputStream(
                new GZIPInputStream(new FileInputStream(filePath)))) {
            return (BackupData) ois.readObject();
        }
    }

    /* ---------- CSV Export / Import ---------- */
    public void exportToCSV(String filePath) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath))) {
            writer.write("Key,Value,Type\n");
            for (Map.Entry<String, Object> entry : data.entrySet()) {
                writer.write(String.format("\"%s\",\"%s\",\"%s\"\n",
                        entry.getKey(),
                        entry.getValue().toString(),
                        entry.getValue().getClass().getSimpleName()));
            }
        }
    }

    public static Map<String, Object> importFromCSV(String filePath) throws IOException {
        Map<String, Object> data = new HashMap<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line;
            boolean first = true;
            while ((line = reader.readLine()) != null) {
                if (first) {
                    first = false;
                    continue;
                }
                String[] parts = line.replace("\"", "").split(",");
                if (parts.length >= 3) {
                    data.put(parts[0], convertValue(parts[1], parts[2]));
                }
            }
        }
        return data;
    }

    /* ---------- JSON Export (No External Library) ---------- */
    public void exportToJSON(String filePath) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath))) {
            writer.write("{\n");
            writer.write("  \"backupId\": \"" + backupId + "\",\n");
            writer.write("  \"backupTime\": \"" + backupTime + "\",\n");
            writer.write("  \"description\": \"" + description + "\",\n");
            writer.write("  \"data\": {\n");

            int count = 0;
            for (Map.Entry<String, Object> entry : data.entrySet()) {
                writer.write("    \"" + entry.getKey() + "\": \"" + entry.getValue() + "\"");
                count++;
                if (count < data.size()) writer.write(",");
                writer.write("\n");
            }

            writer.write("  }\n");
            writer.write("}\n");
        }
    }

    /* ---------- Utility ---------- */
    private static Object convertValue(String value, String type) {
        try {
            switch (type) {
                case "Integer":
                    return Integer.parseInt(value);
                case "Double":
                    return Double.parseDouble(value);
                case "Boolean":
                    return Boolean.parseBoolean(value);
                default:
                    return value;
            }
        } catch (Exception e) {
            return value;
        }
    }

    public String getBackupId() { return backupId; }
    public Date getBackupTime() { return backupTime; }
    public String getDescription() { return description; }
    public Map<String, Object> getData() { return new HashMap<>(data); }

    @Override
    public String toString() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        return String.format("Backup ID: %s\nTime: %s\nDescription: %s\nData Items: %d",
                backupId, sdf.format(backupTime), description, data.size());
    }
}

/* ===================== BACKUP MANAGER ===================== */
class BackupManager {
    private static final String BACKUP_DIR = "backups/";
    private static final String VERSION_DIR = "versions/";
    private static final String RECOVERY_DIR = "recovery_points/";
    private ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();

    public BackupManager() {
        createDirectories();
    }

    private void createDirectories() {
        new File(BACKUP_DIR).mkdirs();
        new File(VERSION_DIR).mkdirs();
        new File(RECOVERY_DIR).mkdirs();
    }

    public String createBackup(String description, Map<String, Object> data) throws IOException {
        BackupData backup = new BackupData(description, data);
        String timestamp = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
        String baseName = BACKUP_DIR + "backup_" + timestamp;

        backup.saveToBinaryFile(baseName + ".dat");
        backup.saveToCompressedFile(baseName + ".dat.gz");
        backup.exportToCSV(baseName + ".csv");
        backup.exportToJSON(baseName + ".json");

        createVersion(backup);
        createRecoveryPoint(backup);

        System.out.println("Backup created successfully!");
        System.out.println("Files created:");
        System.out.println("  • " + baseName + ".dat");
        System.out.println("  • " + baseName + ".dat.gz");
        System.out.println("  • " + baseName + ".csv");
        System.out.println("  • " + baseName + ".json");

        return backup.getBackupId();
    }

    public void createVersion(BackupData backup) throws IOException {
        String versionFile = VERSION_DIR + "version_" + backup.getBackupId() + ".dat";
        backup.saveToBinaryFile(versionFile);
    }

    public List<BackupData> listAllVersions() throws IOException, ClassNotFoundException {
        List<BackupData> versions = new ArrayList<>();
        File dir = new File(VERSION_DIR);
        File[] files = dir.listFiles((d, name) -> name.endsWith(".dat"));
        if (files != null) {
            for (File f : files) {
                versions.add(BackupData.loadFromBinary(f.getPath()));
            }
        }
        versions.sort((a, b) -> b.getBackupTime().compareTo(a.getBackupTime()));
        return versions;
    }

    public void createRecoveryPoint(BackupData backup) throws IOException {
        String file = RECOVERY_DIR + "recovery_" + backup.getBackupId() + ".dat";
        backup.saveToBinaryFile(file);
    }

    public List<BackupData> listRecoveryPoints() throws IOException, ClassNotFoundException {
        List<BackupData> points = new ArrayList<>();
        File dir = new File(RECOVERY_DIR);
        File[] files = dir.listFiles((d, name) -> name.endsWith(".dat"));
        if (files != null) {
            for (File f : files) {
                points.add(BackupData.loadFromBinary(f.getPath()));
            }
        }
        return points;
    }

    public void restoreFromBinary(String filePath) throws IOException, ClassNotFoundException {
        BackupData data = BackupData.loadFromBinary(filePath);
        System.out.println("Restored Backup:\n" + data);
    }

    public void restoreFromCompressed(String filePath) throws IOException, ClassNotFoundException {
        BackupData data = BackupData.loadFromCompressed(filePath);
        System.out.println("Restored Compressed Backup:\n" + data);
    }

    public void restoreFromCSV(String filePath) throws IOException {
        Map<String, Object> data = BackupData.importFromCSV(filePath);
        System.out.println("Restored CSV Data: " + data);
    }

    public void cleanupOldBackups(int keepDays) {
        File dir = new File(BACKUP_DIR);
        if (!dir.exists()) return;

        long cutoff = System.currentTimeMillis() - (keepDays * 24L * 60 * 60 * 1000);
        for (File file : dir.listFiles()) {
            if (file.lastModified() < cutoff) {
                if (file.delete()) {
                    System.out.println("Deleted old backup: " + file.getName());
                }
            }
        }
    }

    public void scheduleAutomaticBackup(String description, Map<String, Object> data, long intervalMinutes) {
        scheduler.scheduleAtFixedRate(() -> {
            try {
                createBackup(description, data);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }, 0, intervalMinutes, TimeUnit.MINUTES);
        System.out.println("Automatic backup scheduled every " + intervalMinutes + " minutes.");
    }

    public void shutdownScheduler() {
        scheduler.shutdown();
    }
}


class FileUtility {

    public static boolean compareFiles(String file1, String file2) throws IOException {
        byte[] f1 = Files.readAllBytes(Paths.get(file1));
        byte[] f2 = Files.readAllBytes(Paths.get(file2));
        return Arrays.equals(f1, f2);
    }

    public static void mergeCSVFiles(String file1, String file2, String outputFile) throws IOException {
        Set<String> lines = new LinkedHashSet<>();
        lines.addAll(Files.readAllLines(Paths.get(file1)));
        lines.addAll(Files.readAllLines(Paths.get(file2)));
        Files.write(Paths.get(outputFile), lines);
        System.out.println("CSV files merged into: " + outputFile);
    }
}


public class BackupSystemDemo {
    public static void main(String[] args) throws Exception {
        BackupManager manager = new BackupManager();

        Map<String, Object> data = new HashMap<>();
        data.put("username", "Rohan");
        data.put("age", 21);
        data.put("balance", 4500.75);
        data.put("active", true);

        
        manager.createBackup("Initial backup", data);

       
        List<BackupData> versions = manager.listAllVersions();
        System.out.println("\nVersions:");
        for (BackupData v : versions) {
            System.out.println(v + "\n");
        }

        
        List<BackupData> points = manager.listRecoveryPoints();
        System.out.println("Recovery Points:");
        for (BackupData p : points) {
            System.out.println(p + "\n");
        }

        
        manager.scheduleAutomaticBackup("Auto backup", data, 10);

        
        manager.cleanupOldBackups(7);
    }
}
