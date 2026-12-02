package br.edu.unifor.missaomarte.servidor.usuario;

import jakarta.validation.Constraint;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import jakarta.validation.Payload;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.nio.charset.StandardCharsets;

/**
 * A senha cabe no BCrypt: no máximo 72 bytes em UTF-8. Acima disso o BCrypt ignora o resto
 * sem avisar, e duas senhas que só diferem no final virariam a mesma. Letras com acento ocupam
 * 2 bytes, por isso a conta é em bytes e não em caracteres.
 */
@Target({ElementType.FIELD, ElementType.RECORD_COMPONENT, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = LimiteBcrypt.Validador.class)
public @interface LimiteBcrypt {

    int MAXIMO_BYTES = 72;

    String message() default "deve ter no máximo 72 bytes";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};

    /** Verificação feita pelo Bean Validation antes de o pedido chegar ao serviço. */
    class Validador implements ConstraintValidator<LimiteBcrypt, String> {
        @Override
        public boolean isValid(String senha, ConstraintValidatorContext contexto) {
            return senha == null || senha.getBytes(StandardCharsets.UTF_8).length <= MAXIMO_BYTES;
        }
    }
}
