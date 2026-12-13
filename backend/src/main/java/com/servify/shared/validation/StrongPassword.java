package com.servify.shared.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/** RN02. O máximo de 72 vem do BCrypt, que ignora o que passar disso. */
@NotBlank(message = "Informe a senha.")
@Size(min = 8, max = 72, message = "A senha deve ter entre 8 e 72 caracteres.")
@Pattern(regexp = "^(?=.*\\p{L})(?=.*\\d).*$", message = "A senha deve conter pelo menos uma letra e um número.")
@Target({ElementType.FIELD, ElementType.METHOD, ElementType.PARAMETER, ElementType.RECORD_COMPONENT})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = {})
public @interface StrongPassword {

    String message() default "Senha inválida.";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
