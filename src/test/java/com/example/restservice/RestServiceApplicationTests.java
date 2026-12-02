package com.example.restservice;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import com.example.restservice.repositories.PostRepository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
class RestServiceApplicationTests {

	@Autowired
	WebApplicationContext context;

	@Autowired
	PostRepository posts;

	MockMvc mvc;

	@BeforeEach
	void setUp() {
		posts.deleteAll();
		mvc = MockMvcBuilders.webAppContextSetup(context).build();
	}

	@Test
	void createsAndFetchesPersistedPosts() throws Exception {
		mvc.perform(get("/post"))
			.andExpect(status().isOk())
			.andExpect(content().json("[]"));

		mvc.perform(post("/post").contentType(MediaType.APPLICATION_JSON)
			.content("{\"message\":\"Hello JPA\"}"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.id").isNumber())
			.andExpect(jsonPath("$.message").value("Hello JPA"));

		var saved = posts.findAll();
		assertThat(saved).hasSize(1);
		assertThat(saved.get(0).getMessage()).isEqualTo("Hello JPA");
		mvc.perform(get("/post"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.length()").value(1))
			.andExpect(jsonPath("$[0].id").value(saved.get(0).getId().intValue()))
			.andExpect(jsonPath("$[0].message").value("Hello JPA"));
	}

	@Test
	void fetchesAllPostsWithDistinctGeneratedIds() throws Exception {
		for (String message : new String[] {"First", "Second"}) {
			mvc.perform(post("/post").contentType(MediaType.APPLICATION_JSON)
				.content("{\"message\":\"" + message + "\"}"))
				.andExpect(status().isOk());
		}

		var saved = posts.findAll();
		assertThat(saved).hasSize(2);
		assertThat(saved).extracting(p -> p.getId()).doesNotHaveDuplicates().doesNotContainNull();
		mvc.perform(get("/post"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.length()").value(2))
			.andExpect(jsonPath("$[*].message",
				org.hamcrest.Matchers.containsInAnyOrder("First", "Second")));
	}

	@Test
	void clientSuppliedIdCannotOverwriteAnExistingPost() throws Exception {
		mvc.perform(post("/post").contentType(MediaType.APPLICATION_JSON)
			.content("{\"message\":\"Original\"}"))
			.andExpect(status().isOk());
		Long originalId = posts.findAll().get(0).getId();

		mvc.perform(post("/post").contentType(MediaType.APPLICATION_JSON)
			.content("{\"id\":" + originalId + ",\"message\":\"New\"}"))
			.andExpect(status().isOk());

		assertThat(posts.count()).isEqualTo(2);
		assertThat(posts.findById(originalId).orElseThrow().getMessage()).isEqualTo("Original");
		assertThat(posts.findAll()).extracting(p -> p.getMessage())
			.containsExactlyInAnyOrder("Original", "New");
	}

	@Test
	void rejectsMalformedJsonWithoutSaving() throws Exception {
		mvc.perform(post("/post").contentType(MediaType.APPLICATION_JSON)
			.content("{\"message\":"))
			.andExpect(status().isBadRequest());
		assertThat(posts.count()).isZero();
	}

	@Test
	void rejectsMissingRequestBodyWithoutSaving() throws Exception {
		mvc.perform(post("/post").contentType(MediaType.APPLICATION_JSON))
			.andExpect(status().isBadRequest());
		assertThat(posts.count()).isZero();
	}

}
