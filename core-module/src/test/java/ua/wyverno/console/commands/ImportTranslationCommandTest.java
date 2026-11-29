package ua.wyverno.console.commands;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import ua.wyverno.sync.crowdin.translation.services.ImportTranslationService;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith({MockitoExtension.class, OutputCaptureExtension.class})
class ImportTranslationCommandTest {

    @Mock
    private ImportTranslationService importTranslationService;

    @InjectMocks
    private ImportTranslationCommand command;

    @Test
    void execute_startsImportInOneThread(CapturedOutput output) {
        command.execute(new String[]{});

        verify(importTranslationService, times(1)).importTranslationsToCrowdin();
        assertThat(output).containsIgnoringCase("Starting importing translation in one thread.");
    }

    @Test
    void execute_ignoresArguments() {
        command.execute(new String[]{"extra", "argument"});

        verify(importTranslationService).importTranslationsToCrowdin();
    }

    @Test
    void execute_whenServiceThrowsException_propagatesException() {
        doThrow(new RuntimeException("Import failed")).when(importTranslationService).importTranslationsToCrowdin();

        assertThrows(RuntimeException.class, () -> command.execute(new String[]{}));
        verify(importTranslationService).importTranslationsToCrowdin();
    }
}
