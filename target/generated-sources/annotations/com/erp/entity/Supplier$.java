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
import java.time.LocalDateTime;

public final class Supplier$ {
  public static Field ownerType;

  public static Field ownerId;

  public static Field notes;

  public static Field bankInfo;

  public static Field id;

  public static Field phone2;

  public static Field phone;

  public static Field code;

  public static Field createdAt;

  public static Field country;

  public static Field email;

  public static Field name;

  public static Field address;

  public static Field isActive;

  public static Field updatedAt;

  public static NonIndexedTextField<Supplier, String> OWNER_TYPE;

  public static NonIndexedNumericField<Supplier, Long> OWNER_ID;

  public static NonIndexedTextField<Supplier, String> NOTES;

  public static NonIndexedTextField<Supplier, String> BANK_INFO;

  public static NumericField<Supplier, Long> ID;

  public static NonIndexedTextField<Supplier, String> PHONE2;

  public static NonIndexedTextField<Supplier, String> PHONE;

  public static NonIndexedTextField<Supplier, String> CODE;

  public static NonIndexedNumericField<Supplier, LocalDateTime> CREATED_AT;

  public static NonIndexedTextField<Supplier, String> COUNTRY;

  public static NonIndexedTextField<Supplier, String> EMAIL;

  public static NonIndexedTextField<Supplier, String> NAME;

  public static NonIndexedTextField<Supplier, String> ADDRESS;

  public static NonIndexedBooleanField<Supplier, Boolean> IS_ACTIVE;

  public static NonIndexedNumericField<Supplier, LocalDateTime> UPDATED_AT;

  public static MetamodelField<Supplier, String> _KEY;

  public static MetamodelField<Supplier, Supplier> _THIS;

  static {
    try {
      ownerType = com.redis.om.spring.util.ObjectUtils.getDeclaredFieldTransitively(Supplier.class, "ownerType");
      ownerId = com.redis.om.spring.util.ObjectUtils.getDeclaredFieldTransitively(Supplier.class, "ownerId");
      notes = com.redis.om.spring.util.ObjectUtils.getDeclaredFieldTransitively(Supplier.class, "notes");
      bankInfo = com.redis.om.spring.util.ObjectUtils.getDeclaredFieldTransitively(Supplier.class, "bankInfo");
      id = com.redis.om.spring.util.ObjectUtils.getDeclaredFieldTransitively(Supplier.class, "id");
      phone2 = com.redis.om.spring.util.ObjectUtils.getDeclaredFieldTransitively(Supplier.class, "phone2");
      phone = com.redis.om.spring.util.ObjectUtils.getDeclaredFieldTransitively(Supplier.class, "phone");
      code = com.redis.om.spring.util.ObjectUtils.getDeclaredFieldTransitively(Supplier.class, "code");
      createdAt = com.redis.om.spring.util.ObjectUtils.getDeclaredFieldTransitively(Supplier.class, "createdAt");
      country = com.redis.om.spring.util.ObjectUtils.getDeclaredFieldTransitively(Supplier.class, "country");
      email = com.redis.om.spring.util.ObjectUtils.getDeclaredFieldTransitively(Supplier.class, "email");
      name = com.redis.om.spring.util.ObjectUtils.getDeclaredFieldTransitively(Supplier.class, "name");
      address = com.redis.om.spring.util.ObjectUtils.getDeclaredFieldTransitively(Supplier.class, "address");
      isActive = com.redis.om.spring.util.ObjectUtils.getDeclaredFieldTransitively(Supplier.class, "isActive");
      updatedAt = com.redis.om.spring.util.ObjectUtils.getDeclaredFieldTransitively(Supplier.class, "updatedAt");
      OWNER_TYPE = new NonIndexedTextField<Supplier, String>(new SearchFieldAccessor("ownerType", "$.ownerType", ownerType),false);
      OWNER_ID = new NonIndexedNumericField<Supplier, Long>(new SearchFieldAccessor("ownerId", "$.ownerId", ownerId),false);
      NOTES = new NonIndexedTextField<Supplier, String>(new SearchFieldAccessor("notes", "$.notes", notes),false);
      BANK_INFO = new NonIndexedTextField<Supplier, String>(new SearchFieldAccessor("bankInfo", "$.bankInfo", bankInfo),false);
      ID = new NumericField<Supplier, Long>(new SearchFieldAccessor("id", "$.id", id),true);
      PHONE2 = new NonIndexedTextField<Supplier, String>(new SearchFieldAccessor("phone2", "$.phone2", phone2),false);
      PHONE = new NonIndexedTextField<Supplier, String>(new SearchFieldAccessor("phone", "$.phone", phone),false);
      CODE = new NonIndexedTextField<Supplier, String>(new SearchFieldAccessor("code", "$.code", code),false);
      CREATED_AT = new NonIndexedNumericField<Supplier, LocalDateTime>(new SearchFieldAccessor("createdAt", "$.createdAt", createdAt),false);
      COUNTRY = new NonIndexedTextField<Supplier, String>(new SearchFieldAccessor("country", "$.country", country),false);
      EMAIL = new NonIndexedTextField<Supplier, String>(new SearchFieldAccessor("email", "$.email", email),false);
      NAME = new NonIndexedTextField<Supplier, String>(new SearchFieldAccessor("name", "$.name", name),false);
      ADDRESS = new NonIndexedTextField<Supplier, String>(new SearchFieldAccessor("address", "$.address", address),false);
      IS_ACTIVE = new NonIndexedBooleanField<Supplier, Boolean>(new SearchFieldAccessor("isActive", "$.isActive", isActive),false);
      UPDATED_AT = new NonIndexedNumericField<Supplier, LocalDateTime>(new SearchFieldAccessor("updatedAt", "$.updatedAt", updatedAt),false);
      _KEY = new MetamodelField<Supplier, String>("__key", String.class, true);
      _THIS = new MetamodelField<Supplier, Supplier>("__this", Supplier.class, true);
    } catch(NoSuchFieldException | SecurityException e) {
      System.err.println(e.getMessage());
    }
  }
}
