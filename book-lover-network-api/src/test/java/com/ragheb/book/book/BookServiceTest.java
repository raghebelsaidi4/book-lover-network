package com.ragheb.book.book;

import com.ragheb.book.exception.OperationNotPermittedException;
import com.ragheb.book.file.FileStorageService;
import com.ragheb.book.history.BookTransactionHistory;
import com.ragheb.book.history.BookTransactionHistoryRepository;
import com.ragheb.book.user.User;

import jakarta.persistence.EntityNotFoundException;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.core.Authentication;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BookServiceTest {

    @Mock
    private BookMapper bookMapper;

    @Mock
    private BookRepository bookRepository;

    @Mock
    private BookTransactionHistoryRepository
            bookTransactionHistoryRepository;

    @Mock
    private FileStorageService fileStorageService;

    @InjectMocks
    private BookService bookService;


    // ==========================================
    // SAVE BOOK TESTS
    // ==========================================

    @Test
    @DisplayName("Should save book successfully")
    void shouldSaveBookSuccessfully() {

        // Given
        BookRequest request = new BookRequest(
                null,
                "Clean Code",
                "Robert C. Martin",
                "9780132350884",
                "A book about clean coding",
                true
        );

        User user = mock(User.class);

        Authentication authentication =
                mock(Authentication.class);

        Book book = mock(Book.class);

        Book savedBook = mock(Book.class);

        when(authentication.getPrincipal())
                .thenReturn(user);

        when(bookMapper.toBook(request))
                .thenReturn(book);

        when(bookRepository.save(book))
                .thenReturn(savedBook);

        when(savedBook.getId())
                .thenReturn(10);

        // When
        Integer result = bookService.save(
                request,
                authentication
        );

        // Then
        assertEquals(10, result);

        verify(authentication).getPrincipal();
        verify(bookMapper).toBook(request);
        verify(book).setOwner(user);
        verify(bookRepository).save(book);
        verify(savedBook).getId();
    }


    // ==========================================
    // FIND BOOK BY ID TESTS
    // ==========================================

    @Test
    @DisplayName("Should return book response when book exists")
    void shouldReturnBookResponseWhenBookExists() {

        // Given
        Integer bookId = 1;

        Book book = mock(Book.class);

        BookResponse expectedResponse =
                mock(BookResponse.class);

        when(bookRepository.findById(bookId))
                .thenReturn(Optional.of(book));

        when(bookMapper.toBookResponse(book))
                .thenReturn(expectedResponse);

        // When
        BookResponse actualResponse =
                bookService.findById(bookId);

        // Then
        assertSame(expectedResponse, actualResponse);

        verify(bookRepository).findById(bookId);

        verify(bookMapper).toBookResponse(book);
    }


    // ==========================================
    // FIND ALL DISPLAYABLE BOOKS TESTS
    // ==========================================

    @Test
    @DisplayName("Should return all displayable books successfully")
    void shouldReturnAllDisplayableBooksSuccessfully() {

        // Given
        int page = 0;
        int size = 2;
        Integer userId = 5;

        User user = mock(User.class);
        Authentication authentication = mock(Authentication.class);

        Book book1 = mock(Book.class);
        Book book2 = mock(Book.class);

        BookResponse response1 = mock(BookResponse.class);
        BookResponse response2 = mock(BookResponse.class);

        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by("createdDate").descending()
        );

        PageImpl<Book> booksPage = new PageImpl<>(
                List.of(book1, book2),
                pageable,
                2
        );

        when(authentication.getPrincipal())
                .thenReturn(user);

        when(user.getId())
                .thenReturn(userId);

        when(bookRepository.findAllDisplayableBooks(
                any(Pageable.class),
                eq(userId)
        )).thenReturn(booksPage);

        when(bookMapper.toBookResponse(book1))
                .thenReturn(response1);

        when(bookMapper.toBookResponse(book2))
                .thenReturn(response2);

        // When
        var result = bookService.findAllBooks(
                page,
                size,
                authentication
        );

        // Then
        assertNotNull(result);

        // Verify authentication
        verify(authentication).getPrincipal();

        verify(user).getId();

        // Verify repository
        ArgumentCaptor<Pageable> pageableCaptor =
                ArgumentCaptor.forClass(Pageable.class);

        verify(bookRepository).findAllDisplayableBooks(
                pageableCaptor.capture(),
                eq(userId)
        );

        Pageable capturedPageable = pageableCaptor.getValue();

        assertEquals(page, capturedPageable.getPageNumber());

        assertEquals(size, capturedPageable.getPageSize());

        assertEquals(
                Sort.Direction.DESC,
                capturedPageable.getSort()
                        .getOrderFor("createdDate")
                        .getDirection()
        );

        // Verify mapper
        verify(bookMapper).toBookResponse(book1);

        verify(bookMapper).toBookResponse(book2);
    }


    // ==========================================
    // FIND ALL BOOKS BY OWNER TESTS
    // ==========================================

    @Test
    @DisplayName("Should return owner's books successfully")
    void shouldReturnOwnerBooksSuccessfully() {

        // Given
        int page = 0;
        int size = 5;
        Integer userId = 10;

        User user = mock(User.class);

        Authentication authentication =
                mock(Authentication.class);

        Book book1 = mock(Book.class);
        Book book2 = mock(Book.class);

        BookResponse response1 = mock(BookResponse.class);
        BookResponse response2 = mock(BookResponse.class);

        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by("createdDate").descending()
        );

        PageImpl<Book> booksPage = new PageImpl<>(
                List.of(book1, book2),
                pageable,
                2
        );

        when(authentication.getPrincipal())
                .thenReturn(user);

        when(user.getId())
                .thenReturn(userId);

        when(bookRepository.findAll(
                any(Specification.class),
                eq(pageable)
        )).thenReturn(booksPage);

        when(bookMapper.toBookResponse(book1))
                .thenReturn(response1);

        when(bookMapper.toBookResponse(book2))
                .thenReturn(response2);


        // When
        var result = bookService.findAllBooksByOwner(
                page,
                size,
                authentication
        );


        // Then
        assertNotNull(result);

        // Verify authentication
        verify(authentication).getPrincipal();

        verify(user).getId();

        // Verify repository
        verify(bookRepository).findAll(
                any(Specification.class),
                eq(pageable)
        );

        // Verify mapper
        verify(bookMapper).toBookResponse(book1);

        verify(bookMapper).toBookResponse(book2);
    }


    @Test
    @DisplayName("Should return empty page when owner has no books")
    void shouldReturnEmptyPageWhenOwnerHasNoBooks() {

        // Given
        int page = 0;
        int size = 5;
        Integer userId = 10;

        User user = mock(User.class);

        Authentication authentication =
                mock(Authentication.class);

        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by("createdDate").descending()
        );

        PageImpl<Book> emptyPage = new PageImpl<>(
                List.of(),
                pageable,
                0
        );

        when(authentication.getPrincipal())
                .thenReturn(user);

        when(user.getId())
                .thenReturn(userId);

        when(bookRepository.findAll(
                any(Specification.class),
                eq(pageable)
        )).thenReturn(emptyPage);


        // When
        var result = bookService.findAllBooksByOwner(
                page,
                size,
                authentication
        );


        // Then
        assertNotNull(result);

        verify(bookRepository).findAll(
                any(Specification.class),
                eq(pageable)
        );

        verifyNoInteractions(bookMapper);
    }


    @Test
    @DisplayName("Should return empty page when no books are available")
    void shouldReturnEmptyPageWhenNoBooksAreAvailable() {

        // Given
        int page = 0;
        int size = 5;
        Integer userId = 5;

        User user = mock(User.class);
        Authentication authentication = mock(Authentication.class);

        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by("createdDate").descending()
        );

        PageImpl<Book> emptyPage = new PageImpl<>(
                List.of(),
                pageable,
                0
        );

        when(authentication.getPrincipal())
                .thenReturn(user);

        when(user.getId())
                .thenReturn(userId);

        when(bookRepository.findAllDisplayableBooks(
                any(Pageable.class),
                eq(userId)
        )).thenReturn(emptyPage);

        // When
        var result = bookService.findAllBooks(
                page,
                size,
                authentication
        );

        // Then
        assertNotNull(result);

        verify(bookRepository).findAllDisplayableBooks(
                any(Pageable.class),
                eq(userId)
        );

        // No books means mapper should not be called
        verifyNoInteractions(bookMapper);
    }


    @Test
    @DisplayName("Should throw EntityNotFoundException when book does not exist")
    void shouldThrowExceptionWhenBookDoesNotExist() {
        // Arrange
        Integer bookId = 100;

        when(bookRepository.findById(bookId))
                .thenReturn(Optional.empty());

        // Act
        EntityNotFoundException exception = assertThrows(
                EntityNotFoundException.class,
                () -> bookService.findById(bookId)
        );

        // Assert
        assertEquals(
                "No book found with ID:: " + bookId,
                exception.getMessage()
        );

        verify(bookRepository).findById(bookId);
        verifyNoInteractions(bookMapper);
    }


    @Test
    @DisplayName("Should update book shareable status successfully")
    void shouldUpdateShareableStatusSuccessfully() {
        // Arrange
        Integer bookId = 1;
        Integer userId = 10;

        User user = mock(User.class);
        User owner = mock(User.class);
        Authentication authentication = mock(Authentication.class);
        Book book = mock(Book.class);

        when(bookRepository.findById(bookId))
                .thenReturn(Optional.of(book));

        when(authentication.getPrincipal())
                .thenReturn(user);

        when(user.getId()).thenReturn(userId);
        when(book.getOwner()).thenReturn(owner);
        when(owner.getId()).thenReturn(userId);

        when(book.isShareable()).thenReturn(false);

        // Act
        Integer result = bookService.updateShareableStatus(
                bookId, authentication
        );

        // Assert
        assertEquals(bookId, result);

        verify(bookRepository).findById(bookId);
        verify(book).setShareable(true);
        verify(bookRepository).save(book);
    }


    @Test
    @DisplayName("Should disable book sharing when currently shareable")
    void shouldDisableBookSharingSuccessfully() {
        // Arrange
        Integer bookId = 1;
        Integer userId = 10;

        User user = mock(User.class);
        User owner = mock(User.class);
        Authentication authentication = mock(Authentication.class);
        Book book = mock(Book.class);

        when(bookRepository.findById(bookId))
                .thenReturn(Optional.of(book));

        when(authentication.getPrincipal())
                .thenReturn(user);

        when(user.getId()).thenReturn(userId);
        when(book.getOwner()).thenReturn(owner);
        when(owner.getId()).thenReturn(userId);

        when(book.isShareable()).thenReturn(true);

        // Act
        Integer result = bookService.updateShareableStatus(
                bookId, authentication
        );

        // Assert
        assertEquals(bookId, result);

        verify(book).setShareable(false);
        verify(bookRepository).save(book);
    }

    @Test
    @DisplayName("Should throw exception when user tries to update another user's book")
    void shouldThrowExceptionWhenUserDoesNotOwnBook() {
        // Arrange
        Integer bookId = 1;
        Integer currentUserId = 10;
        Integer ownerId = 20;

        User user = mock(User.class);
        User owner = mock(User.class);
        Authentication authentication = mock(Authentication.class);
        Book book = mock(Book.class);

        when(bookRepository.findById(bookId))
                .thenReturn(Optional.of(book));

        when(authentication.getPrincipal())
                .thenReturn(user);

        when(user.getId()).thenReturn(currentUserId);
        when(book.getOwner()).thenReturn(owner);
        when(owner.getId()).thenReturn(ownerId);

        // Act & Assert
        assertThrows(
                OperationNotPermittedException.class,
                () -> bookService.updateShareableStatus(
                        bookId, authentication
                )
        );

        verify(bookRepository).findById(bookId);

        verify(bookRepository, never()).save(any(Book.class));
        verify(book, never()).setShareable(anyBoolean());
    }


    @Test
    @DisplayName("Should throw exception when book does not exist for shareable update")
    void shouldThrowExceptionWhenBookDoesNotExistForShareableUpdate() {
        // Arrange
        Integer bookId = 100;

        when(bookRepository.findById(bookId))
                .thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(
                EntityNotFoundException.class,
                () -> bookService.updateShareableStatus(
                        bookId, mock(Authentication.class)
                )
        );

        verify(bookRepository).findById(bookId);
        verify(bookRepository, never()).save(any(Book.class));
    }

    @Test
    @DisplayName("Should archive book successfully")
    void shouldArchiveBookSuccessfully() {
        // Arrange
        Integer bookId = 1;
        Integer userId = 10;

        User user = mock(User.class);
        User owner = mock(User.class);
        Authentication authentication = mock(Authentication.class);
        Book book = mock(Book.class);

        when(bookRepository.findById(bookId))
                .thenReturn(Optional.of(book));

        when(authentication.getPrincipal())
                .thenReturn(user);

        when(user.getId()).thenReturn(userId);
        when(book.getOwner()).thenReturn(owner);
        when(owner.getId()).thenReturn(userId);

        when(book.isArchived()).thenReturn(false);

        // Act
        Integer result = bookService.updateArchivedStatus(
                bookId, authentication
        );

        // Assert
        assertEquals(bookId, result);

        verify(bookRepository).findById(bookId);
        verify(book).setArchived(true);
        verify(bookRepository).save(book);
    }


    @Test
    @DisplayName("Should throw exception when user tries to archive another user's book")
    void shouldThrowExceptionWhenUserDoesNotOwnBookForArchiveUpdate() {
        // Arrange
        Integer bookId = 1;
        Integer currentUserId = 10;
        Integer ownerId = 20;

        User user = mock(User.class);
        User owner = mock(User.class);
        Authentication authentication = mock(Authentication.class);
        Book book = mock(Book.class);

        when(bookRepository.findById(bookId))
                .thenReturn(Optional.of(book));

        when(authentication.getPrincipal())
                .thenReturn(user);

        when(user.getId()).thenReturn(currentUserId);
        when(book.getOwner()).thenReturn(owner);
        when(owner.getId()).thenReturn(ownerId);

        // Act & Assert
        assertThrows(
                OperationNotPermittedException.class,
                () -> bookService.updateArchivedStatus(
                        bookId, authentication
                )
        );

        verify(bookRepository).findById(bookId);

        verify(bookRepository, never()).save(any(Book.class));
        verify(book, never()).setArchived(anyBoolean());
    }


    @Test
    @DisplayName("Should unarchive book successfully")
    void shouldUnarchiveBookSuccessfully() {
        // Arrange
        Integer bookId = 1;
        Integer userId = 10;

        User user = mock(User.class);
        User owner = mock(User.class);
        Authentication authentication = mock(Authentication.class);
        Book book = mock(Book.class);

        when(bookRepository.findById(bookId))
                .thenReturn(Optional.of(book));

        when(authentication.getPrincipal()).thenReturn(user);
        when(user.getId()).thenReturn(userId);
        when(book.getOwner()).thenReturn(owner);
        when(owner.getId()).thenReturn(userId);
        when(book.isArchived()).thenReturn(true);

        // Act
        Integer result = bookService.updateArchivedStatus(
                bookId, authentication
        );

        // Assert
        assertEquals(bookId, result);

        verify(book).setArchived(false);
        verify(bookRepository).save(book);
    }


    @Test
    @DisplayName("Should throw exception when book does not exist for archive update")
    void shouldThrowExceptionWhenBookDoesNotExistForArchiveUpdate() {
        // Arrange
        Integer bookId = 100;

        when(bookRepository.findById(bookId))
                .thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(
                EntityNotFoundException.class,
                () -> bookService.updateArchivedStatus(
                        bookId, mock(Authentication.class)
                )
        );

        verify(bookRepository).findById(bookId);
        verify(bookRepository, never()).save(any(Book.class));
    }


    @Test
    @DisplayName("Should borrow book successfully")
    void shouldBorrowBookSuccessfully() {
        // Arrange
        Integer bookId = 1;
        Integer userId = 10;
        Integer transactionId = 100;

        User user = mock(User.class);
        User owner = mock(User.class);
        Authentication authentication = mock(Authentication.class);
        Book book = mock(Book.class);

        BookTransactionHistory savedHistory =
                mock(BookTransactionHistory.class);

        when(bookRepository.findById(bookId))
                .thenReturn(Optional.of(book));

        when(book.isArchived()).thenReturn(false);
        when(book.isShareable()).thenReturn(true);

        when(authentication.getPrincipal()).thenReturn(user);
        when(user.getId()).thenReturn(userId);

        when(book.getOwner()).thenReturn(owner);
        when(owner.getId()).thenReturn(20);

        when(bookTransactionHistoryRepository
                .isAlreadyBorrowedByUser(bookId, userId))
                .thenReturn(false);

        when(bookTransactionHistoryRepository
                .isAlreadyBorrowed(bookId))
                .thenReturn(false);

        when(bookTransactionHistoryRepository
                .save(any(BookTransactionHistory.class)))
                .thenReturn(savedHistory);

        when(savedHistory.getId()).thenReturn(transactionId);

        // Act
        Integer result = bookService.borrowBook(bookId, authentication);

        // Assert
        assertEquals(transactionId, result);

        ArgumentCaptor<BookTransactionHistory> captor =
                ArgumentCaptor.forClass(BookTransactionHistory.class);

        verify(bookTransactionHistoryRepository).save(captor.capture());

        BookTransactionHistory capturedHistory = captor.getValue();

        assertEquals(user, capturedHistory.getUser());
        assertEquals(book, capturedHistory.getBook());
        assertFalse(capturedHistory.isReturned());
        assertFalse(capturedHistory.isReturnApproved());

        verify(bookTransactionHistoryRepository)
                .isAlreadyBorrowedByUser(bookId, userId);

        verify(bookTransactionHistoryRepository)
                .isAlreadyBorrowed(bookId);
    }

    @Test
    @DisplayName("Should return borrowed book successfully")
    void shouldReturnBorrowedBookSuccessfully() {
        // Arrange
        Integer bookId = 1;
        Integer userId = 10;
        Integer transactionId = 100;

        User user = mock(User.class);
        User owner = mock(User.class);
        Authentication authentication = mock(Authentication.class);
        Book book = mock(Book.class);

        BookTransactionHistory history =
                mock(BookTransactionHistory.class);

        when(bookRepository.findById(bookId))
                .thenReturn(Optional.of(book));

        when(book.isArchived()).thenReturn(false);
        when(book.isShareable()).thenReturn(true);

        when(authentication.getPrincipal()).thenReturn(user);
        when(user.getId()).thenReturn(userId);

        when(book.getOwner()).thenReturn(owner);
        when(owner.getId()).thenReturn(20);

        when(bookTransactionHistoryRepository
                .findByBookIdAndUserId(bookId, userId))
                .thenReturn(Optional.of(history));

        when(bookTransactionHistoryRepository
                .save(history))
                .thenReturn(history);

        when(history.getId()).thenReturn(transactionId);

        // Act
        Integer result = bookService.returnBorrowedBook(
                bookId, authentication
        );

        // Assert
        assertEquals(transactionId, result);

        verify(bookTransactionHistoryRepository)
                .findByBookIdAndUserId(bookId, userId);

        verify(history).setReturned(true);

        verify(bookTransactionHistoryRepository).save(history);
    }


    @Test
    @DisplayName("Should approve borrowed book return successfully")
    void shouldApproveBorrowedBookReturnSuccessfully() {
        // Arrange
        Integer bookId = 1;
        Integer ownerId = 20;
        Integer transactionId = 100;

        User owner = mock(User.class);
        Authentication authentication = mock(Authentication.class);
        Book book = mock(Book.class);

        BookTransactionHistory history =
                mock(BookTransactionHistory.class);

        when(bookRepository.findById(bookId))
                .thenReturn(Optional.of(book));

        when(book.isArchived()).thenReturn(false);
        when(book.isShareable()).thenReturn(true);

        when(authentication.getPrincipal()).thenReturn(owner);
        when(owner.getId()).thenReturn(ownerId);

        when(book.getOwner()).thenReturn(owner);
        when(book.getOwner().getId()).thenReturn(ownerId);

        when(bookTransactionHistoryRepository
                .findByBookIdAndOwnerId(bookId, ownerId))
                .thenReturn(Optional.of(history));

        when(bookTransactionHistoryRepository.save(history))
                .thenReturn(history);

        when(history.getId()).thenReturn(transactionId);

        // Act
        Integer result = bookService.approveReturnBorrowedBook(
                bookId, authentication
        );

        // Assert
        assertEquals(transactionId, result);

        verify(bookTransactionHistoryRepository)
                .findByBookIdAndOwnerId(bookId, ownerId);

        verify(history).setReturnApproved(true);

        verify(bookTransactionHistoryRepository).save(history);
    }

}

