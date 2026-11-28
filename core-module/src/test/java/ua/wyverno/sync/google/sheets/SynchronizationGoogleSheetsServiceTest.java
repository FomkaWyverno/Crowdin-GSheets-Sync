package ua.wyverno.sync.google.sheets;

import com.google.api.client.googleapis.json.GoogleJsonError;
import com.google.api.client.googleapis.json.GoogleJsonResponseException;
import com.google.api.client.http.HttpResponseException;
import com.google.api.services.sheets.v4.model.BatchUpdateValuesRequest;
import com.google.api.services.sheets.v4.model.BatchUpdateValuesResponse;
import com.google.api.services.sheets.v4.model.UpdateValuesResponse;
import com.google.api.services.sheets.v4.model.ValueRange;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Answers;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ua.wyverno.config.ConfigLoader;
import ua.wyverno.config.CoreConfig;
import ua.wyverno.crowdin.managers.fetcher.CrowdinTranslationFetcher;
import ua.wyverno.google.sheets.GoogleSheetsService;
import ua.wyverno.google.sheets.model.GoogleSpreadsheet;
import ua.wyverno.sync.google.sheets.operations.TranslationDiffer;
import ua.wyverno.sync.google.sheets.operations.results.TranslationDiffResult;
import ua.wyverno.utils.json.JSONCreator;
import com.google.api.client.http.HttpHeaders;

import java.io.IOException;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SynchronizationGoogleSheetsServiceTest {

    static final String SPREADSHEET_ID = "spreadsheet-id";

    @Mock
    CrowdinTranslationFetcher fetcher;
    @Mock(answer = Answers.RETURNS_DEEP_STUBS)
    GoogleSheetsService googleSheetsService;
    @Mock
    TranslationDiffer differ;
    @Mock
    ConfigLoader configLoader;
    @Mock
    CoreConfig coreConfig;
    @Mock
    JSONCreator jsonCreator;
    @Mock
    GoogleSpreadsheet spreadsheet;
    @Mock
    TranslationDiffResult diffResult;
    @Captor
    ArgumentCaptor<BatchUpdateValuesRequest> requestCaptor;

    SynchronizationGoogleSheetsService service;

    @BeforeEach
    void setUp() {
        when(configLoader.getCoreConfig()).thenReturn(coreConfig);
        when(coreConfig.getSpreadsheetID()).thenReturn(SPREADSHEET_ID);
        when(differ.diffTranslations(anyList(), eq(spreadsheet))).thenReturn(diffResult);
        service = new SynchronizationGoogleSheetsService(fetcher, googleSheetsService, differ, configLoader, jsonCreator);
    }

    @Test
    void noChangesMeansNoApiCall() {
        when(diffResult.valueRanges()).thenReturn(List.of());

        service.synchronizeToGoogleSheets(spreadsheet);

        verify(googleSheetsService, never()).getApi();
    }

    @Test
    void changesAreSentInOneBatchWithRawInput() throws IOException {
        List<ValueRange> ranges = List.of(new ValueRange().setRange("Sheet1!A1:B2"));
        when(diffResult.valueRanges()).thenReturn(ranges);
        when(googleSheetsService.getApi().spreadsheets().values()
                .batchUpdate(eq(SPREADSHEET_ID), requestCaptor.capture()).execute())
                .thenReturn(new BatchUpdateValuesResponse()
                        .setResponses(List.of(new UpdateValuesResponse().setUpdatedRange("Sheet1!A1:B2"))));

        service.synchronizeToGoogleSheets(spreadsheet);

        assertThat(requestCaptor.getValue().getValueInputOption()).isEqualTo("RAW");
        assertThat(requestCaptor.getValue().getData()).isEqualTo(ranges);
    }

    @Test
    void unexpectedApiErrorIsRethrown() throws IOException {
        when(diffResult.valueRanges()).thenReturn(List.of(new ValueRange()));
        GoogleJsonError details = new GoogleJsonError();
        details.setCode(500);

        GoogleJsonResponseException error = new GoogleJsonResponseException(
                new HttpResponseException.Builder(500, "Server error", new HttpHeaders()),
                details);
        when(googleSheetsService.getApi().spreadsheets().values()
                .batchUpdate(eq(SPREADSHEET_ID), any()).execute())
                .thenThrow(error);

        assertThrows(RuntimeException.class, () -> service.synchronizeToGoogleSheets(spreadsheet));
    }
}