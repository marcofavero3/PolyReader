package com.polyreader.architecture;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.lang.ArchRule;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.*;
import static com.tngtech.archunit.library.Architectures.layeredArchitecture;

/**
 * Testes de arquitetura com ArchUnit.
 *
 * <p>Valida em tempo de compilação (via testes) que as regras de dependência
 * da Clean Architecture são respeitadas:
 * <ul>
 *   <li>domain não importa nada de infrastructure, presentation, Spring ou JPA</li>
 *   <li>application só importa domain (não importa infrastructure/presentation)</li>
 *   <li>infrastructure pode importar application e domain</li>
 *   <li>presentation pode importar application e domain</li>
 * </ul>
 *
 * <p>Esses testes funcionam como "guardiões de arquitetura" — se alguém
 * acidentalmente colocar um @Entity no domínio ou injetar um Repository
 * JPA diretamente num use case, estes testes falharão na CI/CD.
 */
@DisplayName("Testes de Arquitetura — Clean Architecture")
class ArchitectureTest {

    private static JavaClasses importedClasses;

    @BeforeAll
    static void importClasses() {
        importedClasses = new ClassFileImporter()
                .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
                .importPackages("com.polyreader");
    }

    /**
     * Regra central: o domínio deve ser completamente independente de frameworks.
     */
    @Test
    @DisplayName("Domain não deve importar Spring, JPA ou Lombok")
    void domainShouldNotDependOnFrameworks() {
        ArchRule rule = noClasses()
                .that().resideInAPackage("com.polyreader.domain..")
                .should().dependOnClassesThat()
                .resideInAnyPackage(
                        "org.springframework..",
                        "jakarta.persistence..",
                        "javax.persistence..",
                        "org.hibernate..",
                        "lombok.."
                );

        rule.check(importedClasses);
    }

    /**
     * O domínio não pode importar as outras camadas.
     */
    @Test
    @DisplayName("Domain não deve importar application, infrastructure ou presentation")
    void domainShouldNotKnowOtherLayers() {
        ArchRule rule = noClasses()
                .that().resideInAPackage("com.polyreader.domain..")
                .should().dependOnClassesThat()
                .resideInAnyPackage(
                        "com.polyreader.application..",
                        "com.polyreader.infrastructure..",
                        "com.polyreader.presentation.."
                );

        rule.check(importedClasses);
    }

    /**
     * A camada application só pode depender do domain.
     */
    @Test
    @DisplayName("Application não deve importar infrastructure ou presentation")
    void applicationShouldOnlyDependOnDomain() {
        ArchRule rule = noClasses()
                .that().resideInAPackage("com.polyreader.application..")
                .should().dependOnClassesThat()
                .resideInAnyPackage(
                        "com.polyreader.infrastructure..",
                        "com.polyreader.presentation.."
                );

        rule.check(importedClasses);
    }

    /**
     * Controllers (presentation) não devem acessar repositórios JPA diretamente.
     */
    @Test
    @DisplayName("Presentation não deve acessar JPA repositories diretamente")
    void presentationShouldNotAccessJpaRepositories() {
        ArchRule rule = noClasses()
                .that().resideInAPackage("com.polyreader.presentation..")
                .should().dependOnClassesThat()
                .resideInAPackage("com.polyreader.infrastructure.persistence.repository..");

        rule.check(importedClasses);
    }

    /**
     * Entidades JPA devem estar apenas em infrastructure/persistence/entity.
     */
    @Test
    @DisplayName("Anotação @Entity deve estar apenas em infrastructure.persistence.entity")
    void entityAnnotationOnlyInInfrastructure() {
        ArchRule rule = classes()
                .that().areAnnotatedWith("jakarta.persistence.Entity")
                .should().resideInAPackage("com.polyreader.infrastructure.persistence.entity..");

        rule.check(importedClasses);
    }

    /**
     * Controllers devem usar apenas use cases, nunca repositórios.
     */
    @Test
    @DisplayName("Controllers devem depender apenas de use cases da camada application")
    void controllersShouldOnlyDependOnUseCases() {
        ArchRule rule = classes()
                .that().resideInAPackage("com.polyreader.presentation.controller..")
                .should().onlyDependOnClassesThat()
                .resideInAnyPackage(
                        "com.polyreader.application..",
                        "com.polyreader.domain.exception..",
                        "com.polyreader.presentation..",
                        "org.springframework..",
                        "jakarta.validation..",
                        "io.swagger..",
                        "java.."
                );

        rule.check(importedClasses);
    }

    /**
     * Valida a estrutura em camadas como um todo usando a API layeredArchitecture.
     */
    @Test
    @DisplayName("Arquitetura em camadas deve ser respeitada")
    void layeredArchitectureShouldBeRespected() {
        ArchRule rule = layeredArchitecture()
                .consideringAllDependencies()
                .layer("Domain").definedBy("com.polyreader.domain..")
                .layer("Application").definedBy("com.polyreader.application..")
                .layer("Infrastructure").definedBy("com.polyreader.infrastructure..")
                .layer("Presentation").definedBy("com.polyreader.presentation..")
                .whereLayer("Domain").mayNotAccessAnyLayer()
                .whereLayer("Application").mayOnlyAccessLayers("Domain")
                .whereLayer("Infrastructure").mayOnlyAccessLayers("Application", "Domain")
                .whereLayer("Presentation").mayOnlyAccessLayers("Application", "Domain");

        rule.check(importedClasses);
    }
}
