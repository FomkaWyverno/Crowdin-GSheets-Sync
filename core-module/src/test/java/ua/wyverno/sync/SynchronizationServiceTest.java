package ua.wyverno.sync;

import com.google.api.services.sheets.v4.model.Sheet;
import com.google.api.services.sheets.v4.model.SheetProperties;
import com.google.api.services.sheets.v4.model.Spreadsheet;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ua.wyverno.config.ConfigLoader;
import ua.wyverno.config.CoreConfig;
import ua.wyverno.google.sheets.GoogleSheetsService;
import ua.wyverno.google.sheets.model.GoogleSpreadsheet;
import ua.wyverno.sync.crowdin.SynchronizationCrowdinService;
import ua.wyverno.sync.google.sheets.SynchronizationGoogleSheetsService;

import java.io.IOException;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SynchronizationServiceTest {

    static final String SPREADSHEET_ID = "spreadsheet-id";

    @Mock
    SynchronizationCrowdinService crowdinSync;
    @Mock
    SynchronizeSheetManager sheetManager;
    @Mock
    SynchronizationGoogleSheetsService sheetsSync;
    @Mock
    GoogleSheetsService googleSheetsService;
    @Mock
    ConfigLoader configLoader;
    @Mock
    CoreConfig coreConfig;
    @Mock
    GoogleSpreadsheet spreadsheet;
    @Captor
    ArgumentCaptor<List<Sheet>> sheetsCaptor;

    SynchronizationService service;

    @BeforeEach
    void setUp() {
        when(configLoader.getCoreConfig()).thenReturn(coreConfig);
        when(coreConfig.getSpreadsheetID()).thenReturn(SPREADSHEET_ID);
        service = new SynchronizationService(crowdinSync, sheetManager, sheetsSync, googleSheetsService, configLoader);
    }

    private static Sheet sheet(String title) {
        return new Sheet().setProperties(new SheetProperties().setTitle(title).setSheetId(title.hashCode()));
    }

    private void givenSpreadsheetWith(Sheet... sheets) throws IOException {
        when(googleSheetsService.getSpreadsheetMetadata(SPREADSHEET_ID))
                .thenReturn(new Spreadsheet().setSheets(List.of(sheets)));
        when(googleSheetsService.getSpreadsheetData(eq(SPREADSHEET_ID), anyList())).thenReturn(spreadsheet);
    }

    @Test
    void syncsToCrowdinFirstThenToSheetsWithSameSpreadsheet() throws IOException {
        givenSpreadsheetWith();

        service.synchronizeTranslations();

        InOrder order = inOrder(crowdinSync, sheetsSync);
        order.verify(crowdinSync).synchronizeToCrowdin(spreadsheet);
        order.verify(sheetsSync).synchronizeToGoogleSheets(spreadsheet);
    }

    @Test
    void skippedSheetsAreFilteredOut() throws IOException {
        Sheet a = sheet("A"), b = sheet("B"), c = sheet("C");
        givenSpreadsheetWith(a, b, c);
        when(sheetManager.shouldSkipSheetSynchronize(a)).thenReturn(false);
        when(sheetManager.shouldSkipSheetSynchronize(b)).thenReturn(true);
        when(sheetManager.shouldSkipSheetSynchronize(c)).thenReturn(false);

        service.getTranslationSpreadsheet();

        verify(googleSheetsService).getSpreadsheetData(eq(SPREADSHEET_ID), sheetsCaptor.capture());
        assertThat(sheetsCaptor.getValue()).containsExactly(a, c);
    }

    @Test
    void crowdinFailureStopsSheetsSync() throws IOException {
        givenSpreadsheetWith();
        doThrow(new IllegalStateException("boom")).when(crowdinSync).synchronizeToCrowdin(any());

        assertThrows(IllegalStateException.class, () -> service.synchronizeTranslations());

        verifyNoInteractions(sheetsSync);
    }

    @Test
    void ioErrorIsWrappedAndNothingIsSynchronized() throws IOException {
        IOException cause = new IOException("network");
        when(googleSheetsService.getSpreadsheetMetadata(SPREADSHEET_ID)).thenThrow(cause);

        RuntimeException ex = assertThrows(RuntimeException.class, () -> service.synchronizeTranslations());

        assertSame(cause, ex.getCause());
        verifyNoInteractions(crowdinSync, sheetsSync);
    }
}