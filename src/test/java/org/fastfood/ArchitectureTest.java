package org.fastfood;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.lang.ArchRule;
import org.junit.jupiter.api.Test;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

public class ArchitectureTest {
    private final JavaClasses classes = new ClassFileImporter()
            .importPackages("org.fastfood");

    @Test // проверка что домен не зависит от инфраструктуры, спринга и jpa
    void domainDoesNotDependOnInfrastructure() {
        ArchRule rule = noClasses()
                .that().resideInAPackage("..domain..")
                .should().dependOnClassesThat()
                .resideInAnyPackage("..infrastructure..", "org.springframework..", "jakarta.persistence..");
        rule.check(classes);
    }

    @Test // проверка что orders не зависит от analytics
    void ordersDoesNotDependOnAnalytics() {
        ArchRule rule = noClasses()
                .that().resideInAPackage("org.fastfood.orders..")
                .should().dependOnClassesThat()
                .resideInAPackage("org.fastfood.analytics..");
        rule.check(classes);
    }

    @Test // проверка что inventory не зависит от purchasing
    void inventoryDoesNotDependOnPurchasing() {
        ArchRule rule = noClasses()
                .that().resideInAPackage("org.fastfood.inventory..")
                .should().dependOnClassesThat()
                .resideInAPackage("org.fastfood.purchasing..");
        rule.check(classes);
    }
}
