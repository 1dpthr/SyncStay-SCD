package com.mycompany.pbl.repository;

import com.mycompany.pbl.Student;

import java.util.List;
import java.util.Optional;

/** Repository layer — student persistence (file-based, no database). */
public interface StudentRepository {
    List<Student> findAll();
    void saveAll(List<Student> students);
    Optional<Student> findById(String studentId);
    Optional<Student> findByEmail(String email);
}
