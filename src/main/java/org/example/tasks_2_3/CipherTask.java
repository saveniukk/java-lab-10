package org.example.tasks_2_3;

import java.io.*;
import java.text.MessageFormat;
import java.util.Locale;
import java.util.ResourceBundle;
import java.util.Scanner;
import java.util.logging.*;

public class CipherTask {

    private static final Logger logger = Logger.getLogger(CipherTask.class.getName());
    private static ResourceBundle bundle;

    public static void runTask(Scanner scanner) {
        setupLogging();

        System.out.println("Choose language / Оберіть мову (1 - English, 2 - Українська): ");

        String langChoice = scanner.nextLine();
        Locale locale = langChoice.equals("1") ? new Locale("en", "US") : new Locale("uk", "UA");

        try {
            bundle = ResourceBundle.getBundle("location/messages", locale);
        } catch (Exception e) {
            System.err.println("messages.properties not found in resources/location!");
            return;
        }

        logger.info(MessageFormat.format(bundle.getString("log.language.selected"), langChoice));
        logger.info(bundle.getString("log.start"));

        String sourceFile = "src/main/resources/source_cipher.txt";
        String encryptedFile = "encrypted.dat";
        String decryptedFile = "decrypted.txt";

        System.out.println(bundle.getString("task.header"));

        File file = new File(sourceFile);
        if (!file.exists()) {
            System.out.println(MessageFormat.format(bundle.getString("error.file.not.found"), sourceFile));
            System.out.println(bundle.getString("error.create.resource"));

            logger.warning(MessageFormat.format(bundle.getString("log.file.missing"), sourceFile));
            return;
        }

        System.out.print(bundle.getString("prompt.key"));
        int key = 1;
        try {
            String line = scanner.nextLine();
            key = Integer.parseInt(line);
            logger.info(MessageFormat.format(bundle.getString("log.key.entered"), key));
        } catch (NumberFormatException e) {
            System.out.println(bundle.getString("error.invalid.key"));
            logger.warning("Invalid key input: " + e.getMessage());
        }

        encrypt(sourceFile, encryptedFile, key);
        decrypt(encryptedFile, decryptedFile, key);

        logger.info(bundle.getString("log.finish"));
    }

    private static void encrypt(String source, String dest, int key) {
        System.out.print(bundle.getString("status.encrypting"));
        try (FileInputStream fis = new FileInputStream(source);
             EncryptionFilterOutputStream efos = new EncryptionFilterOutputStream(new FileOutputStream(dest), key)) {

            int b;
            while ((b = fis.read()) != -1) {
                efos.write(b);
            }
            System.out.println(MessageFormat.format(bundle.getString("status.done"), dest));

            logger.info(MessageFormat.format(bundle.getString("log.encrypt.success"), source, dest));

        } catch (IOException e) {
            System.out.println(MessageFormat.format(bundle.getString("error.io"), e.getMessage()));
            logger.severe("Encryption failed: " + e.getMessage());
        }
    }

    private static void decrypt(String source, String dest, int key) {
        System.out.print(bundle.getString("status.decrypting"));
        try (DecryptionFilterInputStream dfis = new DecryptionFilterInputStream(new FileInputStream(source), key);
             FileOutputStream fos = new FileOutputStream(dest)) {

            int b;
            while ((b = dfis.read()) != -1) {
                fos.write(b);
            }
            System.out.println(MessageFormat.format(bundle.getString("status.done"), dest));

            logger.info(MessageFormat.format(bundle.getString("log.decrypt.success"), source, dest));

            System.out.println("\n" + bundle.getString("header.decrypted"));
            printFileContent(dest);

        } catch (IOException e) {
            System.out.println(MessageFormat.format(bundle.getString("error.io"), e.getMessage()));
            logger.severe("Decryption failed: " + e.getMessage());
        }
    }

    private static void printFileContent(String fileName) {
        try (BufferedReader reader = new BufferedReader(new FileReader(fileName))) {
            String line;
            while ((line = reader.readLine()) != null) {
                System.out.println(line);
            }
        } catch (IOException e) {
            System.out.println(bundle.getString("error.read"));
            logger.severe("Error reading result file: " + e.getMessage());
        }
    }

    private static void setupLogging() {
        try {
            LogManager.getLogManager().reset();

            FileHandler fileHandler = new FileHandler("cipher_app.log", true);
            fileHandler.setEncoding("UTF-8");

            fileHandler.setFormatter(new Formatter() {
                @Override
                public String format(LogRecord record) {
                    return record.getLevel() + ": " + record.getMessage() + System.lineSeparator();
                }
            });

            fileHandler.setLevel(Level.ALL);
            logger.addHandler(fileHandler);

            ConsoleHandler consoleHandler = new ConsoleHandler();
            consoleHandler.setLevel(Level.SEVERE);
            logger.addHandler(consoleHandler);

            logger.setLevel(Level.ALL);

        } catch (IOException e) {
            System.err.println("Failed to setup logger: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        runTask(scanner);
    }
}
