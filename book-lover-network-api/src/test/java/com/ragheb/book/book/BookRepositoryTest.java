
package com.ragheb.book.book;

import com.ragheb.book.user.User;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
class BookRepositoryTest {

    @Autowired
    private BookRepository bookRepository;

    @Autowired
    private TestEntityManager entityManager;

    // ==========================================
    // findAllDisplayableBooks()
    // ==========================================

    @Test
    @DisplayName("Should return only displayable books belonging to other users")
    void shouldReturnOnlyDisplayableBooksSuccessfully() {

        // Arrange
        User owner = createUser("owner@test.com");
        User currentUser = createUser("current@test.com");
        User anotherOwner = createUser("another@test.com");

        Book shareableBook = createBook(
                "Clean Code",
                owner,
                false,
                true
        );

        Book archivedBook = createBook(
                "Clean Architecture",
                owner,
                true,
                true
        );

        Book notShareableBook = createBook(
                "Effective Java",
                owner,
                false,
                false
        );

        Book currentUserBook = createBook(
                "Java Programming",
                currentUser,
                false,
                true
        );

        Book anotherShareableBook = createBook(
                "Spring in Action",
                anotherOwner,
                false,
                true
        );

        entityManager.flush();
        entityManager.clear();

        Pageable pageable = PageRequest.of(
                0,
                10,
                Sort.by("createdDate").descending()
        );

        // Act
        Page<Book> result = bookRepository.findAllDisplayableBooks(
                pageable,
                currentUser.getId()
        );

        // Assert
        assertNotNull(result);

        assertEquals(2, result.getTotalElements());
        assertEquals(1, result.getTotalPages());

        List<Integer> resultIds = result.getContent()
                .stream()
                .map(Book::getId)
                .toList();

        assertTrue(resultIds.contains(shareableBook.getId()));
        assertTrue(resultIds.contains(anotherShareableBook.getId()));

        assertFalse(resultIds.contains(archivedBook.getId()));
        assertFalse(resultIds.contains(notShareableBook.getId()));
        assertFalse(resultIds.contains(currentUserBook.getId()));
    }

    @Test
    @DisplayName("Should return empty page when no displayable books exist")
    void shouldReturnEmptyPageWhenNoDisplayableBooksExist() {

        // Arrange
        User currentUser = createUser("current@test.com");

        User owner = createUser("owner@test.com");

        createBook(
                "Archived Book",
                owner,
                true,
                true
        );

        createBook(
                "Private Book",
                owner,
                false,
                false
        );

        createBook(
                "Current User Book",
                currentUser,
                false,
                true
        );

        entityManager.flush();
        entityManager.clear();

        Pageable pageable = PageRequest.of(0, 10);

        // Act
        Page<Book> result = bookRepository.findAllDisplayableBooks(
                pageable,
                currentUser.getId()
        );

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
        assertEquals(0, result.getTotalElements());
        assertEquals(0, result.getTotalPages());
    }

    @Test
    @DisplayName("Should apply pagination when retrieving displayable books")
    void shouldApplyPaginationSuccessfully() {

        // Arrange
        User currentUser = createUser("current@test.com");
        User owner = createUser("owner@test.com");

        createBook("Book One", owner, false, true);
        createBook("Book Two", owner, false, true);
        createBook("Book Three", owner, false, true);
        createBook("Book Four", owner, false, true);
        createBook("Book Five", owner, false, true);

        entityManager.flush();
        entityManager.clear();

        Pageable pageable = PageRequest.of(0, 2);

        // Act
        Page<Book> firstPage = bookRepository.findAllDisplayableBooks(
                pageable,
                currentUser.getId()
        );

        Page<Book> secondPage = bookRepository.findAllDisplayableBooks(
                PageRequest.of(1, 2),
                currentUser.getId()
        );

        // Assert
        assertEquals(2, firstPage.getContent().size());
        assertEquals(2, secondPage.getContent().size());

        assertEquals(5, firstPage.getTotalElements());
        assertEquals(3, firstPage.getTotalPages());

        assertTrue(firstPage.isFirst());
        assertFalse(firstPage.isLast());

        assertFalse(secondPage.isFirst());
        assertFalse(secondPage.isLast());
    }

    // ==========================================
    // Helper Methods
    // ==========================================

    private User createUser(String email) {

        User user = User.builder()
                .firstname("Test")
                .lastname("User")
                .email(email)
                .password("password")
                .accountLocked(false)
                .enabled(true)
                .build();

        return entityManager.persist(user);
    }

    private Book createBook(
            String title,
            User owner,
            boolean archived,
            boolean shareable
    ) {

        Book book = Book.builder()
                .title(title)
                .authorName("Test Author")
                .isbn("ISBN-" + title.replace(" ", "-"))
                .synopsis("Test synopsis for " + title)
                .archived(archived)
                .shareable(shareable)
                .owner(owner)
                .build();

        return entityManager.persist(book);
    }
}
