package edu.sst.volunteershifthub;

import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import edu.sst.volunteershifthub.repository.OrganizerProfileRepository;
import edu.sst.volunteershifthub.repository.VolunteerShiftRepository;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.context.WebApplicationContext;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

@SpringBootTest
@Import(VolunteerShiftHubIntegrationTest.TestErrorControllerConfig.class)
class VolunteerShiftHubIntegrationTest {

    @TestConfiguration
    static class TestErrorControllerConfig {
        @RestController
        static class TestErrorController {
            @GetMapping("/api/test-unexpected-error")
            public String fail() {
                throw new RuntimeException("Simulated sensitive DB error");
            }
        }
    }

    @Autowired
    private WebApplicationContext webApplicationContext;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private OrganizerProfileRepository organizerProfileRepository;

    @Autowired
    private VolunteerShiftRepository volunteerShiftRepository;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();
        volunteerShiftRepository.deleteAll();
        organizerProfileRepository.deleteAll();
    }

    @Test
    void lab02RegressionCreateReadReplacePatchSearchAndOwnerListing() throws Exception {
        String organizerJson = """
            {
              "organizationName": "  River Cleanup Collective  ",
              "email": "river-team@example.test",
              "mission": "Organizes riverside cleanups",
              "causes": ["environment"]
            }
            """;

        MvcResult orgResult = mockMvc.perform(post("/api/profiles")
                .contentType(MediaType.APPLICATION_JSON)
                .content(organizerJson))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.organizationName", is("River Cleanup Collective")))
            .andExpect(jsonPath("$.email", is("river-team@example.test")))
            .andExpect(jsonPath("$.mission", is("Organizes riverside cleanups")))
            .andExpect(jsonPath("$.causes", hasItem("environment")))
            .andReturn();

        long orgId = objectMapper.readTree(orgResult.getResponse().getContentAsString()).get("id").asLong();

        mockMvc.perform(get("/api/profiles/{id}", orgId))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.organizationName", is("River Cleanup Collective")));

        String shiftJson = """
            {
              "title": "Riverside Sorting Shift",
              "description": "Saturday 09:00 at the east entrance",
              "causeTags": ["cleanup"],
              "ownerId": %d
            }
            """.formatted(orgId);

        MvcResult shiftResult = mockMvc.perform(post("/api/listings")
                .contentType(MediaType.APPLICATION_JSON)
                .content(shiftJson))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.ownerId", is((int) orgId)))
            .andReturn();

        long shiftId = objectMapper.readTree(shiftResult.getResponse().getContentAsString()).get("id").asLong();

        mockMvc.perform(get("/api/listings/{id}", shiftId))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.title", is("Riverside Sorting Shift")));

        // Replace organizer (PUT)
        mockMvc.perform(put("/api/profiles/{id}", orgId)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "organizationName": "Metro River Alliance",
                      "email": "metro@example.test",
                      "mission": "Updated full mission",
                      "causes": ["water", "community"]
                    }
                    """))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id", is((int) orgId)))
            .andExpect(jsonPath("$.causes", containsInAnyOrder("water", "community")));

        // Replace shift (PUT)
        mockMvc.perform(put("/api/listings/{id}", shiftId)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "title": "Afternoon Cleanup",
                      "description": "Sunday 14:00 at west pier",
                      "causeTags": ["water", "recycling"],
                      "ownerId": %d
                    }
                    """.formatted(orgId)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id", is((int) shiftId)))
            .andExpect(jsonPath("$.causeTags", containsInAnyOrder("water", "recycling")));
    }

    @Test
    void dtoValidationRejectsInvalidFieldsAndPreservesDatabaseIntegrity() throws Exception {
        // Blank, too-short (1 char after trim), too-long (101 chars)
        mockMvc.perform(post("/api/profiles")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "organizationName": " a ",
                      "email": "not-an-email",
                      "mission": "1234",
                      "causes": null
                    }
                    """))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.status", is(400)))
            .andExpect(jsonPath("$.errors.organizationName").exists())
            .andExpect(jsonPath("$.errors.email").exists())
            .andExpect(jsonPath("$.errors.mission").exists())
            .andExpect(jsonPath("$.errors.causes").exists());

        String over100 = "a".repeat(101);
        String over254Email = "a".repeat(246) + "@test.com"; // 255 chars
        String over1000 = "m".repeat(1001);
        mockMvc.perform(post("/api/profiles")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "organizationName": "%s",
                      "email": "%s",
                      "mission": "%s",
                      "causes": ["1","2","3","4","5","6","7","8","9","10","11"]
                    }
                    """.formatted(over100, over254Email, over1000)))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.errors.organizationName").exists())
            .andExpect(jsonPath("$.errors.email").exists())
            .andExpect(jsonPath("$.errors.mission").exists())
            .andExpect(jsonPath("$.errors.causes").exists());

        // Blank or too-long individual tag
        mockMvc.perform(post("/api/profiles")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "organizationName": "Valid Org",
                      "email": "valid@example.test",
                      "mission": "Valid mission text",
                      "causes": ["   "]
                    }
                    """))
            .andExpect(status().isBadRequest());

        mockMvc.perform(post("/api/profiles")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "organizationName": "Valid Org",
                      "email": "valid@example.test",
                      "mission": "Valid mission text",
                      "causes": ["%s"]
                    }
                    """.formatted("t".repeat(41)))
            )
            .andExpect(status().isBadRequest());

        // Invalid shift fields (ownerId <= 0, short title, short description)
        mockMvc.perform(post("/api/listings")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "title": "X",
                      "description": "Hi",
                      "causeTags": [],
                      "ownerId": 0
                    }
                    """))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.errors.title").exists())
            .andExpect(jsonPath("$.errors.description").exists())
            .andExpect(jsonPath("$.errors.ownerId").exists());

        assertEquals(0, organizerProfileRepository.count());
        assertEquals(0, volunteerShiftRepository.count());
    }

    @Test
    void patchSemanticsEmptyObjectEmptyTagsExplicitNullAndRollbackIntegrity() throws Exception {
        long orgId = createOrganizer("River Cleanup Collective", "patch@example.test", List.of("environment"));
        long shiftId = createShift("Morning Shift", "Meet at gate A", List.of("cleanup"), orgId);

        // Empty PATCH body {} is a valid no-op
        mockMvc.perform(patch("/api/profiles/{id}", orgId)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.organizationName", is("River Cleanup Collective")))
            .andExpect(jsonPath("$.causes", hasItem("environment")));

        // Empty array [] clears tags
        mockMvc.perform(patch("/api/profiles/{id}", orgId)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"causes\": []}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.causes", hasSize(0)));

        mockMvc.perform(patch("/api/listings/{id}", shiftId)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"causeTags\": []}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.causeTags", hasSize(0)));

        // Explicit null for required fields is rejected (400)
        mockMvc.perform(patch("/api/profiles/{id}", orgId)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"mission\": null}"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.errors.mission").exists());

        // Failed PATCH (valid organizationName + invalid mission=null) must NOT partially modify record
        mockMvc.perform(patch("/api/profiles/{id}", orgId)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"organizationName\": \"Should Not Persist\", \"mission\": null}"))
            .andExpect(status().isBadRequest());

        mockMvc.perform(get("/api/profiles/{id}", orgId))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.organizationName", is("River Cleanup Collective")));

        // Failed shift PATCH (valid title + explicit null ownerId) must NOT partially modify record
        mockMvc.perform(patch("/api/listings/{id}", shiftId)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"title\": \"Should Not Persist\", \"ownerId\": null}"))
            .andExpect(status().isBadRequest());

        mockMvc.perform(get("/api/listings/{id}", shiftId))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.title", is("Morning Shift")));
    }

    @Test
    void paginationAllFiveEndpointsSortingEdgeCasesAndInvalidParams() throws Exception {
        // Empty results: totalPages=0, first=true, last=true
        mockMvc.perform(get("/api/profiles"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content", hasSize(0)))
            .andExpect(jsonPath("$.page", is(0)))
            .andExpect(jsonPath("$.size", is(10)))
            .andExpect(jsonPath("$.totalElements", is(0)))
            .andExpect(jsonPath("$.totalPages", is(0)))
            .andExpect(jsonPath("$.first", is(true)))
            .andExpect(jsonPath("$.last", is(true)));

        long org1 = createOrganizer("Org One", "org1@example.test", List.of("environment"));
        long org2 = createOrganizer("Org Two", "org2@example.test", List.of("environment"));
        long org3 = createOrganizer("Org Three", "org3@example.test", List.of("education"));

        createShift("Shift 1", "Desc 12345", List.of("cleanup"), org1);
        createShift("Shift 2", "Desc 12345", List.of("cleanup"), org1);
        createShift("Shift 3", "Desc 12345", List.of("cleanup"), org1);

        // Page 0, size 2 on /api/profiles -> first=true, last=false, ascending ID
        mockMvc.perform(get("/api/profiles").param("page", "0").param("size", "2"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content", hasSize(2)))
            .andExpect(jsonPath("$.content[0].id", is((int) org1)))
            .andExpect(jsonPath("$.content[1].id", is((int) org2)))
            .andExpect(jsonPath("$.totalElements", is(3)))
            .andExpect(jsonPath("$.totalPages", is(2)))
            .andExpect(jsonPath("$.first", is(true)))
            .andExpect(jsonPath("$.last", is(false)));

        // Page 1, size 2 on /api/profiles -> first=false, last=true
        mockMvc.perform(get("/api/profiles").param("page", "1").param("size", "2"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content", hasSize(1)))
            .andExpect(jsonPath("$.content[0].id", is((int) org3)))
            .andExpect(jsonPath("$.first", is(false)))
            .andExpect(jsonPath("$.last", is(true)));

        // Out-of-range page -> 200 with empty content and accurate totals
        mockMvc.perform(get("/api/profiles").param("page", "5").param("size", "2"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content", hasSize(0)))
            .andExpect(jsonPath("$.totalElements", is(3)))
            .andExpect(jsonPath("$.totalPages", is(2)));

        // Search organizers paginated
        mockMvc.perform(get("/api/profiles/search").param("tag", "EnViRoNmEnT").param("page", "0").param("size", "1"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content", hasSize(1)))
            .andExpect(jsonPath("$.totalElements", is(2)))
            .andExpect(jsonPath("$.totalPages", is(2)));

        // List shifts paginated
        mockMvc.perform(get("/api/listings").param("page", "0").param("size", "2"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content", hasSize(2)))
            .andExpect(jsonPath("$.totalElements", is(3)));

        // Search shifts paginated
        mockMvc.perform(get("/api/listings/search").param("tag", "cleanup").param("page", "1").param("size", "2"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content", hasSize(1)))
            .andExpect(jsonPath("$.totalElements", is(3)));

        // By-owner paginated
        mockMvc.perform(get("/api/listings/by-owner/{ownerId}", org1).param("page", "0").param("size", "2"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content", hasSize(2)))
            .andExpect(jsonPath("$.totalElements", is(3)))
            .andExpect(jsonPath("$.totalPages", is(2)));

        // Negative page, size=0, size=101 -> 400
        mockMvc.perform(get("/api/profiles").param("page", "-1"))
            .andExpect(status().isBadRequest());
        mockMvc.perform(get("/api/profiles").param("size", "0"))
            .andExpect(status().isBadRequest());
        mockMvc.perform(get("/api/profiles").param("size", "101"))
            .andExpect(status().isBadRequest());
    }

    @Test
    void exceptionHandlersNotFoundDuplicateEmailMalformedMediaMethodAnd500() throws Exception {
        long orgId = createOrganizer("River Org", "dup@example.test", List.of("environment"));

        // 404: missing organizer, missing shift, missing owner
        mockMvc.perform(get("/api/profiles/99999"))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.status", is(404)))
            .andExpect(jsonPath("$.path", is("/api/profiles/99999")));

        mockMvc.perform(get("/api/listings/99999"))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.status", is(404)));

        mockMvc.perform(get("/api/listings/by-owner/99999"))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.status", is(404)));

        // 409: case-insensitive duplicate email, no duplicate row created
        mockMvc.perform(post("/api/profiles")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "organizationName": "Duplicate Org",
                      "email": "DUP@EXAMPLE.TEST",
                      "mission": "Duplicate email check",
                      "causes": []
                    }
                    """))
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.status", is(409)));

        assertEquals(1, organizerProfileRepository.count());

        // 400: invalid path IDs (0, -1, non-numeric)
        mockMvc.perform(get("/api/profiles/0"))
            .andExpect(status().isBadRequest());
        mockMvc.perform(get("/api/profiles/-5"))
            .andExpect(status().isBadRequest());
        mockMvc.perform(get("/api/profiles/abc"))
            .andExpect(status().isBadRequest());
        mockMvc.perform(get("/api/listings/by-owner/0"))
            .andExpect(status().isBadRequest());

        // 400: missing mandatory search tag, blank search tag, >40 char search tag, wrong page type
        mockMvc.perform(get("/api/profiles/search"))
            .andExpect(status().isBadRequest());
        mockMvc.perform(get("/api/profiles/search").param("tag", "   "))
            .andExpect(status().isBadRequest());
        mockMvc.perform(get("/api/listings/search").param("tag", "x".repeat(41)))
            .andExpect(status().isBadRequest());
        mockMvc.perform(get("/api/profiles").param("page", "notANumber"))
            .andExpect(status().isBadRequest());

        // 400: malformed JSON
        mockMvc.perform(post("/api/profiles")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{bad json"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.status", is(400)));

        // 415: unsupported media type
        mockMvc.perform(post("/api/profiles")
                .contentType(MediaType.TEXT_PLAIN)
                .content("hello"))
            .andExpect(status().isUnsupportedMediaType());

        // 405: unsupported HTTP method
        mockMvc.perform(delete("/api/profiles"))
            .andExpect(status().isMethodNotAllowed());

        // 500: unexpected exception handled safely without leaking stack trace
        mockMvc.perform(get("/api/test-unexpected-error"))
            .andExpect(status().isInternalServerError())
            .andExpect(jsonPath("$.status", is(500)))
            .andExpect(jsonPath("$.message", is("Internal server error")))
            .andExpect(jsonPath("$.errors").isMap());

        // Verify original organizer still intact
        mockMvc.perform(get("/api/profiles/{id}", orgId))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.organizationName", is("River Org")));
    }

    private long createOrganizer(String name, String email, List<String> causes) throws Exception {
        String body = objectMapper.writeValueAsString(java.util.Map.of(
            "organizationName", name,
            "email", email,
            "mission", "Sample mission text",
            "causes", causes
        ));
        MvcResult result = mockMvc.perform(post("/api/profiles")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
            .andExpect(status().isCreated())
            .andReturn();
        JsonNode node = objectMapper.readTree(result.getResponse().getContentAsString());
        return node.get("id").asLong();
    }

    private long createShift(String title, String description, List<String> tags, long ownerId) throws Exception {
        String body = objectMapper.writeValueAsString(java.util.Map.of(
            "title", title,
            "description", description,
            "causeTags", tags,
            "ownerId", ownerId
        ));
        MvcResult result = mockMvc.perform(post("/api/listings")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
            .andExpect(status().isCreated())
            .andReturn();
        JsonNode node = objectMapper.readTree(result.getResponse().getContentAsString());
        return node.get("id").asLong();
    }
}
