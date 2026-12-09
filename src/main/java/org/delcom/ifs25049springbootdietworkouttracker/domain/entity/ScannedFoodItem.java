package org.delcom.ifs25049springbootdietworkouttracker.domain.entity;

/** Satu item makanan hasil pemindaian foto. */
public record ScannedFoodItem(String name, int calories, String portion) {
}
