package com.hcltech.booksapi.member;

import com.hcltech.booksapi.member.repository.MemberRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class MemberApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private MemberRepository repository;

    @BeforeEach
    void clearMembers() {
        repository.deleteAll();
    }

    @Test
    void createValidatesRequestAndUsesCreatedResponse() throws Exception {
        mockMvc.perform(post("/api/members")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Aarav Sharma","email":"aarav@example.com","membershipType":"STANDARD"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", org.hamcrest.Matchers.matchesPattern(
                        "/api/members/[0-9]+")))
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.email", is("aarav@example.com")));

        mockMvc.perform(post("/api/members")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":" ","email":"not-an-email","membershipType":"STANDARD"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.name").exists())
                .andExpect(jsonPath("$.errors.email").exists());
    }

    @Test
    void crudUsesResourceRoutesAndCollectionIsPaginated() throws Exception {
        MvcResult createResult = mockMvc.perform(post("/api/members")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Diya Nair","email":"diya@example.com","membershipType":"PREMIUM"}
                                """))
                .andExpect(status().isCreated())
                .andReturn();
        String location = createResult.getResponse().getHeader("Location");

        mockMvc.perform(get(location))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name", is("Diya Nair")));

        mockMvc.perform(get("/api/members").param("page", "0").param("size", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.page.size", is(1)));

        mockMvc.perform(get("/api/members").param("page", "0").param("size", "1000"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.page.size", is(100)));

        mockMvc.perform(put(location)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Diya Nair Updated","email":"diya@example.com","membershipType":"STANDARD"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name", is("Diya Nair Updated")));

        mockMvc.perform(delete(location))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));

        mockMvc.perform(get(location))
                .andExpect(status().isNotFound());
    }

    @Test
    void duplicateEmailReturnsConflictCaseInsensitively() throws Exception {
        String request = """
                {"name":"Maya Patel","email":"maya@example.com","membershipType":"STANDARD"}
                """;
        mockMvc.perform(post("/api/members")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/members")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Maya Patel","email":"MAYA@example.com","membershipType":"STANDARD"}
                                """))
                .andExpect(status().isConflict());
    }
}
