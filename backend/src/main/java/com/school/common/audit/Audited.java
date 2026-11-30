package com.school.common.audit;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Annotation សម្រាប់កំណត់វិធីសាស្រ្តដែលត្រូវកត់ត្រាសវនកម្មស្វ័យប្រវត្តតាមរយៈ CentralAuditAspect
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface Audited {
    String action() default ""; // CREATE, UPDATE, DELETE, LOGIN, LOGOUT, LOGIN_FAILED, APPROVE, PRINT
    String table() default "";  // e.g. SYS_USER, STUDENT, INVOICE, etc.
    String detailKh() default "";
}
