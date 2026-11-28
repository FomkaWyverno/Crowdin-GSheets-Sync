package ua.wyverno.sync;

import com.google.api.services.sheets.v4.model.Sheet;
import com.google.api.services.sheets.v4.model.SheetProperties;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.StringReader;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;

class SynchronizeSheetManagerTest {

    @TempDir
    Path tempDir;
    File file;

    @BeforeEach
    void setUp() {
        file = tempDir.resolve("synchronize.sheets.json").toFile();
    }

    private SynchronizeSheetManager manager(String... userAnswers) throws IOException {
        String input = String.join("\n", userAnswers) + "\n";
        return new SynchronizeSheetManager(file, new BufferedReader(new StringReader(input)));
    }

    private static Sheet sheet(int id, String title) {
        return new Sheet().setProperties(new SheetProperties().setSheetId(id).setTitle(title));
    }

    @Test
    void answerYesSkipsSheetAndPersistsDecision() throws IOException {
        SynchronizeSheetManager manager = manager("yes");

        assertTrue(manager.shouldSkipSheetSynchronize(sheet(1, "Chapter 1")));

        assertThat(Files.readString(file.toPath())).contains("Chapter 1");
    }

    @ParameterizedTest
    @ValueSource(strings = {"no", "y", "", "maybe"})
    void anyAnswerExceptYesDoesNotSkip(String answer) throws IOException {
        assertFalse(manager(answer).shouldSkipSheetSynchronize(sheet(1, "Chapter 1")));
    }

    @Test
    void yesIsCaseInsensitive() throws IOException {
        assertTrue(manager("YES").shouldSkipSheetSynchronize(sheet(1, "Chapter 1")));
    }

    @Test
    void knownSheetIsNotAskedAgain() throws IOException {
        // у "вводі" лише одна відповідь: якби менеджер спитав вдруге, прочитав би null -> false
        SynchronizeSheetManager manager = manager("yes");

        assertTrue(manager.shouldSkipSheetSynchronize(sheet(1, "Chapter 1")));
        assertTrue(manager.shouldSkipSheetSynchronize(sheet(1, "Chapter 1")));
    }

    @Test
    void decisionSurvivesRestart() throws IOException {
        manager("yes").shouldSkipSheetSynchronize(sheet(1, "Chapter 1"));

        SynchronizeSheetManager afterRestart = manager(); // жодних відповідей

        assertTrue(afterRestart.shouldSkipSheetSynchronize(sheet(1, "Chapter 1")));
    }

    @Test
    void sheetIsIdentifiedByIdNotByTitle() throws IOException {
        manager("yes").shouldSkipSheetSynchronize(sheet(1, "Old title"));

        assertTrue(manager().shouldSkipSheetSynchronize(sheet(1, "Renamed")));
    }

    @Test
    void corruptedIgnoreFileFailsFast() throws IOException {
        Files.writeString(file.toPath(), "not a json");

        assertThrows(IOException.class, this::manager);
    }
}