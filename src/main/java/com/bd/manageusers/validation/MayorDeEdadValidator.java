package com.bd.manageusers.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.time.LocalDate;

public class MayorDeEdadValidator implements ConstraintValidator<MayorDeEdad, LocalDate> {

    private int edadMinima;

    @Override
    public void initialize(MayorDeEdad constraintAnnotation) {
        edadMinima = constraintAnnotation.edadMinima();
    }

    @Override
    public boolean isValid(LocalDate fechaNacimiento, ConstraintValidatorContext context) {
        return fechaNacimiento == null || haCumplidoEdad(fechaNacimiento, LocalDate.now(), edadMinima);
    }

    static boolean haCumplidoEdad(LocalDate fechaNacimiento, LocalDate fechaActual, int edadMinima) {
        return !fechaNacimiento.plusYears(edadMinima).isAfter(fechaActual);
    }
}
