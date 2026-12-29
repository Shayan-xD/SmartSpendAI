package com.shayan.smart_spend.security;

import org.springframework.security.core.annotation.AuthenticationPrincipal;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Binds a controller parameter to the authenticated user's ID, read from the
 * JWT subject.
 *
 * <p>{@link CustomJwtAuthenticationConverter} has already verified that the
 * subject is numeric and belongs to an existing user, so the value is safe to
 * pass straight to the service layer. Controllers must use this instead of
 * accepting a user ID from the client.</p>
 */
@Target(ElementType.PARAMETER)
@Retention(RetentionPolicy.RUNTIME)
@Documented
@AuthenticationPrincipal(expression = "T(java.lang.Long).valueOf(subject)")
public @interface CurrentUserId {
}
