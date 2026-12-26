package pro.sketchware.override;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

public final class OverrideManager {

    private OverrideManager() {}

    public static File getOverrideDir(File projectDataDir) {
        return new File(projectDataDir, "override");
    }

    public static boolean hasOverride(File projectDataDir, String relativePath) {
        return new File(getOverrideDir(projectDataDir), relativePath).isFile();
    }

    public static String readOverride(File projectDataDir, String relativePath) throws IOException {
        File file = new File(getOverrideDir(projectDataDir), relativePath);
        return new String(Files.readAllBytes(file.toPath()), StandardCharsets.UTF_8);
    }

    public static void saveOverride(File projectDataDir, String relativePath, String content) throws IOException {
        File file = new File(getOverrideDir(projectDataDir), relativePath);
        File parent = file.getParentFile();
        if (parent != null && !parent.exists()) parent.mkdirs();
        Files.write(file.toPath(), content.getBytes(StandardCharsets.UTF_8));
    }

    public static void deleteOverride(File projectDataDir, String relativePath) {
        File file = new File(getOverrideDir(projectDataDir), relativePath);
        if (file.exists()) file.delete();
    }

    /**
     * Panggil SETELAH Sketchware selesai generate Java/XML/Manifest,
     * SEBELUM compile. Semua file di override/ menimpa file generate
     * dengan path relatif yang sama.
     * Contoh: override/AndroidManifest.xml
     *         override/java/com/app/MainActivity.java
     *         override/res/layout/main.xml
     */
    public static int applyOverrides(File projectDataDir, File generatedRootDir) throws IOException {
        File overrideDir = getOverrideDir(projectDataDir);
        if (!overrideDir.isDirectory()) return 0;
        return copyRecursive(overrideDir, generatedRootDir);
    }
    public static int copyDirectory(File sourceDir, File targetDir) throws IOException {
        if (!sourceDir.isDirectory()) return 0;
        if (!targetDir.exists()) targetDir.mkdirs();
        return copyRecursive(sourceDir, targetDir);
    }

    public static boolean copySingleFile(File sourceFile, File targetFile) throws IOException {
        if (!sourceFile.isFile()) return false;
        File parent = targetFile.getParentFile();
        if (parent != null && !parent.exists()) parent.mkdirs();
        copyFile(sourceFile, targetFile);
        return true;
    }

    private static int copyRecursive(File source, File target) throws IOException {
        int count = 0;
        File[] children = source.listFiles();
        if (children == null) return 0;
        for (File child : children) {
            File dest = new File(target, child.getName());
            if (child.isDirectory()) {
                if (!dest.exists()) dest.mkdirs();
                count += copyRecursive(child, dest);
            } else {
                File parent = dest.getParentFile();
                if (parent != null && !parent.exists()) parent.mkdirs();
                copyFile(child, dest);
                count++;
            }
        }
        return count;
    }

    private static void copyFile(File source, File dest) throws IOException {
        try (InputStream in = new FileInputStream(source);
             OutputStream out = new FileOutputStream(dest)) {
            byte[] buffer = new byte[8192];
            int len;
            while ((len = in.read(buffer)) > 0) out.write(buffer, 0, len);
        }
    }
}
