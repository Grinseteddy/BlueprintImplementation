package org.larder.cookingassistance.adapter.out.persistence;

import java.util.List;

/** The spec's optional arrays: absent when there is nothing to show, never empty or null. */
final class OptionalArrays {

  private OptionalArrays() {}

  static <T> List<T> absentWhenEmpty(List<T> items) {
    return items.isEmpty() ? null : items;
  }
}
