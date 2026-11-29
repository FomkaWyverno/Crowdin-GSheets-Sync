package ua.wyverno.console.commands;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import ua.wyverno.google.sheets.model.GoogleSpreadsheet;
import ua.wyverno.sync.SynchronizationService;
import ua.wyverno.sync.crowdin.SynchronizationCrowdinService;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith({MockitoExtension.class, OutputCaptureExtension.class})
class SyncCrowdinCommandTest {

    @Mock
    private SynchronizationService synchronizationService;

    @Mock
    private SynchronizationCrowdinService synchronizationCrowdinService;

    @InjectMocks
    private SyncCrowdinCommand command;

    @Test
    void execute_runsSynchronizationToCrowdin(CapturedOutput output) {
        GoogleSpreadsheet mockSpreadsheet = mock(GoogleSpreadsheet.class);
        when(synchronizationService.getTranslationSpreadsheet()).thenReturn(mockSpreadsheet);

        command.execute(new String[]{});

        verify(synchronizationService, times(1)).getTranslationSpreadsheet();
        verify(synchronizationCrowdinService, times(1)).synchronizeToCrowdin(mockSpreadsheet);
        assertThat(output).containsIgnoringCase("synchronization Crowdin to Google Sheets");
    }

    @Test
    void execute_ignoresArguments() {
        GoogleSpreadsheet mockSpreadsheet = mock(GoogleSpreadsheet.class);
        when(synchronizationService.getTranslationSpreadsheet()).thenReturn(mockSpreadsheet);

        command.execute(new String[]{"some", "argument"});

        verify(synchronizationService).getTranslationSpreadsheet();
        verify(synchronizationCrowdinService).synchronizeToCrowdin(mockSpreadsheet);
    }

    @Test
    void execute_whenGetTranslationSpreadsheetThrowsException_propagatesException() {
        when(synchronizationService.getTranslationSpreadsheet()).thenThrow(new IllegalStateException("Failed to load spreadsheet"));

        assertThrows(IllegalStateException.class, () -> command.execute(new String[]{}));
        verify(synchronizationService).getTranslationSpreadsheet();
        verifyNoInteractions(synchronizationCrowdinService);
    }

    @Test
    void execute_whenSynchronizeToCrowdinThrowsException_propagatesException() {
        GoogleSpreadsheet mockSpreadsheet = mock(GoogleSpreadsheet.class);
        when(synchronizationService.getTranslationSpreadsheet()).thenReturn(mockSpreadsheet);
        doThrow(new RuntimeException("Sync failure")).when(synchronizationCrowdinService).synchronizeToCrowdin(mockSpreadsheet);

        assertThrows(RuntimeException.class, () -> command.execute(new String[]{}));
        verify(synchronizationService).getTranslationSpreadsheet();
        verify(synchronizationCrowdinService).synchronizeToCrowdin(mockSpreadsheet);
    }
}
