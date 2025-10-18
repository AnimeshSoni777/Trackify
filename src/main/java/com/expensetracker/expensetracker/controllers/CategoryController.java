package com.expensetracker.expensetracker.controllers;

import com.expensetracker.expensetracker.models.Category;
import com.expensetracker.expensetracker.services.CategoryService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.security.access.prepost.PreAuthorize;


@Controller
public class CategoryController {
    private final CategoryService categoryService;

    @Autowired
    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @GetMapping("/categories")
    public String getCategories(@RequestParam(defaultValue = "0") int page,
                                @RequestParam(defaultValue = "10") int size,
                                @RequestParam(required = false) String name,
                                Model model, HttpServletRequest request) {

        Pageable pageable = PageRequest.of(page, size);
        Page<Category> categories = categoryService.getCategories(name, pageable);
        model.addAttribute("requestURI", request.getRequestURI());
        model.addAttribute("categories", categories);
        return "categories";
    }

    @GetMapping("/categories/add")
    public String showCreateCategoryForm(Model model,HttpServletRequest request) {
        model.addAttribute("requestURI", request.getRequestURI());
        model.addAttribute("category", new Category());
        model.addAttribute("pageTitle", "Add New Category - Expense Tracker");
        return "create-new-category";
    }

    @PostMapping("/categories/add")
    public String saveTransaction(@Valid @ModelAttribute("category") Category category,
                                  BindingResult result,
                                  RedirectAttributes redirectAttributes, HttpServletRequest request,Model model) {
        if (result.hasErrors()) {
            System.out.println("Validation errors: " + result.getAllErrors());
            model.addAttribute("requestURI", request.getRequestURI());
            return "create-new-category";
        }
        categoryService.save(category);
        redirectAttributes.addFlashAttribute("successMessage", "Category added successfully!");
        return "redirect:/categories";
    }

    @GetMapping("/categories/edit/{id}")
    public String showCategoryEditForm(@PathVariable Long id, Model model, HttpServletRequest request) {
        Category category = categoryService.getCategoryById(id);
        System.out.println("Searching for category with ID: " + id);
        if (category != null) {
            model.addAttribute("requestURI", request.getRequestURI());
            model.addAttribute("category", category);
            model.addAttribute("pageTitle", "Edit Category - Expense Tracker");
            return "edit-category";
        } else {
            return "redirect:/categories";
        }
    }

    @PostMapping("/categories/edit/{id}")
    public String updateCategory(@PathVariable Long id,
                                 @Valid @ModelAttribute("category") Category category,
                                 BindingResult result,
                                 RedirectAttributes redirectAttributes,
                                 Model model, HttpServletRequest request) {
        if (result.hasErrors()) {
            model.addAttribute("requestURI", request.getRequestURI());
            return "edit-category";
        }

        category.setId(id);
        categoryService.save(category);

        redirectAttributes.addFlashAttribute("successMessage", "Category updated successfully!");
        return "redirect:/categories";
    }
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/category/delete/{id}")
    public String deleteCategory(@PathVariable("id") Long id,
                                 RedirectAttributes redirectAttributes) {
        categoryService.deleteById(id);
        redirectAttributes.addFlashAttribute("successMessage", "Category deleted successfully!");
        return "redirect:/categories";
    }


}