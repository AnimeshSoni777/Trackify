package com.expensetracker.expensetracker.services;

import com.expensetracker.expensetracker.models.Transaction;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.temporal.TemporalAdjusters;
import java.util.HashMap;
import java.util.Map;

@Service
public class TransactionService {

    private final TransactionRepository transactionRepository;

    public TransactionService(TransactionRepository transactionRepository) {
        this.transactionRepository = transactionRepository;
    }

    public Page<Transaction> findTransactions(String description, BigDecimal amount, String amountFilter,
                                              LocalDate startDate, LocalDate endDate, Pageable pageable) {
        return transactionRepository.findFilteredTransactions(description, amount, amountFilter, startDate, endDate, pageable);
    }

    public Transaction getTransactionById(Long id) {
        return transactionRepository.findById(id).orElse(null);
    }

    public Map<String, Double> getTotalExpenses() {
        Map<String, Double> totalExpenses = new HashMap<>();

        LocalDate currentDate = LocalDate.now();

        LocalDate firstDayOfMonth = currentDate.with(TemporalAdjusters.firstDayOfMonth());
        double monthlyExpense = transactionRepository.sumExpensesBetweenDates(firstDayOfMonth, currentDate);
        totalExpenses.put("monthly", monthlyExpense);

        LocalDate startOfWeek = currentDate.with(java.time.DayOfWeek.MONDAY);
        double weeklyExpense = transactionRepository.sumExpensesBetweenDates(startOfWeek, currentDate);
        totalExpenses.put("weekly", weeklyExpense);

        LocalDate firstDayOfYear = currentDate.with(TemporalAdjusters.firstDayOfYear());
        double yearlyExpense = transactionRepository.sumExpensesBetweenDates(firstDayOfYear, currentDate);
        totalExpenses.put("yearly", yearlyExpense);

        return totalExpenses;
    }


    public Map<String, Double> getTotalIncomes() {
        Map<String, Double> totalIncomes = new HashMap<>();

        LocalDate currentDate = LocalDate.now();

        LocalDate firstDayOfMonth = currentDate.with(TemporalAdjusters.firstDayOfMonth());
        double monthlyIncome = transactionRepository.sumIncomesBetweenDates(firstDayOfMonth, currentDate);
        totalIncomes.put("monthly", monthlyIncome);


        LocalDate startOfWeek = currentDate.with(DayOfWeek.MONDAY);
        double weeklyIncome = transactionRepository.sumIncomesBetweenDates(startOfWeek, currentDate);
        totalIncomes.put("weekly", weeklyIncome);

        LocalDate firstDayOfYear = currentDate.with(TemporalAdjusters.firstDayOfYear());
        double yearlyIncome = transactionRepository.sumIncomesBetweenDates(firstDayOfYear, currentDate);
        totalIncomes.put("yearly", yearlyIncome);

        return totalIncomes;
    }


    public Map<String, Double> getTotalTransactions() {
        Map<String, Double> totalIncomes = new HashMap<>();

        LocalDate currentDate = LocalDate.now();

        LocalDate firstDayOfMonth = currentDate.with(TemporalAdjusters.firstDayOfMonth());
        double monthlyIncome = transactionRepository.countTransactionsBetweenDates(firstDayOfMonth, currentDate);
        totalIncomes.put("monthly", monthlyIncome);

        LocalDate startOfWeek = currentDate.with(DayOfWeek.MONDAY);
        double weeklyIncome = transactionRepository.countTransactionsBetweenDates(startOfWeek, currentDate);
        totalIncomes.put("weekly", weeklyIncome);

        LocalDate firstDayOfYear = currentDate.with(TemporalAdjusters.firstDayOfYear());
        double yearlyIncome = transactionRepository.countTransactionsBetweenDates(firstDayOfYear, currentDate);
        totalIncomes.put("yearly", yearlyIncome);

        return totalIncomes;
    }


    public Map<String, Double> getTotalIncomesByMonth() {
        Map<String, Double> totalIncomesByMonth = new HashMap<>();

        LocalDate currentDate = LocalDate.now();
        int currentYear = currentDate.getYear();

        for (int month = 1; month <= 12; month++) {
            YearMonth yearMonth = YearMonth.of(currentYear, month);
            LocalDate firstDayOfMonth = yearMonth.atDay(1); // First day of the month
            LocalDate lastDayOfMonth = yearMonth.atEndOfMonth(); // Last day of the month

            Double totalIncome = transactionRepository.countIncomesBetweenDates(firstDayOfMonth, lastDayOfMonth);

            totalIncomesByMonth.put(yearMonth.getMonth().name(), totalIncome != null ? totalIncome : 0.0);
        }

        return totalIncomesByMonth;
    }

    public Map<String, Double> getTotalExpensesByMonth() {
        Map<String, Double> totalExpensesByMonth = new HashMap<>();

        LocalDate currentDate = LocalDate.now();
        int currentYear = currentDate.getYear();

        for (int month = 1; month <= 12; month++) {
            YearMonth yearMonth = YearMonth.of(currentYear, month);
            LocalDate firstDayOfMonth = yearMonth.atDay(1); // First day of the month
            LocalDate lastDayOfMonth = yearMonth.atEndOfMonth(); // Last day of the month

            Double totalExpense = transactionRepository.countExpensesBetweenDates(firstDayOfMonth, lastDayOfMonth);

            totalExpensesByMonth.put(yearMonth.getMonth().name(), totalExpense != null ? totalExpense : 0.0);
        }

        return totalExpensesByMonth;
    }

    public Map<String, Integer> getTotalTransactionsByMonth() {
        Map<String, Integer> totalTransactionsByMonth = new HashMap<>();

        LocalDate currentDate = LocalDate.now();
        int currentYear = currentDate.getYear();

        for (int month = 1; month <= 12; month++) {
            YearMonth yearMonth = YearMonth.of(currentYear, month);
            LocalDate firstDayOfMonth = yearMonth.atDay(1);
            LocalDate lastDayOfMonth = yearMonth.atEndOfMonth();

            int totalTransactions = transactionRepository.countTransactionsMonth(firstDayOfMonth, lastDayOfMonth);
            totalTransactionsByMonth.put(yearMonth.getMonth().name(), totalTransactions);
        }

        return totalTransactionsByMonth;
    }
    public void deleteTransaction(Long id) {
        transactionRepository.deleteById(id);
    }


}
