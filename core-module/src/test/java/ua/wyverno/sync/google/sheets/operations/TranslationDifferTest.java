package ua.wyverno.sync.google.sheets.operations;

import com.google.api.services.sheets.v4.model.ValueRange;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Answers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ua.wyverno.crowdin.model.CrowdinTranslation;
import ua.wyverno.google.sheets.model.GoogleSheet;
import ua.wyverno.google.sheets.model.GoogleSpreadsheet;
import ua.wyverno.localization.header.TranslationSheetHeader;
import ua.wyverno.localization.header.TranslationSheetHeaderFactory;
import ua.wyverno.localization.model.key.GSheetTranslateKey;
import ua.wyverno.localization.parsers.GSheetTranslateKeyParser;
import ua.wyverno.sync.google.sheets.exceptions.NoMatchCountValuesException;
import ua.wyverno.sync.google.sheets.operations.results.TranslationDiffResult;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TranslationDifferTest {

    @Mock
    GSheetTranslateKeyParser keyParser;
    @Mock
    TranslationSheetHeaderFactory headerFactory;
    @Mock TranslationComparator comparator;
    @Mock
    GoogleSpreadsheet spreadsheet;
    @Mock
    GoogleSheet sheet;
    @Mock
    TranslationSheetHeader header;
    @InjectMocks
    TranslationDiffer differ;

    // ключ перекладу з таблиці: аркуш + ідентифікатор
    private static GSheetTranslateKey key(String sheetName, String identifier) {
        GSheetTranslateKey key = mock(GSheetTranslateKey.class, Answers.RETURNS_DEEP_STUBS);
        lenient().when(key.locationA1().sheetName()).thenReturn(sheetName);
        lenient().when(key.identifier().toString()).thenReturn(identifier);
        return key;
    }

    // переклад з Crowdin з потрібним ідентифікатором
    private static CrowdinTranslation crowdin(String identifier) {
        CrowdinTranslation t = mock(CrowdinTranslation.class, Answers.RETURNS_DEEP_STUBS);
        when(t.getSourceString().getIdentifier()).thenReturn(identifier);
        return t;
    }

    private static ValueRange range(String a1) {
        return new ValueRange().setRange(a1);
    }

    // одна таблиця з одним аркушем "Sheet1" і заданими ключами
    private void givenKeysInSheet(GSheetTranslateKey... keys) {
        doReturn(Map.of("Sheet1", List.of(keys))).when(keyParser).parseSpreadsheet(spreadsheet);
        doReturn(List.of(sheet)).when(spreadsheet).getSheets();
        when(sheet.getSheetName()).thenReturn("Sheet1");
        when(headerFactory.create(sheet)).thenReturn(header);
    }

    @Test
    void noKeysMeansEmptyResult() {
        givenKeysInSheet();

        TranslationDiffResult result = differ.diffTranslations(List.of(), spreadsheet);

        assertThat(result.countTranslationKeyChange()).isZero();
        assertThat(result.valueRanges()).isEmpty();
        assertThat(result.badCountValuesTranslations()).isEmpty();
        verifyNoInteractions(comparator);
    }

    @Test
    void unchangedKeyProducesNothing() throws NoMatchCountValuesException {
        GSheetTranslateKey key = key("Sheet1", "id-1");
        CrowdinTranslation translation = crowdin("id-1");
        givenKeysInSheet(key);
        when(comparator.compareTranslation(translation, key, header)).thenReturn(List.of());

        TranslationDiffResult result = differ.diffTranslations(List.of(translation), spreadsheet);

        assertThat(result.countTranslationKeyChange()).isZero();
        assertThat(result.valueRanges()).isEmpty();
    }

    @Test
    void changedKeysAreCollectedAndCountedPerKeyNotPerRange() throws NoMatchCountValuesException {
        GSheetTranslateKey k1 = key("Sheet1", "id-1");
        GSheetTranslateKey k2 = key("Sheet1", "id-2");
        GSheetTranslateKey k3 = key("Sheet1", "id-3");
        CrowdinTranslation t1 = crowdin("id-1");
        CrowdinTranslation t2 = crowdin("id-2");
        CrowdinTranslation t3 = crowdin("id-3");
        givenKeysInSheet(k1, k2, k3);
        when(comparator.compareTranslation(t1, k1, header)).thenReturn(List.of(range("Sheet1!A1"), range("Sheet1!A2")));
        when(comparator.compareTranslation(t2, k2, header)).thenReturn(List.of(range("Sheet1!B1")));
        when(comparator.compareTranslation(t3, k3, header)).thenReturn(List.of()); // без змін

        TranslationDiffResult result = differ.diffTranslations(List.of(t1, t2, t3), spreadsheet);

        assertThat(result.countTranslationKeyChange()).isEqualTo(2); // k1 (2 діапазони) + k2
        assertThat(result.valueRanges()).containsExactly(range("Sheet1!A1"), range("Sheet1!A2"), range("Sheet1!B1"));
        assertThat(result.badCountValuesTranslations()).isEmpty();
    }

    @Test
    void badLineCountIsReportedAndOtherKeysStillProcessed() throws NoMatchCountValuesException {
        GSheetTranslateKey bad = key("Sheet1", "id-1");
        GSheetTranslateKey good = key("Sheet1", "id-2");
        CrowdinTranslation badTranslation = crowdin("id-1");
        CrowdinTranslation goodTranslation = crowdin("id-2");
        givenKeysInSheet(bad, good);
        // якщо в тебе є конструктор з повідомленням, заміни mock на new NoMatchCountValuesException("...")
        when(comparator.compareTranslation(badTranslation, bad, header))
                .thenThrow(mock(NoMatchCountValuesException.class));
        when(comparator.compareTranslation(goodTranslation, good, header))
                .thenReturn(List.of(range("Sheet1!B1")));

        TranslationDiffResult result = differ.diffTranslations(List.of(badTranslation, goodTranslation), spreadsheet);

        assertThat(result.badCountValuesTranslations())
                .containsOnlyKeys(bad)
                .containsEntry(bad, badTranslation);
        assertThat(result.valueRanges()).containsExactly(range("Sheet1!B1"));
        assertThat(result.countTranslationKeyChange()).isEqualTo(1); // поганий ключ не рахується
    }

    @Test
    void keyFromUnknownSheetFailsWithSheetName() {
        GSheetTranslateKey key = key("Unknown", "id-1");
        givenKeysInSheet(key); // заголовок є лише для "Sheet1"

        assertThatThrownBy(() -> differ.diffTranslations(List.of(crowdin("id-1")), spreadsheet))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Unknown");

        verifyNoInteractions(comparator);
    }
}