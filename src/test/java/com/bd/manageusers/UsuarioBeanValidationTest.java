package com.bd.manageusers;

import com.bd.manageusers.model.Usuario;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class UsuarioBeanValidationTest {

    @Test
    void validatesRequiredFieldsEmailAndMinimumAgeWithoutDatabase() {
        try (ValidatorFactory factory = Validation.buildDefaultValidatorFactory()) {
            Validator validator = factory.getValidator();
            Usuario user = new Usuario();
            user.setNombre("Ana");
            user.setApellidos("García");
            user.setEmail("ana.garcia@example.test");
            user.setNacido(LocalDate.now().minusYears(18));

            assertTrue(validator.validate(user).isEmpty());

            user.setNombre(" ");
            user.setEmail("invalid-email");
            user.setNacido(LocalDate.now().minusYears(17));

            Set<String> invalidProperties = validator.validate(user).stream()
                    .map(violation -> violation.getPropertyPath().toString())
                    .collect(Collectors.toSet());

            assertFalse(invalidProperties.isEmpty());
            assertTrue(invalidProperties.contains("nombre"));
            assertTrue(invalidProperties.contains("email"));
            assertTrue(invalidProperties.contains("nacido"));
        }
    }
}
