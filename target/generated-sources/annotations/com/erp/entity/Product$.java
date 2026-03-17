package com.erp.entity;

import com.redis.om.spring.metamodel.MetamodelField;
import com.redis.om.spring.metamodel.SearchFieldAccessor;
import com.redis.om.spring.metamodel.indexed.NumericField;
import com.redis.om.spring.metamodel.nonindexed.NonIndexedBooleanField;
import com.redis.om.spring.metamodel.nonindexed.NonIndexedNumericField;
import com.redis.om.spring.metamodel.nonindexed.NonIndexedTextField;
import java.lang.Boolean;
import java.lang.Long;
import java.lang.NoSuchFieldException;
import java.lang.SecurityException;
import java.lang.String;
import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public final class Product$ {
  public static Field importPriceUSD;

  public static Field updatedAt;

  public static Field name;

  public static Field isActive;

  public static Field id;

  public static Field primaryCurrency;

  public static Field importPriceRMB;

  public static Field sku;

  public static Field description;

  public static Field unit;

  public static Field category;

  public static Field notes;

  public static Field createdAt;

  public static Field importPriceEGP;

  public static Field ownerType;

  public static Field ownerId;

  public static NonIndexedNumericField<Product, BigDecimal> IMPORT_PRICE_USD;

  public static NonIndexedNumericField<Product, LocalDateTime> UPDATED_AT;

  public static NonIndexedTextField<Product, String> NAME;

  public static NonIndexedBooleanField<Product, Boolean> IS_ACTIVE;

  public static NumericField<Product, Long> ID;

  public static NonIndexedTextField<Product, String> PRIMARY_CURRENCY;

  public static NonIndexedNumericField<Product, BigDecimal> IMPORT_PRICE_RMB;

  public static NonIndexedTextField<Product, String> SKU;

  public static NonIndexedTextField<Product, String> DESCRIPTION;

  public static NonIndexedTextField<Product, String> UNIT;

  public static NonIndexedTextField<Product, String> CATEGORY;

  public static NonIndexedTextField<Product, String> NOTES;

  public static NonIndexedNumericField<Product, LocalDateTime> CREATED_AT;

  public static NonIndexedNumericField<Product, BigDecimal> IMPORT_PRICE_EGP;

  public static NonIndexedTextField<Product, String> OWNER_TYPE;

  public static NonIndexedNumericField<Product, Long> OWNER_ID;

  public static MetamodelField<Product, String> _KEY;

  public static MetamodelField<Product, Product> _THIS;

  static {
    try {
      importPriceUSD = com.redis.om.spring.util.ObjectUtils.getDeclaredFieldTransitively(Product.class, "importPriceUSD");
      updatedAt = com.redis.om.spring.util.ObjectUtils.getDeclaredFieldTransitively(Product.class, "updatedAt");
      name = com.redis.om.spring.util.ObjectUtils.getDeclaredFieldTransitively(Product.class, "name");
      isActive = com.redis.om.spring.util.ObjectUtils.getDeclaredFieldTransitively(Product.class, "isActive");
      id = com.redis.om.spring.util.ObjectUtils.getDeclaredFieldTransitively(Product.class, "id");
      primaryCurrency = com.redis.om.spring.util.ObjectUtils.getDeclaredFieldTransitively(Product.class, "primaryCurrency");
      importPriceRMB = com.redis.om.spring.util.ObjectUtils.getDeclaredFieldTransitively(Product.class, "importPriceRMB");
      sku = com.redis.om.spring.util.ObjectUtils.getDeclaredFieldTransitively(Product.class, "sku");
      description = com.redis.om.spring.util.ObjectUtils.getDeclaredFieldTransitively(Product.class, "description");
      unit = com.redis.om.spring.util.ObjectUtils.getDeclaredFieldTransitively(Product.class, "unit");
      category = com.redis.om.spring.util.ObjectUtils.getDeclaredFieldTransitively(Product.class, "category");
      notes = com.redis.om.spring.util.ObjectUtils.getDeclaredFieldTransitively(Product.class, "notes");
      createdAt = com.redis.om.spring.util.ObjectUtils.getDeclaredFieldTransitively(Product.class, "createdAt");
      importPriceEGP = com.redis.om.spring.util.ObjectUtils.getDeclaredFieldTransitively(Product.class, "importPriceEGP");
      ownerType = com.redis.om.spring.util.ObjectUtils.getDeclaredFieldTransitively(Product.class, "ownerType");
      ownerId = com.redis.om.spring.util.ObjectUtils.getDeclaredFieldTransitively(Product.class, "ownerId");
      IMPORT_PRICE_USD = new NonIndexedNumericField<Product, BigDecimal>(new SearchFieldAccessor("importPriceUSD", "$.importPriceUSD", importPriceUSD),false);
      UPDATED_AT = new NonIndexedNumericField<Product, LocalDateTime>(new SearchFieldAccessor("updatedAt", "$.updatedAt", updatedAt),false);
      NAME = new NonIndexedTextField<Product, String>(new SearchFieldAccessor("name", "$.name", name),false);
      IS_ACTIVE = new NonIndexedBooleanField<Product, Boolean>(new SearchFieldAccessor("isActive", "$.isActive", isActive),false);
      ID = new NumericField<Product, Long>(new SearchFieldAccessor("id", "$.id", id),true);
      PRIMARY_CURRENCY = new NonIndexedTextField<Product, String>(new SearchFieldAccessor("primaryCurrency", "$.primaryCurrency", primaryCurrency),false);
      IMPORT_PRICE_RMB = new NonIndexedNumericField<Product, BigDecimal>(new SearchFieldAccessor("importPriceRMB", "$.importPriceRMB", importPriceRMB),false);
      SKU = new NonIndexedTextField<Product, String>(new SearchFieldAccessor("sku", "$.sku", sku),false);
      DESCRIPTION = new NonIndexedTextField<Product, String>(new SearchFieldAccessor("description", "$.description", description),false);
      UNIT = new NonIndexedTextField<Product, String>(new SearchFieldAccessor("unit", "$.unit", unit),false);
      CATEGORY = new NonIndexedTextField<Product, String>(new SearchFieldAccessor("category", "$.category", category),false);
      NOTES = new NonIndexedTextField<Product, String>(new SearchFieldAccessor("notes", "$.notes", notes),false);
      CREATED_AT = new NonIndexedNumericField<Product, LocalDateTime>(new SearchFieldAccessor("createdAt", "$.createdAt", createdAt),false);
      IMPORT_PRICE_EGP = new NonIndexedNumericField<Product, BigDecimal>(new SearchFieldAccessor("importPriceEGP", "$.importPriceEGP", importPriceEGP),false);
      OWNER_TYPE = new NonIndexedTextField<Product, String>(new SearchFieldAccessor("ownerType", "$.ownerType", ownerType),false);
      OWNER_ID = new NonIndexedNumericField<Product, Long>(new SearchFieldAccessor("ownerId", "$.ownerId", ownerId),false);
      _KEY = new MetamodelField<Product, String>("__key", String.class, true);
      _THIS = new MetamodelField<Product, Product>("__this", Product.class, true);
    } catch(NoSuchFieldException | SecurityException e) {
      System.err.println(e.getMessage());
    }
  }
}
