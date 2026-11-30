--
-- PostgreSQL database dump
--

\restrict 8c4ASZWqVgXqh7C9bIAmzVVgcy7TQRI1TfVGdqtgbSGUbHmeJBoIWbH92Z62Qtx

-- Dumped from database version 18.6
-- Dumped by pg_dump version 18.6

-- Started on 2026-11-29 21:47:35

SET statement_timeout = 0;
SET lock_timeout = 0;
SET idle_in_transaction_session_timeout = 0;
SET transaction_timeout = 0;
SET client_encoding = 'UTF8';
SET standard_conforming_strings = on;
SELECT pg_catalog.set_config('search_path', '', false);
SET check_function_bodies = false;
SET xmloption = content;
SET client_min_messages = warning;
SET row_security = off;

SET default_table_access_method = heap;

--
-- TOC entry 221 (class 1259 OID 16726)
-- Name: course; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.course (
    course_id integer NOT NULL,
    course_name character varying(100) NOT NULL,
    term character varying(50) NOT NULL,
    instructor_id integer NOT NULL
);


--
-- TOC entry 222 (class 1259 OID 16740)
-- Name: enrolled; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.enrolled (
    student_id integer NOT NULL,
    course_id integer NOT NULL,
    grade integer,
    CONSTRAINT enrolled_grade_check CHECK (((grade >= 0) AND (grade <= 100)))
);


--
-- TOC entry 220 (class 1259 OID 16715)
-- Name: instructor; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.instructor (
    instructor_id integer NOT NULL,
    first_name character varying(100) NOT NULL,
    last_name character varying(100) NOT NULL,
    email character varying(255) NOT NULL
);


--
-- TOC entry 219 (class 1259 OID 16704)
-- Name: student; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.student (
    student_id integer NOT NULL,
    first_name character varying(100) NOT NULL,
    last_name character varying(100) NOT NULL,
    email character varying(255) NOT NULL
);


--
-- TOC entry 5032 (class 0 OID 16726)
-- Dependencies: 221
-- Data for Name: course; Type: TABLE DATA; Schema: public; Owner: -
--

INSERT INTO public.course VALUES (1, 'Database Management', 'Fall 2026', 1);
INSERT INTO public.course VALUES (2, 'Data Structures and Algorithms', 'Fall 2026', 1);
INSERT INTO public.course VALUES (3, 'Calculus I', 'Fall 2026', 2);
INSERT INTO public.course VALUES (4, 'Calculus II', 'Fall 2026', 2);
INSERT INTO public.course VALUES (5, 'Operating Systems', 'Fall 2026', 3);
INSERT INTO public.course VALUES (6, 'Calculus III', 'Fall 2026', 4);
INSERT INTO public.course VALUES (7, 'Discrete Mathematical Structures', 'Fall 2026', 4);
INSERT INTO public.course VALUES (8, 'Probability and Statistics', 'Fall 2026', 5);


--
-- TOC entry 5033 (class 0 OID 16740)
-- Dependencies: 222
-- Data for Name: enrolled; Type: TABLE DATA; Schema: public; Owner: -
--

INSERT INTO public.enrolled VALUES (1, 1, 95);
INSERT INTO public.enrolled VALUES (1, 3, 88);
INSERT INTO public.enrolled VALUES (2, 1, 91);
INSERT INTO public.enrolled VALUES (2, 2, 86);
INSERT INTO public.enrolled VALUES (3, 3, 78);
INSERT INTO public.enrolled VALUES (4, 1, 97);
INSERT INTO public.enrolled VALUES (4, 5, 93);
INSERT INTO public.enrolled VALUES (5, 2, 82);
INSERT INTO public.enrolled VALUES (5, 6, 89);
INSERT INTO public.enrolled VALUES (6, 3, 94);
INSERT INTO public.enrolled VALUES (6, 7, 85);
INSERT INTO public.enrolled VALUES (7, 4, 76);
INSERT INTO public.enrolled VALUES (7, 8, 88);
INSERT INTO public.enrolled VALUES (8, 1, 90);
INSERT INTO public.enrolled VALUES (8, 5, 84);
INSERT INTO public.enrolled VALUES (9, 7, 92);
INSERT INTO public.enrolled VALUES (10, 6, 87);
INSERT INTO public.enrolled VALUES (10, 8, NULL);
INSERT INTO public.enrolled VALUES (1, 5, NULL);
INSERT INTO public.enrolled VALUES (9, 2, 89);


