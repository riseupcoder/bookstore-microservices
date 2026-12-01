-- =====================================================
-- AUTHORS
-- =====================================================

INSERT INTO authors (id, name, bio, photo_url)
VALUES (1, 'Robert C. Martin',
        'Software engineer and author known for Clean Code.',
        'https://example.com/authors/robert-martin.jpg'),

       (2, 'Martin Fowler',
        'Software developer and author known for his work on software architecture and refactoring.',
        'https://example.com/authors/martin-fowler.jpg'),

       (3, 'Andrew Hunt',
        'Software developer and co-author of The Pragmatic Programmer.',
        'https://example.com/authors/andrew-hunt.jpg'),

       (4, 'David Thomas',
        'Software developer and co-author of The Pragmatic Programmer.',
        'https://example.com/authors/david-thomas.jpg') ON CONFLICT (id) DO NOTHING;


-- =====================================================
-- CATEGORIES
-- =====================================================

INSERT INTO categories (id, name, description)
VALUES (1, 'Programming',
        'Books about programming languages and software development.'),

       (2, 'Software Engineering',
        'Books about software design, architecture and engineering practices.'),

       (3, 'Database',
        'Books about database systems, SQL and data modelling.'),

       (4, 'Fiction',
        'Fictional literature and storytelling.') ON CONFLICT (id) DO NOTHING;


-- =====================================================
-- BOOKS
-- =====================================================

INSERT INTO books (isbn, title, description, image_url, price)
VALUES ('9780132350884',
        'Clean Code',
        'A handbook of agile software craftsmanship.',
        'https://example.com/books/clean-code.jpg',
        42.99),

       ('9780134757599',
        'Refactoring',
        'Improving the design of existing code through refactoring techniques.',
        'https://example.com/books/refactoring.jpg',
        49.99),

       ('9780135957059',
        'The Pragmatic Programmer',
        'Your journey to mastery in software development.',
        'https://example.com/books/pragmatic-programmer.jpg',
        45.99),

       ('9780321193681',
        'UML Distilled',
        'A brief guide to the standard object modeling language.',
        'https://example.com/books/uml-distilled.jpg',
        39.99) ON CONFLICT (isbn) DO NOTHING;


-- =====================================================
-- BOOK AUTHORS (MANY-TO-MANY)
-- =====================================================

INSERT INTO book_authors (book_id, author_id)
SELECT b.id, mapping.author_id
FROM (VALUES ('9780132350884', 1),
             ('9780134757599', 2),
             ('9780135957059', 3),
             ('9780135957059', 4),
             ('9780321193681', 2)) AS mapping(isbn, author_id)
         JOIN books b ON b.isbn = mapping.isbn ON CONFLICT DO NOTHING;


-- =====================================================
-- BOOK CATEGORIES (MANY-TO-MANY)
-- =====================================================

INSERT INTO book_categories (book_id, category_id)
SELECT b.id, mapping.category_id
FROM (VALUES ('9780132350884', 1),
             ('9780132350884', 2),

             ('9780134757599', 2),

             ('9780135957059', 1),
             ('9780135957059', 2),

             ('9780321193681', 2)) AS mapping(isbn, category_id)
         JOIN books b ON b.isbn = mapping.isbn ON CONFLICT DO NOTHING;

-- =====================================================
-- SYNCHRONIZE IDENTITY SEQUENCES
-- =====================================================

SELECT setval(
               pg_get_serial_sequence('authors', 'id'),
               COALESCE((SELECT MAX(id) FROM authors), 1),
               EXISTS (SELECT 1 FROM authors)
       );

SELECT setval(
               pg_get_serial_sequence('categories', 'id'),
               COALESCE((SELECT MAX(id) FROM categories), 1),
               EXISTS (SELECT 1 FROM categories)
       );