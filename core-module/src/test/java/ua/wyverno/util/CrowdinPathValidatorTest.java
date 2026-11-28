package ua.wyverno.util;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CrowdinPathValidatorTest {

    @ParameterizedTest
    @ValueSource(strings = {"Detroit Become Human", "Detroit-Become-Human", "Beyond Two Souls", "game_01"})
    void acceptsNormalNames(String path) {
        assertTrue(CrowdinPathValidator.isValid(path));
    }

    @ParameterizedTest
    @ValueSource(strings = {"a\\b", "a/b", "a:b", "a*b", "a?b", "a\"b", "a<b", "a>b", "a|b"})
    void rejectsForbiddenCharacters(String path) {
        assertFalse(CrowdinPathValidator.isValid(path));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    void rejectsNullAndBlank(String path) {
        assertFalse(CrowdinPathValidator.isValid(path));
    }
}