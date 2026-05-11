package it.unicas.spring.owasp.dto;

/**
 * DTO (Data Transfer Object) for book loan requests.
 */
public class LoanRequest {
    
    private Long bookId;

    public LoanRequest() {}

    public LoanRequest(Long bookId) {
        this.bookId = bookId;
    }

    public Long getBookId() {
        return bookId;
    }

    public void setBookId(Long bookId) {
        this.bookId = bookId;
    }
}

