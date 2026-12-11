package org.larder.cookingassistance.domain.helprequest;

// INV-27 (step 3 r36, security review SEC-25): a budget is 0 to 100,000 euro with at most 2
// decimals
/**
 * A meal-plan request whose Occasion budget is below 0, beyond 100,000 euro or finer than a cent.
 */
public final class BudgetOutOfBounds extends DomainRejection {
  public BudgetOutOfBounds() {
    super("INV-27", "VALIDATION_FAILED", "A budget is 0 to 100,000 euro with at most 2 decimals");
  }
}
