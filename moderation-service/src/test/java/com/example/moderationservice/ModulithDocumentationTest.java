package com.example.moderationservice;

import org.junit.jupiter.api.Test;
import org.springframework.modulith.core.ApplicationModules;
import org.springframework.modulith.docs.Documenter;
import org.springframework.modulith.docs.Documenter.DiagramOptions;
import org.springframework.modulith.docs.Documenter.CanvasOptions;

class ModulithDocumentationTest {
    @Test
    void generatesDocumentation() {
        ApplicationModules modules =
                ApplicationModules.of(ModerationServiceApplication.class);

        DiagramOptions diagramOptions = DiagramOptions.defaults()
                .withStyle(DiagramOptions.DiagramStyle.UML)
                .withElementsWithoutRelationships(
                        DiagramOptions.ElementsWithoutRelationships.VISIBLE);

        CanvasOptions canvasOptions = CanvasOptions.defaults()
                .revealInternals()
                .withApiBase("https://mkrzempek.github.io/recuitment-playground/javadoc/moderation-service");

        new Documenter(modules, "target/modulith-docs")
                .writeDocumentation(diagramOptions, canvasOptions)
                .writeAggregatingDocument(diagramOptions, canvasOptions);
    }
}
