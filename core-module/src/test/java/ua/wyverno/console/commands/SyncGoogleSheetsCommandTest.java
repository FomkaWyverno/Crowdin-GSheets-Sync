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
import ua.wyverno.sync.google.sheets.SynchronizationGoogleSheetsService;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith({MockitoExtension.class, OutputCaptureExtension.class})
class SyncGoogleSheetsCommandTest {

    @Mock
    private SynchronizationService synchronizationService;

    @Mock
    private SynchronizationGoogleSheetsService synchronizationGoogleSheetsService;

    @InjectMocks
    private SyncGoogleSheetsCommand command;

    @Test
    void execute_runsSynchronizationToGoogleSheets(CapturedOutput output) {
        GoogleSpreadsheet mockSpreadsheet = mock(GoogleSpreadsheet.class);
        when(synchronizationService.getTranslationSpreadsheet()).thenReturn(mockSpreadsheet);

        command.execute(new String[]{});

        verify(synchronizationService, times(1)).getTranslationSpreadsheet();
        verify(synchronizationGoogleSheetsService, times(1)).synchronizeToGoogleSheets(mockSpreadsheet);
        assertThat(output).containsIgnoringCase("synchronization Google Sheets to Crowdin translations");
    }

    @Test
    void execute_ignoresArguments() {
        GoogleSpreadsheet mockSpreadsheet = mock(GoogleSpreadsheet.class);
        when(synchronizationService.getTranslationSpreadsheet()).thenReturn(mockSpreadsheet);

        command.execute(new String[]{"extra", "args"});

        verify(synchronizationService).getTranslationSpreadsheet();
        verify(synchronizationGoogleSheetsService).synchronizeToGoogleSheets(mockSpreadsheet);
    }

    @Test
    void execute_whenGetTranslationSpreadsheetThrowsException_propagatesException() {
        when(synchronizationService.getTranslationSpreadsheet()).thenThrow(new IllegalStateException("Failed to load spreadsheet"));

        assertThrows(IllegalStateException.class, () -> command.execute(new String[]{}));
        verify(synchronizationService).getTranslationSpreadsheet();
        verifyNoInteractions(synchronizationGoogleSheetsService);
    }

    @Test
    void execute_whenSynchronizeToGoogleSheetsThrowsException_propagatesException() {
        GoogleSpreadsheet mockSpreadsheet = mock(GoogleSpreadsheet.class);
        when(synchronizationService.getTranslationSpreadsheet()).thenReturn(mockSpreadsheet);
        doThrow(new RuntimeException("Sync failure")).when(synchronizationGoogleSheetsService).synchronizeToGoogleSheets(mockSpreadsheet);

        assertThrows(RuntimeException.class, () -> command.execute(new String[]{}));
        verify(synchronizationService).getTranslationSpreadsheet();
        verify(synchronizationGoogleSheetsService).synchronizeToGoogleSheets(mockSpreadsheet);
    }
}
