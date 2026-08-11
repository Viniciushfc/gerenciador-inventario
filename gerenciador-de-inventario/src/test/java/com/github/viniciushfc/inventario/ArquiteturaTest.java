package com.github.viniciushfc.inventario;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.lang.ArchRule;
import org.junit.jupiter.api.Test;

import java.util.List;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.library.dependencies.SlicesRuleDefinition.slices;

/**
 * As fronteiras descritas em docs/ARQUITETURA.md, em forma executavel.
 *
 * <p>Convencao nao segura fronteira: um import distraido derruba o design.
 * Quando um destes testes falhar, a pergunta certa nao e "como faco passar",
 * e sim "o spec deste modulo mudou?".
 */
class ArquiteturaTest {

    private static final String RAIZ = "com.github.viniciushfc.inventario";

    /** Modulos de dominio. `shared` fica de fora: e o kernel, todo ele e publico. */
    private static final List<String> MODULOS = List.of("catalogo", "movimentacao", "reposicao");

    private final JavaClasses classes = new ClassFileImporter()
            .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
            .importPackages(RAIZ);

    @Test
    void moduloNaoEnxergaOInternoDeOutroModulo() {
        MODULOS.forEach(modulo -> noClasses()
                .that().resideOutsideOfPackage(subpacoteDe(modulo, ""))
                .should().dependOnClassesThat().resideInAnyPackage(
                        subpacoteDe(modulo, "domain"),
                        subpacoteDe(modulo, "infrastructure"),
                        subpacoteDe(modulo, "api"))
                .because("um modulo so publica seu pacote 'application'; "
                        + "o resto e privado (docs/ARQUITETURA.md)")
                .check(classes));
    }

    @Test
    void sharedNaoConheceModuloAlgum() {
        String[] modulos = MODULOS.stream()
                .map(modulo -> subpacoteDe(modulo, ""))
                .toArray(String[]::new);

        noClasses()
                .that().resideInAPackage(RAIZ + ".shared..")
                .should().dependOnClassesThat().resideInAnyPackage(modulos)
                .because("o kernel e dependido por todos e nao depende de ninguem")
                .check(classes);
    }

    @Test
    void dominioNaoConheceSpring() {
        noClasses()
                .that().resideInAPackage("..domain..")
                .should().dependOnClassesThat().resideInAnyPackage("org.springframework..")
                .because("regra de negocio deve ser testavel sem subir contexto")
                .check(classes);
    }

    @Test
    void dependenciaApontaParaDentro() {
        noClasses()
                .that().resideInAPackage("..domain..")
                .should().dependOnClassesThat().resideInAnyPackage(
                        "..application..", "..infrastructure..", "..api..")
                .because("o dominio e o circulo mais interno")
                .check(classes);

        noClasses()
                .that().resideInAPackage("..application..")
                .should().dependOnClassesThat().resideInAnyPackage("..infrastructure..", "..api..")
                .because("o caso de uso declara ports; quem implementa e a infraestrutura")
                .check(classes);
    }

    @Test
    void naoHaCicloEntreModulos() {
        ArchRule semCiclos = slices()
                .matching(RAIZ + ".(*)..")
                .should().beFreeOfCycles();

        semCiclos.check(classes);
    }

    /** {@code subpacoteDe("catalogo", "domain")} -> {@code "...inventario.catalogo.domain.."} */
    private String subpacoteDe(String modulo, String camada) {
        String prefixo = RAIZ + "." + modulo;
        return camada.isEmpty() ? prefixo + ".." : prefixo + "." + camada + "..";
    }
}
