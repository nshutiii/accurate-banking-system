package com.accuratebank.util;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.regex.Pattern;

/**
 * Utility class for input validation Implements the five technical validations required by the
 * project
 */
public class Validator {

  // Email validation pattern
  private static final Pattern EMAIL_PATTERN =
      Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

  // Phone number pattern (Rwanda format)
  private static final Pattern PHONE_PATTERN = Pattern.compile("^(\\+250|0)?[7][0-9]{8}$");

  // Valid user roles
  private static final String[] VALID_ROLES = {"ADMIN", "TELLER", "MANAGER"};

  // Valid account types
  private static final String[] VALID_ACCOUNT_TYPES = {"SAVINGS", "CHECKING", "LOAN"};

  /** Validation 1: Check if a field is null or empty */
  public static boolean isNullOrEmpty(String value) {
    return value == null || value.trim().isEmpty();
  }

  /** Validation 2: Validate numeric input */
  public static boolean isValidNumeric(String value) {
    if (isNullOrEmpty(value)) return false;
    try {
      new BigDecimal(value);
      return true;
    } catch (NumberFormatException e) {
      return false;
    }
  }

  /** Validation 3: Validate date input (yyyy-MM-dd format) */
  public static boolean isValidDate(String dateStr) {
    if (isNullOrEmpty(dateStr)) return false;
    try {
      LocalDate.parse(dateStr, DateTimeFormatter.ISO_LOCAL_DATE);
      return true;
    } catch (DateTimeParseException e) {
      return false;
    }
  }

  /** Validation 4: Validate email format */
  public static boolean isValidEmail(String email) {
    if (isNullOrEmpty(email)) return false;
    return EMAIL_PATTERN.matcher(email).matches();
  }

  /** Validation 5: Validate user role (restricted roles) */
  public static boolean isValidRole(String role) {
    if (isNullOrEmpty(role)) return false;
    for (String validRole : VALID_ROLES) {
      if (validRole.equalsIgnoreCase(role)) {
        return true;
      }
    }
    return false;
  }

  /** Additional: Validate phone number */
  public static boolean isValidPhoneNumber(String phone) {
    if (isNullOrEmpty(phone)) return false;
    return PHONE_PATTERN.matcher(phone).matches();
  }

  /** Additional: Validate string length */
  public static boolean isValidLength(String value, int minLength, int maxLength) {
    if (value == null) return false;
    int length = value.length();
    return length >= minLength && length <= maxLength;
  }

  /** Additional: Validate account type */
  public static boolean isValidAccountType(String accountType) {
    if (isNullOrEmpty(accountType)) return false;
    for (String validType : VALID_ACCOUNT_TYPES) {
      if (validType.equalsIgnoreCase(accountType)) {
        return true;
      }
    }
    return false;
  }

  /** Additional: Validate positive amount */
  public static boolean isPositiveAmount(BigDecimal amount) {
    return amount != null && amount.compareTo(BigDecimal.ZERO) > 0;
  }

  /** Additional: Validate minimum age */
  public static boolean isMinimumAge(LocalDate dateOfBirth, int minimumAge) {
    if (dateOfBirth == null) return false;
    LocalDate minimumDate = LocalDate.now().minusYears(minimumAge);
    return dateOfBirth.isBefore(minimumDate) || dateOfBirth.isEqual(minimumDate);
  }
}
