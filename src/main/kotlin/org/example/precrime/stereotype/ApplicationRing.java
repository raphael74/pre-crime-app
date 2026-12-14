package org.example.precrime.stereotype;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Identifies the application ring in an onion architecture. The application ring implements and orchestrates
 * business use cases. To do so, it only depends on the inner ring, i.e. the {@link DomainRing}.
 * <p>
 * This annotation is defined in Java (rather than Kotlin) because Kotlin has no package annotation target; in
 * this codebase it is applied to the package (and its sub-packages) via the Java {@code package-info.java} in
 * the application package. It can also be applied to individual types.
 */
@Retention(RetentionPolicy.RUNTIME)
@Target({ ElementType.PACKAGE, ElementType.TYPE, ElementType.ANNOTATION_TYPE })
@Documented
public @interface ApplicationRing {
}
