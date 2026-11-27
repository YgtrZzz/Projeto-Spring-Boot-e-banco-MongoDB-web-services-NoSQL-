package com.nelioalves.workshopmongo.services;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Date;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.nelioalves.workshopmongo.domain.Post;
import com.nelioalves.workshopmongo.domain.User;
import com.nelioalves.workshopmongo.dto.AuthorDTO;
import com.nelioalves.workshopmongo.repository.PostRepository;
import com.nelioalves.workshopmongo.services.exception.ObjectNotFoundException;

@ExtendWith(MockitoExtension.class)
class PostServiceTest {

	@Mock
	private PostRepository repo;

	@InjectMocks
	private PostService service;

	@Test
	void findByIdShouldReturnPostWhenExists() {
		AuthorDTO author = new AuthorDTO(new User("1", "Maria Brown", "maria@gmail.com"));
		Post post = new Post("p1", new Date(), "Partiu viagem", "Vou viajar para São Paulo.", author);
		when(repo.findById("p1")).thenReturn(Optional.of(post));

		Post result = service.findById("p1");

		assertThat(result.getTitle()).isEqualTo("Partiu viagem");
	}

	@Test
	void findByIdShouldThrowWhenPostDoesNotExist() {
		when(repo.findById("404")).thenReturn(Optional.empty());

		assertThatThrownBy(() -> service.findById("404"))
				.isInstanceOf(ObjectNotFoundException.class)
				.hasMessage("Objeto não encontrado");
	}

	@Test
	void findByTitleShouldDelegateToSearchTitleQuery() {
		Post post = new Post("p2", new Date(), "Bom dia", "Acordei feliz hoje!", null);
		when(repo.searchTitle("bom dia")).thenReturn(List.of(post));

		List<Post> result = service.findByTitle("bom dia");

		assertThat(result).containsExactly(post);
		verify(repo).searchTitle("bom dia");
	}

	@Test
	void fullSearchShouldAdd24HoursToMaxDate() {
		Date minDate = new Date(1_521_504_000_000L);
		Date maxDate = new Date(1_521_676_800_000L);
		long expectedMaxMillis = maxDate.getTime() + 24L * 60 * 60 * 1000;

		when(repo.fullSearch(eq("aproveite"), eq(minDate), eq(new Date(expectedMaxMillis))))
				.thenReturn(List.of());

		service.fullSearch("aproveite", minDate, maxDate);

		ArgumentCaptor<Date> maxCaptor = ArgumentCaptor.forClass(Date.class);
		verify(repo).fullSearch(eq("aproveite"), eq(minDate), maxCaptor.capture());
		assertThat(maxCaptor.getValue().getTime()).isEqualTo(expectedMaxMillis);
	}
}
