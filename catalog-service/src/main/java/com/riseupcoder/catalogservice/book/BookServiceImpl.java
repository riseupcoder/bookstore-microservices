package com.riseupcoder.catalogservice.book;

import com.riseupcoder.catalogservice.author.Author;
import com.riseupcoder.catalogservice.author.AuthorRepository;
import com.riseupcoder.catalogservice.category.Category;
import com.riseupcoder.catalogservice.category.CategoryRepository;
import com.riseupcoder.catalogservice.dto.request.CreateBookRequest;
import com.riseupcoder.catalogservice.dto.response.BookPageResponse;
import com.riseupcoder.catalogservice.dto.response.BookResponse;
import com.riseupcoder.catalogservice.mapper.BookMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
public class BookServiceImpl implements BookService {

    private static final int PAGE_SIZE = 20;

    private final BookRepository bookRepository;
    private final AuthorRepository authorRepository;
    private final CategoryRepository categoryRepository;
    private final BookMapper bookMapper;

    public BookServiceImpl(BookRepository bookRepository, AuthorRepository authorRepository, CategoryRepository categoryRepository, BookMapper bookMapper) {
        this.bookRepository = bookRepository;
        this.authorRepository = authorRepository;
        this.categoryRepository = categoryRepository;
        this.bookMapper = bookMapper;
    }

    @Override
    @Transactional
    public BookResponse createBook(CreateBookRequest request) {

        List<Author> foundAuthors = authorRepository.findAllById(request.authorIds());

        Set<Long> missingAuthors = new HashSet<>(request.authorIds());

        foundAuthors.forEach(author -> {
            missingAuthors.remove(author.getId());
        });

        if (!missingAuthors.isEmpty())
            throw new RuntimeException("The author does not exists " + missingAuthors);

        List<Category> foundCategories = categoryRepository.findAllById(request.categoryIds());

        Set<Long> missingCategories = new HashSet<>(request.categoryIds());

        foundCategories.forEach(category -> {
            missingCategories.remove(category.getId());
        });

        if (!missingCategories.isEmpty())
            throw new RuntimeException("The category doesn't exists " + missingCategories);

        Book book = bookMapper.toEntity(request);

        Set<Author> authors = new HashSet<>(foundAuthors);
        Set<Category> categories = new HashSet<>(foundCategories);

        book.setAuthors(authors);
        book.setCategories(categories);

        Book savedBook = bookRepository.save(book);

        return bookMapper.toDto(savedBook);
    }

    @Override
    @Transactional(readOnly = true)
    public BookResponse getBookById(Long bookId) {

        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new RuntimeException("Book not found: " + bookId));

        Collection<Long> bookIds = Collections.singleton(book.getId());

        bookRepository.findAllWithAuthorsByIdIn(bookIds);

        bookRepository.findAllWithCategoriesByIdIn(bookIds);

        return bookMapper.toDto(book);
    }

    @Override
    @Transactional(readOnly = true)
    public BookPageResponse getBooks(int page) {

        Pageable pageable = PageRequest.of(page, PAGE_SIZE);

        Page<Book> bookPage = bookRepository.findAll(pageable);

        List<Book> books = bookPage.getContent();

        List<Long> bookIds = books.stream().map(Book::getId).toList();

        if (!bookIds.isEmpty()) {
            bookRepository.findAllWithAuthorsByIdIn(bookIds);

            bookRepository.findAllWithCategoriesByIdIn(bookIds);
        }

        List<BookResponse> bookResponses = books.stream()
                .map(bookMapper::toDto)
                .toList();

        return BookPageResponse.builder()
                .contents(bookResponses)
                .page(bookPage.getNumber())
                .pageSize(bookPage.getSize())
                .totalElements(bookPage.getTotalElements())
                .totalPages(bookPage.getTotalPages())
                .isLastPage(bookPage.isLast())
                .build();
    }
}
