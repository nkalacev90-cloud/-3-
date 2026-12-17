
package ru.ithub.helpdesk.service;

import org.junit.jupiter.api.Test;
import ru.ithub.helpdesk.exception.ValidationException;

import static org.junit.jupiter.api.Assertions.*;

class ValidatorsTest {

    @Test
    void requireText_validText_returnsTrimmedText() {
        String result = Validators.requireText("  Привет  ", "Название", 10);

        assertEquals("Привет", result);
    }

    @Test
    void requireText_nullValue_throwsException() {
        assertThrows(
                ValidationException.class,
                () -> Validators.requireText(null, "Название", 10)
        );
    }

    @Test
    void requireText_emptyValue_throwsException() {
        assertThrows(
                ValidationException.class,
                () -> Validators.requireText("", "Название", 10)
        );
    }

    @Test
    void requireText_blankValue_throwsException() {
        assertThrows(
                ValidationException.class,
                () -> Validators.requireText("   ", "Название", 10)
        );
    }

    @Test
    void requireText_tooLongValue_throwsException() {
        assertThrows(
                ValidationException.class,
                () -> Validators.requireText("Очень длинный текст", "Название", 5)
        );
    }

    @Test
    void requireText_maxLengthValue_returnsText() {
        String result = Validators.requireText("12345", "Название", 5);

        assertEquals("12345", result);
    }
}
