package org.larder.cookingassistance.adapter.in.rest;

import java.util.List;
import java.util.Objects;
import org.springframework.lang.Nullable;

/**
 * The spec's optional arrays: absent when there is nothing to show, never empty or null; absent in
 * a request, no items.
 */
final class OptionalArrays {

  private OptionalArrays() {}

  @Nullable
  static <T> List<T> absentWhenEmpty(List<T> items) {
    return items.isEmpty() ? null : items;
  }

  static <T> List<T> emptyWhenAbsent(@Nullable List<T> items) {
    return Objects.requireNonNullElse(items, List.of());
  }
}
