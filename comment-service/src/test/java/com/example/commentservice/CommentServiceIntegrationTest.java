package com.example.commentservice;

import com.example.commentservice.application.CommentPublishedEvent;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.MediaType;
import org.springframework.modulith.events.CompletedEventPublications;
import org.springframework.modulith.events.IncompleteEventPublications;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.containers.RabbitMQContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
@Testcontainers
class CommentServiceIntegrationTest {
    @Container
    static PostgreSQLContainer<?> postgres =
            new PostgreSQLContainer<>("postgres:16-alpine")
                    .withDatabaseName("commentdb")
                    .withUsername("blog")
                    .withPassword("blog");

    @Container
    static RabbitMQContainer rabbit =
            new RabbitMQContainer("rabbitmq:3.13-management-alpine");

    @DynamicPropertySource
    static void configure(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
        registry.add("spring.rabbitmq.host", rabbit::getHost);
        registry.add("spring.rabbitmq.port", rabbit::getAmqpPort);
        registry.add("spring.rabbitmq.username", rabbit::getAdminUsername);
        registry.add("spring.rabbitmq.password", rabbit::getAdminPassword);
    }

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private CompletedEventPublications completedEventPublications;

    @Autowired
    private IncompleteEventPublications incompleteEventPublications;

    @Autowired
    private ApplicationEventPublisher eventPublisher;

    @Test
    void createsPendingCommentAndReadsItBack() throws Exception {
        String response = mockMvc.perform(post("/api/comments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "postId": "123",
                                  "author": "Ada",
                                  "content": "A calm, clean comment"
                                }
                                """))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        JsonNode created = objectMapper.readTree(response);
        assertThat(created.get("status").asText()).isEqualTo("PENDING");
        assertThat(created.get("postId").asText()).isEqualTo("123");

        mockMvc.perform(get("/api/comments/" + created.get("id").asText()))
                .andExpect(status().isOk())
                .andExpect(result -> {
                    JsonNode readBack = objectMapper.readTree(
                            result.getResponse().getContentAsString());
                    assertThat(readBack.get("status").asText()).isEqualTo("PENDING");
                });
    }

    @Test
    void exposesCompletedAndIncompletePublicationSupport() {
        UUID commentId = UUID.randomUUID();
        eventPublisher.publishEvent(new CommentPublishedEvent(
                commentId, "published-post", "Ada", "Approved"));

        assertThat(completedEventPublications).isNotNull();
        assertThat(incompleteEventPublications).isNotNull();
        assertThat(completedEventPublications.findAll())
                .hasOnlyElementsOfType(org.springframework.modulith.events.EventPublication.class);
    }
}
