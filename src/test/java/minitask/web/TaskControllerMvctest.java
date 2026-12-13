package minitask.web;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class TaskControllerMvcTest {

   @Autowired
   MockMvc mvc;

   @Test
      void createsAndListsTasksInV1() throws Exception {
         mvc.perform(post("/v1/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Preparar sesión 3\"}"))
               .andExpect(status().isCreated())
               .andExpect(jsonPath("$.title").value("Preparar sesión 3"))
               .andExpect(jsonPath("$.done").value(false));

        mvc.perform(get("/v1/tasks"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].done").value(false));
    }

   @Test
      void getsExistingTaskByIdInV1() throws Exception {
         String responseBody = mvc.perform(post("/v1/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Leer tarea por id\"}"))
               .andExpect(status().isCreated())
               .andReturn().getResponse().getContentAsString();

         Number id = com.jayway.jsonpath.JsonPath.read(responseBody, "$.id");

         mvc.perform(get("/v1/tasks/" + id))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.id").value(id.longValue()))
               .andExpect(jsonPath("$.title").value("Leer tarea por id"))
               .andExpect(jsonPath("$.done").value(false));
   }

   @Test
   void returns404ForUnknownTaskInV1() throws Exception {
      mvc.perform(get("/v1/tasks/999"))
            .andExpect(status().isNotFound());
   }

   @Test
      void createsTaskInV2WithLocationHeader() throws Exception {
         mvc.perform(post("/v2/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Tarea V2\"}"))
               .andExpect(status().isCreated())
               .andExpect(header().string("Location", containsString("/v2/tasks/")))
               .andExpect(jsonPath("$.done").value(false));
   }
}