--
-- TOC entry 5031 (class 0 OID 16715)
-- Dependencies: 220
-- Data for Name: instructor; Type: TABLE DATA; Schema: public; Owner: -
--

INSERT INTO public.instructor VALUES (1, 'Halle', 'Freeman', 'hfreeman@asu.edu');
INSERT INTO public.instructor VALUES (2, 'Myrtle', 'Franklin', 'mfranklin@asu.edu');
INSERT INTO public.instructor VALUES (3, 'Lewis', 'Graves', 'lgraves@asu.edu');
INSERT INTO public.instructor VALUES (4, 'Nyah', 'Macdonald', 'nmacdonald@asu.edu');
INSERT INTO public.instructor VALUES (5, 'Tegan', 'Newton', 'tnewton@asu.edu');


--
-- TOC entry 5030 (class 0 OID 16704)
-- Dependencies: 219
-- Data for Name: student; Type: TABLE DATA; Schema: public; Owner: -
--

INSERT INTO public.student VALUES (1, 'Mina', 'Roberts', 'mroberts@asu.edu');
INSERT INTO public.student VALUES (2, 'Kaylee', 'Matthams', 'kmatthams@asu.edu');
INSERT INTO public.student VALUES (3, 'Lester', 'Wilson', 'lwilson@asu.edu');
INSERT INTO public.student VALUES (4, 'Shreya', 'Patel', 'spatel@asu.edu');
INSERT INTO public.student VALUES (5, 'Bonnie', 'Ali', 'bali@asu.edu');
INSERT INTO public.student VALUES (6, 'Carol', 'Daniel', 'cdaniel@asu.edu');
INSERT INTO public.student VALUES (7, 'Rayyan', 'Colon', 'rcolon@asu.edu');
INSERT INTO public.student VALUES (8, 'Selena', 'Cuevas', 'scuevas@asu.edu');
INSERT INTO public.student VALUES (9, 'Hollie', 'Preston', 'hpreston@asu.edu');
INSERT INTO public.student VALUES (10, 'Nikhil', 'Pineda', 'npineda@asu.edu');


--
-- TOC entry 4877 (class 2606 OID 16734)
-- Name: course course_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.course
    ADD CONSTRAINT course_pkey PRIMARY KEY (course_id);


--
-- TOC entry 4879 (class 2606 OID 16747)
-- Name: enrolled enrolled_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.enrolled
    ADD CONSTRAINT enrolled_pkey PRIMARY KEY (student_id, course_id);


--
-- TOC entry 4873 (class 2606 OID 16725)
-- Name: instructor instructor_email_key; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.instructor
    ADD CONSTRAINT instructor_email_key UNIQUE (email);


--
-- TOC entry 4875 (class 2606 OID 16723)
-- Name: instructor instructor_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.instructor
    ADD CONSTRAINT instructor_pkey PRIMARY KEY (instructor_id);


--
-- TOC entry 4869 (class 2606 OID 16714)
-- Name: student student_email_key; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.student
    ADD CONSTRAINT student_email_key UNIQUE (email);


--
-- TOC entry 4871 (class 2606 OID 16712)
-- Name: student student_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.student
    ADD CONSTRAINT student_pkey PRIMARY KEY (student_id);


--
-- TOC entry 4880 (class 2606 OID 16735)
-- Name: course course_instructor_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.course
    ADD CONSTRAINT course_instructor_id_fkey FOREIGN KEY (instructor_id) REFERENCES public.instructor(instructor_id);


--
-- TOC entry 4881 (class 2606 OID 16753)
-- Name: enrolled enrolled_course_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.enrolled
    ADD CONSTRAINT enrolled_course_id_fkey FOREIGN KEY (course_id) REFERENCES public.course(course_id);


--
-- TOC entry 4882 (class 2606 OID 16748)
-- Name: enrolled enrolled_student_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.enrolled
    ADD CONSTRAINT enrolled_student_id_fkey FOREIGN KEY (student_id) REFERENCES public.student(student_id);


-- Completed on 2026-11-29 21:47:35

--
-- PostgreSQL database dump complete
--

\unrestrict 8c4ASZWqVgXqh7C9bIAmzVVgcy7TQRI1TfVGdqtgbSGUbHmeJBoIWbH92Z62Qtx

