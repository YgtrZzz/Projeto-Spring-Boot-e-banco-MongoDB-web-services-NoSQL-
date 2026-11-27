package com.nelioalves.workshopmongo.services;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.nelioalves.workshopmongo.domain.User;
import com.nelioalves.workshopmongo.dto.UserDTO;
import com.nelioalves.workshopmongo.repository.UserRepository;
import com.nelioalves.workshopmongo.services.exception.ObjectNotFoundException;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

	@Mock
	private UserRepository repo;

	@InjectMocks
	private UserService service;

	@Test
	void findAllShouldReturnListOfUsers() {
		User maria = new User("1", "Maria Brown", "maria@gmail.com");
		when(repo.findAll()).thenReturn(List.of(maria));

		List<User> result = service.findAll();

		assertThat(result).containsExactly(maria);
	}

	@Test
	void findByIdShouldReturnUserWhenExists() {
		User maria = new User("1", "Maria Brown", "maria@gmail.com");
		when(repo.findById("1")).thenReturn(Optional.of(maria));

		User result = service.findById("1");

		assertThat(result.getName()).isEqualTo("Maria Brown");
	}

	@Test
	void findByIdShouldThrowObjectNotFoundExceptionWhenMissing() {
		when(repo.findById("999")).thenReturn(Optional.empty());

		assertThatThrownBy(() -> service.findById("999"))
				.isInstanceOf(ObjectNotFoundException.class)
				.hasMessage("Objeto não encontrado");
	}

	@Test
	void insertShouldPersistNewUser() {
		User input = new User(null, "Ana Silva", "ana@gmail.com");
		User saved = new User("10", "Ana Silva", "ana@gmail.com");
		when(repo.insert(input)).thenReturn(saved);

		User result = service.insert(input);

		assertThat(result.getId()).isEqualTo("10");
		verify(repo).insert(input);
	}

	@Test
	void deleteShouldValidateExistenceAndDeleteById() {
		User maria = new User("1", "Maria Brown", "maria@gmail.com");
		when(repo.findById("1")).thenReturn(Optional.of(maria));

		service.delete("1");

		verify(repo).deleteById("1");
	}

	@Test
	void deleteShouldThrowWithoutDeletingWhenIdNotFound() {
		when(repo.findById("999")).thenReturn(Optional.empty());

		assertThatThrownBy(() -> service.delete("999"))
				.isInstanceOf(ObjectNotFoundException.class);
		verify(repo, never()).deleteById(any());
	}

	@Test
	void updateShouldCopyNameAndEmailAndSave() {
		User existing = new User("1", "Maria Brown", "maria@gmail.com");
		User incoming = new User("1", "Maria Nova", "nova@gmail.com");
		when(repo.findById("1")).thenReturn(Optional.of(existing));
		when(repo.save(existing)).thenReturn(existing);

		User updated = service.update(incoming);

		assertThat(updated.getName()).isEqualTo("Maria Nova");
		assertThat(updated.getEmail()).isEqualTo("nova@gmail.com");
		verify(repo).save(existing);
	}

	@Test
	void fromDtoShouldConvertFieldsCorrectly() {
		UserDTO dto = new UserDTO(new User("1", "Bob Grey", "bob@gmail.com"));

		User entity = service.fromDTO(dto);

		assertThat(entity.getId()).isEqualTo("1");
		assertThat(entity.getName()).isEqualTo("Bob Grey");
		assertThat(entity.getEmail()).isEqualTo("bob@gmail.com");
	}
}
