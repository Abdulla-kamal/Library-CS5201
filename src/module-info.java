/**
 * Module descriptor for the Library Management System.
 *
 * This file satisfies the "Modules" (JPMS) requirement.
 * It declares:
 *   - The module name.
 *   - What the module requires from other modules (java.sql, java.desktop, etc.).
 *   - What packages the module exports (library.view for the Main class).
 *   - What packages are open for reflective access (needed by some JDBC drivers).
 *
 * NOTE: If you compile this project with IntelliJ IDEA, you can simply remove
 * this file — IntelliJ compiles the unnamed-module path by default.
 * To run with the module system: java --module-path out -m library/library.view.Main
 */
module library {
    requires java.sql;
    requires java.desktop;
    requires java.naming;       // some JDBC drivers use JNDI
    requires com.formdev.flatlaf;

    // Export the entry-point package so java -m can find Main.
    exports library.view;

    // Open internal packages for reflective access (MySQL Connector/J needs this).
    opens library.config;
    opens library.model;
    opens library.repository;
    opens library.service;
    opens library.util;
    opens library.exception;
}
