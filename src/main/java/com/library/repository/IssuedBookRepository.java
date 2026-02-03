package com.library.repository;

import com.library.model.Book;
import com.library.model.IssuedBook;
import com.library.model.Student;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface IssuedBookRepository extends JpaRepository<IssuedBook, Long> {

	void deleteByBook(Book book);
	boolean existsByBook(Book book);
	List<IssuedBook> findByStudent(Student student);

}
