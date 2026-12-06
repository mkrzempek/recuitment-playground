package com.example.contentservice;

import org.junit.jupiter.api.Test;
import org.springframework.modulith.core.ApplicationModules;
import org.springframework.modulith.docs.Documenter;

class ModulithDocumentationTest {
    @Test
    void generatesDocumentation() {
        ApplicationModules modules =
                ApplicationModules.of(ContentServiceApplication.class);

        new Documenter(modules, "target/modulith-docs")
                .writeDocumentation();
    }
}
