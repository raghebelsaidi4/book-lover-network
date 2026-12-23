package com.ragheb.book.feedback;

import com.ragheb.book.common.PageResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("feedbacks")
@Tag(name = "Feedback")
@Validated
public class FeedbackController {

    private final FeedbackService service;

    @PostMapping
    public ResponseEntity<Integer> saveFeedback(@Valid @RequestBody FeedbackRequest request, Authentication connectedUser) {
        return ResponseEntity.ok(service.save(request, connectedUser));
    }

    @GetMapping("/book/{book-id}")
    public ResponseEntity<PageResponse<FeedbackResponse>> findAllFeedbacksByBook(
            @PathVariable("book-id") Integer bookId,
            @RequestParam(name = "page", defaultValue = "0")
            @Min(value = 0, message = "Page must be greater than or equal to zero") int page,
            @RequestParam(name = "size", defaultValue = "10")
            @Min(value = 1, message = "Size must be greater than zero")
            @Max(value = 50, message = "Size cannot exceed 50") int size,
            Authentication connectedUser
    ) {
        return ResponseEntity.ok(
                service.findAllFeedbacksByBook(bookId, page, size, connectedUser)
        );
    }
}
