package com.example.expensetracker.service;

import com.example.expensetracker.exception.ResourceNotFoundException;
import com.example.expensetracker.model.Expense;
import com.example.expensetracker.model.User;
import com.example.expensetracker.repository.ExpenseRepository;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.util.List;

@Service
public class ExpenseService {
    private final ExpenseRepository repo;
    public ExpenseService(ExpenseRepository repo) { this.repo = repo; }
    public Expense create(Expense expense) { return repo.save(expense); }
    public Expense update(Long id, Expense updated, User user) {
        Expense existing = repo.findById(id).orElseThrow(() -> new ResourceNotFoundException("Expense not found"));
        if (!existing.getUser().getId().equals(user.getId())) throw new IllegalArgumentException("Not allowed");
        existing.setTitle(updated.getTitle());
        existing.setDescription(updated.getDescription());
        existing.setAmount(updated.getAmount());
        existing.setCategory(updated.getCategory());
        existing.setDate(updated.getDate());
        return repo.save(existing);
    }
    public void delete(Long id, User user) {
        Expense existing = repo.findById(id).orElseThrow(() -> new ResourceNotFoundException("Expense not found"));
        if (!existing.getUser().getId().equals(user.getId())) throw new IllegalArgumentException("Not allowed");
        repo.delete(existing);
    }
    public List<Expense> findByUser(User user) { return repo.findByUser(user); }
    public List<Expense> findByUserAndDateRange(User user, LocalDate start, LocalDate end) { return repo.findByUserAndDateBetween(user, start, end); }
    public Expense getById(Long id) { return repo.findById(id).orElseThrow(() -> new ResourceNotFoundException("Expense not found")); }
}
