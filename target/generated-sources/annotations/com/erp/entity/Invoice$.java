package com.erp.entity;

import com.redis.om.spring.metamodel.MetamodelField;
import com.redis.om.spring.metamodel.SearchFieldAccessor;
import com.redis.om.spring.metamodel.indexed.NumericField;
import com.redis.om.spring.metamodel.nonindexed.NonIndexedNumericField;
import com.redis.om.spring.metamodel.nonindexed.NonIndexedTagField;
import com.redis.om.spring.metamodel.nonindexed.NonIndexedTextField;
import java.lang.Long;
import java.lang.NoSuchFieldException;
import java.lang.SecurityException;
import java.lang.String;
import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public final class Invoice$ {
  public static Field customerId;

  public static Field toId;

  public static Field id;

  public static Field fromName;

  public static Field notes;

  public static Field items;

  public static Field toType;

  public static Field invoiceDate;

  public static Field totalAmount;

  public static Field fromId;

  public static Field type;

  public static Field toName;

  public static Field supplierName;

  public static Field paidAmount;

  public static Field totalDiscount;

  public static Field updatedAt;

  public static Field currency;

  public static Field totalAmountEGP;

  public static Field createdAt;

  public static Field customerName;

  public static Field paymentMethod;

  public static Field fromType;

  public static Field supplierId;

  public static Field invoiceNumber;

  public static Field exchangeRateToEGP;

  public static NonIndexedNumericField<Invoice, Long> CUSTOMER_ID;

  public static NonIndexedNumericField<Invoice, Long> TO_ID;

  public static NumericField<Invoice, Long> ID;

  public static NonIndexedTextField<Invoice, String> FROM_NAME;

  public static NonIndexedTextField<Invoice, String> NOTES;

  public static NonIndexedTagField<Invoice, List<InvoiceItem>> ITEMS;

  public static NonIndexedTextField<Invoice, String> TO_TYPE;

  public static NonIndexedNumericField<Invoice, LocalDate> INVOICE_DATE;

  public static NonIndexedNumericField<Invoice, BigDecimal> TOTAL_AMOUNT;

  public static NonIndexedNumericField<Invoice, Long> FROM_ID;

  public static NonIndexedTextField<Invoice, String> TYPE;

  public static NonIndexedTextField<Invoice, String> TO_NAME;

  public static NonIndexedTextField<Invoice, String> SUPPLIER_NAME;

  public static NonIndexedNumericField<Invoice, BigDecimal> PAID_AMOUNT;

  public static NonIndexedNumericField<Invoice, BigDecimal> TOTAL_DISCOUNT;

  public static NonIndexedNumericField<Invoice, LocalDateTime> UPDATED_AT;

  public static NonIndexedTextField<Invoice, String> CURRENCY;

  public static NonIndexedNumericField<Invoice, BigDecimal> TOTAL_AMOUNT_EGP;

  public static NonIndexedNumericField<Invoice, LocalDateTime> CREATED_AT;

  public static NonIndexedTextField<Invoice, String> CUSTOMER_NAME;

  public static NonIndexedTextField<Invoice, String> PAYMENT_METHOD;

  public static NonIndexedTextField<Invoice, String> FROM_TYPE;

  public static NonIndexedNumericField<Invoice, Long> SUPPLIER_ID;

  public static NonIndexedTextField<Invoice, String> INVOICE_NUMBER;

  public static NonIndexedNumericField<Invoice, BigDecimal> EXCHANGE_RATE_TO_EGP;

  public static MetamodelField<Invoice, String> _KEY;

  public static MetamodelField<Invoice, Invoice> _THIS;

  static {
    try {
      customerId = com.redis.om.spring.util.ObjectUtils.getDeclaredFieldTransitively(Invoice.class, "customerId");
      toId = com.redis.om.spring.util.ObjectUtils.getDeclaredFieldTransitively(Invoice.class, "toId");
      id = com.redis.om.spring.util.ObjectUtils.getDeclaredFieldTransitively(Invoice.class, "id");
      fromName = com.redis.om.spring.util.ObjectUtils.getDeclaredFieldTransitively(Invoice.class, "fromName");
      notes = com.redis.om.spring.util.ObjectUtils.getDeclaredFieldTransitively(Invoice.class, "notes");
      items = com.redis.om.spring.util.ObjectUtils.getDeclaredFieldTransitively(Invoice.class, "items");
      toType = com.redis.om.spring.util.ObjectUtils.getDeclaredFieldTransitively(Invoice.class, "toType");
      invoiceDate = com.redis.om.spring.util.ObjectUtils.getDeclaredFieldTransitively(Invoice.class, "invoiceDate");
      totalAmount = com.redis.om.spring.util.ObjectUtils.getDeclaredFieldTransitively(Invoice.class, "totalAmount");
      fromId = com.redis.om.spring.util.ObjectUtils.getDeclaredFieldTransitively(Invoice.class, "fromId");
      type = com.redis.om.spring.util.ObjectUtils.getDeclaredFieldTransitively(Invoice.class, "type");
      toName = com.redis.om.spring.util.ObjectUtils.getDeclaredFieldTransitively(Invoice.class, "toName");
      supplierName = com.redis.om.spring.util.ObjectUtils.getDeclaredFieldTransitively(Invoice.class, "supplierName");
      paidAmount = com.redis.om.spring.util.ObjectUtils.getDeclaredFieldTransitively(Invoice.class, "paidAmount");
      totalDiscount = com.redis.om.spring.util.ObjectUtils.getDeclaredFieldTransitively(Invoice.class, "totalDiscount");
      updatedAt = com.redis.om.spring.util.ObjectUtils.getDeclaredFieldTransitively(Invoice.class, "updatedAt");
      currency = com.redis.om.spring.util.ObjectUtils.getDeclaredFieldTransitively(Invoice.class, "currency");
      totalAmountEGP = com.redis.om.spring.util.ObjectUtils.getDeclaredFieldTransitively(Invoice.class, "totalAmountEGP");
      createdAt = com.redis.om.spring.util.ObjectUtils.getDeclaredFieldTransitively(Invoice.class, "createdAt");
      customerName = com.redis.om.spring.util.ObjectUtils.getDeclaredFieldTransitively(Invoice.class, "customerName");
      paymentMethod = com.redis.om.spring.util.ObjectUtils.getDeclaredFieldTransitively(Invoice.class, "paymentMethod");
      fromType = com.redis.om.spring.util.ObjectUtils.getDeclaredFieldTransitively(Invoice.class, "fromType");
      supplierId = com.redis.om.spring.util.ObjectUtils.getDeclaredFieldTransitively(Invoice.class, "supplierId");
      invoiceNumber = com.redis.om.spring.util.ObjectUtils.getDeclaredFieldTransitively(Invoice.class, "invoiceNumber");
      exchangeRateToEGP = com.redis.om.spring.util.ObjectUtils.getDeclaredFieldTransitively(Invoice.class, "exchangeRateToEGP");
      CUSTOMER_ID = new NonIndexedNumericField<Invoice, Long>(new SearchFieldAccessor("customerId", "$.customerId", customerId),false);
      TO_ID = new NonIndexedNumericField<Invoice, Long>(new SearchFieldAccessor("toId", "$.toId", toId),false);
      ID = new NumericField<Invoice, Long>(new SearchFieldAccessor("id", "$.id", id),true);
      FROM_NAME = new NonIndexedTextField<Invoice, String>(new SearchFieldAccessor("fromName", "$.fromName", fromName),false);
      NOTES = new NonIndexedTextField<Invoice, String>(new SearchFieldAccessor("notes", "$.notes", notes),false);
      ITEMS = new NonIndexedTagField<Invoice, List<InvoiceItem>>(new SearchFieldAccessor("items", "$.items", items),false);
      TO_TYPE = new NonIndexedTextField<Invoice, String>(new SearchFieldAccessor("toType", "$.toType", toType),false);
      INVOICE_DATE = new NonIndexedNumericField<Invoice, LocalDate>(new SearchFieldAccessor("invoiceDate", "$.invoiceDate", invoiceDate),false);
      TOTAL_AMOUNT = new NonIndexedNumericField<Invoice, BigDecimal>(new SearchFieldAccessor("totalAmount", "$.totalAmount", totalAmount),false);
      FROM_ID = new NonIndexedNumericField<Invoice, Long>(new SearchFieldAccessor("fromId", "$.fromId", fromId),false);
      TYPE = new NonIndexedTextField<Invoice, String>(new SearchFieldAccessor("type", "$.type", type),false);
      TO_NAME = new NonIndexedTextField<Invoice, String>(new SearchFieldAccessor("toName", "$.toName", toName),false);
      SUPPLIER_NAME = new NonIndexedTextField<Invoice, String>(new SearchFieldAccessor("supplierName", "$.supplierName", supplierName),false);
      PAID_AMOUNT = new NonIndexedNumericField<Invoice, BigDecimal>(new SearchFieldAccessor("paidAmount", "$.paidAmount", paidAmount),false);
      TOTAL_DISCOUNT = new NonIndexedNumericField<Invoice, BigDecimal>(new SearchFieldAccessor("totalDiscount", "$.totalDiscount", totalDiscount),false);
      UPDATED_AT = new NonIndexedNumericField<Invoice, LocalDateTime>(new SearchFieldAccessor("updatedAt", "$.updatedAt", updatedAt),false);
      CURRENCY = new NonIndexedTextField<Invoice, String>(new SearchFieldAccessor("currency", "$.currency", currency),false);
      TOTAL_AMOUNT_EGP = new NonIndexedNumericField<Invoice, BigDecimal>(new SearchFieldAccessor("totalAmountEGP", "$.totalAmountEGP", totalAmountEGP),false);
      CREATED_AT = new NonIndexedNumericField<Invoice, LocalDateTime>(new SearchFieldAccessor("createdAt", "$.createdAt", createdAt),false);
      CUSTOMER_NAME = new NonIndexedTextField<Invoice, String>(new SearchFieldAccessor("customerName", "$.customerName", customerName),false);
      PAYMENT_METHOD = new NonIndexedTextField<Invoice, String>(new SearchFieldAccessor("paymentMethod", "$.paymentMethod", paymentMethod),false);
      FROM_TYPE = new NonIndexedTextField<Invoice, String>(new SearchFieldAccessor("fromType", "$.fromType", fromType),false);
      SUPPLIER_ID = new NonIndexedNumericField<Invoice, Long>(new SearchFieldAccessor("supplierId", "$.supplierId", supplierId),false);
      INVOICE_NUMBER = new NonIndexedTextField<Invoice, String>(new SearchFieldAccessor("invoiceNumber", "$.invoiceNumber", invoiceNumber),false);
      EXCHANGE_RATE_TO_EGP = new NonIndexedNumericField<Invoice, BigDecimal>(new SearchFieldAccessor("exchangeRateToEGP", "$.exchangeRateToEGP", exchangeRateToEGP),false);
      _KEY = new MetamodelField<Invoice, String>("__key", String.class, true);
      _THIS = new MetamodelField<Invoice, Invoice>("__this", Invoice.class, true);
    } catch(NoSuchFieldException | SecurityException e) {
      System.err.println(e.getMessage());
    }
  }
}
