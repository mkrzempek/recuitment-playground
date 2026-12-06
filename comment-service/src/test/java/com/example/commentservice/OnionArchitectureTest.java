package com.example.commentservice;

import org.junit.jupiter.api.Test;
import org.springframework.modulith.core.ApplicationModules;

class OnionArchitectureTest {
    @Test
    void enforcesOnionLayerDependencies() {
        ApplicationModules.of(CommentServiceApplication.class).verify();
    }
}
