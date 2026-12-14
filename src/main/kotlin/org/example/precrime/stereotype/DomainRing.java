package org.example.precrime.stereotype;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Identifies the domain ring in an onion architecture. The domain ring is the inner-most ring in the onion and is
 * only coupled to itself. It combines behaviour (logic), state (data) and the interfaces needed for e.g. storing
 * and retrieving data, i.e. repository interfaces.
 * <p>
 * This annotation is defined in Java (rather than Kotlin) because Kotlin has no package annotation target; in
 * this codebase it is applied to the package (and its sub-packages) via the Java {@code package-info.java} in
 * the domain package. It can also be applied to individual types.
 */
@Retention(RetentionPolicy.RUNTIME)
@Target({ ElementType.PACKAGE, ElementType.TYPE, ElementType.ANNOTATION_TYPE })
@Documented
public @interface DomainRing {
}
