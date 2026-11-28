package ua.wyverno.console.commands.syncconfig;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import ua.wyverno.config.ConfigLoader;
import ua.wyverno.config.SyncConfig;

import java.io.IOException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith({MockitoExtension.class, OutputCaptureExtension.class})
class UpdateCrowdinDirTitleCommandTest {

    @Mock
    ConfigLoader configLoader;
    @Mock
    SyncConfig syncConfig;

    UpdateCrowdinDirTitleCommand command;

    @BeforeEach
    void setUp() {
        when(configLoader.getSyncConfig()).thenReturn(syncConfig);
        command = new UpdateCrowdinDirTitleCommand(configLoader);
    }

    @ParameterizedTest
    @ValueSource(strings = {"Detroit: Become Human", "Beyond Two Souls", "A/B | C?"})
    void acceptsAnyTitle(String title, CapturedOutput output) throws IOException {
        command.execute(new String[]{title});

        verify(syncConfig).updateCrowdinDirectoryRootTitle(title);
        assertThat(output).contains("Update dir title");
    }

    @Test
    void noArgsDoesNotTouchConfig(CapturedOutput output) {
        command.execute(new String[]{});

        verifyNoInteractions(syncConfig);
        assertThat(output).contains("Must 1 argument");
    }

    @Test
    void tooManyArgsDoesNotTouchConfig() {
        command.execute(new String[]{"Detroit", "Become"});

        verifyNoInteractions(syncConfig);
    }

    @ParameterizedTest
    @EmptySource
    @ValueSource(strings = {"   "})
    void blankTitleDoesNotTouchConfig(String title) {
        command.execute(new String[]{title});

        verifyNoInteractions(syncConfig);
    }

    @Test
    void ioFailureIsRethrown() throws IOException {
        doThrow(new IOException("disk")).when(syncConfig).updateCrowdinDirectoryRootTitle(any());

        assertThrows(RuntimeException.class, () -> command.execute(new String[]{"ok"}));
    }
}