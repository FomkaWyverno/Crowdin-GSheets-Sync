package ua.wyverno.console.commands;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import ua.wyverno.sync.crowdin.translation.services.AsyncImportTranslationService;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith({MockitoExtension.class, OutputCaptureExtension.class})
class AsyncImportTranslationCommandTest {

    @Mock
    private AsyncImportTranslationService asyncImportTranslationService;

    @InjectMocks
    private AsyncImportTranslationCommand command;

    @Test
    void execute_startsAsyncImport(CapturedOutput output) {
        command.execute(new String[]{});

        verify(asyncImportTranslationService, times(1)).importTranslationsToCrowdin();
        assertThat(output).containsIgnoringCase("Starting asynchronous importing translation.");
    }

    @Test
    void execute_ignoresArguments() {
        command.execute(new String[]{"some_arg"});

        verify(asyncImportTranslationService).importTranslationsToCrowdin();
    }

    @Test
    void execute_whenServiceThrowsException_propagatesException() {
        doThrow(new RuntimeException("Async import failed")).when(asyncImportTranslationService).importTranslationsToCrowdin();

        assertThrows(RuntimeException.class, () -> command.execute(new String[]{}));
        verify(asyncImportTranslationService).importTranslationsToCrowdin();
    }
}
