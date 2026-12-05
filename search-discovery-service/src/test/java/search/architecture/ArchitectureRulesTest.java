package search.architecture;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RestController;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.fields;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.methods;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.library.Architectures.layeredArchitecture;

@AnalyzeClasses(
        packages = "search.service",
        importOptions = ImportOption.DoNotIncludeTests.class
)
public class ArchitectureRulesTest {

    @ArchTest
    static final ArchRule mvc_layers_must_be_respected = layeredArchitecture()
            .consideringOnlyDependenciesInLayers()
            .withOptionalLayers(true)
            .layer("Controller").definedBy("..controller..")
            .layer("Messaging").definedBy("..messaging..")
            .layer("Service").definedBy("..service..")
            .layer("Repository").definedBy("..repository..")
            .layer("Model").definedBy("..model..")
            .layer("DTO").definedBy("..dto..")
            .layer("Mapper").definedBy("..mapper..")

            .whereLayer("Controller").mayNotBeAccessedByAnyLayer()
            .whereLayer("Messaging").mayNotBeAccessedByAnyLayer()
            .whereLayer("Service").mayOnlyBeAccessedByLayers("Controller", "Messaging", "Service")
            .whereLayer("Repository").mayOnlyBeAccessedByLayers("Service", "Repository")
            .whereLayer("Model").mayOnlyBeAccessedByLayers("Service", "Repository", "Mapper", "DTO", "Model");

    @ArchTest
    static final ArchRule controllers_must_not_access_repositories_directly = noClasses()
            .that().resideInAPackage("..controller..")
            .should().dependOnClassesThat().resideInAPackage("..repository..")
            .allowEmptyShould(true)
            .because("Controllers devem delegar toda lógica de busca para a camada Service (SRP / MVC).");

    @ArchTest
    static final ArchRule messaging_consumers_must_not_access_repositories_directly = noClasses()
            .that().resideInAPackage("..messaging..")
            .should().dependOnClassesThat().resideInAPackage("..repository..")
            .allowEmptyShould(true)
            .because("Consumers Kafka devem delegar a persistência para o CatalogSyncService (SRP).");

    @ArchTest
    static final ArchRule domain_models_must_not_depend_on_outer_layers = noClasses()
            .that().resideInAPackage("..model..")
            .should().dependOnClassesThat().resideInAnyPackage(
                    "..controller..",
                    "..service..",
                    "..repository..",
                    "..messaging..",
                    "..dto..",
                    "..mapper.."
            )
            .allowEmptyShould(true)
            .because("Entidades de domínio devem ser coesas e livres de dependências de camadas superiores (POO / DIP).");

    @ArchTest
    static final ArchRule controllers_must_not_expose_domain_documents = methods()
            .that().areDeclaredInClassesThat().areAnnotatedWith(RestController.class)
            .and().arePublic()
            .should().notHaveRawReturnType("search.service.model.TitleDocument")
            .allowEmptyShould(true)
            .because("Controllers devem retornar apenas DTOs imutáveis (records), nunca documentos do MongoDB.");

    @ArchTest
    static final ArchRule no_field_injection_allowed = fields()
            .that().areDeclaredInClassesThat().resideInAnyPackage(
                    "..controller..",
                    "..service..",
                    "..messaging.."
            )
            .should().notBeAnnotatedWith(Autowired.class)
            .allowEmptyShould(true)
            .because("Injeção de dependência deve ser feita exclusivamente via construtor (SOLID - DIP).");

    @ArchTest
    static final ArchRule domain_models_must_encapsulate_fields = fields()
            .that().areDeclaredInClassesThat().resideInAPackage("..model..")
            .should().notBePublic()
            .allowEmptyShould(true)
            .because("Atributos de domínio devem ser encapsulados (POO).");
}
