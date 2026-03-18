package com.erp.entity;

import com.redis.om.spring.metamodel.MetamodelField;
import com.redis.om.spring.metamodel.SearchFieldAccessor;
import com.redis.om.spring.metamodel.indexed.NumericField;
import com.redis.om.spring.metamodel.nonindexed.NonIndexedBooleanField;
import com.redis.om.spring.metamodel.nonindexed.NonIndexedNumericField;
import com.redis.om.spring.metamodel.nonindexed.NonIndexedTextField;
import java.lang.Boolean;
import java.lang.Integer;
import java.lang.Long;
import java.lang.NoSuchFieldException;
import java.lang.SecurityException;
import java.lang.String;
import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public final class Product$ {
  public static Field importPriceRMB;

  public static Field createdAt;

  public static Field description;

  public static Field totalPriceUSD;

  public static Field totalPriceRMB;

  public static Field updatedAt;

  public static Field importPriceEGP;

  public static Field primaryCurrency;

  public static Field notes;

  public static Field sku;

  public static Field category;

  public static Field image;

  public static Field ownerType;

  public static Field itemsPerCarton;

  public static Field isActive;

  public static Field importPriceUSD;

  public static Field carton;

  public static Field totalCartons;

  public static Field name;

  public static Field id;

  public static Field unit;

  public static Field ownerId;

  public static Field totalPriceEGP;

  public static NonIndexedNumericField<Product, BigDecimal> IMPORT_PRICE_RMB;

  public static NonIndexedNumericField<Product, LocalDateTime> CREATED_AT;

  public static NonIndexedTextField<Product, String> DESCRIPTION;

  public static NonIndexedNumericField<Product, BigDecimal> TOTAL_PRICE_USD;

  public static NonIndexedNumericField<Product, BigDecimal> TOTAL_PRICE_RMB;

  public static NonIndexedNumericField<Product, LocalDateTime> UPDATED_AT;

  public static NonIndexedNumericField<Product, BigDecimal> IMPORT_PRICE_EGP;

  public static NonIndexedTextField<Product, String> PRIMARY_CURRENCY;

  public static NonIndexedTextField<Product, String> NOTES;

  public static NonIndexedTextField<Product, String> SKU;

  public static NonIndexedTextField<Product, String> CATEGORY;

  public static NonIndexedTextField<Product, String> IMAGE;

  public static NonIndexedTextField<Product, String> OWNER_TYPE;

  public static NonIndexedNumericField<Product, Integer> ITEMS_PER_CARTON;

  public static NonIndexedBooleanField<Product, Boolean> IS_ACTIVE;

  public static NonIndexedNumericField<Product, BigDecimal> IMPORT_PRICE_USD;

  public static NonIndexedTextField<Product, String> CARTON;

  public static NonIndexedNumericField<Product, Integer> TOTAL_CARTONS;

  public static NonIndexedTextField<Product, String> NAME;

  public static NumericField<Product, Long> ID;

  public static NonIndexedTextField<Product, String> UNIT;

  public static NonIndexedNumericField<Product, Long> OWNER_ID;

  public static NonIndexedNumericField<Product, BigDecimal> TOTAL_PRICE_EGP;

  public static MetamodelField<Product, String> _KEY;

  public static MetamodelField<Product, Product> _THIS;

  static {
    try {
      importPriceRMB = com.redis.om.spring.util.ObjectUtils.getDeclaredFieldTransitively(Product.class, "importPriceRMB");
      createdAt = com.redis.om.spring.util.ObjectUtils.getDeclaredFieldTransitively(Product.class, "createdAt");
      description = com.redis.om.spring.util.ObjectUtils.getDeclaredFieldTransitively(Product.class, "description");
      totalPriceUSD = com.redis.om.spring.util.ObjectUtils.getDeclaredFieldTransitively(Product.class, "totalPriceUSD");
      totalPriceRMB = com.redis.om.spring.util.ObjectUtils.getDeclaredFieldTransitively(Product.class, "totalPriceRMB");
      updatedAt = com.redis.om.spring.util.ObjectUtils.getDeclaredFieldTransitively(Product.class, "updatedAt");
      importPriceEGP = com.redis.om.spring.util.ObjectUtils.getDeclaredFieldTransitively(Product.class, "importPriceEGP");
      primaryCurrency = com.redis.om.spring.util.ObjectUtils.getDeclaredFieldTransitively(Product.class, "primaryCurrency");
      notes = com.redis.om.spring.util.ObjectUtils.getDeclaredFieldTransitively(Product.class, "notes");
      sku = com.redis.om.spring.util.ObjectUtils.getDeclaredFieldTransitively(Product.class, "sku");
      category = com.redis.om.spring.util.ObjectUtils.getDeclaredFieldTransitively(Product.class, "category");
      image = com.redis.om.spring.util.ObjectUtils.getDeclaredFieldTransitively(Product.class, "image");
      ownerType = com.redis.om.spring.util.ObjectUtils.getDeclaredFieldTransitively(Product.class, "ownerType");
      itemsPerCarton = com.redis.om.spring.util.ObjectUtils.getDeclaredFieldTransitively(Product.class, "itemsPerCarton");
      isActive = com.redis.om.spring.util.ObjectUtils.getDeclaredFieldTransitively(Product.class, "isActive");
      importPriceUSD = com.redis.om.spring.util.ObjectUtils.getDeclaredFieldTransitively(Product.class, "importPriceUSD");
      carton = com.redis.om.spring.util.ObjectUtils.getDeclaredFieldTransitively(Product.class, "carton");
      totalCartons = com.redis.om.spring.util.ObjectUtils.getDeclaredFieldTransitively(Product.class, "totalCartons");
      name = com.redis.om.spring.util.ObjectUtils.getDeclaredFieldTransitively(Product.class, "name");
      id = com.redis.om.spring.util.ObjectUtils.getDeclaredFieldTransitively(Product.class, "id");
      unit = com.redis.om.spring.util.ObjectUtils.getDeclaredFieldTransitively(Product.class, "unit");
      ownerId = com.redis.om.spring.util.ObjectUtils.getDeclaredFieldTransitively(Product.class, "ownerId");
      totalPriceEGP = com.redis.om.spring.util.ObjectUtils.getDeclaredFieldTransitively(Product.class, "totalPriceEGP");
      IMPORT_PRICE_RMB = new NonIndexedNumericField<Product, BigDecimal>(new SearchFieldAccessor("importPriceRMB", "$.importPriceRMB", importPriceRMB),false);
      CREATED_AT = new NonIndexedNumericField<Product, LocalDateTime>(new SearchFieldAccessor("createdAt", "$.createdAt", createdAt),false);
      DESCRIPTION = new NonIndexedTextField<Product, String>(new SearchFieldAccessor("description", "$.description", description),false);
      TOTAL_PRICE_USD = new NonIndexedNumericField<Product, BigDecimal>(new SearchFieldAccessor("totalPriceUSD", "$.totalPriceUSD", totalPriceUSD),false);
      TOTAL_PRICE_RMB = new NonIndexedNumericField<Product, BigDecimal>(new SearchFieldAccessor("totalPriceRMB", "$.totalPriceRMB", totalPriceRMB),false);
      UPDATED_AT = new NonIndexedNumericField<Product, LocalDateTime>(new SearchFieldAccessor("updatedAt", "$.updatedAt", updatedAt),false);
      IMPORT_PRICE_EGP = new NonIndexedNumericField<Product, BigDecimal>(new SearchFieldAccessor("importPriceEGP", "$.importPriceEGP", importPriceEGP),false);
      PRIMARY_CURRENCY = new NonIndexedTextField<Product, String>(new SearchFieldAccessor("primaryCurrency", "$.primaryCurrency", primaryCurrency),false);
      NOTES = new NonIndexedTextField<Product, String>(new SearchFieldAccessor("notes", "$.notes", notes),false);
      SKU = new NonIndexedTextField<Product, String>(new SearchFieldAccessor("sku", "$.sku", sku),false);
      CATEGORY = new NonIndexedTextField<Product, String>(new SearchFieldAccessor("category", "$.category", category),false);
      IMAGE = new NonIndexedTextField<Product, String>(new SearchFieldAccessor("image", "$.image", image),false);
      OWNER_TYPE = new NonIndexedTextField<Product, String>(new SearchFieldAccessor("ownerType", "$.ownerType", ownerType),false);
      ITEMS_PER_CARTON = new NonIndexedNumericField<Product, Integer>(new SearchFieldAccessor("itemsPerCarton", "$.itemsPerCarton", itemsPerCarton),false);
      IS_ACTIVE = new NonIndexedBooleanField<Product, Boolean>(new SearchFieldAccessor("isActive", "$.isActive", isActive),false);
      IMPORT_PRICE_USD = new NonIndexedNumericField<Product, BigDecimal>(new SearchFieldAccessor("importPriceUSD", "$.importPriceUSD", importPriceUSD),false);
      CARTON = new NonIndexedTextField<Product, String>(new SearchFieldAccessor("carton", "$.carton", carton),false);
      TOTAL_CARTONS = new NonIndexedNumericField<Product, Integer>(new SearchFieldAccessor("totalCartons", "$.totalCartons", totalCartons),false);
      NAME = new NonIndexedTextField<Product, String>(new SearchFieldAccessor("name", "$.name", name),false);
      ID = new NumericField<Product, Long>(new SearchFieldAccessor("id", "$.id", id),true);
      UNIT = new NonIndexedTextField<Product, String>(new SearchFieldAccessor("unit", "$.unit", unit),false);
      OWNER_ID = new NonIndexedNumericField<Product, Long>(new SearchFieldAccessor("ownerId", "$.ownerId", ownerId),false);
      TOTAL_PRICE_EGP = new NonIndexedNumericField<Product, BigDecimal>(new SearchFieldAccessor("totalPriceEGP", "$.totalPriceEGP", totalPriceEGP),false);
      _KEY = new MetamodelField<Product, String>("__key", String.class, true);
      _THIS = new MetamodelField<Product, Product>("__this", Product.class, true);
    } catch(NoSuchFieldException | SecurityException e) {
      System.err.println(e.getMessage());
    }
  }
}
