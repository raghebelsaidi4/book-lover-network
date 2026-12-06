
package com.ragheb.book.book;

import com.ragheb.book.file.FileUtils;
import com.ragheb.book.history.BookTransactionHistory;
import com.ragheb.book.user.User;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class BookMapperTest {

    private BookMapper bookMapper;

    @BeforeEach
    void setUp() {
        bookMapper = new BookMapper();
    }

    // ==========================================
    // toBook()
    // ==========================================

    @Test
    @DisplayName("Should map BookRequest to Book successfully")
    void shouldMapBookRequestToBookSuccessfully() {

        // Arrange
        BookRequest request = new BookRequest(
                1,
                "Clean Code",
                "Robert C. Martin",
                "9780132350884",
                "A handbook of agile software craftsmanship",
                true
        );

        // Act
        Book book = bookMapper.toBook(request);

        // Assert
        assertNotNull(book);
        assertEquals(request.id(), book.getId());
        assertEquals(request.title(), book.getTitle());
        assertEquals(request.authorName(), book.getAuthorName());
        assertEquals(request.isbn(), book.getIsbn());
        assertEquals(request.synopsis(), book.getSynopsis());

        assertFalse(book.isArchived());
        assertTrue(book.isShareable());
    }

    // ==========================================
    // toBookResponse()
    // ==========================================

    @Test
    @DisplayName("Should map Book to BookResponse successfully")
    void shouldMapBookToBookResponseSuccessfully() {

        // Arrange
        Integer bookId = 1;
        String title = "Clean Code";
        String authorName = "Robert C. Martin";
        String isbn = "9780132350884";
        String synopsis = "A handbook of agile software craftsmanship";
        String ownerName = "John Doe";
        String coverPath = "users/1/books/cover.png";
        double rate = 4.5;

        byte[] coverContent = {1, 2, 3, 4};

        Book book = mock(Book.class);
        User owner = mock(User.class);

        when(book.getId()).thenReturn(bookId);
        when(book.getTitle()).thenReturn(title);
        when(book.getAuthorName()).thenReturn(authorName);
        when(book.getIsbn()).thenReturn(isbn);
        when(book.getSynopsis()).thenReturn(synopsis);
        when(book.getRate()).thenReturn(rate);
        when(book.isArchived()).thenReturn(false);
        when(book.isShareable()).thenReturn(true);
        when(book.getOwner()).thenReturn(owner);
        when(owner.fullName()).thenReturn(ownerName);
        when(book.getBookCover()).thenReturn(coverPath);

        try (var fileUtilsMock = mockStatic(FileUtils.class)) {

            fileUtilsMock
                    .when(() -> FileUtils.readFileFromLocation(coverPath))
                    .thenReturn(coverContent);

            // Act
            BookResponse response = bookMapper.toBookResponse(book);

            // Assert
            assertNotNull(response);
            assertEquals(bookId, response.getId());
            assertEquals(title, response.getTitle());
            assertEquals(authorName, response.getAuthorName());
            assertEquals(isbn, response.getIsbn());
            assertEquals(synopsis, response.getSynopsis());
            assertEquals(rate, response.getRate(), 0.001);
            assertFalse(response.isArchived());
            assertTrue(response.isShareable());
            assertEquals(ownerName, response.getOwner());
            assertArrayEquals(coverContent, response.getCover());

            fileUtilsMock.verify(
                    () -> FileUtils.readFileFromLocation(coverPath)
            );
        }
    }

    // ==========================================
    // toBorrowedBookResponse()
    // ==========================================

//    @Test
//    @DisplayName("Should map BookTransactionHistory to BorrowedBookResponse successfully")
//    void shouldMapBookTransactionHistoryToBorrowedBookResponseSuccessfully() {
//
//        // Arrange
//        Integer bookId = 1;
//        String title = "Clean Code";
//        String authorName = "Robert C. Martin";
//        String isbn = "9780132350884";
//        double rate = 4.5;
//
//        Book book = mock(Book.class);
//        BookTransactionHistory history =
//                mock(BookTransactionHistory.class);
//
//        when(history.getBook()).thenReturn(book);
//
//        when(book.getId()).thenReturn(bookId);
//        when(book.getTitle()).thenReturn(title);
//        when(book.getAuthorName()).thenReturn(authorName);
//        when(book.getIsbn()).thenReturn(isbn);
//        when(book.getRate()).thenReturn(rate);
//
//        when(history.isReturned()).thenReturn(true);
//        when(history.isReturnApproved()).thenReturn(false);
//
//        // Act
//        BorrowedBookResponse response =
//                bookMapper.toBorrowedBookResponse(history);
//
//        // Assert
//        assertNotNull(response);
//        assertEquals(bookId, response.getId());
//        assertEquals(title, response.getTitle());
//        assertEquals(authorName, response.getAuthorName());
//        assertEquals(isbn, response.getIsbn());
//        assertEquals(rate, response.getRate(), 0.001);
//        assertTrue(response.isReturned());
//        assertFalse(response.isReturnApproved());
//    }
}
