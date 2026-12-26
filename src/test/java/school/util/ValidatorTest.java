package school.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static school.TestData.money;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

class ValidatorTest {

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   ", "\t"})
    void requiredTextRejectsMissingValues(String value) {
        assertThrows(IllegalArgumentException.class, () -> Validator.requireText(value, "Name"));
    }

    @Test
    void textIsTrimmed() {
        assertEquals("Ann", Validator.requireText("  Ann ", "Name"));
        assertEquals("B1", Validator.optionalText(" B1 "));
        assertEquals("", Validator.optionalText(null));
    }

    @ParameterizedTest
    @ValueSource(strings = {"0115550100", "+966 11 555 0100", "(011) 555-0100", "12345"})
    void acceptsPhoneNumbers(String phone) {
        assertEquals(phone, Validator.requirePhone(phone, "Phone"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "abc", "1234", "555-CALL-NOW", "-----", "011+5550100"})
    void rejectsInvalidPhoneNumbers(String phone) {
        assertThrows(IllegalArgumentException.class, () -> Validator.requirePhone(phone, "Phone"));
    }

    @Test
    void wholeNumberLimits() {
        assertEquals(1, Validator.requirePositive(1, "Count"));
        assertThrows(IllegalArgumentException.class, () -> Validator.requirePositive(0, "Count"));
        assertEquals(0, Validator.requireNotNegative(0, "Count"));
        assertThrows(IllegalArgumentException.class, () -> Validator.requireNotNegative(-1, "Count"));
    }

    @ParameterizedTest
    @ValueSource(doubles = {0, -0.5, Double.NaN, Double.POSITIVE_INFINITY})
    void rejectsInvalidMeasurements(double value) {
        assertThrows(IllegalArgumentException.class, () -> Validator.requirePositive(value, "Area"));
    }

    @Test
    void moneyKeepsTwoDecimals() {
        assertEquals(money("5.00"), Validator.requireMoney(money("5"), "Fees"));
        assertEquals(money("0.00"), Validator.requireMoney(money("0"), "Fees"));
        assertEquals(money("1.50"), Validator.requireMoney(money("1.5000"), "Fees"));
    }

    @Test
    void rejectsInvalidMoney() {
        assertThrows(IllegalArgumentException.class, () -> Validator.requireMoney(null, "Fees"));
        assertThrows(IllegalArgumentException.class, () -> Validator.requireMoney(money("-0.01"), "Fees"));
        assertThrows(IllegalArgumentException.class, () -> Validator.requireMoney(money("1.005"), "Fees"));
        assertThrows(IllegalArgumentException.class, () -> Validator.requirePositiveMoney(money("0.00"), "Fees"));
    }
}
