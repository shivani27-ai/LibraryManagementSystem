package com.library.controller;

import com.library.model.Book;
import com.library.model.Student;
import com.library.model.IssuedBook;
import com.library.repository.BookRepository;
import com.library.repository.StudentRepository;

import jakarta.transaction.Transactional;

import com.library.repository.IssuedBookRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Date;
import java.util.List;
import java.util.Optional;

@Controller
public class LibraryController {

    @Autowired
    private BookRepository bookRepository;
    @Autowired
    private StudentRepository studentRepository;
    @Autowired
    private IssuedBookRepository issuedBookRepository;

    @GetMapping("/")
    public String home(Model model) {
        List<Book> books = bookRepository.findAll();
        model.addAttribute("books", books);
        return "index";
    }

    @GetMapping("/add-book")
    public String addBookForm() {
        return "add-book";
    }

    @PostMapping("/add-book")
    public String addBook(Book book) {
        bookRepository.save(book);
        return "redirect:/";
    }

    @GetMapping("/add-student")
    public String addStudentForm() {
        return "add-student";
    }

    @PostMapping("/add-student")
    public String addStudent(Student student) {
        studentRepository.save(student);
        return "redirect:/";
    }

    @GetMapping("/issue-book")
    public String issueBookForm(Model model) {
        List<Student> students = studentRepository.findAll();
        List<Book> books = bookRepository.findAll();
        model.addAttribute("students", students);
        model.addAttribute("books", books);
        return "issue-book";
    }

    @PostMapping("/issue-book")
    public String issueBook(@RequestParam Long studentId, @RequestParam Long bookId) {
        Student student = studentRepository.findById(studentId).orElse(null);
        Book book = bookRepository.findById(bookId).orElse(null);

        if (student != null && book != null && book.getQuantity() > 0) {
            IssuedBook issuedBook = new IssuedBook();
            issuedBook.setStudent(student);
            issuedBook.setBook(book);
            issuedBook.setIssueDate(new Date());
            issuedBook.setReturnDate(null);  // Set return date as null when issued

            issuedBookRepository.save(issuedBook);

            book.setQuantity(book.getQuantity() - 1);
            bookRepository.save(book);
        }
        return "redirect:/";
    }

    @GetMapping("/issued-books")
    public String viewIssuedBooks(Model model) {
        List<IssuedBook> issuedBooks = issuedBookRepository.findAll();
        model.addAttribute("issuedBooks", issuedBooks);
        return "issued-books";
    }

    @GetMapping("/students")
    public String viewStudents(Model model) {
        List<Student> students = studentRepository.findAll();
        model.addAttribute("students", students);
        return "students";
    }
    
 // LibraryController.java

 // Show the form to edit a book
 @GetMapping("/edit-book/{id}")
 public String editBook(@PathVariable("id") Long id, Model model) {
     Book book = bookRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Invalid book Id:" + id));
     model.addAttribute("book", book);
     return "edit-book";  // This is the page where users will edit the book details
 }

 // Update the book after form submission
 @PostMapping("/update-book")
 public String updateBook(@ModelAttribute Book book) {
     bookRepository.save(book); // Save the updated book to the database
     return "redirect:/"; // Redirect back to the home page (index.html) after updating the book
 }

// // Delete a book by ID
// @GetMapping("/delete-book/{id}")
// public String deleteBook(@PathVariable("id") Long id) {
//     bookRepository.deleteById(id); // Delete the book by its ID
//     return "redirect:/"; // Redirect back to the home page after deletion
// }
 
 @GetMapping("/delete-book/{id}")
 public String deleteBook(@PathVariable("id") int id, RedirectAttributes redirectAttributes) {
     Optional<Book> optionalBook = bookRepository.findById((long) id);

     if (optionalBook.isPresent()) {
         Book book = optionalBook.get();

         // Check if any issued record exists for this book
         boolean isIssued = issuedBookRepository.existsByBook(book);

         if (isIssued) {
             redirectAttributes.addFlashAttribute("error", "This book is issued and cannot be deleted.");
             return "redirect:/"; // Redirect to your books list or home
         }

         // If not issued, delete the book
         bookRepository.delete(book);
         redirectAttributes.addFlashAttribute("success", "Book deleted successfully.");
     } else {
         redirectAttributes.addFlashAttribute("error", "Book not found.");
     }

     return "redirect:/"; // Adjust path to where you list books
 }


// // Delete student by ID
// @GetMapping("/students/delete/{id}")
// public String deleteStudent(@PathVariable("id") Long id) {
//     studentRepository.deleteById(id);
//     return "redirect:/students";  // Redirect to the list of students after deletion
// }
 
 @GetMapping("/students/delete/{id}")
 @Transactional
 public String deleteStudent(@PathVariable("id") Long id, RedirectAttributes redirectAttributes) {
     Optional<Student> optionalStudent = studentRepository.findById(id);

     if (optionalStudent.isPresent()) {
         Student student = optionalStudent.get();

         // Check if this student has any issued books
         List<IssuedBook> issuedBooks = issuedBookRepository.findByStudent(student);
         if (!issuedBooks.isEmpty()) {
             redirectAttributes.addFlashAttribute("error", "Cannot delete student. They have issued books.");
             return "redirect:/students";
         }

         studentRepository.delete(student);
         redirectAttributes.addFlashAttribute("success", "Student deleted successfully.");
     } else {
         redirectAttributes.addFlashAttribute("error", "Student not found.");
     }

     return "redirect:/students";
 }

 

@GetMapping("/delete-issued-book/{id}")
public String deleteIssuedBook(@PathVariable("id") Long id, RedirectAttributes redirectAttributes) {
    try {
        // Step 1: Delete the issued book record
        issuedBookRepository.deleteById(id);

        redirectAttributes.addFlashAttribute("success", "Issued book record deleted successfully.");
    } catch (Exception e) {
        redirectAttributes.addFlashAttribute("error", "Error deleting issued book: " + e.getMessage());
    }
    return "redirect:/issued-books";  // Update this to your issued books list path
}

}
