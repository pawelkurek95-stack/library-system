INSERT INTO public.users (name, email, role, password_hash)
VALUES
    (
        'James Wilson',
        'james@example.com',
        'ADMIN',
        '$2a$12$LKMEVst9Eb3ok30BrnWxwO.JVAvGSDLdgLgo/5CVBbL2HGc4rlaDe'
    ),
    (
        'Anna Kowalska',
        'anna@example.com',
        'USER',
        '$2a$12$BWokD9fNYg/2ZrQWvdz.n.sr50DVI35oKwq.PoLca5z5SOwKRaMoO'
    ),
    (
        'Michael Brown',
        'michael@example.com',
        'USER',
        '$2a$12$JwmHerSfRNVWAm10/nJcKOw4/M/R0RCZX3Q3tAb990m0fAqpb1Are'
    ),
    (
        'Sophie Taylor',
        'sophie@example.com',
        'USER',
        '$2a$12$hKh8tdXqlbDD..806L6agOVZtTEwv/BrEyRx/XjMz.qBqAYsyoHHC'
    );
INSERT INTO public.books (title, author)
VALUES
    ('The Hobbit', 'J.R.R. Tolkien'),
    ('1984', 'George Orwell'),
    ('Dune', 'Frank Herbert'),
    ('Clean Code', 'Robert C. Martin'),
    ('Effective Java', 'Joshua Bloch'),
    ('The Pragmatic Programmer', 'Andrew Hunt and David Thomas'),
    ('Foundation', 'Isaac Asimov'),
    ('The Martian', 'Andy Weir'),
    ('Dracula', 'Bram Stoker'),
    ('The Time Machine', 'H.G. Wells');