package org.larder.cookingassistance.adapter.in.messaging;

/**
 * The message breaks the spec only by an enum value this service does not know yet; a tolerant
 * reader ignores it (backlog #13, AsyncAPI info).
 */
final class UnknownEnumValue extends RuntimeException {

  private static final long serialVersionUID = 1L;

  UnknownEnumValue() {
    super("unknown enum value");
  }
}
