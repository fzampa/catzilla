package app.catzilla.api;

import static com.tngtech.archunit.core.domain.JavaClass.Predicates.resideInAPackage;
import static com.tngtech.archunit.core.domain.JavaClass.Predicates.resideInAnyPackage;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.library.dependencies.SlicesRuleDefinition.slices;

import com.tngtech.archunit.base.DescribedPredicate;
import com.tngtech.archunit.core.domain.Dependency;
import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchCondition;
import com.tngtech.archunit.lang.ArchRule;
import com.tngtech.archunit.lang.ConditionEvents;
import com.tngtech.archunit.lang.SimpleConditionEvent;
import java.util.Set;
import java.util.TreeSet;
import org.springframework.data.repository.Repository;

/**
 * Features (app.catzilla.api.&lt;feature&gt;) are split into controller, service and model packages, and may have
 * sub-features split the same way. Classes shared between those packages have to be public, so these rules keep them
 * inside their feature where the compiler can't.
 */
@AnalyzeClasses(packages = "app.catzilla.api", importOptions = ImportOption.DoNotIncludeTests.class)
class ArchitectureTest {

    private static final String BASE = "app.catzilla.api.";

    @ArchTest
    static final ArchRule featuresAreFreeOfCycles = slices().matching("app.catzilla.api.(*)..")
            .should()
            .beFreeOfCycles()
            .allowEmptyShould(true);

    /** Covers auth's sub-features (passwordreset, emailverification) and its own layers. */
    @ArchTest
    static final ArchRule partsOfAuthAreFreeOfCycles =
            slices().matching("app.catzilla.api.auth.(*)..").should().beFreeOfCycles();

    @ArchTest
    static final ArchRule modelsDoNotUseTheLayersAbove = noClasses()
            .that()
            .resideInAPackage("..model..")
            .should()
            .dependOnClassesThat(resideInAnyPackage(BASE + ".service..", BASE + ".controller.."));

    @ArchTest
    static final ArchRule servicesDoNotUseControllers = noClasses()
            .that()
            .resideInAPackage("..service..")
            .should()
            .dependOnClassesThat(resideInAPackage(BASE + ".controller.."));

    /** Everyone else goes through that service, also inside the same feature. */
    @ArchTest
    static final ArchRule repositoriesAreUsedOnlyByTheirOwnService =
            classes().that().areAssignableTo(Repository.class).should(beUsedByOneServiceNextToThem());

    /** Other features go through the service. It may hand out users, so the user model is open to them. */
    @ArchTest
    static final ArchRule controllersAndModelsStayInsideTheirFeature = classes()
            .should(onlyBeUsedInsideTheirFeature(resideInAnyPackage(BASE + ".controller..", BASE + ".model..")
                    .and(DescribedPredicate.not(resideInAPackage(BASE + "user.model..")))));

    private static ArchCondition<JavaClass> beUsedByOneServiceNextToThem() {
        return new ArchCondition<>("be used only by one service of the same feature") {
            @Override
            public void check(JavaClass repository, ConditionEvents events) {
                String servicePackage = repository.getPackageName().replaceFirst("\\.model$", ".service");
                Set<String> users = new TreeSet<>();
                for (Dependency dependency : repository.getDirectDependenciesToSelf()) {
                    JavaClass user = dependency.getOriginClass();
                    users.add(user.getName().split("\\$", 2)[0]);
                    if (!user.getPackageName().equals(servicePackage)) {
                        events.add(SimpleConditionEvent.violated(dependency, dependency.getDescription()));
                    }
                }
                if (users.size() > 1) {
                    events.add(SimpleConditionEvent.violated(
                            repository, repository.getName() + " is used by more than one class: " + users));
                }
            }
        };
    }

    private static ArchCondition<JavaClass> onlyBeUsedInsideTheirFeature(DescribedPredicate<JavaClass> internal) {
        return new ArchCondition<>("not use another feature's controllers or model") {
            @Override
            public void check(JavaClass user, ConditionEvents events) {
                for (Dependency dependency : user.getDirectDependenciesFromSelf()) {
                    JavaClass used = dependency.getTargetClass();
                    if (internal.test(used) && !featureOf(used).equals(featureOf(user))) {
                        events.add(SimpleConditionEvent.violated(dependency, dependency.getDescription()));
                    }
                }
            }
        };
    }

    private static String featureOf(JavaClass javaClass) {
        String name = javaClass.getPackageName();
        return name.startsWith(BASE) ? name.substring(BASE.length()).split("\\.", 2)[0] : "";
    }
}
