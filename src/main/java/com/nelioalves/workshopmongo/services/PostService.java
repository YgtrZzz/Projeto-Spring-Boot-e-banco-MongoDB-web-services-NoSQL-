package com.nelioalves.workshopmongo.services;

import java.util.Date;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.nelioalves.workshopmongo.domain.Post;
import com.nelioalves.workshopmongo.repository.PostRepository;
import com.nelioalves.workshopmongo.services.exception.ObjectNotFoundException;

@Service
public class PostService {

	private static final long MILLIS_IN_DAY = 24L * 60 * 60 * 1000;

	private final PostRepository repo;

	public PostService(PostRepository repo) {
		this.repo = repo;
	}

	public Post findById(String id) {
		Optional<Post> obj = repo.findById(id);
		return obj.orElseThrow(() -> new ObjectNotFoundException("Objeto não encontrado"));
	}

	public List<Post> findByTitle(String text) {
		return repo.searchTitle(text);
	}

	public List<Post> fullSearch(String text, Date minDate, Date maxDate) {
		Date endOfMaxDay = new Date(maxDate.getTime() + MILLIS_IN_DAY);
		return repo.fullSearch(text, minDate, endOfMaxDay);
	}
}
