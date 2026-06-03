package agents;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class MedicalCaseRepository {

    private final Path storageFile;

    public MedicalCaseRepository() {
        this(Path.of("data", "medical-history.txt"));
    }

    public MedicalCaseRepository(Path storageFile) {
        this.storageFile = storageFile;
    }

    public synchronized void save(MedicalCase medicalCase) {
        try {
            Path parent = storageFile.getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            Files.writeString(
                    storageFile,
                    medicalCase.toPayload() + System.lineSeparator(),
                    StandardCharsets.UTF_8,
                    Files.exists(storageFile) ? java.nio.file.StandardOpenOption.APPEND : java.nio.file.StandardOpenOption.CREATE
            );
        } catch (IOException e) {
            System.err.println("Could not save medical case history: " + e.getMessage());
        }
    }

    public synchronized List<MedicalCase> loadAll() {
        if (!Files.exists(storageFile)) {
            return Collections.emptyList();
        }

        try {
            List<MedicalCase> cases = new ArrayList<>();
            for (String line : Files.readAllLines(storageFile, StandardCharsets.UTF_8)) {
                String trimmed = line.trim();
                if (!trimmed.isEmpty()) {
                    cases.add(MedicalCase.fromPayload(trimmed));
                }
            }
            return cases;
        } catch (IOException e) {
            System.err.println("Could not load medical case history: " + e.getMessage());
            return Collections.emptyList();
        }
    }
}
