package job.agent.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

import static org.assertj.core.api.Assertions.assertThat;

class ZipBuilderTest {

    @TempDir Path tempDir;

    @Test
    void zipContainsDbEntry() throws Exception {
        Files.writeString(tempDir.resolve("jobagent.db"), "fake-db-content");

        byte[] zip = new ZipBuilder(tempDir.toString()).createZip();

        assertThat(entryNames(zip)).contains("db/jobagent.db");
    }

    @Test
    void zipContainsContextFiles() throws Exception {
        Files.writeString(tempDir.resolve("permanent.md"), "# постоянный");
        Files.writeString(tempDir.resolve("temporary.md"), "# временный");

        byte[] zip = new ZipBuilder(tempDir.toString()).createZip();

        assertThat(entryNames(zip)).contains("context/permanent.md", "context/temporary.md");
    }

    @Test
    void zipAlwaysContainsMeta() throws Exception {
        byte[] zip = new ZipBuilder(tempDir.toString()).createZip();

        assertThat(entryNames(zip)).contains("META.txt");
    }

    @Test
    void zipSkipsMissingFiles() throws Exception {
        byte[] zip = new ZipBuilder(tempDir.toString()).createZip();

        List<String> entries = entryNames(zip);
        assertThat(entries).doesNotContain("db/jobagent.db");
        assertThat(entries).contains("META.txt");
    }

    private List<String> entryNames(byte[] zip) throws IOException {
        List<String> names = new ArrayList<>();
        try (ZipInputStream zis = new ZipInputStream(new ByteArrayInputStream(zip))) {
            ZipEntry entry;
            while ((entry = zis.getNextEntry()) != null) {
                names.add(entry.getName());
            }
        }
        return names;
    }
}
