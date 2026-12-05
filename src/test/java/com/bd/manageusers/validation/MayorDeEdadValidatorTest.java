package com.bd.manageusers.validation;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MayorDeEdadValidatorTest {

    @Test
    void treatsFebruary29AsFebruary28InNonLeapYears() {
        LocalDate birthDate = LocalDate.of(2004, 2, 29);

        assertFalse(MayorDeEdadValidator.haCumplidoEdad(birthDate, LocalDate.of(2022, 2, 27), 18));
        assertTrue(MayorDeEdadValidator.haCumplidoEdad(birthDate, LocalDate.of(2022, 2, 28), 18));
    }
}
