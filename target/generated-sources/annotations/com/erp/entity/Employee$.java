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
import java.time.LocalDate;
import java.time.LocalDateTime;

public final class Employee$ {
  public static Field phone;

  public static Field department;

  public static Field hireDate;

  public static Field updatedAt;

  public static Field baseSalary;

  public static Field notes;

  public static Field fullName;

  public static Field address;

  public static Field createdAt;

  public static Field isActive;

  public static Field id;

  public static Field email;

  public static Field ownerType;

  public static Field position;

  public static Field ownerId;

  public static Field nationalId;

  public static NonIndexedTextField<Employee, String> PHONE;

  public static NonIndexedTextField<Employee, String> DEPARTMENT;

  public static NonIndexedNumericField<Employee, LocalDate> HIRE_DATE;

  public static NonIndexedNumericField<Employee, LocalDateTime> UPDATED_AT;

  public static NonIndexedNumericField<Employee, BigDecimal> BASE_SALARY;

  public static NonIndexedTextField<Employee, String> NOTES;

  public static NonIndexedTextField<Employee, String> FULL_NAME;

  public static NonIndexedTextField<Employee, String> ADDRESS;

  public static NonIndexedNumericField<Employee, LocalDateTime> CREATED_AT;

  public static NonIndexedBooleanField<Employee, Boolean> IS_ACTIVE;

  public static NumericField<Employee, Long> ID;

  public static NonIndexedTextField<Employee, String> EMAIL;

  public static NonIndexedTextField<Employee, String> OWNER_TYPE;

  public static NonIndexedTextField<Employee, String> POSITION;

  public static NonIndexedNumericField<Employee, Long> OWNER_ID;

  public static NonIndexedTextField<Employee, String> NATIONAL_ID;

  public static MetamodelField<Employee, String> _KEY;

  public static MetamodelField<Employee, Employee> _THIS;

  static {
    try {
      phone = com.redis.om.spring.util.ObjectUtils.getDeclaredFieldTransitively(Employee.class, "phone");
      department = com.redis.om.spring.util.ObjectUtils.getDeclaredFieldTransitively(Employee.class, "department");
      hireDate = com.redis.om.spring.util.ObjectUtils.getDeclaredFieldTransitively(Employee.class, "hireDate");
      updatedAt = com.redis.om.spring.util.ObjectUtils.getDeclaredFieldTransitively(Employee.class, "updatedAt");
      baseSalary = com.redis.om.spring.util.ObjectUtils.getDeclaredFieldTransitively(Employee.class, "baseSalary");
      notes = com.redis.om.spring.util.ObjectUtils.getDeclaredFieldTransitively(Employee.class, "notes");
      fullName = com.redis.om.spring.util.ObjectUtils.getDeclaredFieldTransitively(Employee.class, "fullName");
      address = com.redis.om.spring.util.ObjectUtils.getDeclaredFieldTransitively(Employee.class, "address");
      createdAt = com.redis.om.spring.util.ObjectUtils.getDeclaredFieldTransitively(Employee.class, "createdAt");
      isActive = com.redis.om.spring.util.ObjectUtils.getDeclaredFieldTransitively(Employee.class, "isActive");
      id = com.redis.om.spring.util.ObjectUtils.getDeclaredFieldTransitively(Employee.class, "id");
      email = com.redis.om.spring.util.ObjectUtils.getDeclaredFieldTransitively(Employee.class, "email");
      ownerType = com.redis.om.spring.util.ObjectUtils.getDeclaredFieldTransitively(Employee.class, "ownerType");
      position = com.redis.om.spring.util.ObjectUtils.getDeclaredFieldTransitively(Employee.class, "position");
      ownerId = com.redis.om.spring.util.ObjectUtils.getDeclaredFieldTransitively(Employee.class, "ownerId");
      nationalId = com.redis.om.spring.util.ObjectUtils.getDeclaredFieldTransitively(Employee.class, "nationalId");
      PHONE = new NonIndexedTextField<Employee, String>(new SearchFieldAccessor("phone", "$.phone", phone),false);
      DEPARTMENT = new NonIndexedTextField<Employee, String>(new SearchFieldAccessor("department", "$.department", department),false);
      HIRE_DATE = new NonIndexedNumericField<Employee, LocalDate>(new SearchFieldAccessor("hireDate", "$.hireDate", hireDate),false);
      UPDATED_AT = new NonIndexedNumericField<Employee, LocalDateTime>(new SearchFieldAccessor("updatedAt", "$.updatedAt", updatedAt),false);
      BASE_SALARY = new NonIndexedNumericField<Employee, BigDecimal>(new SearchFieldAccessor("baseSalary", "$.baseSalary", baseSalary),false);
      NOTES = new NonIndexedTextField<Employee, String>(new SearchFieldAccessor("notes", "$.notes", notes),false);
      FULL_NAME = new NonIndexedTextField<Employee, String>(new SearchFieldAccessor("fullName", "$.fullName", fullName),false);
      ADDRESS = new NonIndexedTextField<Employee, String>(new SearchFieldAccessor("address", "$.address", address),false);
      CREATED_AT = new NonIndexedNumericField<Employee, LocalDateTime>(new SearchFieldAccessor("createdAt", "$.createdAt", createdAt),false);
      IS_ACTIVE = new NonIndexedBooleanField<Employee, Boolean>(new SearchFieldAccessor("isActive", "$.isActive", isActive),false);
      ID = new NumericField<Employee, Long>(new SearchFieldAccessor("id", "$.id", id),true);
      EMAIL = new NonIndexedTextField<Employee, String>(new SearchFieldAccessor("email", "$.email", email),false);
      OWNER_TYPE = new NonIndexedTextField<Employee, String>(new SearchFieldAccessor("ownerType", "$.ownerType", ownerType),false);
      POSITION = new NonIndexedTextField<Employee, String>(new SearchFieldAccessor("position", "$.position", position),false);
      OWNER_ID = new NonIndexedNumericField<Employee, Long>(new SearchFieldAccessor("ownerId", "$.ownerId", ownerId),false);
      NATIONAL_ID = new NonIndexedTextField<Employee, String>(new SearchFieldAccessor("nationalId", "$.nationalId", nationalId),false);
      _KEY = new MetamodelField<Employee, String>("__key", String.class, true);
      _THIS = new MetamodelField<Employee, Employee>("__this", Employee.class, true);
    } catch(NoSuchFieldException | SecurityException e) {
      System.err.println(e.getMessage());
    }
  }
}
