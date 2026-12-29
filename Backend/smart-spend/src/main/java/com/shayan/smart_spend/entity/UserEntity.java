package com.shayan.smart_spend.entity;

import com.shayan.smart_spend.common.BaseAuditEntity;
import com.shayan.smart_spend.entity.enumarated.CurrencyCode;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.util.List;

@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class UserEntity extends BaseAuditEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private String password;

    /**
     * Currency amounts are shown in. Display only; stored amounts are not converted.
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 3)
    @Builder.Default
    private CurrencyCode currency = CurrencyCode.PKR;

    @OneToMany(mappedBy = "user")
    private List<ExpenseEntity> expenses;

    @OneToMany(mappedBy = "user")
    private List<IncomeEntity> incomes;

    @OneToMany(mappedBy = "user")
    private List<BudgetEntity> budgets;

    @OneToMany(mappedBy = "user")
    private List<SavingGoalEntity> savingGoals;
}