package org.larder.cookingassistance.domain.helprequest;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** The typed reference to a Cook is never empty (defect found in step 9 of increment 4). */
class CookIdTest {

  @DisplayName(
      "a CookId of null is refused (NullPointerException naming the CookId), so a missing Chef cannot pass ensureChefPicked as CookId(null) -- B1-S01 US-CA-01a INV-29 (defect from step 9, user 2026-12-06)")
  @Test
  void aCookIdOfNullIsRefused() {
    assertThatThrownBy(() -> new CookId(null))
        .isInstanceOf(NullPointerException.class)
        .hasMessageContaining("CookId");
  }
}
