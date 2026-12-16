CREATE TYPE public.book_status AS ENUM (
    'AVAILABLE',
    'BORROWED'
);

CREATE TABLE public.users (
                              id SERIAL PRIMARY KEY,
                              name VARCHAR(255) NOT NULL,
                              email VARCHAR(255) NOT NULL,
                              password_hash VARCHAR(255) NOT NULL,
                              role VARCHAR(20) NOT NULL DEFAULT 'USER',

                              CONSTRAINT users_role_check
                                  CHECK (role IN ('USER', 'ADMIN')),

                              CONSTRAINT users_email_unique
                                  UNIQUE (email),

                              CONSTRAINT users_email_normalized_check
                                  CHECK (email = LOWER(TRIM(email)))
);

CREATE TABLE public.books (
                              id SERIAL PRIMARY KEY,
                              title VARCHAR(255) NOT NULL,
                              author VARCHAR(255) NOT NULL,
                              status public.book_status NOT NULL DEFAULT 'AVAILABLE',
                              user_id INTEGER,
                              version BIGINT NOT NULL DEFAULT 0,


                              CONSTRAINT books_user_id_fkey
                                  FOREIGN KEY (user_id)
                                      REFERENCES public.users(id)
);