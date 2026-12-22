package edu.sst.volunteershifthub;

import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.nullValue;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import edu.sst.volunteershifthub.repository.OrganizerProfileRepository;
import edu.sst.volunteershifthub.repository.VolunteerShiftRepository;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

@SpringBootTest
class VolunteerShiftHubIntegrationTest {

    @Autowired
    private WebApplicationContext webApplicationContext;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private OrganizerProfileRepository organizerProfileRepository;

    @Autowired
    private VolunteerShiftRepository volunteerShiftRepository;

    @Autowired
    private EntityManager entityManager;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();
        volunteerShiftRepository.deleteAll();
        organizerProfileRepository.deleteAll();
    }

    @Test
    void fullLab02WorkflowCreateReadSearchAndOwnerListing() throws Exception {
        // 1. Create organizer (sample data)
        String organizerJson = """
            {
              "organizationName": "River Cleanup Collective",
              "email": "river-team@example.test",
              "mission": "Organizes riverside cleanups",
              "causes": ["environment"]
            }
            """;

        MvcResult createOrganizerResult = mockMvc.perform(post("/api/profiles")
                .contentType(MediaType.APPLICATION_JSON)
                .content(organizerJson))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.id").isNumber())
            .andExpect(jsonPath("$.organizationName", is("River Cleanup Collective")))
            .andExpect(jsonPath("$.email", is("river-team@example.test")))
            .andExpect(jsonPath("$.mission", is("Organizes riverside cleanups")))
            .andExpect(jsonPath("$.causes", hasItem("environment")))
            .andReturn();

        JsonNode createdOrganizer = objectMapper.readTree(
            createOrganizerResult.getResponse().getContentAsString()
        );
        long organizerId = createdOrganizer.get("id").asLong();

        // 2. List organizers
        mockMvc.perform(get("/api/profiles"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$", hasSize(1)))
            .andExpect(jsonPath("$[0].id", is((int) organizerId)));

        // 3. Retrieve organizer by ID
        mockMvc.perform(get("/api/profiles/{id}", organizerId))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.organizationName", is("River Cleanup Collective")));

        // 6 & 14. Search organizer by tag (exact and mixed-case)
        mockMvc.perform(get("/api/profiles/search").param("tag", "environment"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$", hasSize(1)))
            .andExpect(jsonPath("$[0].id", is((int) organizerId)));

        mockMvc.perform(get("/api/profiles/search").param("tag", "EnViRoNmEnT"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$", hasSize(1)))
            .andExpect(jsonPath("$[0].id", is((int) organizerId)));

        // 7. Create shift under the created organizer
        String shiftJson = """
            {
              "title": "Riverside Sorting Shift",
              "description": "Saturday 09:00 at the east entrance",
              "causeTags": ["cleanup"],
              "ownerId": %d
            }
            """.formatted(organizerId);

        MvcResult createShiftResult = mockMvc.perform(post("/api/listings")
                .contentType(MediaType.APPLICATION_JSON)
                .content(shiftJson))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.id").isNumber())
            .andExpect(jsonPath("$.title", is("Riverside Sorting Shift")))
            .andExpect(jsonPath("$.description", is("Saturday 09:00 at the east entrance")))
            .andExpect(jsonPath("$.causeTags", hasItem("cleanup")))
            .andExpect(jsonPath("$.ownerId", is((int) organizerId)))
            .andReturn();

        long shiftId = objectMapper.readTree(
            createShiftResult.getResponse().getContentAsString()
        ).get("id").asLong();

        // 8. List shifts
        mockMvc.perform(get("/api/listings"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$", hasSize(1)))
            .andExpect(jsonPath("$[0].id", is((int) shiftId)));

        // 9. Retrieve shift by ID
        mockMvc.perform(get("/api/listings/{id}", shiftId))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.title", is("Riverside Sorting Shift")))
            .andExpect(jsonPath("$.ownerId", is((int) organizerId)));

        // 12 & 14. Search shift by tag (exact and mixed-case)
        mockMvc.perform(get("/api/listings/search").param("tag", "cleanup"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$", hasSize(1)))
            .andExpect(jsonPath("$[0].id", is((int) shiftId)));

        mockMvc.perform(get("/api/listings/search").param("tag", "ClEaNuP"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$", hasSize(1)))
            .andExpect(jsonPath("$[0].id", is((int) shiftId)));

        // 13. Retrieve shifts by owner
        mockMvc.perform(get("/api/listings/by-owner/{ownerId}", organizerId))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$", hasSize(1)))
            .andExpect(jsonPath("$[0].id", is((int) shiftId)));

        // 15. Empty search results
        mockMvc.perform(get("/api/profiles/search").param("tag", "nonexistent"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$", hasSize(0)));

        mockMvc.perform(get("/api/listings/search").param("tag", "nonexistent"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$", hasSize(0)));

        // 21. Persistence verification: clear JPA first-level cache and re-read from PostgreSQL
        entityManager.clear();
        assertEquals(1, organizerProfileRepository.count());
        assertEquals(1, volunteerShiftRepository.count());
        mockMvc.perform(get("/api/listings/{id}", shiftId))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.title", is("Riverside Sorting Shift")))
            .andExpect(jsonPath("$.ownerId", is((int) organizerId)));
    }

    @Test
    void replaceAndPatchOrganizerPreserveIdAndHandleExplicitNulls() throws Exception {
        long organizerId = createSampleOrganizer("River Cleanup Collective", "river@example.test");

        // 4. Replace organizer (PUT)
        String replaceJson = """
            {
              "organizationName": "Metro River Alliance",
              "email": "metro@example.test",
              "mission": "Updated full mission",
              "causes": ["water", "community"]
            }
            """;

        mockMvc.perform(put("/api/profiles/{id}", organizerId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(replaceJson))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id", is((int) organizerId)))
            .andExpect(jsonPath("$.organizationName", is("Metro River Alliance")))
            .andExpect(jsonPath("$.email", is("metro@example.test")))
            .andExpect(jsonPath("$.mission", is("Updated full mission")))
            .andExpect(jsonPath("$.causes", containsInAnyOrder("water", "community")));

        // 5a. Patch organizer: update only organizationName, omit other fields
        mockMvc.perform(patch("/api/profiles/{id}", organizerId)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"organizationName\": \"Metro River Hub\"}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id", is((int) organizerId)))
            .andExpect(jsonPath("$.organizationName", is("Metro River Hub")))
            .andExpect(jsonPath("$.email", is("metro@example.test")))
            .andExpect(jsonPath("$.mission", is("Updated full mission")))
            .andExpect(jsonPath("$.causes", containsInAnyOrder("water", "community")));

        // 5b. Patch organizer: explicit null clears optional mission
        mockMvc.perform(patch("/api/profiles/{id}", organizerId)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"mission\": null}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.mission", nullValue()))
            .andExpect(jsonPath("$.organizationName", is("Metro River Hub")));

        // 5c. Patch organizer: explicit null on required organizationName returns 400
        mockMvc.perform(patch("/api/profiles/{id}", organizerId)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"organizationName\": null}"))
            .andExpect(status().isBadRequest());
    }

    @Test
    void replaceAndPatchShiftPreserveIdAndHandleExplicitNulls() throws Exception {
        long organizerId = createSampleOrganizer("River Cleanup Collective", "river2@example.test");
        long shiftId = createSampleShift("Morning Shift", "Meet at gate A", organizerId);

        // 10. Replace shift (PUT)
        String replaceJson = """
            {
              "title": "Afternoon Cleanup",
              "description": "Sunday 14:00 at west pier",
              "causeTags": ["water", "recycling"],
              "ownerId": %d
            }
            """.formatted(organizerId);

        mockMvc.perform(put("/api/listings/{id}", shiftId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(replaceJson))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id", is((int) shiftId)))
            .andExpect(jsonPath("$.title", is("Afternoon Cleanup")))
            .andExpect(jsonPath("$.description", is("Sunday 14:00 at west pier")))
            .andExpect(jsonPath("$.causeTags", containsInAnyOrder("water", "recycling")))
            .andExpect(jsonPath("$.ownerId", is((int) organizerId)));

        // 11a. Patch shift: update only title
        mockMvc.perform(patch("/api/listings/{id}", shiftId)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"title\": \"Evening Cleanup\"}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.title", is("Evening Cleanup")))
            .andExpect(jsonPath("$.description", is("Sunday 14:00 at west pier")));

        // 11b. Patch shift: explicit null clears optional description
        mockMvc.perform(patch("/api/listings/{id}", shiftId)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"description\": null}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.description", nullValue()))
            .andExpect(jsonPath("$.title", is("Evening Cleanup")));

        // 11c. Patch shift: explicit null on required title returns 400
        mockMvc.perform(patch("/api/listings/{id}", shiftId)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"title\": null}"))
            .andExpect(status().isBadRequest());
    }

    @Test
    void validationNotFoundAndDuplicateEmailErrorHandling() throws Exception {
        long organizerId = createSampleOrganizer("River Cleanup Collective", "river3@example.test");

        // 16. Invalid input -> 400
        mockMvc.perform(post("/api/profiles")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"organizationName\": \"\", \"email\": \"not-an-email\"}"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.status", is(400)))
            .andExpect(jsonPath("$.fieldErrors.organizationName").exists())
            .andExpect(jsonPath("$.fieldErrors.email").exists());

        mockMvc.perform(post("/api/listings")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"title\": \"\", \"ownerId\": null}"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.status", is(400)))
            .andExpect(jsonPath("$.fieldErrors.title").exists())
            .andExpect(jsonPath("$.fieldErrors.ownerId").exists());

        // 17. Missing organizer -> 404
        mockMvc.perform(get("/api/profiles/99999"))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.status", is(404)));

        // 18. Missing shift -> 404
        mockMvc.perform(get("/api/listings/99999"))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.status", is(404)));

        // 19. Unknown owner -> 404
        mockMvc.perform(post("/api/listings")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "title": "Orphan Shift",
                      "description": "No owner",
                      "causeTags": ["cleanup"],
                      "ownerId": 99999
                    }
                    """))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.status", is(404)));

        mockMvc.perform(get("/api/listings/by-owner/99999"))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.status", is(404)));

        // 20. Duplicate email (case-insensitive) -> 409
        mockMvc.perform(post("/api/profiles")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "organizationName": "Another Org",
                      "email": "RIVER3@EXAMPLE.TEST",
                      "mission": "Duplicate email test",
                      "causes": ["environment"]
                    }
                    """))
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.status", is(409)));

        // Also ensure self-PUT with same email succeeds (200)
        mockMvc.perform(put("/api/profiles/{id}", organizerId)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "organizationName": "River Cleanup Collective",
                      "email": "river3@example.test",
                      "mission": "Same email on self update",
                      "causes": ["environment"]
                    }
                    """))
            .andExpect(status().isOk());
    }

    private long createSampleOrganizer(String name, String email) throws Exception {
        String body = """
            {
              "organizationName": "%s",
              "email": "%s",
              "mission": "Sample mission",
              "causes": ["environment"]
            }
            """.formatted(name, email);

        MvcResult result = mockMvc.perform(post("/api/profiles")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
            .andExpect(status().isCreated())
            .andReturn();

        return objectMapper.readTree(result.getResponse().getContentAsString()).get("id").asLong();
    }

    private long createSampleShift(String title, String description, long ownerId) throws Exception {
        String body = """
            {
              "title": "%s",
              "description": "%s",
              "causeTags": ["cleanup"],
              "ownerId": %d
            }
            """.formatted(title, description, ownerId);

        MvcResult result = mockMvc.perform(post("/api/listings")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
            .andExpect(status().isCreated())
            .andReturn();

        return objectMapper.readTree(result.getResponse().getContentAsString()).get("id").asLong();
    }
}
