package csd230.lab1;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(
        properties = {
                "spring.profiles.active=render",
                "spring.datasource.url=jdbc:h2:mem:rendertest",
                "spring.datasource.driver-class-name=org.h2.Driver",
                "spring.datasource.username=sa",
                "spring.datasource.password=",
                "app.jwt.secret=test-secret-for-render-hosting"
        }
)
@AutoConfigureMockMvc
class RenderHostingTests {

    @Autowired
    MockMvc mockMvc;

    @Test
    void booksApiAccessible() throws Exception {
        mockMvc.perform(get("/api/rest/books"))
                .andExpect(status().isOk());
    }

    @Test
    void magazinesApiAccessible() throws Exception {
        mockMvc.perform(get("/api/rest/magazines"))
                .andExpect(status().isOk());
    }
}