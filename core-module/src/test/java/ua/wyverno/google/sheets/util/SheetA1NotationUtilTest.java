package ua.wyverno.google.sheets.util;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SheetA1NotationUtilTest {

    @ParameterizedTest(name = "{0} -> {1}")
    @CsvSource({
            "A,   0",
            "B,   1",
            "C,   2",
            "D,   3",
            "Z,   25",
            "AA,  26",
            "AB,  27",
            "AZ,  51",
            "BA,  52",
            "ZZ,  701",
            "AAA, 702"
    })
    void letterToColumnIndex(String letters, int expectedIndex) {
        assertEquals(expectedIndex, SheetA1NotationUtil.letterToColumnIndex(letters));
    }
}