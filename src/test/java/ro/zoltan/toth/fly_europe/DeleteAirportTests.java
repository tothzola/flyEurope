package ro.zoltan.toth.fly_europe;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import ro.zoltan.toth.fly_europe.service.AirportService;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class DeleteAirportTests {

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private AirportService airportService;

    @Test
    void aLinkCannotDelete() throws Exception {
        mvc.perform(get("/delete/1").with(user("admin").roles("administrator"))).andExpect(status().isMethodNotAllowed());
        verify(airportService, never()).delete(any());
    }

    @Test
    void aFormWithoutTokenCannotDelete() throws Exception {
        mvc.perform(post("/delete/1").with(user("admin").roles("administrator")));
        verify(airportService, never()).delete(any());
    }

    @Test
    void theAdministratorCanDelete() throws Exception {
        mvc.perform(post("/delete/1").with(user("admin").roles("administrator")).with(csrf()))
                .andExpect(status().is3xxRedirection());
        verify(airportService).delete(1L);
    }
}
