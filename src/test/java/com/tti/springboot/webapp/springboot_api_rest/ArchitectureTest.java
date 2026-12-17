package com.tti.springboot.webapp.springboot_api_rest;

import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.lang.ArchRule;

import static com.tngtech.archunit.base.DescribedPredicate.not;
import static com.tngtech.archunit.core.domain.JavaClass.Predicates.resideInAPackage;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

/**
 * Reglas de arquitectura comprobadas automaticamente con ArchUnit.
 * Si alguna falla, el build falla: asi la arquitectura no depende de la memoria de nadie.
 *
 * Hay dos grupos de reglas:
 *  1. Hexagonal: las dependencias apuntan hacia dentro (domain <- application <- infrastructure).
 *  2. Slices: un slice (author, book) solo puede usar a otro slice a traves de su puerto de entrada
 *     (paquete port.in). Nunca usa sus servicios, adaptadores ni modelos internos.
 */
@AnalyzeClasses(packages = "com.tti.springboot.webapp.springboot_api_rest",
        importOptions = ImportOption.DoNotIncludeTests.class)
class ArchitectureTest {

    // ---------- 1. Reglas hexagonales ----------

    @ArchTest
    static final ArchRule domain_no_depende_de_capas_externas = noClasses()
            .that().resideInAPackage("..domain..")
            .should().dependOnClassesThat()
            .resideInAnyPackage("..application..", "..infrastructure..", "..bootstrap..", "org.springframework..");

    @ArchTest
    static final ArchRule application_no_depende_de_infraestructura = noClasses()
            .that().resideInAPackage("..application..")
            .should().dependOnClassesThat()
            .resideInAnyPackage("..infrastructure..", "..bootstrap..", "org.springframework..");

    @ArchTest
    static final ArchRule shared_no_depende_de_los_slices = noClasses()
            .that().resideInAPackage("..shared..")
            .should().dependOnClassesThat()
            .resideInAnyPackage("..author..", "..book..", "..bootstrap..");

    // ---------- 2. Reglas de slices ----------

    @ArchTest
    static final ArchRule author_solo_usa_book_por_su_puerto_de_entrada = noClasses()
            .that().resideInAPackage("..author..")
            .should().dependOnClassesThat(
                    resideInAPackage("..book..").and(not(resideInAPackage("..port.in.."))));

    @ArchTest
    static final ArchRule book_solo_usa_author_por_su_puerto_de_entrada = noClasses()
            .that().resideInAPackage("..book..")
            .should().dependOnClassesThat(
                    resideInAPackage("..author..").and(not(resideInAPackage("..port.in.."))));

    @ArchTest
    static final ArchRule slices_no_dependen_de_bootstrap = noClasses()
            .that().resideInAnyPackage("..author..", "..book..")
            .should().dependOnClassesThat().resideInAPackage("..bootstrap..");
}
