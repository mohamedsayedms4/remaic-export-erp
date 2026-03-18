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

public final class Customer$ {
  public static Field isActive;

  public static Field name;

  public static Field createdAt;

  public static Field address;

  public static Field updatedAt;

  public static Field phone;

  public static Field bankInfo;

  public static Field phone2;

  public static Field ownerType;

  public static Field id;

  public static Field code;

  public static Field notes;

  public static Field email;

  public static Field ownerId;

  public static Field country;

  public static NonIndexedBooleanField<Customer, Boolean> IS_ACTIVE;

  public static NonIndexedTextField<Customer, String> NAME;

  public static NonIndexedNumericField<Customer, LocalDateTime> CREATED_AT;

  public static NonIndexedTextField<Customer, String> ADDRESS;

  public static NonIndexedNumericField<Customer, LocalDateTime> UPDATED_AT;

  public static NonIndexedTextField<Customer, String> PHONE;

  public static NonIndexedTextField<Customer, String> BANK_INFO;

  public static NonIndexedTextField<Customer, String> PHONE2;

  public static NonIndexedTextField<Customer, String> OWNER_TYPE;

  public static NumericField<Customer, Long> ID;

  public static NonIndexedTextField<Customer, String> CODE;

  public static NonIndexedTextField<Customer, String> NOTES;

  public static NonIndexedTextField<Customer, String> EMAIL;

  public static NonIndexedNumericField<Customer, Long> OWNER_ID;

  public static NonIndexedTextField<Customer, String> COUNTRY;

  public static MetamodelField<Customer, String> _KEY;

  public static MetamodelField<Customer, Customer> _THIS;

  static {
    try {
      isActive = com.redis.om.spring.util.ObjectUtils.getDeclaredFieldTransitively(Customer.class, "isActive");
      name = com.redis.om.spring.util.ObjectUtils.getDeclaredFieldTransitively(Customer.class, "name");
      createdAt = com.redis.om.spring.util.ObjectUtils.getDeclaredFieldTransitively(Customer.class, "createdAt");
      address = com.redis.om.spring.util.ObjectUtils.getDeclaredFieldTransitively(Customer.class, "address");
      updatedAt = com.redis.om.spring.util.ObjectUtils.getDeclaredFieldTransitively(Customer.class, "updatedAt");
      phone = com.redis.om.spring.util.ObjectUtils.getDeclaredFieldTransitively(Customer.class, "phone");
      bankInfo = com.redis.om.spring.util.ObjectUtils.getDeclaredFieldTransitively(Customer.class, "bankInfo");
      phone2 = com.redis.om.spring.util.ObjectUtils.getDeclaredFieldTransitively(Customer.class, "phone2");
      ownerType = com.redis.om.spring.util.ObjectUtils.getDeclaredFieldTransitively(Customer.class, "ownerType");
      id = com.redis.om.spring.util.ObjectUtils.getDeclaredFieldTransitively(Customer.class, "id");
      code = com.redis.om.spring.util.ObjectUtils.getDeclaredFieldTransitively(Customer.class, "code");
      notes = com.redis.om.spring.util.ObjectUtils.getDeclaredFieldTransitively(Customer.class, "notes");
      email = com.redis.om.spring.util.ObjectUtils.getDeclaredFieldTransitively(Customer.class, "email");
      ownerId = com.redis.om.spring.util.ObjectUtils.getDeclaredFieldTransitively(Customer.class, "ownerId");
      country = com.redis.om.spring.util.ObjectUtils.getDeclaredFieldTransitively(Customer.class, "country");
      IS_ACTIVE = new NonIndexedBooleanField<Customer, Boolean>(new SearchFieldAccessor("isActive", "$.isActive", isActive),false);
      NAME = new NonIndexedTextField<Customer, String>(new SearchFieldAccessor("name", "$.name", name),false);
      CREATED_AT = new NonIndexedNumericField<Customer, LocalDateTime>(new SearchFieldAccessor("createdAt", "$.createdAt", createdAt),false);
      ADDRESS = new NonIndexedTextField<Customer, String>(new SearchFieldAccessor("address", "$.address", address),false);
      UPDATED_AT = new NonIndexedNumericField<Customer, LocalDateTime>(new SearchFieldAccessor("updatedAt", "$.updatedAt", updatedAt),false);
      PHONE = new NonIndexedTextField<Customer, String>(new SearchFieldAccessor("phone", "$.phone", phone),false);
      BANK_INFO = new NonIndexedTextField<Customer, String>(new SearchFieldAccessor("bankInfo", "$.bankInfo", bankInfo),false);
      PHONE2 = new NonIndexedTextField<Customer, String>(new SearchFieldAccessor("phone2", "$.phone2", phone2),false);
      OWNER_TYPE = new NonIndexedTextField<Customer, String>(new SearchFieldAccessor("ownerType", "$.ownerType", ownerType),false);
      ID = new NumericField<Customer, Long>(new SearchFieldAccessor("id", "$.id", id),true);
      CODE = new NonIndexedTextField<Customer, String>(new SearchFieldAccessor("code", "$.code", code),false);
      NOTES = new NonIndexedTextField<Customer, String>(new SearchFieldAccessor("notes", "$.notes", notes),false);
      EMAIL = new NonIndexedTextField<Customer, String>(new SearchFieldAccessor("email", "$.email", email),false);
      OWNER_ID = new NonIndexedNumericField<Customer, Long>(new SearchFieldAccessor("ownerId", "$.ownerId", ownerId),false);
      COUNTRY = new NonIndexedTextField<Customer, String>(new SearchFieldAccessor("country", "$.country", country),false);
      _KEY = new MetamodelField<Customer, String>("__key", String.class, true);
      _THIS = new MetamodelField<Customer, Customer>("__this", Customer.class, true);
    } catch(NoSuchFieldException | SecurityException e) {
      System.err.println(e.getMessage());
    }
  }
}
