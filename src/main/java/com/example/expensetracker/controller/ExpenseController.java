package com.example.expensetracker.controller;

import com.example.expensetracker.dto.ExpenseDTO;
import com.example.expensetracker.model.Category;
import com.example.expensetracker.model.Expense;
import com.example.expensetracker.model.User;
import com.example.expensetracker.service.ExpenseService;
import com.example.expensetracker.service.UserService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/expenses")
public class ExpenseController {
    private final ExpenseService expenseService;
    private final UserService userService;
    public ExpenseController(ExpenseService expenseService, UserService userService) { this.expenseService = expenseService; this.userService = userService; }

    @PostMapping
    public ResponseEntity<?> createExpense(@RequestBody ExpenseDTO dto, Authentication authentication) {
        User user = (User) authentication.getPrincipal();
        Expense e = toEntity(dto);
        e.setUser(user);
        Expense saved = expenseService.create(e);
        return ResponseEntity.ok(toDto(saved));
    }

    @GetMapping
    public ResponseEntity<?> listExpenses(Authentication authentication) {
        User user = (User) authentication.getPrincipal();
        List<Expense> list = expenseService.findByUser(user);
        List<ExpenseDTO> dtos = list.stream().map(this::toDto).collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getExpense(@PathVariable Long id, Authentication authentication) {
        Expense e = expenseService.getById(id);
        User user = (User) authentication.getPrincipal();
        if (!e.getUser().getId().equals(user.getId())) return ResponseEntity.status(403).body("Forbidden");
        return ResponseEntity.ok(toDto(e));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateExpense(@PathVariable Long id, @RequestBody ExpenseDTO dto, Authentication authentication) {
        User user = (User) authentication.getPrincipal();
        Expense updated = toEntity(dto);
        Expense res = expenseService.update(id, updated, user);
        return ResponseEntity.ok(toDto(res));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteExpense(@PathVariable Long id, Authentication authentication) {
        User user = (User) authentication.getPrincipal();
        expenseService.delete(id, user);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/range")
    public ResponseEntity<?> getInRange(
            Authentication authentication,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate start,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate end) {
        User user = (User) authentication.getPrincipal();
        List<Expense> list = expenseService.findByUserAndDateRange(user, start, end);
        return ResponseEntity.ok(list.stream().map(this::toDto).collect(Collectors.toList()));
    }

    private Expense toEntity(ExpenseDTO dto) {
        Expense e = new Expense();
        e.setTitle(dto.getTitle());
        e.setDescription(dto.getDescription());
        e.setAmount(dto.getAmount() == null ? BigDecimal.ZERO : dto.getAmount());
        e.setDate(dto.getDate() == null ? LocalDate.now() : dto.getDate());
        if (dto.getCategory() != null) {
            try { e.setCategory(Category.valueOf(dto.getCategory().toUpperCase())); } catch (Exception ex) { e.setCategory(Category.OTHER); }
        } else e.setCategory(Category.OTHER);
        return e;
    }

    private ExpenseDTO toDto(Expense e) {
        ExpenseDTO d = new ExpenseDTO();
        d.setId(e.getId());
        d.setTitle(e.getTitle());
        d.setDescription(e.getDescription());
        d.setAmount(e.getAmount());
        d.setCategory(e.getCategory() == null ? "OTHER" : e.getCategory().name());
        d.setDate(e.getDate());
        return d;
    }
}
