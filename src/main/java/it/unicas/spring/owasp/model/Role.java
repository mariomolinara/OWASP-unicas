package it.unicas.spring.owasp.model;

/**
 * Enum representing user roles in the library system.
 * 
 * - ADMIN: Can manage books, users, and view all loans
 * - USER: Can search books and manage their own loans
 */
public enum Role {
    ADMIN,
    USER
}

