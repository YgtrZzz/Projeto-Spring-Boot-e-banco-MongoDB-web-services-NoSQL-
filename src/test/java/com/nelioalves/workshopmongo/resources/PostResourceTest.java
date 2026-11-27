package com.nelioalves.workshopmongo.resources;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Date;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.nelioalves.workshopmongo.domain.Post;
import com.nelioalves.workshopmongo.domain.User;
import com.nelioalves.workshopmongo.dto.AuthorDTO;
import com.nelioalves.workshopmongo.services.PostService;
import com.nelioalves.workshopmongo.services.exception.ObjectNotFoundException;

@WebMvcTest(PostResource.class)
class PostResourceTest {

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private PostService service;

	@Test
	void findByIdShouldReturnPost() throws Exception {
		AuthorDTO author = new AuthorDTO(new User("1001", "Maria Brown", "maria@gmail.com"));
		Post post = new Post("5001", new Date(), "Bom dia", "Acordei feliz hoje!", author);
		when(service.findById("5001")).thenReturn(post);

		mockMvc.perform(get("/posts/5001"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.title").value("Bom dia"))
				.andExpect(jsonPath("$.author.name").value("Maria Brown"));
	}

	@Test
	void findByIdShouldReturn404WhenMissing() throws Exception {
		when(service.findById("999")).thenThrow(new ObjectNotFoundException("Objeto não encontrado"));

		mockMvc.perform(get("/posts/999"))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.status").value(404))
				.andExpect(jsonPath("$.path").value("/posts/999"));
	}

	@Test
	void titleSearchShouldDecodeParamAndReturnMatchingPosts() throws Exception {
		Post post = new Post("5010", new Date(), "Bom dia", "Acordei feliz hoje!", null);
		when(service.findByTitle("bom dia")).thenReturn(List.of(post));

		mockMvc.perform(get("/posts/titlesearch").param("text", "bom%20dia"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$", hasSize(1)))
				.andExpect(jsonPath("$[0].title").value("Bom dia"));

		verify(service).findByTitle("bom dia");
	}

	@Test
	void fullSearchShouldDecodeParamConvertDatesAndReturnPosts() throws Exception {
		Post post = new Post("5001", new Date(), "Partiu viagem", "Vou viajar para São Paulo.", null);
		when(service.fullSearch(eq("aproveite"), any(Date.class), any(Date.class)))
				.thenReturn(List.of(post));

		mockMvc.perform(get("/posts/fullsearch")
						.param("text", "aproveite")
						.param("minDate", "2018-03-20")
						.param("maxDate", "2018-03-22"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$", hasSize(1)))
				.andExpect(jsonPath("$[0].id").value("5001"));

		verify(service).fullSearch(eq("aproveite"), any(Date.class), any(Date.class));
	}
}
