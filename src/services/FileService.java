package services; // FileService is in the services package

import java.io.*; // For input and output streams
import java.nio.file.*; // To handle file paths and operations
import java.util.*; // For utilities like Optional and List
import java.util.zip.*; // For compression (GZIP)
import java.security.*; // For security (hashing and encryption)
import javax.crypto.*; // For encryption and decryption
import javax.crypto.spec.*; // For defining encryption key specs

// ❓ What does FileService do?
// ✅ It handles saving and loading files, encrypting data, creating backups, and restoring if something breaks
public class FileService {

    private static final String BACKUP_DIR = "data/backups/"; // folder where backups are stored
    private static final String ENCRYPTION_KEY = "7A2B4C6D8E0F1A3B"; // secret key used to encrypt/decrypt
    private static final String ENCRYPTION_ALGORITHM = "AES"; // AES is a common encryption method

    // ❓ What does writeToFile do?
    // ✅ It saves (writes) any object to a file securely with encryption
    public boolean writeToFile(String filename, Object data) {
        Path filePath = Paths.get(filename); // convert string to Path object
        try {
            Files.createDirectories(filePath.getParent()); // make sure folder exists
            createBackup(filename); // create a backup before writing

            // Open file with encryption and save the object
            try (ObjectOutputStream oos = new ObjectOutputStream(
                 new CipherOutputStream(
                 new BufferedOutputStream(
                 new FileOutputStream(filename)), getCipher(Cipher.ENCRYPT_MODE)))) {

                oos.writeObject(data); // write the object
                System.out.println("✅ Data written to: " + filename);
                return true;
            }
        } catch (IOException | GeneralSecurityException e) {
            System.err.println("Error writing to file: " + e.getMessage());
            restoreBackup(filename); // if failed, try to restore old file
            return false;
        }
    }

    // ❓ What does readFromFile do?
    // ✅ It reads (loads) an object from a file and decrypts it
    public Object readFromFile(String filename) {
        try {
            if (!Files.exists(Paths.get(filename)) || Files.size(Paths.get(filename)) == 0) {
                return null; // no file or file is empty
            }

            try (ObjectInputStream ois = new ObjectInputStream(
                 new CipherInputStream(
                 new BufferedInputStream(
                 new FileInputStream(filename)), getCipher(Cipher.DECRYPT_MODE)))) {

                return ois.readObject(); // return the object read
            }
        } catch (InvalidClassException e) {
            System.err.println("Class version mismatch: " + filename);
        } catch (StreamCorruptedException e) {
            System.err.println("Corrupted file: " + filename);
            attemptRecovery(filename);
        } catch (IOException | ClassNotFoundException | GeneralSecurityException e) {
            System.err.println("Error reading file: " + e.getMessage());
        }
        return null;
    }

    // ❓ What is createBackup?
    // ✅ It copies the original file to a backup file before writing new data
    private void createBackup(String filename) {
        try {
            Path source = Paths.get(filename);
            if (!Files.exists(source)) return;

            Path backupDir = Paths.get(BACKUP_DIR);
            Files.createDirectories(backupDir); // ensure backup folder exists

            String timestamp = String.valueOf(System.currentTimeMillis()); // get current time
            Path backupPath = backupDir.resolve(source.getFileName() + ".bak_" + timestamp); // name backup uniquely
            Files.copy(source, backupPath, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            System.err.println("Backup failed: " + e.getMessage());
        }
    }

    // ❓ What does restoreBackup do?
    // ✅ If writing fails, try to copy the latest backup over the broken file
    private boolean restoreBackup(String filename) {
        try {
            Path original = Paths.get(filename);
            Path backupDir = Paths.get(BACKUP_DIR);

            if (!Files.exists(backupDir)) return false;

            Optional<Path> latestBackup = Files.list(backupDir)
                .filter(p -> p.getFileName().toString().startsWith(original.getFileName().toString()))
                .max(Comparator.comparingLong(p -> p.toFile().lastModified()));

            if (latestBackup.isPresent()) {
                Files.copy(latestBackup.get(), original, StandardCopyOption.REPLACE_EXISTING);
                return true;
            }
        } catch (IOException e) {
            System.err.println("Restore failed: " + e.getMessage());
        }
        return false;
    }

    // Tries restoring backup if the file was corrupted
    private void attemptRecovery(String filename) {
        if (!restoreBackup(filename)) {
            System.err.println("Recovery failed for: " + filename);
        }
    }

    // ❓ What does getCipher do?
    // ✅ It creates an AES cipher in encrypt or decrypt mode
    private Cipher getCipher(int mode) throws GeneralSecurityException {
        SecretKeySpec keySpec = new SecretKeySpec(ENCRYPTION_KEY.getBytes(), ENCRYPTION_ALGORITHM); // use our key
        Cipher cipher = Cipher.getInstance(ENCRYPTION_ALGORITHM); // create AES cipher
        cipher.init(mode, keySpec); // set mode (encrypt/decrypt)
        return cipher;
    }

    // ❓ What does compressFile do?
    // ✅ Reduces file size by compressing its contents using GZIP
    public boolean compressFile(String sourcePath, String destPath) {
        try (InputStream in = Files.newInputStream(Paths.get(sourcePath));
             OutputStream out = new GZIPOutputStream(Files.newOutputStream(Paths.get(destPath)))) {

            byte[] buffer = new byte[1024];
            int len;
            while ((len = in.read(buffer)) > 0) {
                out.write(buffer, 0, len);
            }
            return true;
        } catch (IOException e) {
            System.err.println("Compression failed: " + e.getMessage());
            return false;
        }
    }

    // ❓ What does decompressFile do?
    // ✅ Restores original file from a GZIP-compressed version
    public boolean decompressFile(String sourcePath, String destPath) {
        try (InputStream in = new GZIPInputStream(Files.newInputStream(Paths.get(sourcePath)));
             OutputStream out = Files.newOutputStream(Paths.get(destPath))) {

            byte[] buffer = new byte[1024];
            int len;
            while ((len = in.read(buffer)) > 0) {
                out.write(buffer, 0, len);
            }
            return true;
        } catch (IOException e) {
            System.err.println("Decompression failed: " + e.getMessage());
            return false;
        }
    }

    // ❓ What does calculateChecksum do?
    // ✅ It computes a unique hash (SHA-256) for a file to check its integrity
    public String calculateChecksum(String filename) {
        try (InputStream is = Files.newInputStream(Paths.get(filename))) {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] buffer = new byte[1024];
            int bytesRead;
            while ((bytesRead = is.read(buffer)) != -1) {
                md.update(buffer, 0, bytesRead);
            }

            byte[] digest = md.digest(); // get final hash
            StringBuilder sb = new StringBuilder();
            for (byte b : digest) {
                sb.append(String.format("%02x", b)); // convert to hex
            }
            return sb.toString();
        } catch (IOException | NoSuchAlgorithmException e) {
            System.err.println("Checksum failed: " + e.getMessage());
            return null;
        }
    }
}