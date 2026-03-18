package com.erp.entity;

import com.redis.om.spring.metamodel.MetamodelField;
import com.redis.om.spring.metamodel.SearchFieldAccessor;
import com.redis.om.spring.metamodel.indexed.NumericField;
import com.redis.om.spring.metamodel.nonindexed.NonIndexedNumericField;
import com.redis.om.spring.metamodel.nonindexed.NonIndexedTextField;
import java.lang.Long;
import java.lang.NoSuchFieldException;
import java.lang.SecurityException;
import java.lang.String;
import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public final class Expense$ {
  public static Field ownerId;

  public static Field notes;

  public static Field exchangeRate;

  public static Field description;

  public static Field amount;

  public static Field expenseDate;

  public static Field category;

  public static Field id;

  public static Field createdAt;

  public static Field supplierId;

  public static Field ownerType;

  public static Field amountEGP;

  public static Field currency;

  public static NonIndexedNumericField<Expense, Long> OWNER_ID;

  public static NonIndexedTextField<Expense, String> NOTES;

  public static NonIndexedNumericField<Expense, BigDecimal> EXCHANGE_RATE;

  public static NonIndexedTextField<Expense, String> DESCRIPTION;

  public static NonIndexedNumericField<Expense, BigDecimal> AMOUNT;

  public static NonIndexedNumericField<Expense, LocalDate> EXPENSE_DATE;

  public static NonIndexedTextField<Expense, String> CATEGORY;

  public static NumericField<Expense, Long> ID;

  public static NonIndexedNumericField<Expense, LocalDateTime> CREATED_AT;

  public static NonIndexedNumericField<Expense, Long> SUPPLIER_ID;

  public static NonIndexedTextField<Expense, String> OWNER_TYPE;

  public static NonIndexedNumericField<Expense, BigDecimal> AMOUNT_EGP;

  public static NonIndexedTextField<Expense, String> CURRENCY;

  public static MetamodelField<Expense, String> _KEY;

  public static MetamodelField<Expense, Expense> _THIS;

  static {
    try {
      ownerId = com.redis.om.spring.util.ObjectUtils.getDeclaredFieldTransitively(Expense.class, "ownerId");
      notes = com.redis.om.spring.util.ObjectUtils.getDeclaredFieldTransitively(Expense.class, "notes");
      exchangeRate = com.redis.om.spring.util.ObjectUtils.getDeclaredFieldTransitively(Expense.class, "exchangeRate");
      description = com.redis.om.spring.util.ObjectUtils.getDeclaredFieldTransitively(Expense.class, "description");
      amount = com.redis.om.spring.util.ObjectUtils.getDeclaredFieldTransitively(Expense.class, "amount");
      expenseDate = com.redis.om.spring.util.ObjectUtils.getDeclaredFieldTransitively(Expense.class, "expenseDate");
      category = com.redis.om.spring.util.ObjectUtils.getDeclaredFieldTransitively(Expense.class, "category");
      id = com.redis.om.spring.util.ObjectUtils.getDeclaredFieldTransitively(Expense.class, "id");
      createdAt = com.redis.om.spring.util.ObjectUtils.getDeclaredFieldTransitively(Expense.class, "createdAt");
      supplierId = com.redis.om.spring.util.ObjectUtils.getDeclaredFieldTransitively(Expense.class, "supplierId");
      ownerType = com.redis.om.spring.util.ObjectUtils.getDeclaredFieldTransitively(Expense.class, "ownerType");
      amountEGP = com.redis.om.spring.util.ObjectUtils.getDeclaredFieldTransitively(Expense.class, "amountEGP");
      currency = com.redis.om.spring.util.ObjectUtils.getDeclaredFieldTransitively(Expense.class, "currency");
      OWNER_ID = new NonIndexedNumericField<Expense, Long>(new SearchFieldAccessor("ownerId", "$.ownerId", ownerId),false);
      NOTES = new NonIndexedTextField<Expense, String>(new SearchFieldAccessor("notes", "$.notes", notes),false);
      EXCHANGE_RATE = new NonIndexedNumericField<Expense, BigDecimal>(new SearchFieldAccessor("exchangeRate", "$.exchangeRate", exchangeRate),false);
      DESCRIPTION = new NonIndexedTextField<Expense, String>(new SearchFieldAccessor("description", "$.description", description),false);
      AMOUNT = new NonIndexedNumericField<Expense, BigDecimal>(new SearchFieldAccessor("amount", "$.amount", amount),false);
      EXPENSE_DATE = new NonIndexedNumericField<Expense, LocalDate>(new SearchFieldAccessor("expenseDate", "$.expenseDate", expenseDate),false);
      CATEGORY = new NonIndexedTextField<Expense, String>(new SearchFieldAccessor("category", "$.category", category),false);
      ID = new NumericField<Expense, Long>(new SearchFieldAccessor("id", "$.id", id),true);
      CREATED_AT = new NonIndexedNumericField<Expense, LocalDateTime>(new SearchFieldAccessor("createdAt", "$.createdAt", createdAt),false);
      SUPPLIER_ID = new NonIndexedNumericField<Expense, Long>(new SearchFieldAccessor("supplierId", "$.supplierId", supplierId),false);
      OWNER_TYPE = new NonIndexedTextField<Expense, String>(new SearchFieldAccessor("ownerType", "$.ownerType", ownerType),false);
      AMOUNT_EGP = new NonIndexedNumericField<Expense, BigDecimal>(new SearchFieldAccessor("amountEGP", "$.amountEGP", amountEGP),false);
      CURRENCY = new NonIndexedTextField<Expense, String>(new SearchFieldAccessor("currency", "$.currency", currency),false);
      _KEY = new MetamodelField<Expense, String>("__key", String.class, true);
      _THIS = new MetamodelField<Expense, Expense>("__this", Expense.class, true);
    } catch(NoSuchFieldException | SecurityException e) {
      System.err.println(e.getMessage());
    }
  }
}
