package com.bd.manageusers;

import com.bd.manageusers.model.Usuario;
import com.bd.manageusers.repository.UsuarioRepository;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import jakarta.validation.ConstraintViolationException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.LocalDate;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
class ValidationTest {

    @Autowired
    private Validator validator;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Test
    void validatesValidAndInvalidUsers() {
        Usuario validUser = validUser();
        assertTrue(validator.validate(validUser).isEmpty());

        Usuario invalidUser = validUser();
        invalidUser.setNombre(" ");
        invalidUser.setEmail("not-an-email");
        invalidUser.setNacido(LocalDate.now().minusYears(17));

        Set<ConstraintViolation<Usuario>> violations = validator.validate(invalidUser);
        assertFalse(violations.isEmpty());
        violations.forEach(violation -> System.out.printf("%s: %s%n",
                violation.getPropertyPath(), violation.getMessage()));
        assertTrue(violations.stream().anyMatch(violation -> violation.getPropertyPath().toString().equals("nombre")));
        assertTrue(violations.stream().anyMatch(violation -> violation.getPropertyPath().toString().equals("email")));
        assertTrue(violations.stream().anyMatch(violation -> violation.getPropertyPath().toString().equals("nacido")));
    }

    @Test
    void validatesTheAdultAgeBoundary() {
        Usuario user = validUser();
        user.setNacido(LocalDate.now().minusYears(18));
        assertTrue(validator.validate(user).stream()
                .noneMatch(violation -> violation.getPropertyPath().toString().equals("nacido")));

        user.setNacido(LocalDate.now().minusYears(18).plusDays(1));
        assertTrue(validator.validate(user).stream()
                .anyMatch(violation -> violation.getPropertyPath().toString().equals("nacido")));
    }

    @Test
    void repositoryRejectsAnInvalidUser() {
        Usuario invalidUser = validUser();
        invalidUser.setNombre(" ");

        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> usuarioRepository.saveAndFlush(invalidUser));

        assertTrue(hasCause(exception, ConstraintViolationException.class), exception::toString);
        assertNull(invalidUser.getId());
    }

    private Usuario validUser() {
        Usuario user = new Usuario();
        user.setNombre("Ana");
        user.setApellidos("García");
        user.setEmail("ana.garcia.validation@example.test");
        user.setNacido(LocalDate.now().minusYears(30));
        return user;
    }

    private boolean hasCause(Throwable throwable, Class<? extends Throwable> expectedType) {
        Throwable current = throwable;
        while (current != null) {
            if (expectedType.isInstance(current)) {
                return true;
            }
            current = current.getCause();
        }
        return false;
    }
}
