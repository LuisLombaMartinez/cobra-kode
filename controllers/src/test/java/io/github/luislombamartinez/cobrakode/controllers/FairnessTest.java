package io.github.luislombamartinez.cobrakode.controllers;

import static com.tngtech.archunit.core.domain.JavaClass.Predicates.resideInAPackage;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noFields;

import com.tngtech.archunit.base.DescribedPredicate;
import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;
import io.github.luislombamartinez.cobrakode.engine.GameState;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.Set;

/** Keeps the algorithms from going around the thinking budget by accident. See ADR 0001. */
@AnalyzeClasses(packages = "io.github.luislombamartinez.cobrakode.controllers", importOptions = ImportOption.DoNotIncludeTests.class)
class FairnessTest {

    private static final Set<String> ALLOWED_UTILITIES = Set.of(
            List.class.getName(),
            Optional.class.getName(),
            OptionalInt.class.getName(),
            Comparator.class.getName(),
            Objects.class.getName());

    private static final DescribedPredicate<JavaClass> UNMETERED_UTILITIES = resideInAPackage("java.util")
            .and(DescribedPredicate.describe(
                    "aren't on the allowed list", type -> !ALLOWED_UTILITIES.contains(type.getName())));

    @ArchTest
    static final ArchRule ALGORITHMS_USE_THE_WORKBENCH = noClasses()
            .that()
            .resideInAPackage("..algorithms..")
            .should()
            .dependOnClassesThat(UNMETERED_UTILITIES)
            .because("only the workbench's structures count against the thinking budget");

    @ArchTest
    static final ArchRule ALGORITHMS_KEEP_NO_LISTS_OR_ARRAYS = noFields()
            .that()
            .areDeclaredInClassesThat(resideInAPackage("..algorithms..")
                    .and(DescribedPredicate.not(JavaClass.Predicates.assignableTo(Enum.class))))
            .should()
            .haveRawType(DescribedPredicate.describe(
                    "a list or an array", type -> type.isArray() || type.isAssignableTo(List.class)))
            .because("what is kept between ticks counts as memory");

    @ArchTest
    static final ArchRule ALGORITHMS_ONLY_SEE_THE_VIEW = noClasses()
            .that()
            .resideInAPackage("..algorithms..")
            .should()
            .dependOnClassesThat()
            .areAssignableTo(GameState.class)
            .because("looking at the arena costs time");

    @ArchTest
    static final ArchRule CONTROLLERS_ARE_REPRODUCIBLE = noClasses()
            .should()
            .dependOnClassesThat()
            .resideInAnyPackage("java.time..", "java.util.random..", "java.util.concurrent..", "java.io..", "java.nio..")
            .orShould()
            .callMethod(System.class, "nanoTime")
            .orShould()
            .callMethod(System.class, "currentTimeMillis");
}
