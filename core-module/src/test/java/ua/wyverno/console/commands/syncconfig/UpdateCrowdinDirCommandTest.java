package ua.wyverno.console.commands.syncconfig;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import ua.wyverno.config.ConfigLoader;
import ua.wyverno.config.SyncConfig;


import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith({MockitoExtension.class, OutputCaptureExtension.class})
class UpdateCrowdinDirCommandTest {

    @Mock
    ConfigLoader configLoader;
    @Mock
    SyncConfig syncConfig;

    UpdateCrowdinDirCommand command;

    @BeforeEach
    void setUp() {
        when(configLoader.getSyncConfig()).thenReturn(syncConfig);
        command = new UpdateCrowdinDirCommand(configLoader);
    }

    @Test
    void validPathUpdatesConfig(CapturedOutput output) throws IOException {
        command.execute(new String[]{"Detroit Become Human"});

        verify(syncConfig).updateCrowdinDirectoryRoot("Detroit Become Human");
        assertThat(output).contains("Update root dir");
    }

    @Test
    void noArgsDoesNotTouchConfig(CapturedOutput output) {
        command.execute(new String[]{});

        verifyNoInteractions(syncConfig);
        assertThat(output).contains("Must 1 argument");
    }

    @Test
    void tooManyArgsDoesNotTouchConfig() {
        command.execute(new String[]{"a", "b"});

        verifyNoInteractions(syncConfig);
    }

    @Test
    void forbiddenCharacterDoesNotTouchConfig(CapturedOutput output) {
        command.execute(new String[]{"bad|name"});

        verifyNoInteractions(syncConfig);
        assertThat(output).contains("can't contain");
    }

    @Test
    void ioFailureIsRethrown() throws IOException {
        doThrow(new IOException("disk")).when(syncConfig).updateCrowdinDirectoryRoot(any());

        assertThrows(RuntimeException.class, () -> command.execute(new String[]{"ok"}));
    }
}