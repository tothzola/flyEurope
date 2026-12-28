package ro.zoltan.toth.fly_europe;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import ro.zoltan.toth.fly_europe.domain.Airport;
import ro.zoltan.toth.fly_europe.domain.Country;
import ro.zoltan.toth.fly_europe.domain.User;
import ro.zoltan.toth.fly_europe.repository.AirportRepository;
import ro.zoltan.toth.fly_europe.repository.UserRepository;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.authenticated;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.unauthenticated;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Pages as visitors, signed-in users and the administrator see them. */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class PagesTests {

    @Autowired
    private MockMvc mvc;
    @Autowired
    private AirportRepository airports;
    @Autowired
    private UserRepository users;
    @Autowired
    private BCryptPasswordEncoder encoder;

    private Airport airport;

    @BeforeEach
    void data() {
        Country country = new Country();
        country.setName("Testland");
        airport = new Airport();
        airport.setName("Test Airport");
        airport.setCity("Testville");
        airport.setIata("TST");
        airport.setCountry(country);
        airport = airports.save(airport);
        User admin = new User();
        admin.setEmail("admin@example.test");
        admin.setPassword(encoder.encode("test-only"));
        admin.setRole("administrator");
        users.save(admin);
    }

    @Test
    void visitorsSeeThePublicPagesWithoutDelete() throws Exception {
        mvc.perform(get("/")).andExpect(status().isOk())
                .andExpect(content().string(containsString("Test Airport")))
                .andExpect(content().string(containsString("Testland")))
                .andExpect(content().string(not(containsString("/delete/"))));
        for (String page : new String[]{"/page/1?sortField=name&sortDir=desc", "/airlines", "/flights", "/login",
                "/airport/" + airport.getId(), "/css/layout.css"}) {
            mvc.perform(get(page)).andExpect(status().isOk());
        }
    }

    @Test
    void searchFindsByCity() throws Exception {
        mvc.perform(post("/search").with(csrf()).param("keyword", "Testvi")).andExpect(status().isOk())
                .andExpect(content().string(containsString("Test Airport")));
    }

    @Test
    void theAdministratorSeesADeleteForm() throws Exception {
        mvc.perform(get("/").with(user("admin").roles("administrator"))).andExpect(status().isOk())
                .andExpect(content().string(containsString("action=\"/delete/" + airport.getId() + "\"")))
                .andExpect(content().string(containsString("_csrf")));
    }

    @Test
    void otherPagesNeedTheAdministrator() throws Exception {
        mvc.perform(get("/countries")).andExpect(redirectedUrl("/login"));
        mvc.perform(get("/countries").with(user("admin").roles("administrator"))).andExpect(status().isOk());
        mvc.perform(get("/countries").with(user("someone").roles("user"))).andExpect(redirectedUrl("/403"));
        mvc.perform(get("/403").with(user("someone").roles("user"))).andExpect(status().isOk())
                .andExpect(content().string(containsString("someone")));
    }

    @Test
    void onlyTheRightPasswordSignsIn() throws Exception {
        mvc.perform(formLogin().user("admin@example.test").password("test-only"))
                .andExpect(authenticated().withRoles("administrator"));
        mvc.perform(formLogin().user("admin@example.test").password("wrong")).andExpect(unauthenticated());
        mvc.perform(get("/logout").with(user("admin").roles("administrator"))).andExpect(redirectedUrl("/login?logout"));
    }
}
