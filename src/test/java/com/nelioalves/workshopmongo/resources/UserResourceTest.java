package com.nelioalves.workshopmongo.resources;

import static org.hamcrest.Matchers.endsWith;
import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Date;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.nelioalves.workshopmongo.domain.Post;
import com.nelioalves.workshopmongo.domain.User;
import com.nelioalves.workshopmongo.dto.AuthorDTO;
import com.nelioalves.workshopmongo.dto.CommentDTO;
import com.nelioalves.workshopmongo.services.UserService;
import com.nelioalves.workshopmongo.services.exception.ObjectNotFoundException;

@WebMvcTest(UserResource.class)
class UserResourceTest {

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private UserService service;

	@Test
	void findAllShouldReturnListOfUserDtos() throws Exception {
		User maria = new User("1001", "Maria Brown", "maria@gmail.com");
		User alex = new User("1002", "Alex Green", "alex@gmail.com");
		when(service.findAll()).thenReturn(List.of(maria, alex));

		mockMvc.perform(get("/users"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$", hasSize(2)))
				.andExpect(jsonPath("$[0].id").value("1001"))
				.andExpect(jsonPath("$[0].name").value("Maria Brown"))
				.andExpect(jsonPath("$[0].posts").doesNotExist());
	}

	@Test
	void findByIdShouldReturnUserDto() throws Exception {
		User maria = new User("1001", "Maria Brown", "maria@gmail.com");
		when(service.findById("1001")).thenReturn(maria);

		mockMvc.perform(get("/users/1001"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.email").value("maria@gmail.com"));
	}

	@Test
	void findByIdShouldReturn404StandardErrorWhenNotFound() throws Exception {
		when(service.findById("999")).thenThrow(new ObjectNotFoundException("Objeto não encontrado"));

		mockMvc.perform(get("/users/999"))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.status").value(404))
				.andExpect(jsonPath("$.error").value("Não encontrado"))
				.andExpect(jsonPath("$.message").value("Objeto não encontrado"))
				.andExpect(jsonPath("$.path").value("/users/999"));
	}

	@Test
	void insertShouldReturn201WithLocationHeader() throws Exception {
		User converted = new User(null, "Ana Silva", "ana@gmail.com");
		User saved = new User("2001", "Ana Silva", "ana@gmail.com");
		when(service.fromDTO(any())).thenReturn(converted);
		when(service.insert(converted)).thenReturn(saved);

		mockMvc.perform(post("/users")
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"name\":\"Ana Silva\",\"email\":\"ana@gmail.com\"}"))
				.andExpect(status().isCreated())
				.andExpect(header().string("Location", endsWith("/users/2001")));
	}

	@Test
	void updateShouldReturn204NoContent() throws Exception {
		User converted = new User(null, "Maria Nova", "maria.nova@gmail.com");
		when(service.fromDTO(any())).thenReturn(converted);
		when(service.update(converted)).thenReturn(converted);

		mockMvc.perform(put("/users/1001")
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"name\":\"Maria Nova\",\"email\":\"maria.nova@gmail.com\"}"))
				.andExpect(status().isNoContent());

		verify(service).update(converted);
	}

	@Test
	void deleteShouldReturn204NoContent() throws Exception {
		mockMvc.perform(delete("/users/1001"))
				.andExpect(status().isNoContent());

		verify(service).delete("1001");
	}

	@Test
	void findPostsShouldReturnUserPostsWithEmbeddedAuthorAndComments() throws Exception {
		User maria = new User("1001", "Maria Brown", "maria@gmail.com");
		User alex = new User("1013", "Alex Green", "alex@gmail.com");
		Post post = new Post("5001", new Date(), "Partiu viagem", "Vou viajar para São Paulo.", new AuthorDTO(maria));
		post.getComments().add(new CommentDTO("Boa viagem mano!", new Date(), new AuthorDTO(alex)));
		maria.getPosts().add(post);

		when(service.findById("1001")).thenReturn(maria);

		mockMvc.perform(get("/users/1001/posts"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$", hasSize(1)))
				.andExpect(jsonPath("$[0].title").value("Partiu viagem"))
				.andExpect(jsonPath("$[0].author.name").value("Maria Brown"))
				.andExpect(jsonPath("$[0].comments[0].text").value("Boa viagem mano!"))
				.andExpect(jsonPath("$[0].comments[0].author.name").value("Alex Green"));
	}
}
