package com.library.model;



import java.util.Date;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

@Entity
public class IssuedBook {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "student_id")
    private Student student;

    @ManyToOne
    @JoinColumn(name = "book_id")
    private Book book;

    private Date issueDate;
    @Override
	public String toString() {
		return "IssuedBook [id=" + id + ", student=" + student + ", book=" + book + ", issueDate=" + issueDate
				+ ", returnDate=" + returnDate + "]";
	}
	public IssuedBook() {
		super();
		// TODO Auto-generated constructor stub
	}
	public IssuedBook(Long id, Student student, Book book, Date issueDate, Date returnDate) {
		super();
		this.id = id;
		this.student = student;
		this.book = book;
		this.issueDate = issueDate;
		this.returnDate = returnDate;
	}
	public Long getId() {
		return id;
	}
	public void setId(Long id) {
		this.id = id;
	}
	public Student getStudent() {
		return student;
	}
	public void setStudent(Student student) {
		this.student = student;
	}
	public Book getBook() {
		return book;
	}
	public void setBook(Book book) {
		this.book = book;
	}
	public Date getIssueDate() {
		return issueDate;
	}
	public void setIssueDate(Date issueDate) {
		this.issueDate = issueDate;
	}
	public Date getReturnDate() {
		return returnDate;
	}
	public void setReturnDate(Date returnDate) {
		this.returnDate = returnDate;
	}
	private Date returnDate;

    // Getters and Setters
}
